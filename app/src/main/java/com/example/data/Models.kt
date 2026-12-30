package com.example.data

import com.squareup.moshi.JsonClass

enum class AppRoute {
    HUB,
    AUCTION,
    SQUAD,
    TABLE,
    PROFILE,
    NETS,
    MATCH_ARENA
}

enum class PlayerRole(val shortLabel: String) {
    BAT("BAT"),
    WK("WK"),
    ALL("ALL"),
    BOWL("BOWL")
}

enum class BowlingStyle(val label: String) {
    NONE("—"),
    FAST("Fast"),
    MEDIUM_SWING("Swing"),
    OFF_SPIN("Off-Spin"),
    LEG_SPIN("Leg-Spin")
}

enum class MatchStage(val label: String) {
    LEAGUE("League"),
    QUALIFIER_1("Qualifier 1"),
    ELIMINATOR("Eliminator"),
    QUALIFIER_2("Qualifier 2"),
    FINAL("Grand Final")
}

enum class TimingGrade(val label: String) {
    EARLY("EARLY"),
    GOOD("GOOD"),
    PERFECT("PERFECT"),
    LATE("LATE"),
    MISS("MISS")
}

@JsonClass(generateAdapter = true)
data class Player(
    val id: String,
    val name: String,
    val role: PlayerRole,
    val batting: Int,
    val bowling: Int,
    val power: Int,
    val timing: Int,
    val bowlingStyle: BowlingStyle,
    val basePriceCr: Double,
    val isOverseas: Boolean,
    val country: String,
    val teamId: String? = null,
    val soldPriceCr: Double = 0.0,
    val seasonRuns: Int = 0,
    val seasonBalls: Int = 0,
    val seasonWickets: Int = 0,
    val seasonOversBowled: Int = 0,
    val seasonRunsConceded: Int = 0,
    val isRetained: Boolean = false
) {
    val overall: Int
        get() = when (role) {
            PlayerRole.BAT, PlayerRole.WK -> (batting * 0.55 + timing * 0.25 + power * 0.20).toInt()
            PlayerRole.BOWL -> (bowling * 0.80 + batting * 0.20).toInt()
            PlayerRole.ALL -> (batting * 0.45 + bowling * 0.45 + power * 0.10).toInt()
        }

    val strikeRate: Double
        get() = if (seasonBalls > 0) (seasonRuns * 100.0) / seasonBalls else 0.0
}

@JsonClass(generateAdapter = true)
data class Team(
    val id: String,
    val shortName: String,
    val name: String,
    val city: String,
    val stadium: String,
    val primaryColorHex: Long,
    val secondaryColorHex: Long,
    val purseRemainingCr: Double = 100.0,
    val squadIds: List<String> = emptyList(),
    val playingXiIds: List<String> = emptyList(),
    val battingOrderIds: List<String> = emptyList(),
    val bowlingOrderIds: List<String> = emptyList(),
    val captainId: String? = null,
    val wicketKeeperId: String? = null,
    val overAllocations: Map<String, Int> = emptyMap()
)

@JsonClass(generateAdapter = true)
data class MatchFixture(
    val id: String,
    val matchNumber: Int,
    val round: Int,
    val stage: MatchStage,
    val homeTeamId: String,
    val awayTeamId: String,
    val venue: String,
    val isCompleted: Boolean = false,
    val homeRuns: Int = 0,
    val homeWickets: Int = 0,
    val homeBalls: Int = 0,
    val awayRuns: Int = 0,
    val awayWickets: Int = 0,
    val awayBalls: Int = 0,
    val winnerId: String? = null,
    val resultSummary: String = "",
    val playerOfMatch: String = ""
)

@JsonClass(generateAdapter = true)
data class StandingRow(
    val teamId: String,
    val played: Int = 0,
    val won: Int = 0,
    val lost: Int = 0,
    val tied: Int = 0,
    val points: Int = 0,
    val runsFor: Int = 0,
    val ballsFor: Int = 0,
    val runsAgainst: Int = 0,
    val ballsAgainst: Int = 0,
    val form: List<String> = emptyList()
) {
    val nrr: Double
        get() {
            val forRate = if (ballsFor > 0) (runsFor * 6.0) / ballsFor else 0.0
            val againstRate = if (ballsAgainst > 0) (runsAgainst * 6.0) / ballsAgainst else 0.0
            return forRate - againstRate
        }
}

@JsonClass(generateAdapter = true)
data class AuctionLogEntry(
    val playerId: String,
    val playerName: String,
    val role: PlayerRole,
    val winningTeamId: String?,
    val soldPriceCr: Double,
    val status: String
)

@JsonClass(generateAdapter = true)
data class AuctionState(
    val isComplete: Boolean = false,
    val remainingPoolIds: List<String> = emptyList(),
    val currentPlayerId: String? = null,
    val currentBidCr: Double = 0.0,
    val leadingTeamId: String? = null,
    val timerSeconds: Int = 10,
    val isUserPassed: Boolean = false,
    val logs: List<AuctionLogEntry> = emptyList(),
    val lastHammerMessage: String = ""
)

@JsonClass(generateAdapter = true)
data class WagonWheelShot(
    val angleDeg: Float,
    val distanceMeters: Float,
    val runs: Int,
    val shotName: String,
    val timing: TimingGrade,
    val exitSpeedKmh: Float
)

@JsonClass(generateAdapter = true)
data class SavedMatchSnapshot(
    val fixtureId: String,
    val runs: Int,
    val wickets: Int,
    val ballsBowled: Int,
    val targetScore: Int,
    val strikerIdx: Int,
    val nonStrikerIdx: Int,
    val bowlerRuns: Int,
    val bowlerWickets: Int,
    val arenaRole: String = "BAT",
    val stadiumTime: String = "NIGHT",
    val lastSixBalls: List<String> = emptyList(),
    val strikerRunsMap: Map<String, Int> = emptyMap(),
    val strikerBallsMap: Map<String, Int> = emptyMap()
)

@JsonClass(generateAdapter = true)
data class TournamentState(
    val seasonYear: Int = 2027,
    val userTeamId: String = "MI",
    val hasSelectedFranchise: Boolean = false,
    val auctionAllPlayersMode: Boolean = true,
    val teams: List<Team> = emptyList(),
    val players: List<Player> = emptyList(),
    val fixtures: List<MatchFixture> = emptyList(),
    val auction: AuctionState = AuctionState(),
    val championTeamId: String? = null,
    val matchOversFormat: Int = 2,
    val wagonWheel: List<WagonWheelShot> = emptyList(),
    val netHighScore: Int = 0,
    val netTotalSixes: Int = 0,
    val netTotalBalls: Int = 0,
    val netTotalRuns: Int = 0,
    val savedMatch: SavedMatchSnapshot? = null
) {
    fun teamById(id: String?): Team? = teams.find { it.id == id }
    fun playerById(id: String?): Player? = players.find { it.id == id }
    fun squadOf(teamId: String): List<Player> =
        players.filter { it.teamId == teamId }
}
