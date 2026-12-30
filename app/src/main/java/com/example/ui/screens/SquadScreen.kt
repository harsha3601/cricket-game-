package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Player
import com.example.data.PlayerRole
import com.example.data.SimulationEngine
import com.example.data.TournamentState
import com.example.ui.components.FranchiseBadge
import com.example.ui.components.RatingBarRow
import com.example.ui.components.RolePill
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
fun SquadScreen(
    state: TournamentState,
    onToggleXi: (String) -> Unit,
    onMoveBatting: (String, Int) -> Unit,
    onMoveBowling: (String, Int) -> Unit,
    onAdjustOvers: (String, Int) -> Unit,
    onSetCaptain: (String) -> Unit,
    onSetWk: (String) -> Unit,
    onSellPlayer: (String) -> Unit = {},
    onBuyFreeAgent: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val team = state.teamById(state.userTeamId) ?: return
    val squad = state.squadOf(team.id)
    val ratings = remember(state.players, state.teams, state.userTeamId) {
        SimulationEngine.teamRatings(state, team.id)
    }
    val overseasInXi = team.playingXiIds.count { state.playerById(it)?.isOverseas == true }
    val wkCount = team.playingXiIds.count { state.playerById(it)?.role == PlayerRole.WK }

    var selectedTab by remember { mutableIntStateOf(0) } // 0=Batting Order, 1=Bowling Order, 2=Full Squad

    val battingList = team.battingOrderIds.mapNotNull { state.playerById(it) }
    val bowlingList = team.bowlingOrderIds.mapNotNull { state.playerById(it) }
    val totalAllocatedOvers = bowlingList.sumOf { team.overAllocations[it.id] ?: 0 }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(StadiumMidnight)
            .statusBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header Card
        item {
            Surface(
                color = CardSurface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FranchiseBadge(team = team, size = 50.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = team.name.uppercase(),
                                style = MaterialTheme.typography.headlineMedium,
                                color = FloodlightWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "XI: ${team.playingXiIds.size}/11 • OS: $overseasInXi/4 • WK: $wkCount",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (overseasInXi <= 4 && team.playingXiIds.size == 11) TurfEmerald else TrophyGold
                            )
                        }
                        Surface(
                            color = CardSurfaceHigh,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, TrophyGold.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("OVR", style = MaterialTheme.typography.labelSmall, color = TrophyGold)
                                Text("${ratings.overall}", style = MaterialTheme.typography.headlineMedium, color = FloodlightWhite)
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        RatingBarRow("BATTING", ratings.batting, FloodlightCyan, Modifier.weight(1f))
                        RatingBarRow("BOWLING", ratings.bowling, BoundaryCrimson, Modifier.weight(1f))
                        RatingBarRow("POWER", ratings.power, TrophyGold, Modifier.weight(1f))
                    }
                }
            }
        }

        // Tabs
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Batting Order", "Bowling Order", "XI & Bench (${squad.size})").forEachIndexed { idx, label ->
                    FilterChip(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = TrophyGold.copy(alpha = 0.22f),
                            selectedLabelColor = TrophyGold
                        ),
                        modifier = Modifier.testTag("squad_tab_$idx")
                    )
                }
            }
        }

        when (selectedTab) {
            0 -> {
                item {
                    Text(
                        text = "Use the arrows to arrange your Batting Order (#1 Opener to #11 Tailender). Top batters get wider timing sweet spots in 3D play.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                itemsIndexed(battingList, key = { _, p -> "bat_${p.id}" }) { idx, player ->
                    OrderPlayerCard(
                        rank = idx + 1,
                        badgeLabel = when {
                            idx <= 1 -> "OPENER"
                            idx <= 4 -> "MIDDLE"
                            idx <= 7 -> "FINISH"
                            else -> "TAIL"
                        },
                        player = player,
                        isCaptain = team.captainId == player.id,
                        isWk = team.wicketKeeperId == player.id,
                        canMoveUp = idx > 0,
                        canMoveDown = idx < battingList.lastIndex,
                        statText = "BAT ${player.batting} • TIM ${player.timing} • PWR ${player.power}",
                        onMoveUp = { onMoveBatting(player.id, -1) },
                        onMoveDown = { onMoveBatting(player.id, 1) },
                        onSetCaptain = { onSetCaptain(player.id) },
                        onSetWk = { onSetWk(player.id) }
                    )
                }
            }

            1 -> {
                item {
                    Surface(
                        color = CardSurfaceHigh,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Bowling Order & Over Quota (T20)",
                                style = MaterialTheme.typography.titleSmall,
                                color = FloodlightWhite
                            )
                            Text(
                                text = "$totalAllocatedOvers / 20 Overs",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (totalAllocatedOvers == 20) TurfEmerald else TrophyGold
                            )
                        }
                    }
                }
                itemsIndexed(bowlingList, key = { _, p -> "bowl_${p.id}" }) { idx, player ->
                    val overs = team.overAllocations[player.id] ?: 0
                    Surface(
                        color = CardSurface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.width(38.dp)
                            ) {
                                Text(
                                    text = "#${idx + 1}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = FloodlightCyan
                                )
                                Text(
                                    text = when {
                                        idx < 2 -> "NEW"
                                        idx < 4 -> "MID"
                                        else -> "DTH"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = player.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = FloodlightWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    RolePill(player.role)
                                }
                                Text(
                                    text = "${player.bowlingStyle.label} • BOWL ${player.bowling} • ${player.seasonWickets} wkts",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    IconButton(
                                        onClick = { onAdjustOvers(player.id, -1) },
                                        modifier = Modifier.testTag("bowl_dec_${player.id}")
                                    ) {
                                        Icon(Icons.Default.Remove, contentDescription = "Decrease overs", tint = BroadcastSilverFallback, modifier = Modifier.size(18.dp))
                                    }
                                    Text(
                                        text = "$overs Ov",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TrophyGold
                                    )
                                    IconButton(
                                        onClick = { onAdjustOvers(player.id, 1) },
                                        modifier = Modifier.testTag("bowl_inc_${player.id}")
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "Increase overs", tint = TurfEmerald, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            Column {
                                IconButton(
                                    onClick = { onMoveBowling(player.id, -1) },
                                    enabled = idx > 0
                                ) {
                                    Icon(Icons.Default.ArrowUpward, contentDescription = stringResource(R.string.cd_move_up), modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = { onMoveBowling(player.id, 1) },
                                    enabled = idx < bowlingList.lastIndex
                                ) {
                                    Icon(Icons.Default.ArrowDownward, contentDescription = stringResource(R.string.cd_move_down), modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                item {
                    Text(
                        text = "Tap the check icon to swap players between your Playing XI and Bench.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                itemsIndexed(squad.sortedByDescending { it.id in team.playingXiIds }, key = { _, p -> "sq_${p.id}" }) { _, player ->
                    val inXi = player.id in team.playingXiIds
                    Surface(
                        color = if (inXi) CardSurfaceHigh else CardSurface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, if (inXi) TurfEmerald.copy(alpha = 0.55f) else CardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            IconButton(
                                onClick = { onToggleXi(player.id) },
                                modifier = Modifier.testTag("toggle_xi_${player.id}")
                            ) {
                                Icon(
                                    imageVector = if (inXi) Icons.Default.CheckCircle else Icons.Outlined.Circle,
                                    contentDescription = if (inXi) "In Playing XI" else "On Bench",
                                    tint = if (inXi) TurfEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(player.name, style = MaterialTheme.typography.titleSmall, color = FloodlightWhite)
                                    RolePill(player.role)
                                    if (player.isOverseas) {
                                        Text("OS", style = MaterialTheme.typography.labelSmall, color = FloodlightCyan)
                                    }
                                }
                                Text(
                                    text = "OVR ${player.overall} • BAT ${player.batting} • BOWL ${player.bowling} • ₹${String.format(java.util.Locale.US, "%.1f", player.soldPriceCr)}Cr",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (!inXi && squad.size > 11) {
                                TextButton(
                                    onClick = { onSellPlayer(player.id) },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text("Sell", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = TrophyGold)
                                }
                            } else {
                                Text(
                                    text = if (inXi) "XI" else "BENCH",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (inXi) TurfEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                val freeAgents = state.players.filter { it.teamId == null }.sortedByDescending { it.overall }.take(12)
                if (freeAgents.isNotEmpty()) {
                    item {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "PLAYER MARKET • FREE AGENTS (${freeAgents.size})",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = TrophyGold
                        )
                        Text(
                            text = "Purse available: ₹${String.format(java.util.Locale.US, "%.1f", team.purseRemainingCr)} Cr • +1 Coin bonus per signing",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    itemsIndexed(freeAgents, key = { _, p -> "fa_${p.id}" }) { _, player ->
                        Surface(
                            color = CardSurface,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, FloodlightCyan.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(player.name, style = MaterialTheme.typography.titleSmall, color = FloodlightWhite)
                                        RolePill(player.role)
                                    }
                                    Text(
                                        text = "OVR ${player.overall} • Price ₹${String.format(java.util.Locale.US, "%.1f", player.basePriceCr)} Cr",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                TextButton(
                                    onClick = { onBuyFreeAgent(player.id) },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text("Buy", style = MaterialTheme.typography.labelLarge, color = TurfEmerald)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private val BroadcastSilverFallback = com.example.ui.theme.BroadcastSilver

@Composable
private fun OrderPlayerCard(
    rank: Int,
    badgeLabel: String,
    player: Player,
    isCaptain: Boolean,
    isWk: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    statText: String,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onSetCaptain: () -> Unit,
    onSetWk: () -> Unit
) {
    Surface(
        color = CardSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, if (isCaptain) TrophyGold.copy(alpha = 0.65f) else CardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(42.dp)
            ) {
                Text("#$rank", style = MaterialTheme.typography.headlineMedium, color = TrophyGold)
                Text(badgeLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = player.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = FloodlightWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    RolePill(player.role)
                    if (isCaptain) {
                        Text("C", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = TrophyGold)
                    }
                    if (isWk) {
                        Text("WK", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = FloodlightCyan)
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(statText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = onSetCaptain,
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(14.dp), tint = if (isCaptain) TrophyGold else BroadcastSilverFallback)
                        Spacer(Modifier.width(2.dp))
                        Text(if (isCaptain) "Captain" else "Set C", style = MaterialTheme.typography.labelSmall, color = if (isCaptain) TrophyGold else BroadcastSilverFallback)
                    }
                    if (player.role == PlayerRole.WK) {
                        TextButton(
                            onClick = onSetWk,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                        ) {
                            Text(if (isWk) "Keeper" else "Set WK", style = MaterialTheme.typography.labelSmall, color = if (isWk) FloodlightCyan else BroadcastSilverFallback)
                        }
                    }
                }
            }
            Column {
                IconButton(
                    onClick = onMoveUp,
                    enabled = canMoveUp,
                    modifier = Modifier.testTag("bat_up_${player.id}")
                ) {
                    Icon(Icons.Default.ArrowUpward, contentDescription = stringResource(R.string.cd_move_up), modifier = Modifier.size(18.dp))
                }
                IconButton(
                    onClick = onMoveDown,
                    enabled = canMoveDown,
                    modifier = Modifier.testTag("bat_down_${player.id}")
                ) {
                    Icon(Icons.Default.ArrowDownward, contentDescription = stringResource(R.string.cd_move_down), modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
