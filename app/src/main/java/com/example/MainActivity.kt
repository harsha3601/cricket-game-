package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Leaderboard
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.CricketCommentary
import com.example.data.AppRoute
import com.example.ui.screens.AuctionScreen
import com.example.ui.screens.BattingArenaScreen
import com.example.ui.screens.EnterNameScreen
import com.example.ui.screens.HubScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SquadScreen
import com.example.ui.screens.TableScreen
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CricketChampionsTheme
import com.example.ui.theme.FloodlightWhite
import com.example.ui.theme.PitchSlate
import com.example.ui.theme.StadiumMidnight
import com.example.ui.theme.TrophyGold
import com.example.ui.theme.TurfEmerald
import com.example.ui.viewmodel.CricketViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: CricketViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CricketChampionsTheme {
                CricketAppRoot(viewModel = viewModel)
            }
        }
    }
}

private data class NavDest(
    val route: AppRoute,
    val labelRes: Int,
    val labelFallback: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

private val TopDestinations = listOf(
    NavDest(AppRoute.HUB, R.string.nav_hub, "Hub", Icons.Filled.Home, Icons.Outlined.Home, "nav_hub"),
    NavDest(AppRoute.AUCTION, R.string.nav_auction, "Auction", Icons.Filled.Gavel, Icons.Outlined.Gavel, "nav_auction"),
    NavDest(AppRoute.SQUAD, R.string.nav_squad, "Squad", Icons.Filled.Groups, Icons.Outlined.Groups, "nav_squad"),
    NavDest(AppRoute.TABLE, R.string.nav_table, "Table", Icons.Filled.Leaderboard, Icons.Outlined.Leaderboard, "nav_table"),
    NavDest(AppRoute.PROFILE, R.string.nav_hub, "Profile", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
)

@Composable
private fun CricketAppRoot(viewModel: CricketViewModel) {
    val account by viewModel.activeAccount.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val route by viewModel.route.collectAsStateWithLifecycle()
    val activeFixtureId by viewModel.activeMatchFixtureId.collectAsStateWithLifecycle()
    val toastMsg by viewModel.toastMessage.collectAsStateWithLifecycle()
    val commentaryLine by viewModel.commentaryLine.collectAsStateWithLifecycle()
    val rewardPopup by viewModel.rewardPopup.collectAsStateWithLifecycle()
    val levelUpPopup by viewModel.levelUpPopup.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toastMsg) {
        val msg = toastMsg ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearToast()
    }

    // 1. Player Name Entry (no login/create account needed — auto-saved locally)
    if (account == null) {
        EnterNameScreen(
            errorMessage = authError,
            onEnterGame = viewModel::enterWithPlayerName,
            onClearError = viewModel::clearAuthError
        )
        return
    }

    // 2. First-launch Franchise Selection + ₹90 Cr Mega Auction / Skip Setup
    if (!state.hasSelectedFranchise) {
        OnboardingScreen(
            teams = state.teams,
            initialSelectedTeamId = state.userTeamId,
            totalPlayersCount = state.players.size,
            onStartMegaAuction = { teamId, allPlayersMode ->
                viewModel.startSeasonFromSetup(teamId, allPlayersMode, skipAuction = false)
            },
            onSkipToTournament = { teamId, allPlayersMode ->
                viewModel.startSeasonFromSetup(teamId, allPlayersMode, skipAuction = true)
            }
        )
        return
    }

    if (route != AppRoute.HUB && route != AppRoute.MATCH_ARENA) {
        BackHandler { viewModel.navigate(AppRoute.HUB) }
    }

    // 3. Full-screen immersive 3D Match Arena (opens ONLY when playing a match)
    if (route == AppRoute.MATCH_ARENA) {
        val fixture = state.fixtures.find { it.id == activeFixtureId }
        BattingArenaScreen(
            state = state,
            matchFixture = fixture,
            onRecordNetShot = viewModel::recordNetShot,
            onRecordNetHighScore = viewModel::recordNetHighScore,
            onFinishMatch = viewModel::finishPlayableMatch,
            onExit = { viewModel.navigate(AppRoute.TABLE) },
            soundEngine = viewModel.soundEngine,
            onCommentary = { viewModel.postCommentary(it, speak = true) },
            initialGraphicsQuality = account?.graphicsQuality ?: "HIGH",
            onUpdateGraphics = viewModel::updateGraphicsQuality,
            onSaveMatchSnapshot = viewModel::saveMatchSnapshot,
            onClearSavedMatch = viewModel::clearSavedMatch
        )
        return
    }

    val currentAccount = account!!

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(StadiumMidnight)
    ) {
        val isExpanded = maxWidth >= 600.dp

        Scaffold(
            containerColor = StadiumMidnight,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (!isExpanded) {
                    NavigationBar(
                        containerColor = PitchSlate,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        TopDestinations.forEach { dest ->
                            val selected = route == dest.route
                            val label = if (dest.route == AppRoute.PROFILE) "Profile" else stringResource(dest.labelRes)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.navigate(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = StadiumMidnight,
                                    selectedTextColor = TrophyGold,
                                    indicatorColor = TrophyGold,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(dest.tag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isExpanded) {
                    NavigationRail(containerColor = PitchSlate) {
                        TopDestinations.forEach { dest ->
                            val selected = route == dest.route
                            val label = if (dest.route == AppRoute.PROFILE) "Profile" else stringResource(dest.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.navigate(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = StadiumMidnight,
                                    selectedTextColor = TrophyGold,
                                    indicatorColor = TrophyGold,
                                    unselectedIconColor = FloodlightWhite.copy(alpha = 0.65f),
                                    unselectedTextColor = FloodlightWhite.copy(alpha = 0.65f)
                                ),
                                modifier = Modifier.testTag(dest.tag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (route) {
                        AppRoute.HUB -> HubScreen(
                            state = state,
                            account = currentAccount,
                            commentaryLine = commentaryLine,
                            onSelectFranchise = viewModel::selectFranchise,
                            onNavigate = viewModel::navigate,
                            onPlayMatch = viewModel::launchPlayableMatch,
                            onSimulateMatch = viewModel::simulateFixture,
                            onSimulateNextRound = viewModel::simulateNextRound,
                            onSetOversFormat = viewModel::setMatchOversFormat,
                            onNewSeason = viewModel::startNewSeason,
                            onPickAnyTeam = viewModel::openTeamSelectionForNewSeason,
                            onOpenProfile = { viewModel.navigate(AppRoute.PROFILE) }
                        )

                        AppRoute.AUCTION -> AuctionScreen(
                            state = state,
                            userCoins = currentAccount.coins,
                            onPlaceBid = viewModel::placeUserBid,
                            onPass = viewModel::passCurrentAuctionPlayer,
                            onAutoComplete = viewModel::autoCompleteAuction,
                            onEnterTournament = { viewModel.navigate(AppRoute.HUB) }
                        )

                        AppRoute.SQUAD -> SquadScreen(
                            state = state,
                            onToggleXi = viewModel::togglePlayerInXi,
                            onMoveBatting = viewModel::moveBattingOrder,
                            onMoveBowling = viewModel::moveBowlingOrder,
                            onAdjustOvers = viewModel::setBowlerOvers,
                            onSetCaptain = viewModel::setCaptain,
                            onSetWk = viewModel::setWicketKeeper,
                            onSellPlayer = viewModel::sellPlayerFromSquad,
                            onBuyFreeAgent = viewModel::buyFreeAgentPlayer
                        )

                        AppRoute.TABLE -> TableScreen(
                            state = state,
                            onPlayMatch = viewModel::launchPlayableMatch,
                            onSimulateMatch = viewModel::simulateFixture,
                            onSimulateNextRound = viewModel::simulateNextRound,
                            onSimulateToPlayoffs = viewModel::simulateToPlayoffs,
                            onSimulateTournament = viewModel::simulateEntireTournament,
                            onReplaySameTeam = { viewModel.startNewSeason(state.userTeamId) },
                            onPickAnyTeam = viewModel::openTeamSelectionForNewSeason
                        )

                        AppRoute.PROFILE -> ProfileScreen(
                            account = currentAccount,
                            onPickAvatarIndex = viewModel::updateAvatarIndex,
                            onPickPhotoUri = viewModel::saveProfilePhoto,
                            onUpdateAudio = viewModel::updateAudioSettings,
                            onTestCommentary = {
                                viewModel.soundEngine.playBoundaryCelebration(true)
                                viewModel.postCommentary(CricketCommentary.forShot(6, false, "Lofted Drive"))
                            },
                            onUpdateName = viewModel::updatePlayerName,
                            onBack = { viewModel.navigate(AppRoute.HUB) },
                            onUpdateGraphics = viewModel::updateGraphicsQuality
                        )

                        AppRoute.NETS, AppRoute.MATCH_ARENA -> Unit
                    }
                }
            }
        }
    }

    // Animated Coin Reward Celebration Dialog (+20 Coins Tournament Win / +1 Auction Win / +10 Welcome)
    rewardPopup?.let { popup ->
        val popScale by animateFloatAsState(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            ),
            label = "coinRewardScale"
        )
        AlertDialog(
            onDismissRequest = viewModel::dismissRewardPopup,
            containerColor = CardSurface,
            title = {
                Column(
                    modifier = Modifier.scale(popScale),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MonetizationOn,
                        contentDescription = "Coins awarded",
                        tint = TrophyGold,
                        modifier = Modifier.size(56.dp)
                    )
                    Text(
                        text = "+${popup.amount} COINS!",
                        style = MaterialTheme.typography.displayMedium,
                        color = TrophyGold
                    )
                }
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(popup.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = FloodlightWhite)
                    Text(popup.subtitle, style = MaterialTheme.typography.bodySmall, color = TurfEmerald)
                    Spacer(Modifier.height(4.dp))
                    Text("Total Balance: ${currentAccount.coins} Coins", style = MaterialTheme.typography.labelMedium, color = TrophyGold)
                }
            },
            confirmButton = {
                Button(
                    onClick = viewModel::dismissRewardPopup,
                    colors = ButtonDefaults.buttonColors(containerColor = TrophyGold, contentColor = StadiumMidnight),
                    modifier = Modifier.testTag("reward_popup_ok_button")
                ) {
                    Text("Awesome!")
                }
            }
        )
    }

    // Animated Level Up Celebration Dialog
    levelUpPopup?.let { lvl ->
        val popScale by animateFloatAsState(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            ),
            label = "levelUpScale"
        )
        AlertDialog(
            onDismissRequest = viewModel::dismissLevelUpPopup,
            containerColor = CardSurface,
            title = {
                Column(
                    modifier = Modifier.scale(popScale),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Level up star",
                        tint = TrophyGold,
                        modifier = Modifier.size(58.dp)
                    )
                    Text(
                        text = "LEVEL UP! LV ${lvl.newLevel}",
                        style = MaterialTheme.typography.displayMedium,
                        color = TrophyGold
                    )
                }
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "New Rank: ${lvl.rankTitle}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TurfEmerald
                    )
                    Text(
                        text = lvl.reason,
                        style = MaterialTheme.typography.bodySmall,
                        color = FloodlightWhite.copy(alpha = 0.85f)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "+${lvl.bonusCoins} Bonus Coins Awarded!",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = TrophyGold
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = viewModel::dismissLevelUpPopup,
                    colors = ButtonDefaults.buttonColors(containerColor = TurfEmerald, contentColor = StadiumMidnight),
                    modifier = Modifier.testTag("level_up_ok_button")
                ) {
                    Text("Keep Playing!")
                }
            }
        )
    }
}
