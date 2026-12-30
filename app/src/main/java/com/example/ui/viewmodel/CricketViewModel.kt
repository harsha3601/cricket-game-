package com.example.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioSettings
import com.example.audio.CricketCommentary
import com.example.audio.SoundEngine
import com.example.data.AccountsStore
import com.example.data.AppRoute
import com.example.data.AuctionHistoryItem
import com.example.data.AuctionLogEntry
import com.example.data.LevelSystem
import com.example.data.MatchFixture
import com.example.data.MatchStage
import com.example.data.Player
import com.example.data.PlayerIdGenerator
import com.example.data.SavedMatchSnapshot
import com.example.data.SeedData
import com.example.data.SimulationEngine
import com.example.data.StandingRow
import com.example.data.TournamentState
import com.example.data.UserAccount
import com.example.data.WagonWheelShot
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import kotlin.random.Random

data class RewardPopup(
    val amount: Int,
    val title: String,
    val subtitle: String
)

data class LevelUpPopup(
    val newLevel: Int,
    val rankTitle: String,
    val bonusCoins: Int,
    val reason: String
)

class CricketViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val stateAdapter = moshi.adapter(TournamentState::class.java)
    private val accountsAdapter = moshi.adapter(AccountsStore::class.java)
    private val accountsFile = File(application.filesDir, "cc27_accounts_v1.json")

    val soundEngine = SoundEngine(application)

    private val _accountsStore = MutableStateFlow(loadAccountsStore())
    val activeAccount: StateFlow<UserAccount?> = MutableStateFlow(currentAccountFrom(_accountsStore.value))

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _state = MutableStateFlow(loadTournamentFor(_accountsStore.value.activePlayerId))
    val state: StateFlow<TournamentState> = _state.asStateFlow()

    private val _route = MutableStateFlow(AppRoute.HUB)
    val route: StateFlow<AppRoute> = _route.asStateFlow()

    private val _activeMatchFixtureId = MutableStateFlow<String?>(null)
    val activeMatchFixtureId: StateFlow<String?> = _activeMatchFixtureId.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _commentaryLine = MutableStateFlow("Welcome to IPL 2027! Pick your shots and chase glory.")
    val commentaryLine: StateFlow<String> = _commentaryLine.asStateFlow()

    private val _rewardPopup = MutableStateFlow<RewardPopup?>(null)
    val rewardPopup: StateFlow<RewardPopup?> = _rewardPopup.asStateFlow()

    private val _levelUpPopup = MutableStateFlow<LevelUpPopup?>(null)
    val levelUpPopup: StateFlow<LevelUpPopup?> = _levelUpPopup.asStateFlow()

    private var auctionTimerJob: Job? = null

    init {
        syncAudioFromActiveAccount()
        startAuctionLoopIfNeeded()
    }

    private fun tournamentFileFor(playerId: String?): File {
        val safe = playerId?.replace(Regex("[^A-Za-z0-9_-]"), "_") ?: "guest"
        return File(appContext.filesDir, "cc27_tournament_$safe.json")
    }

    private fun loadAccountsStore(): AccountsStore {
        return try {
            val loaded = if (accountsFile.exists()) {
                accountsAdapter.fromJson(accountsFile.readText()) ?: AccountsStore()
            } else AccountsStore()
            if (loaded.activePlayerId == null && loaded.accounts.isNotEmpty()) {
                loaded.copy(activePlayerId = loaded.accounts.first().playerId)
            } else loaded
        } catch (_: Exception) {
            AccountsStore()
        }
    }

    private fun persistAccounts(store: AccountsStore) {
        _accountsStore.value = store
        (activeAccount as MutableStateFlow).value = currentAccountFrom(store)
        viewModelScope.launch(Dispatchers.IO) {
            try {
                accountsFile.writeText(accountsAdapter.toJson(store))
            } catch (_: Exception) {}
        }
    }

    private fun currentAccountFrom(store: AccountsStore): UserAccount? =
        store.activePlayerId?.let { id -> store.accounts.find { it.playerId == id } }

    private fun loadTournamentFor(playerId: String?): TournamentState {
        return try {
            val file = tournamentFileFor(playerId)
            if (file.exists()) {
                stateAdapter.fromJson(file.readText()) ?: SeedData.createInitialTournament()
            } else {
                SeedData.createInitialTournament()
            }
        } catch (_: Exception) {
            SeedData.createInitialTournament()
        }
    }

    private fun persistTournament(next: TournamentState) {
        val pid = _accountsStore.value.activePlayerId
        viewModelScope.launch(Dispatchers.IO) {
            try {
                tournamentFileFor(pid).writeText(stateAdapter.toJson(next))
            } catch (_: Exception) {}
        }
    }

    private fun updateState(transform: (TournamentState) -> TournamentState) {
        _state.update { current ->
            val next = transform(current)
            persistTournament(next)
            next
        }
    }

    private fun updateActiveAccount(transform: (UserAccount) -> UserAccount) {
        val store = _accountsStore.value
        val activeId = store.activePlayerId ?: return
        val updated = store.accounts.map { if (it.playerId == activeId) transform(it) else it }
        persistAccounts(store.copy(accounts = updated))
    }

    private fun syncAudioFromActiveAccount() {
        val acc = currentAccountFrom(_accountsStore.value)
        soundEngine.applySettings(
            AudioSettings(
                soundEnabled = acc?.soundEnabled ?: true,
                commentaryEnabled = acc?.commentaryEnabled ?: true,
                stadiumMusicEnabled = acc?.stadiumMusicEnabled ?: false,
                volume = acc?.volume ?: 0.8f
            )
        )
    }

    // =====================================================
    // PLAYER NAME ENTRY & PROFILE (NO LOGIN REQUIRED)
    // =====================================================

    fun clearAuthError() {
        _authError.value = null
    }

    fun enterWithPlayerName(name: String, avatarIndex: Int = 0): Boolean {
        val cleaned = name.trim()
        if (cleaned.length < 2) {
            _authError.value = "Please enter a name (at least 2 letters)."
            return false
        }

        val existing = _accountsStore.value.accounts.firstOrNull()
        if (existing != null) {
            val updated = existing.copy(
                username = cleaned,
                avatarIndex = avatarIndex
            )
            persistAccounts(
                _accountsStore.value.copy(
                    activePlayerId = updated.playerId,
                    accounts = listOf(updated) + _accountsStore.value.accounts.drop(1)
                )
            )
            _state.value = loadTournamentFor(updated.playerId)
            _route.value = AppRoute.HUB
            _authError.value = null
            syncAudioFromActiveAccount()
            postCommentary("Welcome back, $cleaned! Level ${updated.level} ${LevelSystem.rankTitle(updated.level)}!")
            return true
        }

        val account = UserAccount(
            playerId = PlayerIdGenerator.generatePlayerId(),
            username = cleaned,
            avatarIndex = avatarIndex,
            coins = 10,
            totalCoinsEarned = 10,
            xp = 0,
            level = 1
        )
        val nextStore = AccountsStore(
            activePlayerId = account.playerId,
            accounts = listOf(account)
        )
        persistAccounts(nextStore)
        val freshTournament = SeedData.createInitialTournament()
        _state.value = freshTournament
        persistTournament(freshTournament)
        _route.value = AppRoute.HUB
        _authError.value = null
        syncAudioFromActiveAccount()
        postCommentary("Welcome, $cleaned! Level 1 Rookie ready for IPL 2027!")
        _rewardPopup.value = RewardPopup(10, "Welcome, $cleaned!", "10 starter coins added • Level 1 Rookie!")
        soundEngine.playCoinReward()
        return true
    }

    fun updatePlayerName(newName: String): Boolean {
        val cleaned = newName.trim()
        if (cleaned.length < 2) {
            _toastMessage.value = "Name must be at least 2 letters."
            return false
        }
        updateActiveAccount { it.copy(username = cleaned) }
        _toastMessage.value = "Player name updated to $cleaned"
        return true
    }

    fun updateAvatarIndex(index: Int) {
        updateActiveAccount { it.copy(avatarIndex = index, avatarUri = null) }
    }

    fun saveProfilePhoto(uri: Uri) {
        val acc = currentAccountFrom(_accountsStore.value) ?: return
        viewModelScope.launch(Dispatchers.IO) {
            try {
                appContext.contentResolver.openInputStream(uri)?.use { input ->
                    val decoded = BitmapFactory.decodeStream(input) ?: return@use
                    val scaled = Bitmap.createScaledBitmap(decoded, 256, 256, true)
                    val outFile = File(appContext.filesDir, "avatar_${acc.playerId}.png")
                    FileOutputStream(outFile).use { fos ->
                        scaled.compress(Bitmap.CompressFormat.PNG, 90, fos)
                    }
                    updateActiveAccount { it.copy(avatarUri = outFile.absolutePath) }
                }
            } catch (_: Exception) {
                _toastMessage.value = "Could not load selected image"
            }
        }
    }

    fun updateAudioSettings(
        soundEnabled: Boolean? = null,
        commentaryEnabled: Boolean? = null,
        stadiumMusicEnabled: Boolean? = null,
        volume: Float? = null
    ) {
        updateActiveAccount { acc ->
            val updated = acc.copy(
                soundEnabled = soundEnabled ?: acc.soundEnabled,
                commentaryEnabled = commentaryEnabled ?: acc.commentaryEnabled,
                stadiumMusicEnabled = stadiumMusicEnabled ?: acc.stadiumMusicEnabled,
                volume = (volume ?: acc.volume).coerceIn(0f, 1f)
            )
            soundEngine.applySettings(
                AudioSettings(
                    soundEnabled = updated.soundEnabled,
                    commentaryEnabled = updated.commentaryEnabled,
                    stadiumMusicEnabled = updated.stadiumMusicEnabled,
                    volume = updated.volume
                )
            )
            updated
        }
    }

    fun updateGraphicsQuality(quality: String) {
        updateActiveAccount { it.copy(graphicsQuality = quality) }
    }

    fun saveMatchSnapshot(snapshot: SavedMatchSnapshot) {
        updateState { it.copy(savedMatch = snapshot) }
    }

    fun clearSavedMatch() {
        if (_state.value.savedMatch != null) {
            updateState { it.copy(savedMatch = null) }
        }
    }

    fun dismissRewardPopup() {
        _rewardPopup.value = null
    }

    fun dismissLevelUpPopup() {
        _levelUpPopup.value = null
    }

    fun postCommentary(line: String, speak: Boolean = true) {
        _commentaryLine.value = line
        if (speak) soundEngine.speakCommentary(line)
    }

    private fun grantCoins(amount: Int, title: String, subtitle: String, showPopup: Boolean = true) {
        if (amount <= 0) return
        updateActiveAccount {
            it.copy(
                coins = it.coins + amount,
                totalCoinsEarned = it.totalCoinsEarned + amount
            )
        }
        soundEngine.playCoinReward()
        if (showPopup) {
            _rewardPopup.value = RewardPopup(amount, title, subtitle)
        }
    }

    private fun grantXp(amount: Int, reason: String) {
        if (amount <= 0) return
        var leveledUpPopup: LevelUpPopup? = null
        updateActiveAccount { acc ->
            val result = LevelSystem.applyXp(acc.level, acc.xp, amount)
            if (result.levelsGained > 0) {
                leveledUpPopup = LevelUpPopup(
                    newLevel = result.newLevel,
                    rankTitle = LevelSystem.rankTitle(result.newLevel),
                    bonusCoins = result.bonusCoins,
                    reason = reason
                )
            }
            acc.copy(
                level = result.newLevel,
                xp = result.newXp,
                coins = acc.coins + result.bonusCoins,
                totalCoinsEarned = acc.totalCoinsEarned + result.bonusCoins
            )
        }
        leveledUpPopup?.let { popup ->
            _levelUpPopup.value = popup
            soundEngine.playTournamentVictory()
            postCommentary("Level up! You reached Level ${popup.newLevel}, ${popup.rankTitle}! Plus ${popup.bonusCoins} bonus coins!")
        }
    }

    private fun recordAuctionHistory(player: Player, action: String, priceCr: Double, teamShort: String) {
        val item = AuctionHistoryItem(
            id = "${System.currentTimeMillis()}_${player.id}",
            playerName = player.name,
            role = player.role,
            action = action,
            priceCr = priceCr,
            teamShortName = teamShort,
            timestampMs = System.currentTimeMillis()
        )
        updateActiveAccount {
            it.copy(auctionHistory = (listOf(item) + it.auctionHistory).take(60))
        }
    }

    // =====================================================
    // NAVIGATION & FRANCHISE SETUP
    // =====================================================

    fun navigate(target: AppRoute) {
        _route.value = target
        if (target == AppRoute.AUCTION) {
            startAuctionLoopIfNeeded()
        } else {
            auctionTimerJob?.cancel()
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun selectFranchise(teamId: String) {
        updateState { it.copy(userTeamId = teamId, hasSelectedFranchise = true) }
        val name = _state.value.teamById(teamId)?.name ?: teamId
        _toastMessage.value = "Managing $name"
    }

    fun setMatchOversFormat(overs: Int) {
        updateState { it.copy(matchOversFormat = overs.coerceIn(1, 5)) }
    }

    fun startSeasonFromSetup(
        teamId: String,
        allPlayersMode: Boolean,
        skipAuction: Boolean
    ) {
        auctionTimerJob?.cancel()
        var fresh = if (allPlayersMode) {
            SeedData.createMegaAuctionTournament(userTeamId = teamId, hasSelectedFranchise = true)
        } else {
            SeedData.createInitialTournament(userTeamId = teamId, hasSelectedFranchise = true)
        }

        if (skipAuction) {
            fresh = SimulationEngine.autoFillRemainingMegaAuction(fresh)
            _state.value = fresh
            persistTournament(fresh)
            _activeMatchFixtureId.value = null
            _route.value = AppRoute.HUB
            postCommentary("All 10 IPL squads are locked! Let the tournament begin!")
            _toastMessage.value = "Auction skipped! All 10 teams drafted under ₹90 Cr."
        } else {
            _state.value = fresh
            persistTournament(fresh)
            _activeMatchFixtureId.value = null
            _route.value = AppRoute.AUCTION
            startAuctionLoopIfNeeded()
            postCommentary("The ₹90 Crore Mega Auction is underway!")
            _toastMessage.value = if (allPlayersMode) {
                "₹90 Cr Mega Auction live! Bid on all ${fresh.players.size} players."
            } else {
                "Star Auction live for ${fresh.teamById(teamId)?.shortName}!"
            }
        }
    }

    fun openTeamSelectionForNewSeason() {
        auctionTimerJob?.cancel()
        updateState { it.copy(hasSelectedFranchise = false) }
        _activeMatchFixtureId.value = null
        _route.value = AppRoute.HUB
    }

    fun startNewSeason(teamId: String = _state.value.userTeamId) {
        startSeasonFromSetup(
            teamId = teamId,
            allPlayersMode = _state.value.auctionAllPlayersMode,
            skipAuction = false
        )
    }

    // =====================================================
    // AUCTION ENGINE (WITH BUY, SELL & COIN REWARDS)
    // =====================================================

    fun startAuctionLoopIfNeeded() {
        auctionTimerJob?.cancel()
        if (_route.value != AppRoute.AUCTION) return
        if (_state.value.auction.isComplete) return

        auctionTimerJob = viewModelScope.launch {
            while (_route.value == AppRoute.AUCTION && !_state.value.auction.isComplete) {
                delay(1100L)
                tickAuction()
            }
        }
    }

    private fun tickAuction() {
        val current = _state.value
        val auc = current.auction
        if (auc.isComplete || auc.currentPlayerId == null) return
        val player = current.playerById(auc.currentPlayerId) ?: run {
            advanceAuctionToNextPlayer(current, soldToTeam = null, price = 0.0)
            return
        }

        if (auc.timerSeconds in 3..8 && Random.nextFloat() < 0.42f) {
            val aiTeam = SimulationEngine.pickAiBidder(
                current, player, auc.currentBidCr, auc.leadingTeamId
            )
            if (aiTeam != null) {
                val nextBid = SimulationEngine.nextBidStep(auc.currentBidCr)
                updateState { st ->
                    st.copy(
                        auction = st.auction.copy(
                            currentBidCr = nextBid,
                            leadingTeamId = aiTeam,
                            timerSeconds = 8,
                            lastHammerMessage = "${st.teamById(aiTeam)?.shortName} raised to ₹${formatCr(nextBid)}"
                        )
                    )
                }
                return
            }
        }

        if (auc.timerSeconds <= 1) {
            advanceAuctionToNextPlayer(current, auc.leadingTeamId, auc.currentBidCr)
        } else {
            updateState { st ->
                st.copy(auction = st.auction.copy(timerSeconds = st.auction.timerSeconds - 1))
            }
        }
    }

    fun placeUserBid(incrementCr: Double? = null) {
        val current = _state.value
        val auc = current.auction
        if (auc.isComplete || auc.currentPlayerId == null) return
        val userTeam = current.teamById(current.userTeamId) ?: return
        val player = current.playerById(auc.currentPlayerId) ?: return

        val nextBid = if (auc.leadingTeamId == null && incrementCr == null) {
            player.basePriceCr
        } else {
            val step = incrementCr ?: (SimulationEngine.nextBidStep(auc.currentBidCr) - auc.currentBidCr)
            round1(auc.currentBidCr + step)
        }

        if (userTeam.purseRemainingCr < nextBid) {
            _toastMessage.value = "Insufficient purse (₹${formatCr(userTeam.purseRemainingCr)} left)"
            return
        }
        val squad = current.squadOf(userTeam.id)
        if (squad.size >= 16) {
            _toastMessage.value = "Squad full (max 16 players)"
            return
        }

        soundEngine.playBatHit(true)
        updateState { st ->
            st.copy(
                auction = st.auction.copy(
                    currentBidCr = nextBid,
                    leadingTeamId = userTeam.id,
                    timerSeconds = 9,
                    isUserPassed = false,
                    lastHammerMessage = "${userTeam.shortName} bid ₹${formatCr(nextBid)}!"
                )
            )
        }
    }

    fun passCurrentAuctionPlayer() {
        val current = _state.value
        val auc = current.auction
        if (auc.isComplete || auc.currentPlayerId == null) return
        val player = current.playerById(auc.currentPlayerId) ?: return

        var winner = auc.leadingTeamId
        var price = auc.currentBidCr
        if (winner == null) {
            val ai = SimulationEngine.pickAiBidder(current, player, player.basePriceCr, null)
            if (ai != null) {
                winner = ai
                price = round1(player.basePriceCr + Random.nextInt(1, 5) * 0.5)
            }
        }
        advanceAuctionToNextPlayer(current, winner, price)
    }

    fun autoCompleteAuction() {
        auctionTimerJob?.cancel()
        updateState { SimulationEngine.autoFillRemainingMegaAuction(it) }
        postCommentary("The auction hammer falls! All 10 squads are finalized!")
        _toastMessage.value = "Mega Auction completed under ₹90 Cr! Check your Squad."
    }

    fun sellPlayerFromSquad(playerId: String) {
        val current = _state.value
        val team = current.teamById(current.userTeamId) ?: return
        val player = current.playerById(playerId) ?: return
        if (player.teamId != team.id) return
        val squad = current.squadOf(team.id)
        if (squad.size <= 11) {
            _toastMessage.value = "Keep at least 11 players in your squad before selling."
            return
        }
        val refund = round1((player.soldPriceCr.takeIf { it > 0.0 } ?: player.basePriceCr) * 0.9)
        updateState { st ->
            val updatedPlayers = st.players.map {
                if (it.id == player.id) it.copy(teamId = null, soldPriceCr = 0.0, isRetained = false) else it
            }
            val updatedTeams = st.teams.map {
                if (it.id == team.id) it.copy(
                    purseRemainingCr = round1((it.purseRemainingCr + refund).coerceAtMost(SeedData.MEGA_AUCTION_PURSE_CR)),
                    squadIds = it.squadIds.filterNot { id -> id == player.id },
                    playingXiIds = it.playingXiIds.filterNot { id -> id == player.id },
                    battingOrderIds = it.battingOrderIds.filterNot { id -> id == player.id },
                    bowlingOrderIds = it.bowlingOrderIds.filterNot { id -> id == player.id }
                ) else it
            }
            st.copy(players = updatedPlayers, teams = updatedTeams)
        }
        recordAuctionHistory(player, "SOLD", refund, team.shortName)
        grantXp(10, "Squad transfer")
        soundEngine.playCoinReward()
        _toastMessage.value = "Sold ${player.name} for ₹${formatCr(refund)} (+10 XP)"
    }

    fun buyFreeAgentPlayer(playerId: String) {
        val current = _state.value
        val team = current.teamById(current.userTeamId) ?: return
        val player = current.playerById(playerId) ?: return
        if (player.teamId != null) return
        val squad = current.squadOf(team.id)
        if (squad.size >= 16) {
            _toastMessage.value = "Squad is full (max 16 players)."
            return
        }
        val price = player.basePriceCr
        if (team.purseRemainingCr < price) {
            _toastMessage.value = "Not enough purse (₹${formatCr(team.purseRemainingCr)} left)."
            return
        }
        updateState { st ->
            val updatedPlayers = st.players.map {
                if (it.id == player.id) it.copy(teamId = team.id, soldPriceCr = price) else it
            }
            val updatedTeams = st.teams.map {
                if (it.id == team.id) it.copy(
                    purseRemainingCr = round1((it.purseRemainingCr - price).coerceAtLeast(0.0)),
                    squadIds = (it.squadIds + player.id).distinct()
                ) else it
            }
            st.copy(players = updatedPlayers, teams = updatedTeams)
        }
        recordAuctionHistory(player, "BOUGHT", price, team.shortName)
        grantCoins(1, "Auction Bonus!", "Signed ${player.name} • +1 Coin", showPopup = false)
        grantXp(25, "Signed ${player.name}")
        _toastMessage.value = "Bought ${player.name} for ₹${formatCr(price)} (+1 Coin, +25 XP!)"
    }

    private fun advanceAuctionToNextPlayer(
        current: TournamentState,
        soldToTeam: String?,
        price: Double
    ) {
        val player = current.playerById(current.auction.currentPlayerId) ?: return
        val finalPrice = if (soldToTeam != null) round1(price.coerceAtLeast(player.basePriceCr)) else 0.0
        updateState { st -> applyHammerSale(st, player, soldToTeam, finalPrice) }

        if (soldToTeam == current.userTeamId) {
            val short = current.teamById(soldToTeam)?.shortName ?: soldToTeam
            recordAuctionHistory(player, "BOUGHT", finalPrice, short)
            grantCoins(1, "Auction Win!", "You won ${player.name} (+1 Coin, +25 XP)!", showPopup = true)
            grantXp(25, "Auction Win: ${player.name}")
            postCommentary("Sold! ${player.name} joins $short!")
        } else if (soldToTeam != null) {
            soundEngine.playCrowdCheer(0.55f)
        }
    }

    private fun applyHammerSale(
        st: TournamentState,
        player: Player,
        soldToTeamId: String?,
        price: Double
    ): TournamentState {
        val finalPrice = if (soldToTeamId != null) round1(price.coerceAtLeast(player.basePriceCr)) else 0.0
        val updatedPlayers = st.players.map {
            if (it.id == player.id && soldToTeamId != null) {
                it.copy(teamId = soldToTeamId, soldPriceCr = finalPrice)
            } else it
        }
        val updatedTeams = st.teams.map { team ->
            if (team.id == soldToTeamId) {
                val newPurse = round1((team.purseRemainingCr - finalPrice).coerceAtLeast(0.0))
                val newSquad = (team.squadIds + player.id).distinct()
                val newXi = if (team.playingXiIds.size < 11) (team.playingXiIds + player.id).distinct() else team.playingXiIds
                val newBat = if (team.battingOrderIds.size < 11) (team.battingOrderIds + player.id).distinct() else team.battingOrderIds
                val newBowl = if (player.bowling >= 60 && player.id !in team.bowlingOrderIds) {
                    team.bowlingOrderIds + player.id
                } else team.bowlingOrderIds
                team.copy(
                    purseRemainingCr = newPurse,
                    squadIds = newSquad,
                    playingXiIds = newXi,
                    battingOrderIds = newBat,
                    bowlingOrderIds = newBowl
                )
            } else team
        }

        val logMsg = if (soldToTeamId != null) {
            "SOLD! ${player.name} → ${st.teamById(soldToTeamId)?.shortName} for ₹${formatCr(finalPrice)}"
        } else {
            "UNSOLD • ${player.name}"
        }

        val logEntry = AuctionLogEntry(
            playerId = player.id,
            playerName = player.name,
            role = player.role,
            winningTeamId = soldToTeamId,
            soldPriceCr = finalPrice,
            status = if (soldToTeamId != null) "SOLD" else "UNSOLD"
        )

        val remaining = st.auction.remainingPoolIds
        val nextId = remaining.firstOrNull()
        val nextPlayer = updatedPlayers.find { it.id == nextId }

        return st.copy(
            teams = updatedTeams,
            players = updatedPlayers,
            auction = st.auction.copy(
                isComplete = nextId == null,
                currentPlayerId = nextId,
                remainingPoolIds = if (remaining.isNotEmpty()) remaining.drop(1) else emptyList(),
                currentBidCr = nextPlayer?.basePriceCr ?: 0.0,
                leadingTeamId = null,
                timerSeconds = 10,
                isUserPassed = false,
                logs = listOf(logEntry) + st.auction.logs,
                lastHammerMessage = logMsg
            )
        )
    }

    // =====================================================
    // SQUAD / TEAM MANAGEMENT
    // =====================================================

    fun togglePlayerInXi(playerId: String) {
        updateState { st ->
            val team = st.teamById(st.userTeamId) ?: return@updateState st
            val xi = team.playingXiIds.toMutableList()
            val bat = team.battingOrderIds.toMutableList()
            val bowl = team.bowlingOrderIds.toMutableList()

            if (playerId in xi) {
                if (xi.size <= 7) {
                    _toastMessage.value = "Keep at least 7 players in XI"
                    return@updateState st
                }
                xi.remove(playerId)
                bat.remove(playerId)
                bowl.remove(playerId)
            } else {
                if (xi.size >= 11) {
                    _toastMessage.value = "Playing XI already has 11 players — drop one first"
                    return@updateState st
                }
                xi.add(playerId)
                bat.add(playerId)
                val p = st.playerById(playerId)
                if (p != null && p.bowling >= 60 && playerId !in bowl) {
                    bowl.add(playerId)
                }
            }

            st.copy(teams = st.teams.map {
                if (it.id == team.id) it.copy(
                    playingXiIds = xi,
                    battingOrderIds = bat,
                    bowlingOrderIds = bowl
                ) else it
            })
        }
    }

    fun moveBattingOrder(playerId: String, direction: Int) {
        updateState { st ->
            val team = st.teamById(st.userTeamId) ?: return@updateState st
            val order = team.battingOrderIds.toMutableList()
            val idx = order.indexOf(playerId)
            val newIdx = idx + direction
            if (idx < 0 || newIdx !in order.indices) return@updateState st
            val tmp = order[idx]; order[idx] = order[newIdx]; order[newIdx] = tmp
            st.copy(teams = st.teams.map {
                if (it.id == team.id) it.copy(battingOrderIds = order) else it
            })
        }
    }

    fun moveBowlingOrder(playerId: String, direction: Int) {
        updateState { st ->
            val team = st.teamById(st.userTeamId) ?: return@updateState st
            val order = team.bowlingOrderIds.toMutableList()
            val idx = order.indexOf(playerId)
            val newIdx = idx + direction
            if (idx < 0 || newIdx !in order.indices) return@updateState st
            val tmp = order[idx]; order[idx] = order[newIdx]; order[newIdx] = tmp
            st.copy(teams = st.teams.map {
                if (it.id == team.id) it.copy(bowlingOrderIds = order) else it
            })
        }
    }

    fun setBowlerOvers(playerId: String, delta: Int) {
        updateState { st ->
            val team = st.teamById(st.userTeamId) ?: return@updateState st
            val alloc = team.overAllocations.toMutableMap()
            val nextOvers = ((alloc[playerId] ?: 0) + delta).coerceIn(0, 4)
            alloc[playerId] = nextOvers
            st.copy(teams = st.teams.map {
                if (it.id == team.id) it.copy(overAllocations = alloc) else it
            })
        }
    }

    fun setCaptain(playerId: String) {
        updateState { st ->
            st.copy(teams = st.teams.map {
                if (it.id == st.userTeamId) it.copy(captainId = playerId) else it
            })
        }
    }

    fun setWicketKeeper(playerId: String) {
        updateState { st ->
            st.copy(teams = st.teams.map {
                if (it.id == st.userTeamId) it.copy(wicketKeeperId = playerId) else it
            })
        }
    }

    // =====================================================
    // MATCHES, SIMULATION, PLAYOFFS & TOURNAMENT REWARDS
    // =====================================================

    private fun handleMatchStatsAndRewards(
        prevChampId: String?,
        nextState: TournamentState,
        completedFixture: MatchFixture,
        wasPlayedManually: Boolean = false
    ) {
        val userId = nextState.userTeamId
        if (completedFixture.homeTeamId == userId || completedFixture.awayTeamId == userId) {
            val won = completedFixture.winnerId == userId
            val lost = completedFixture.winnerId != null && !won
            updateActiveAccount {
                it.copy(
                    matchesPlayed = it.matchesPlayed + 1,
                    matchesWon = it.matchesWon + if (won) 1 else 0,
                    matchesLost = it.matchesLost + if (lost) 1 else 0
                )
            }
            val matchXp = when {
                wasPlayedManually && won -> 80
                wasPlayedManually -> 45
                won -> 50
                else -> 25
            }
            grantXp(matchXp, if (won) "Match Victory!" else "Match Played")
        }

        if (prevChampId == null && nextState.championTeamId != null) {
            val champName = nextState.teamById(nextState.championTeamId)?.name ?: "Champion"
            if (nextState.championTeamId == userId) {
                updateActiveAccount { it.copy(tournamentsWon = it.tournamentsWon + 1) }
                grantCoins(
                    amount = 20,
                    title = "IPL CHAMPIONS!",
                    subtitle = "$champName won! +20 Reward Coins & +250 XP earned!",
                    showPopup = true
                )
                grantXp(250, "IPL Champion!")
                soundEngine.playTournamentVictory()
                postCommentary(CricketCommentary.tournamentWin(champName))
            } else {
                soundEngine.playCrowdCheer(1.0f)
                postCommentary("What a finish! The match is over! $champName win IPL 2027!")
            }
        }
    }

    fun simulateFixture(fixtureId: String) {
        val current = _state.value
        val fixture = current.fixtures.find { it.id == fixtureId && !it.isCompleted } ?: return
        val (next, updated) = SimulationEngine.simulateMatch(current, fixture)
        _state.value = next
        persistTournament(next)
        handleMatchStatsAndRewards(current.championTeamId, next, updated)
        _toastMessage.value = "${updated.stage.label}: ${updated.resultSummary}"
    }

    fun simulateNextRound() {
        val prevChamp = _state.value.championTeamId
        val completedList = mutableListOf<MatchFixture>()
        updateState { current ->
            var st = current
            val nextUnplayed = st.fixtures.firstOrNull { !it.isCompleted } ?: return@updateState st
            val targetRound = nextUnplayed.round
            val toSim = st.fixtures.filter { !it.isCompleted && it.round == targetRound }
            toSim.forEach { fix ->
                val freshFix = st.fixtures.find { it.id == fix.id } ?: return@forEach
                if (!freshFix.isCompleted) {
                    val res = SimulationEngine.simulateMatch(st, freshFix)
                    st = res.first
                    completedList.add(res.second)
                }
            }
            _toastMessage.value = "Simulated Round $targetRound (${toSim.size} matches)"
            st
        }
        val latest = _state.value
        completedList.forEach { fix -> handleMatchStatsAndRewards(prevChamp, latest, fix) }
    }

    fun simulateToPlayoffs() {
        val prevChamp = _state.value.championTeamId
        val completedList = mutableListOf<MatchFixture>()
        updateState { current ->
            var st = current
            val pendingLeague = st.fixtures.filter { it.stage == MatchStage.LEAGUE && !it.isCompleted }
            if (pendingLeague.isEmpty()) {
                _toastMessage.value = "League stage complete! Play or sim Playoffs."
                return@updateState st
            }
            pendingLeague.forEach { fix ->
                val fresh = st.fixtures.find { it.id == fix.id } ?: return@forEach
                if (!fresh.isCompleted) {
                    val res = SimulationEngine.simulateMatch(st, fresh)
                    st = res.first
                    completedList.add(res.second)
                }
            }
            _toastMessage.value = "League complete! Top 4 Playoffs bracket unlocked!"
            st
        }
        val latest = _state.value
        completedList.forEach { fix -> handleMatchStatsAndRewards(prevChamp, latest, fix) }
    }

    fun simulateEntireTournament() {
        val prevChamp = _state.value.championTeamId
        val completedList = mutableListOf<MatchFixture>()
        updateState { current ->
            var st = current
            var safety = 0
            while (st.fixtures.any { !it.isCompleted } && safety < 60) {
                val next = st.fixtures.firstOrNull { !it.isCompleted } ?: break
                val res = SimulationEngine.simulateMatch(st, next)
                st = res.first
                completedList.add(res.second)
                safety++
            }
            val champ = st.teamById(st.championTeamId)?.name ?: "Champion"
            _toastMessage.value = "$champ crowned IPL 2027 Champions!"
            st
        }
        val latest = _state.value
        completedList.forEachIndexed { idx, fix ->
            handleMatchStatsAndRewards(if (idx == completedList.lastIndex) prevChamp else latest.championTeamId, latest, fix)
        }
    }

    fun launchPlayableMatch(fixtureId: String) {
        _activeMatchFixtureId.value = fixtureId
        _route.value = AppRoute.MATCH_ARENA
        postCommentary("The crowd goes crazy! Match time!")
    }

    fun finishPlayableMatch(
        fixtureId: String,
        userRuns: Int,
        userWickets: Int,
        userBalls: Int,
        oppRuns: Int,
        oppWickets: Int,
        oppBalls: Int,
        strikerRunsMap: Map<String, Pair<Int, Int>>
    ) {
        val prevChamp = _state.value.championTeamId
        updateState { st ->
            SimulationEngine.commitPlayableMatchResult(
                state = st.copy(savedMatch = null),
                fixtureId = fixtureId,
                userRuns = userRuns,
                userWickets = userWickets,
                userBalls = userBalls,
                oppRuns = oppRuns,
                oppWickets = oppWickets,
                oppBalls = oppBalls,
                strikerRunsMap = strikerRunsMap
            )
        }
        val latest = _state.value
        val fix = latest.fixtures.find { it.id == fixtureId }
        if (fix != null) {
            handleMatchStatsAndRewards(prevChamp, latest, fix, wasPlayedManually = true)
            val won = fix.winnerId == latest.userTeamId
            postCommentary(CricketCommentary.matchFinish(won, latest.teamById(latest.userTeamId)?.shortName ?: "Your team"))
        }
        _toastMessage.value = fix?.resultSummary ?: "Match recorded in Points Table!"
    }

    fun recordNetShot(shot: WagonWheelShot) {
        updateState { st ->
            val updatedWheel = (listOf(shot) + st.wagonWheel).take(32)
            st.copy(
                wagonWheel = updatedWheel,
                netTotalBalls = st.netTotalBalls + 1,
                netTotalRuns = st.netTotalRuns + shot.runs,
                netTotalSixes = st.netTotalSixes + if (shot.runs == 6) 1 else 0
            )
        }
        val shotXp = when {
            shot.runs >= 6 -> 12
            shot.runs >= 4 -> 8
            shot.runs > 0 -> shot.runs * 2
            else -> 1
        }
        grantXp(shotXp, if (shot.runs >= 6) "Smashing a SIX!" else if (shot.runs >= 4) "Cracking a FOUR!" else "Match batting")
    }

    fun recordNetHighScore(score: Int) {
        if (score > _state.value.netHighScore) {
            updateState { it.copy(netHighScore = score) }
        }
    }

    override fun onCleared() {
        soundEngine.release()
        super.onCleared()
    }

    private fun formatCr(v: Double): String = String.format(java.util.Locale.US, "%.1f Cr", v)
    private fun round1(v: Double): Double = Math.round(v * 10.0) / 10.0
}
