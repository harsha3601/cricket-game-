package com.example.data

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.random.Random

object SimulationEngine {

    /**
     * Generates a balanced 45-match full single round-robin league (every team plays all 9 rivals).
     */
    fun generateLeagueFixtures(teams: List<Team>): List<MatchFixture> {
        val ids = teams.map { it.id }.toMutableList()
        if (ids.size % 2 != 0) return emptyList()
        val numTeams = ids.size
        val numRounds = numTeams - 1
        val matchesPerRound = numTeams / 2
        val fixtures = mutableListOf<MatchFixture>()
        var matchNo = 1

        val rotating = ids.drop(1).toMutableList()
        val fixed = ids.first()

        for (round in 0 until numRounds) {
            val roundTeams = listOf(fixed) + rotating
            for (i in 0 until matchesPerRound) {
                val tA = roundTeams[i]
                val tB = roundTeams[numTeams - 1 - i]
                val home = if ((round + i) % 2 == 0) tA else tB
                val away = if (home == tA) tB else tA
                val venue = teams.find { it.id == home }?.stadium ?: "Neutral Venue"
                fixtures.add(
                    MatchFixture(
                        id = "L_$matchNo",
                        matchNumber = matchNo,
                        round = round + 1,
                        stage = MatchStage.LEAGUE,
                        homeTeamId = home,
                        awayTeamId = away,
                        venue = venue
                    )
                )
                matchNo++
            }
            val last = rotating.removeAt(rotating.lastIndex)
            rotating.add(0, last)
        }
        return fixtures
    }

    fun computeStandings(state: TournamentState): List<StandingRow> {
        val map = state.teams.associate { it.id to StandingRow(teamId = it.id) }.toMutableMap()

        state.fixtures
            .filter { it.stage == MatchStage.LEAGUE && it.isCompleted }
            .sortedBy { it.matchNumber }
            .forEach { fix ->
                val h = map[fix.homeTeamId] ?: return@forEach
                val a = map[fix.awayTeamId] ?: return@forEach
                val homeWon = fix.winnerId == fix.homeTeamId
                val awayWon = fix.winnerId == fix.awayTeamId
                val tied = fix.winnerId == null

                map[fix.homeTeamId] = h.copy(
                    played = h.played + 1,
                    won = h.won + if (homeWon) 1 else 0,
                    lost = h.lost + if (awayWon) 1 else 0,
                    tied = h.tied + if (tied) 1 else 0,
                    points = h.points + when {
                        homeWon -> 2
                        tied -> 1
                        else -> 0
                    },
                    runsFor = h.runsFor + fix.homeRuns,
                    ballsFor = h.ballsFor + max(1, fix.homeBalls),
                    runsAgainst = h.runsAgainst + fix.awayRuns,
                    ballsAgainst = h.ballsAgainst + max(1, fix.awayBalls),
                    form = (h.form + when {
                        homeWon -> "W"
                        tied -> "T"
                        else -> "L"
                    }).takeLast(5)
                )

                map[fix.awayTeamId] = a.copy(
                    played = a.played + 1,
                    won = a.won + if (awayWon) 1 else 0,
                    lost = a.lost + if (homeWon) 1 else 0,
                    tied = a.tied + if (tied) 1 else 0,
                    points = a.points + when {
                        awayWon -> 2
                        tied -> 1
                        else -> 0
                    },
                    runsFor = a.runsFor + fix.awayRuns,
                    ballsFor = a.ballsFor + max(1, fix.awayBalls),
                    runsAgainst = a.runsAgainst + fix.homeRuns,
                    ballsAgainst = a.ballsAgainst + max(1, fix.homeBalls),
                    form = (a.form + when {
                        awayWon -> "W"
                        tied -> "T"
                        else -> "L"
                    }).takeLast(5)
                )
            }

        return map.values.sortedWith(
            compareByDescending<StandingRow> { it.points }
                .thenByDescending { it.nrr }
                .thenByDescending { it.won }
                .thenBy { it.teamId }
        )
    }

    fun teamRatings(state: TournamentState, teamId: String): TeamRatingSummary {
        val team = state.teamById(teamId) ?: return TeamRatingSummary(70, 70, 70, 70)
        val xi = team.playingXiIds.mapNotNull { state.playerById(it) }
            .ifEmpty { state.squadOf(teamId).take(11) }
        if (xi.isEmpty()) return TeamRatingSummary(65, 65, 65, 65)

        val bat = xi.sortedByDescending { it.batting }.take(7).map { it.batting }.average().roundToInt()
        val bowl = xi.sortedByDescending { it.bowling }.take(5).map { it.bowling }.average().roundToInt()
        val power = xi.sortedByDescending { it.power }.take(6).map { it.power }.average().roundToInt()
        val ovr = (bat * 0.45 + bowl * 0.40 + power * 0.15).roundToInt()
        return TeamRatingSummary(bat, bowl, power, ovr)
    }

    /**
     * Simulates a full T20 match (20 overs = 120 balls) ball-by-ball with individual player stats.
     */
    fun simulateMatch(
        state: TournamentState,
        fixture: MatchFixture,
        rng: Random = Random.Default
    ): Pair<TournamentState, MatchFixture> {
        val homeTeam = state.teamById(fixture.homeTeamId) ?: return state to fixture
        val awayTeam = state.teamById(fixture.awayTeamId) ?: return state to fixture
        val homeRatings = teamRatings(state, homeTeam.id)
        val awayRatings = teamRatings(state, awayTeam.id)

        val homeLineup = orderedLineup(state, homeTeam)
        val awayLineup = orderedLineup(state, awayTeam)
        val homeBowlers = orderedBowlers(state, homeTeam)
        val awayBowlers = orderedBowlers(state, awayTeam)

        val batFirstIsHome = rng.nextBoolean()
        val firstTeam = if (batFirstIsHome) homeTeam else awayTeam
        val secondTeam = if (batFirstIsHome) awayTeam else homeTeam

        val playerDeltas = mutableMapOf<String, PlayerStatDelta>()

        val firstInnings = simInnings(
            batLineup = if (batFirstIsHome) homeLineup else awayLineup,
            bowlLineup = if (batFirstIsHome) awayBowlers else homeBowlers,
            batRating = if (batFirstIsHome) homeRatings.batting + 2 else awayRatings.batting,
            bowlRating = if (batFirstIsHome) awayRatings.bowling else homeRatings.bowling + 1,
            target = null,
            maxBalls = 120,
            deltas = playerDeltas,
            rng = rng
        )

        val secondInnings = simInnings(
            batLineup = if (batFirstIsHome) awayLineup else homeLineup,
            bowlLineup = if (batFirstIsHome) homeBowlers else awayBowlers,
            batRating = if (batFirstIsHome) awayRatings.batting else homeRatings.batting + 2,
            bowlRating = if (batFirstIsHome) homeRatings.bowling + 1 else awayRatings.bowling,
            target = firstInnings.runs + 1,
            maxBalls = 120,
            deltas = playerDeltas,
            rng = rng
        )

        val homeRuns = if (batFirstIsHome) firstInnings.runs else secondInnings.runs
        val homeWkts = if (batFirstIsHome) firstInnings.wickets else secondInnings.wickets
        val homeBalls = if (batFirstIsHome) firstInnings.balls else secondInnings.balls
        val awayRuns = if (batFirstIsHome) secondInnings.runs else firstInnings.runs
        val awayWkts = if (batFirstIsHome) secondInnings.wickets else firstInnings.wickets
        val awayBalls = if (batFirstIsHome) secondInnings.balls else firstInnings.balls

        val winnerId: String?
        val summary: String
        when {
            firstInnings.runs > secondInnings.runs -> {
                winnerId = firstTeam.id
                summary = "${firstTeam.shortName} won by ${firstInnings.runs - secondInnings.runs} runs"
            }
            secondInnings.runs > firstInnings.runs -> {
                winnerId = secondTeam.id
                val wktsLeft = (10 - secondInnings.wickets).coerceAtLeast(1)
                summary = "${secondTeam.shortName} won by $wktsLeft wkts"
            }
            else -> {
                // Super Over tie-breaker in playoffs, tie allowed in league
                if (fixture.stage != MatchStage.LEAGUE) {
                    val homeWinsSo = homeRatings.overall + rng.nextInt(10) >= awayRatings.overall + rng.nextInt(10)
                    winnerId = if (homeWinsSo) homeTeam.id else awayTeam.id
                    val wTeam = if (homeWinsSo) homeTeam.shortName else awayTeam.shortName
                    summary = "$wTeam won via Super Over"
                } else {
                    winnerId = null
                    summary = "Match Tied"
                }
            }
        }

        val pomEntry = playerDeltas.maxByOrNull { (_, d) -> d.runs + d.wickets * 24 }
        val pomName = state.playerById(pomEntry?.key)?.name ?: "Team Effort"

        val updatedFixture = fixture.copy(
            isCompleted = true,
            homeRuns = homeRuns,
            homeWickets = homeWkts,
            homeBalls = homeBalls,
            awayRuns = awayRuns,
            awayWickets = awayWkts,
            awayBalls = awayBalls,
            winnerId = winnerId,
            resultSummary = summary,
            playerOfMatch = pomName
        )

        val updatedPlayers = state.players.map { p ->
            val d = playerDeltas[p.id] ?: return@map p
            p.copy(
                seasonRuns = p.seasonRuns + d.runs,
                seasonBalls = p.seasonBalls + d.balls,
                seasonWickets = p.seasonWickets + d.wickets,
                seasonOversBowled = p.seasonOversBowled + (d.ballsBowled / 6),
                seasonRunsConceded = p.seasonRunsConceded + d.runsConceded
            )
        }

        val updatedFixtures = state.fixtures.map { if (it.id == fixture.id) updatedFixture else it }
        var nextState = state.copy(players = updatedPlayers, fixtures = updatedFixtures)
        nextState = advancePlayoffBracketIfNeeded(nextState)
        return nextState to updatedFixture
    }

    /**
     * Commits a playable 3D batting arena match result straight into the real IPL Tournament!
     */
    fun commitPlayableMatchResult(
        state: TournamentState,
        fixtureId: String,
        userRuns: Int,
        userWickets: Int,
        userBalls: Int,
        oppRuns: Int,
        oppWickets: Int,
        oppBalls: Int,
        strikerRunsMap: Map<String, Pair<Int, Int>>
    ): TournamentState {
        val fixture = state.fixtures.find { it.id == fixtureId } ?: return state
        val userIsHome = fixture.homeTeamId == state.userTeamId
        val homeTeam = state.teamById(fixture.homeTeamId) ?: return state
        val awayTeam = state.teamById(fixture.awayTeamId) ?: return state

        val hR = if (userIsHome) userRuns else oppRuns
        val hW = if (userIsHome) userWickets else oppWickets
        val hB = if (userIsHome) userBalls else oppBalls
        val aR = if (userIsHome) oppRuns else userRuns
        val aW = if (userIsHome) oppWickets else userWickets
        val aB = if (userIsHome) oppBalls else userBalls

        val winnerId: String?
        val summary: String
        when {
            hR > aR -> {
                winnerId = homeTeam.id
                summary = if (userIsHome) {
                    "${homeTeam.shortName} won by ${hR - aR} runs"
                } else {
                    "${homeTeam.shortName} won by ${(10 - hW).coerceAtLeast(1)} wkts"
                }
            }
            aR > hR -> {
                winnerId = awayTeam.id
                summary = if (!userIsHome) {
                    "${awayTeam.shortName} won by ${(10 - aW).coerceAtLeast(1)} wkts"
                } else {
                    "${awayTeam.shortName} won by ${aR - hR} runs"
                }
            }
            else -> {
                winnerId = if (fixture.stage != MatchStage.LEAGUE) state.userTeamId else null
                summary = if (fixture.stage != MatchStage.LEAGUE) {
                    "${state.teamById(state.userTeamId)?.shortName} won Super Over!"
                } else "Match Tied"
            }
        }

        val topBatEntry = strikerRunsMap.maxByOrNull { it.value.first }
        val pomName = state.playerById(topBatEntry?.key)?.name
            ?: state.teamById(winnerId)?.shortName ?: "Match Star"

        val updatedFixture = fixture.copy(
            isCompleted = true,
            homeRuns = hR,
            homeWickets = hW,
            homeBalls = hB.coerceAtLeast(1),
            awayRuns = aR,
            awayWickets = aW,
            awayBalls = aB.coerceAtLeast(1),
            winnerId = winnerId,
            resultSummary = summary,
            playerOfMatch = pomName
        )

        val updatedPlayers = state.players.map { p ->
            val pair = strikerRunsMap[p.id] ?: return@map p
            p.copy(
                seasonRuns = p.seasonRuns + pair.first,
                seasonBalls = p.seasonBalls + pair.second
            )
        }

        val next = state.copy(
            players = updatedPlayers,
            fixtures = state.fixtures.map { if (it.id == fixture.id) updatedFixture else it }
        )
        return advancePlayoffBracketIfNeeded(next)
    }

    /**
     * Automatically builds Q1 (1v2), Eliminator (3v4), Q2, and Grand Final once ready.
     */
    fun advancePlayoffBracketIfNeeded(state: TournamentState): TournamentState {
        val leagueFixtures = state.fixtures.filter { it.stage == MatchStage.LEAGUE }
        if (leagueFixtures.isEmpty() || leagueFixtures.any { !it.isCompleted }) return state

        val fixtures = state.fixtures.toMutableList()
        val standings = computeStandings(state)
        if (standings.size < 4) return state

        val t1 = standings[0].teamId
        val t2 = standings[1].teamId
        val t3 = standings[2].teamId
        val t4 = standings[3].teamId

        if (fixtures.none { it.stage == MatchStage.QUALIFIER_1 }) {
            fixtures.add(
                MatchFixture(
                    id = "PO_Q1",
                    matchNumber = 46,
                    round = 10,
                    stage = MatchStage.QUALIFIER_1,
                    homeTeamId = t1,
                    awayTeamId = t2,
                    venue = state.teamById(t1)?.stadium ?: "Eden Gardens"
                )
            )
        }
        if (fixtures.none { it.stage == MatchStage.ELIMINATOR }) {
            fixtures.add(
                MatchFixture(
                    id = "PO_ELIM",
                    matchNumber = 47,
                    round = 10,
                    stage = MatchStage.ELIMINATOR,
                    homeTeamId = t3,
                    awayTeamId = t4,
                    venue = state.teamById(t3)?.stadium ?: "Chepauk"
                )
            )
        }

        val q1 = fixtures.find { it.stage == MatchStage.QUALIFIER_1 }
        val elim = fixtures.find { it.stage == MatchStage.ELIMINATOR }
        if (q1 != null && q1.isCompleted && elim != null && elim.isCompleted &&
            fixtures.none { it.stage == MatchStage.QUALIFIER_2 }
        ) {
            val q1Loser = if (q1.winnerId == q1.homeTeamId) q1.awayTeamId else q1.homeTeamId
            val elimWinner = elim.winnerId ?: elim.homeTeamId
            fixtures.add(
                MatchFixture(
                    id = "PO_Q2",
                    matchNumber = 48,
                    round = 11,
                    stage = MatchStage.QUALIFIER_2,
                    homeTeamId = q1Loser,
                    awayTeamId = elimWinner,
                    venue = "Wankhede Stadium"
                )
            )
        }

        val q2 = fixtures.find { it.stage == MatchStage.QUALIFIER_2 }
        if (q1 != null && q1.isCompleted && q2 != null && q2.isCompleted &&
            fixtures.none { it.stage == MatchStage.FINAL }
        ) {
            val q1Winner = q1.winnerId ?: q1.homeTeamId
            val q2Winner = q2.winnerId ?: q2.homeTeamId
            fixtures.add(
                MatchFixture(
                    id = "PO_FINAL",
                    matchNumber = 49,
                    round = 12,
                    stage = MatchStage.FINAL,
                    homeTeamId = q1Winner,
                    awayTeamId = q2Winner,
                    venue = "Narendra Modi Stadium"
                )
            )
        }

        val finalMatch = fixtures.find { it.stage == MatchStage.FINAL }
        val champion = if (finalMatch?.isCompleted == true) finalMatch.winnerId else state.championTeamId

        return state.copy(fixtures = fixtures, championTeamId = champion)
    }

    /**
     * AI franchise auction valuation to decide whether to counter-bid.
     */
    fun pickAiBidder(
        state: TournamentState,
        player: Player,
        currentBidCr: Double,
        leadingTeamId: String?,
        rng: Random = Random.Default
    ): String? {
        val nextBid = nextBidStep(currentBidCr)
        val candidates = state.teams.filter { team ->
            if (team.id == state.userTeamId) return@filter false
            if (team.id == leadingTeamId) return@filter false
            if (team.purseRemainingCr < nextBid) return@filter false
            val squad = state.squadOf(team.id)
            if (squad.size >= 14) return@filter false
            // Preserve budget reserve so AI can fill at least 11 players
            val slotsLeft = (11 - squad.size).coerceAtLeast(0)
            val minReserve = slotsLeft * 0.5
            if (team.purseRemainingCr - nextBid < minReserve) return@filter false

            val fairValue = estimatePlayerValue(player, rng)
            nextBid <= fairValue
        }
        return candidates.maxByOrNull { (12 - state.squadOf(it.id).size) * 2 + rng.nextInt(5) }?.id
    }

    /**
     * Completes / skips the remainder of any auction fairly within every team's ₹90 Cr purse,
     * guaranteeing all 10 teams end with a balanced 11-13 player squad, batting order,
     * bowling attack, captain, and wicketkeeper.
     */
    fun autoFillRemainingMegaAuction(
        initialState: TournamentState,
        rng: Random = Random.Default
    ): TournamentState {
        val playersMap = initialState.players.associateBy { it.id }.toMutableMap()
        val teamsMap = initialState.teams.associateBy { it.id }.toMutableMap()
        val logs = initialState.auction.logs.toMutableList()

        val remainingIds = buildList {
            initialState.auction.currentPlayerId?.let { add(it) }
            addAll(initialState.auction.remainingPoolIds)
        }.distinct()

        // First assign any active leading bid cleanly
        val currentLeader = initialState.auction.leadingTeamId
        val activePlayerId = initialState.auction.currentPlayerId
        var poolToAssign = remainingIds.toMutableList()

        if (activePlayerId != null && currentLeader != null) {
            val p = playersMap[activePlayerId]
            val t = teamsMap[currentLeader]
            if (p != null && t != null && t.purseRemainingCr >= initialState.auction.currentBidCr) {
                val price = round1(initialState.auction.currentBidCr)
                playersMap[activePlayerId] = p.copy(teamId = t.id, soldPriceCr = price)
                teamsMap[t.id] = t.copy(
                    purseRemainingCr = round1((t.purseRemainingCr - price).coerceAtLeast(0.0)),
                    squadIds = (t.squadIds + p.id).distinct()
                )
                logs.add(
                    0,
                    AuctionLogEntry(
                        playerId = p.id,
                        playerName = p.name,
                        role = p.role,
                        winningTeamId = t.id,
                        soldPriceCr = price,
                        status = "SOLD"
                    )
                )
                poolToAssign.remove(activePlayerId)
            }
        }

        // Draft remaining players prioritizing teams with fewest players and role needs
        poolToAssign.forEach { pid ->
            val p = playersMap[pid] ?: return@forEach
            val eligible = teamsMap.values.filter { team ->
                team.squadIds.size < 13 && team.purseRemainingCr >= p.basePriceCr
            }
            val needy = eligible.sortedWith(
                compareBy<Team> { it.squadIds.size }
                    .thenBy { team ->
                        val roleCount = team.squadIds.count { playersMap[it]?.role == p.role }
                        when (p.role) {
                            PlayerRole.WK -> if (roleCount == 0) -3 else roleCount
                            PlayerRole.BOWL -> if (roleCount < 4) -2 else roleCount
                            else -> roleCount
                        }
                    }
                    .thenByDescending { it.purseRemainingCr }
            )
            val winner = needy.take(3).randomOrNull(rng) ?: needy.firstOrNull()
            if (winner != null) {
                val slotsLeft = (11 - winner.squadIds.size).coerceAtLeast(1)
                val maxAffordable = (winner.purseRemainingCr - (slotsLeft - 1) * 0.5).coerceAtLeast(p.basePriceCr)
                val fairPrice = estimatePlayerValue(p, rng).coerceIn(p.basePriceCr, maxAffordable)
                val finalPrice = round1(fairPrice.coerceAtMost(winner.purseRemainingCr))
                playersMap[pid] = p.copy(teamId = winner.id, soldPriceCr = finalPrice)
                teamsMap[winner.id] = winner.copy(
                    purseRemainingCr = round1((winner.purseRemainingCr - finalPrice).coerceAtLeast(0.0)),
                    squadIds = (winner.squadIds + pid).distinct()
                )
                logs.add(
                    0,
                    AuctionLogEntry(
                        playerId = p.id,
                        playerName = p.name,
                        role = p.role,
                        winningTeamId = winner.id,
                        soldPriceCr = finalPrice,
                        status = "SOLD"
                    )
                )
            } else {
                logs.add(
                    0,
                    AuctionLogEntry(
                        playerId = p.id,
                        playerName = p.name,
                        role = p.role,
                        winningTeamId = null,
                        soldPriceCr = 0.0,
                        status = "UNSOLD"
                    )
                )
            }
        }

        // Hydrate batting order, bowling order, XI, captain, WK, and over quotas for every team
        val finalPlayers = initialState.players.map { playersMap[it.id] ?: it }
        val finalTeams = initialState.teams.map { base ->
            val t = teamsMap[base.id] ?: base
            val squad = finalPlayers.filter { it.teamId == t.id }
            val batSorted = squad.sortedByDescending {
                when (it.role) {
                    PlayerRole.BAT -> it.batting + 8
                    PlayerRole.WK -> it.batting + 5
                    PlayerRole.ALL -> it.batting + 2
                    PlayerRole.BOWL -> it.batting - 15
                }
            }.map { it.id }

            val xi = if (t.playingXiIds.size == 11 && t.playingXiIds.all { id -> squad.any { it.id == id } }) {
                t.playingXiIds
            } else batSorted.take(11)

            val batOrder = if (t.battingOrderIds.size == xi.size && t.battingOrderIds.all { it in xi }) {
                t.battingOrderIds
            } else xi

            val bowlOrder = squad.filter { it.bowling >= 60 }
                .sortedByDescending { it.bowling }
                .map { it.id }
                .ifEmpty { squad.takeLast(5).map { it.id } }

            val allocations = mutableMapOf<String, Int>()
            bowlOrder.take(5).forEach { id -> allocations[id] = 4 }

            t.copy(
                squadIds = squad.map { it.id },
                playingXiIds = xi,
                battingOrderIds = batOrder,
                bowlingOrderIds = bowlOrder,
                captainId = t.captainId?.takeIf { id -> squad.any { it.id == id } } ?: batOrder.firstOrNull(),
                wicketKeeperId = t.wicketKeeperId?.takeIf { id -> squad.any { it.id == id } }
                    ?: squad.firstOrNull { it.role == PlayerRole.WK }?.id
                    ?: batOrder.firstOrNull(),
                overAllocations = allocations
            )
        }

        return initialState.copy(
            teams = finalTeams,
            players = finalPlayers,
            auction = initialState.auction.copy(
                isComplete = true,
                currentPlayerId = null,
                remainingPoolIds = emptyList(),
                leadingTeamId = null,
                currentBidCr = 0.0,
                timerSeconds = 0,
                logs = logs.take(160),
                lastHammerMessage = "All 10 IPL squads finalized within ₹90 Cr!"
            )
        )
    }

    fun nextBidStep(currentBidCr: Double): Double = when {
        currentBidCr < 4.0 -> round1(currentBidCr + 0.5)
        currentBidCr < 10.0 -> round1(currentBidCr + 1.0)
        else -> round1(currentBidCr + 1.5)
    }

    private fun estimatePlayerValue(player: Player, rng: Random): Double {
        val ovr = player.overall
        val base = when {
            ovr >= 91 -> 10.5
            ovr >= 87 -> 7.5
            ovr >= 83 -> 4.8
            ovr >= 78 -> 2.6
            else -> 1.1
        }
        return base + rng.nextDouble(-0.8, 2.2)
    }

    private fun orderedLineup(state: TournamentState, team: Team): List<Player> {
        val list = team.battingOrderIds.mapNotNull { state.playerById(it) }
        return if (list.size >= 6) list else state.squadOf(team.id)
    }

    private fun orderedBowlers(state: TournamentState, team: Team): List<Player> {
        val list = team.bowlingOrderIds.mapNotNull { state.playerById(it) }
        return if (list.size >= 4) list else state.squadOf(team.id).sortedByDescending { it.bowling }.take(5)
    }

    private data class InningsResult(val runs: Int, val wickets: Int, val balls: Int)
    private data class PlayerStatDelta(
        var runs: Int = 0,
        var balls: Int = 0,
        var wickets: Int = 0,
        var ballsBowled: Int = 0,
        var runsConceded: Int = 0
    )

    private fun simInnings(
        batLineup: List<Player>,
        bowlLineup: List<Player>,
        batRating: Int,
        bowlRating: Int,
        target: Int?,
        maxBalls: Int,
        deltas: MutableMap<String, PlayerStatDelta>,
        rng: Random
    ): InningsResult {
        var runs = 0
        var wickets = 0
        var balls = 0
        var strikerIdx = 0
        var nonStrikerIdx = 1

        val advantage = (batRating - bowlRating).coerceIn(-18, 18) * 0.004

        while (balls < maxBalls && wickets < 10) {
            if (target != null && runs >= target) break
            val overIdx = balls / 6
            val bowler = bowlLineup.getOrNull(overIdx % bowlLineup.size.coerceAtLeast(1))
            val striker = batLineup.getOrNull(strikerIdx % batLineup.size.coerceAtLeast(1))
            val bDelta = bowler?.id?.let { deltas.getOrPut(it) { PlayerStatDelta() } }
            val sDelta = striker?.id?.let { deltas.getOrPut(it) { PlayerStatDelta() } }

            val roll = rng.nextDouble()
            val deathBoost = if (overIdx >= 15) 0.04 else 0.0
            val wktProb = (0.048 - advantage * 0.4 + deathBoost * 0.35).coerceIn(0.02, 0.09)
            val sixProb = (0.062 + advantage + deathBoost).coerceIn(0.02, 0.14)
            val fourProb = (0.115 + advantage * 1.1 + deathBoost * 0.5).coerceIn(0.05, 0.18)

            balls++
            bDelta?.ballsBowled = (bDelta?.ballsBowled ?: 0) + 1
            sDelta?.balls = (sDelta?.balls ?: 0) + 1

            when {
                roll < wktProb -> {
                    wickets++
                    bDelta?.wickets = (bDelta?.wickets ?: 0) + 1
                    strikerIdx = (max(strikerIdx, nonStrikerIdx) + 1).coerceAtMost(batLineup.lastIndex)
                }
                roll < wktProb + sixProb -> {
                    runs += 6
                    sDelta?.runs = (sDelta?.runs ?: 0) + 6
                    bDelta?.runsConceded = (bDelta?.runsConceded ?: 0) + 6
                }
                roll < wktProb + sixProb + fourProb -> {
                    runs += 4
                    sDelta?.runs = (sDelta?.runs ?: 0) + 4
                    bDelta?.runsConceded = (bDelta?.runsConceded ?: 0) + 4
                }
                roll < wktProb + sixProb + fourProb + 0.08 -> {
                    runs += 2
                    sDelta?.runs = (sDelta?.runs ?: 0) + 2
                    bDelta?.runsConceded = (bDelta?.runsConceded ?: 0) + 2
                }
                roll < wktProb + sixProb + fourProb + 0.46 -> {
                    runs += 1
                    sDelta?.runs = (sDelta?.runs ?: 0) + 1
                    bDelta?.runsConceded = (bDelta?.runsConceded ?: 0) + 1
                    val tmp = strikerIdx; strikerIdx = nonStrikerIdx; nonStrikerIdx = tmp
                }
                else -> {
                    // dot ball
                }
            }

            if (balls % 6 == 0) {
                val tmp = strikerIdx; strikerIdx = nonStrikerIdx; nonStrikerIdx = tmp
            }
        }
        return InningsResult(runs, wickets, balls)
    }

    fun formatOvers(balls: Int): String = "${balls / 6}.${balls % 6}"
    fun formatNrr(nrr: Double): String {
        val sign = if (nrr >= 0) "+" else "-"
        return "$sign${String.format(java.util.Locale.US, "%.2f", abs(nrr))}"
    }
    private fun round1(v: Double): Double = Math.round(v * 10.0) / 10.0
}

data class TeamRatingSummary(
    val batting: Int,
    val bowling: Int,
    val power: Int,
    val overall: Int
)
