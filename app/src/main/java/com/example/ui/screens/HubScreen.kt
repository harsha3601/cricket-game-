package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppRoute
import com.example.data.LevelSystem
import com.example.data.SimulationEngine
import com.example.data.TournamentState
import com.example.ui.components.FranchiseBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatBadgeCard
import com.example.ui.theme.BoundaryCrimson
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceHigh
import com.example.ui.theme.FloodlightCyan
import com.example.ui.theme.FloodlightWhite
import com.example.ui.theme.StadiumMidnight
import com.example.ui.theme.TrophyGold
import com.example.ui.theme.TurfEmerald

@Composable
fun HubScreen(
    state: TournamentState,
    onSelectFranchise: (String) -> Unit,
    onNavigate: (AppRoute) -> Unit,
    onPlayMatch: (String) -> Unit,
    onSimulateMatch: (String) -> Unit,
    onSimulateNextRound: () -> Unit,
    onSetOversFormat: (Int) -> Unit,
    onNewSeason: (String) -> Unit,
    onPickAnyTeam: () -> Unit,
    account: com.example.data.UserAccount? = null,
    commentaryLine: String = "",
    onOpenProfile: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val userTeam = state.teamById(state.userTeamId)
    val standings = remember(state.fixtures, state.teams) { SimulationEngine.computeStandings(state) }
    val userStandingIdx = standings.indexOfFirst { it.teamId == state.userTeamId }
    val userStanding = standings.getOrNull(userStandingIdx)
    val userRating = remember(state.players, state.teams, state.userTeamId) {
        SimulationEngine.teamRatings(state, state.userTeamId)
    }
    val nextFixture = remember(state.fixtures, state.userTeamId) {
        state.fixtures.firstOrNull {
            !it.isCompleted && (it.homeTeamId == state.userTeamId || it.awayTeamId == state.userTeamId)
        }
    }
    val completedCount = state.fixtures.count { it.isCompleted }
    val orangeCap = remember(state.players) { state.players.maxByOrNull { it.seasonRuns } }
    val purpleCap = remember(state.players) { state.players.maxByOrNull { it.seasonWickets } }
    val champion = state.championTeamId?.let { state.teamById(it) }

    var showFranchisePicker by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(StadiumMidnight),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_stadium_hero_1797951432488),
                    contentDescription = stringResource(R.string.cd_stadium_hero),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    StadiumMidnight.copy(alpha = 0.25f),
                                    StadiumMidnight.copy(alpha = 0.58f),
                                    StadiumMidnight
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = TrophyGold.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, TrophyGold.copy(alpha = 0.7f))
                        ) {
                            Text(
                                text = "IPL ${state.seasonYear} • 10 TEAMS",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = TrophyGold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        if (champion != null) {
                            Surface(
                                color = TurfEmerald.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, TurfEmerald.copy(alpha = 0.7f))
                            ) {
                                Text(
                                    text = "CHAMPION: ${champion.shortName}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = TurfEmerald,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_user_logo_square),
                            contentDescription = "App logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Text(
                            text = stringResource(R.string.brand_title),
                            style = MaterialTheme.typography.displayLarge,
                            color = FloodlightWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showFranchisePicker = true }
                                .padding(vertical = 4.dp)
                                .testTag("change_franchise_button")
                        ) {
                            FranchiseBadge(team = userTeam, size = 34.dp)
                            Column {
                                Text(
                                    text = if (account != null) "Welcome, ${account.username}!" else (userTeam?.name ?: "Select Franchise"),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = FloodlightWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${userTeam?.shortName ?: "IPL"} • Purse ₹${String.format(java.util.Locale.US, "%.1f", userTeam?.purseRemainingCr ?: 0.0)} Cr",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TrophyGold,
                                    maxLines = 1
                                )
                                if (account != null) {
                                    Spacer(Modifier.height(3.dp))
                                    val lvProgress = LevelSystem.progressFraction(account.level, account.xp)
                                    val lvReq = LevelSystem.xpRequiredForLevel(account.level)
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "LV ${account.level} • ${LevelSystem.rankTitle(account.level)}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = TurfEmerald,
                                            maxLines = 1
                                        )
                                        LinearProgressIndicator(
                                            progress = { lvProgress },
                                            color = TrophyGold,
                                            trackColor = FloodlightWhite.copy(alpha = 0.22f),
                                            modifier = Modifier
                                                .width(68.dp)
                                                .height(5.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                        )
                                        Text(
                                            text = "${account.xp}/$lvReq",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = FloodlightCyan,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(24.dp))
                                .clickable { onOpenProfile() }
                                .background(StadiumMidnight.copy(alpha = 0.78f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("hub_profile_button")
                        ) {
                            Text(
                                text = "🪙 ${account?.coins ?: 0}",
                                style = MaterialTheme.typography.labelMedium,
                                color = TrophyGold
                            )
                            ProfileAvatar(account = account, size = 32.dp)
                        }
                    }
                }
            }
        }

        // Live Commentary Ticker
        if (commentaryLine.isNotBlank()) {
            item {
                Surface(
                    color = CardSurface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, FloodlightCyan.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable { onOpenProfile() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = BoundaryCrimson,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "LIVE",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = FloodlightWhite,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                        Text(
                            text = commentaryLine,
                            style = MaterialTheme.typography.bodySmall,
                            color = FloodlightWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // KPI Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatBadgeCard(
                    label = "Rank",
                    value = if (userStandingIdx >= 0) "#${userStandingIdx + 1}" else "-",
                    accent = TrophyGold,
                    modifier = Modifier.weight(1f)
                )
                StatBadgeCard(
                    label = "Points",
                    value = "${userStanding?.points ?: 0}",
                    accent = FloodlightCyan,
                    modifier = Modifier.weight(1f)
                )
                StatBadgeCard(
                    label = "Team OVR",
                    value = "${userRating.overall}",
                    accent = TurfEmerald,
                    modifier = Modifier.weight(1f)
                )
                StatBadgeCard(
                    label = "Matches",
                    value = "$completedCount/${state.fixtures.size}",
                    accent = FloodlightWhite,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Champion Card or Next Match Card
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                if (champion != null) {
                    Surface(
                        color = CardSurface,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.5.dp, TrophyGold),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Default.EmojiEvents,
                                contentDescription = "Championship trophy",
                                tint = TrophyGold,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "${champion.name.uppercase()} WIN IPL 2027!",
                                style = MaterialTheme.typography.headlineMedium,
                                color = TrophyGold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (champion.id == state.userTeamId)
                                    "You lifted the trophy! Start a fresh mega auction anytime."
                                else "Season complete. Reset for a new IPL 2027 campaign.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { onNewSeason(state.userTeamId) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = TrophyGold,
                                        contentColor = StadiumMidnight
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("new_season_button")
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Replay ${userTeam?.shortName ?: ""}", maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = onPickAnyTeam,
                                    border = BorderStroke(1.dp, FloodlightCyan.copy(alpha = 0.8f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = FloodlightCyan),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("pick_any_team_button")
                                ) {
                                    Text("Pick Any Team", maxLines = 1)
                                }
                            }
                        }
                    }
                } else if (nextFixture != null) {
                    val home = state.teamById(nextFixture.homeTeamId)
                    val away = state.teamById(nextFixture.awayTeamId)
                    Surface(
                        color = CardSurface,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, CardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "NEXT • ${nextFixture.stage.label.uppercase()} #${nextFixture.matchNumber}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TrophyGold
                                )
                                Text(
                                    text = nextFixture.venue,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    FranchiseBadge(team = home, size = 56.dp)
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = home?.shortName ?: "",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = FloodlightWhite
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "VS",
                                        style = MaterialTheme.typography.headlineLarge,
                                        color = TrophyGold
                                    )
                                    Text(
                                        text = "${state.matchOversFormat}-Over Blitz",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = FloodlightCyan
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    FranchiseBadge(team = away, size = 56.dp)
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = away?.shortName ?: "",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = FloodlightWhite
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Format:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                listOf(1, 2, 5).forEach { overs ->
                                    FilterChip(
                                        selected = state.matchOversFormat == overs,
                                        onClick = { onSetOversFormat(overs) },
                                        label = { Text("$overs Ov") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = TrophyGold.copy(alpha = 0.2f),
                                            selectedLabelColor = TrophyGold
                                        )
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                val hasSaved = state.savedMatch?.fixtureId == nextFixture.id
                                Button(
                                    onClick = { onPlayMatch(nextFixture.id) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (hasSaved) TurfEmerald else TrophyGold,
                                        contentColor = StadiumMidnight
                                    ),
                                    modifier = Modifier
                                        .weight(1.4f)
                                        .height(48.dp)
                                        .testTag("play_next_match_button")
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = if (hasSaved) {
                                            val sm = state.savedMatch!!
                                            "RESUME ${sm.runs}/${sm.wickets}"
                                        } else {
                                            stringResource(R.string.action_play_match)
                                        }
                                    )
                                }
                                OutlinedButton(
                                    onClick = { onSimulateMatch(nextFixture.id) },
                                    border = BorderStroke(1.dp, CardBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("sim_next_match_button")
                                ) {
                                    Icon(Icons.Default.FastForward, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(stringResource(R.string.action_simulate))
                                }
                            }
                        }
                    }
                } else {
                    Surface(
                        color = CardSurface,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, CardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "SIMULATE NEXT ROUND",
                                style = MaterialTheme.typography.headlineMedium,
                                color = FloodlightWhite
                            )
                            Text(
                                text = "Advance the other franchises through the playoffs to crown the IPL 2027 Champion.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = onSimulateNextRound,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = FloodlightCyan,
                                    contentColor = StadiumMidnight
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Simulate Next Round")
                            }
                        }
                    }
                }
            }
        }

        // Quick Action Grid
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(title = "Franchise Command", subtitle = "Auction, team orders & points table")
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickActionTile(
                        title = "Player Auction",
                        subtitle = if (state.auction.isComplete) "Completed" else "${state.auction.remainingPoolIds.size + 1} left",
                        icon = Icons.Default.Gavel,
                        accent = TrophyGold,
                        onClick = { onNavigate(AppRoute.AUCTION) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("hub_tile_auction")
                    )
                    QuickActionTile(
                        title = "Team Orders",
                        subtitle = "${userTeam?.playingXiIds?.size ?: 0}/11 Playing XI",
                        icon = Icons.Default.Groups,
                        accent = FloodlightCyan,
                        onClick = { onNavigate(AppRoute.SQUAD) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("hub_tile_squad")
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickActionTile(
                        title = "Points & Playoffs",
                        subtitle = "10-team table & final",
                        icon = Icons.Default.Leaderboard,
                        accent = TurfEmerald,
                        onClick = { onNavigate(AppRoute.TABLE) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("hub_tile_table")
                    )
                    QuickActionTile(
                        title = "Profile & Sound",
                        subtitle = "Coins, SFX & Logout",
                        icon = Icons.Default.EmojiEvents,
                        accent = TrophyGold,
                        onClick = onOpenProfile,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("hub_tile_profile")
                    )
                }
            }
        }

        // 10-Team Franchise Strip
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "10 IPL Franchises",
                    subtitle = "Tap any crest to manage that franchise",
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.teams, key = { it.id }) { team ->
                        val isUser = team.id == state.userTeamId
                        Surface(
                            color = if (isUser) CardSurfaceHigh else CardSurface,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(if (isUser) 1.5.dp else 1.dp, if (isUser) TrophyGold else CardBorder),
                            modifier = Modifier
                                .width(92.dp)
                                .clickable { onSelectFranchise(team.id) }
                                .testTag("franchise_card_${team.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                FranchiseBadge(team = team, size = 44.dp)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = team.shortName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isUser) TrophyGold else FloodlightWhite
                                )
                                Text(
                                    text = team.city,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Cap Leaders
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = CardSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, TrophyGold.copy(alpha = 0.45f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "ORANGE CAP",
                            style = MaterialTheme.typography.labelSmall,
                            color = TrophyGold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = orangeCap?.name ?: "—",
                            style = MaterialTheme.typography.titleMedium,
                            color = FloodlightWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${orangeCap?.seasonRuns ?: 0} runs (${orangeCap?.teamId ?: "—"})",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    color = CardSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color(0xFFA855F7).copy(alpha = 0.55f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "PURPLE CAP",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFC084FC)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = purpleCap?.name ?: "—",
                            style = MaterialTheme.typography.titleMedium,
                            color = FloodlightWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${purpleCap?.seasonWickets ?: 0} wkts (${purpleCap?.teamId ?: "—"})",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (showFranchisePicker) {
        AlertDialog(
            onDismissRequest = { showFranchisePicker = false },
            containerColor = CardSurface,
            title = {
                Text("Select IPL Franchise", style = MaterialTheme.typography.headlineMedium, color = FloodlightWhite)
            },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.teams, key = { it.id }) { team ->
                        val selected = team.id == state.userTeamId
                        Surface(
                            color = if (selected) CardSurfaceHigh else StadiumMidnight.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (selected) TrophyGold else CardBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectFranchise(team.id)
                                    showFranchisePicker = false
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                FranchiseBadge(team = team, size = 38.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(team.name, style = MaterialTheme.typography.titleSmall, color = FloodlightWhite)
                                    Text(team.stadium, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showFranchisePicker = false }) { Text("Close", color = TrophyGold) }
            }
        )
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = CardSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CardBorder),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.16f))
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = FloodlightWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
