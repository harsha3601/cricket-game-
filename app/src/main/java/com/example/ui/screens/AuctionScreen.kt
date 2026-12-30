package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.TournamentState
import com.example.ui.components.FranchiseBadge
import com.example.ui.components.RatingBarRow
import com.example.ui.components.RolePill
import com.example.ui.components.SectionHeader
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
fun AuctionScreen(
    state: TournamentState,
    userCoins: Int = 0,
    onPlaceBid: (Double?) -> Unit,
    onPass: () -> Unit,
    onAutoComplete: () -> Unit,
    onEnterTournament: () -> Unit,
    modifier: Modifier = Modifier
) {
    val auc = state.auction
    val currentPlayer = state.playerById(auc.currentPlayerId)
    val userTeam = state.teamById(state.userTeamId)
    val leadingTeam = state.teamById(auc.leadingTeamId)
    val userSquadCount = state.squadOf(state.userTeamId).size

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(StadiumMidnight),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Stage Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_auction_stage_1797951434755),
                    contentDescription = stringResource(R.string.cd_auction_stage),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    StadiumMidnight.copy(alpha = 0.35f),
                                    StadiumMidnight
                                )
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (state.auctionAllPlayersMode) "₹90 CR MEGA AUCTION" else "LIVE STAR AUCTION",
                            style = MaterialTheme.typography.headlineLarge,
                            color = TrophyGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${userTeam?.shortName} ₹${String.format(java.util.Locale.US, "%.1f", userTeam?.purseRemainingCr ?: 0.0)} Cr • Coins: $userCoins (+1/win)",
                            style = MaterialTheme.typography.labelMedium,
                            color = FloodlightWhite
                        )
                        Text(
                            text = "Squad: $userSquadCount/16 players",
                            style = MaterialTheme.typography.labelSmall,
                            color = FloodlightCyan
                        )
                    }
                    if (!auc.isComplete) {
                        Spacer(Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = onAutoComplete,
                            border = BorderStroke(1.dp, TurfEmerald.copy(alpha = 0.85f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = TurfEmerald),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("auction_auto_complete_button")
                        ) {
                            Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Skip Auction", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // Active Hammer Card or Complete Card
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                if (auc.isComplete || currentPlayer == null) {
                    Surface(
                        color = CardSurface,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.5.dp, TurfEmerald),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = TurfEmerald,
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = "AUCTION COMPLETE",
                                style = MaterialTheme.typography.headlineLarge,
                                color = TurfEmerald
                            )
                            Text(
                                text = "All 10 IPL squads are locked within ₹90.0 Cr. Enter the full tournament or fine-tune your batting & bowling orders.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = onEnterTournament,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = TrophyGold,
                                    contentColor = StadiumMidnight
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("auction_enter_tournament_button")
                            ) {
                                Text("Play IPL Tournament", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                } else {
                    Surface(
                        color = CardSurface,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.5.dp, TrophyGold.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    RolePill(role = currentPlayer.role)
                                    Surface(
                                        color = if (currentPlayer.isOverseas) FloodlightCyan.copy(alpha = 0.16f) else CardSurfaceHigh,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = if (currentPlayer.isOverseas) "OS • ${currentPlayer.country}" else currentPlayer.country,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (currentPlayer.isOverseas) FloodlightCyan else FloodlightWhite,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Text(
                                        text = "${auc.remainingPoolIds.size + 1} left",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (auc.timerSeconds <= 3) BoundaryCrimson.copy(alpha = 0.25f)
                                            else TrophyGold.copy(alpha = 0.2f)
                                        )
                                ) {
                                    Text(
                                        text = "${auc.timerSeconds}s",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (auc.timerSeconds <= 3) BoundaryCrimson else TrophyGold
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = currentPlayer.name,
                                        style = MaterialTheme.typography.displayMedium,
                                        color = FloodlightWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Base ₹${String.format(java.util.Locale.US, "%.1f", currentPlayer.basePriceCr)} Cr • Style: ${currentPlayer.bowlingStyle.label}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    color = CardSurfaceHigh,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, TrophyGold.copy(alpha = 0.4f))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("OVR", style = MaterialTheme.typography.labelSmall, color = TrophyGold)
                                        Text(
                                            text = "${currentPlayer.overall}",
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = FloodlightWhite
                                        )
                                    }
                                }
                            }

                            // Ratings Grid
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                RatingBarRow("BAT", currentPlayer.batting, FloodlightCyan, Modifier.weight(1f))
                                RatingBarRow("BOWL", currentPlayer.bowling, BoundaryCrimson, Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                RatingBarRow("POWER", currentPlayer.power, TrophyGold, Modifier.weight(1f))
                                RatingBarRow("TIMING", currentPlayer.timing, TurfEmerald, Modifier.weight(1f))
                            }

                            // Current Bid Panel
                            Surface(
                                color = StadiumMidnight.copy(alpha = 0.72f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, CardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            text = "CURRENT BID",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "₹${String.format(java.util.Locale.US, "%.1f", auc.currentBidCr)} Cr",
                                            style = MaterialTheme.typography.displayMedium,
                                            color = TrophyGold
                                        )
                                    }
                                    if (leadingTeam != null) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text(
                                                    text = "LEADING",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TurfEmerald
                                                )
                                                Text(
                                                    text = leadingTeam.shortName,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = FloodlightWhite
                                                )
                                            }
                                            FranchiseBadge(team = leadingTeam, size = 38.dp)
                                        }
                                    } else {
                                        Text(
                                            text = "No bids yet",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            if (auc.lastHammerMessage.isNotBlank()) {
                                Text(
                                    text = auc.lastHammerMessage,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = FloodlightCyan
                                )
                            }

                            // Bid Controls
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onPlaceBid(null) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = TrophyGold,
                                        contentColor = StadiumMidnight
                                    ),
                                    modifier = Modifier
                                        .weight(1.4f)
                                        .height(48.dp)
                                        .testTag("auction_bid_button")
                                ) {
                                    Icon(Icons.Default.Gavel, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (auc.leadingTeamId == null) "Open Bid" else "Raise Bid")
                                }
                                OutlinedButton(
                                    onClick = { onPlaceBid(2.0) },
                                    border = BorderStroke(1.dp, TrophyGold.copy(alpha = 0.6f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TrophyGold),
                                    modifier = Modifier
                                        .weight(0.9f)
                                        .height(48.dp)
                                        .testTag("auction_bid_plus2_button")
                                ) {
                                    Text("+2 Cr", style = MaterialTheme.typography.labelLarge)
                                }
                                OutlinedButton(
                                    onClick = onPass,
                                    border = BorderStroke(1.dp, CardBorder),
                                    modifier = Modifier
                                        .weight(0.95f)
                                        .height(48.dp)
                                        .testTag("auction_pass_button")
                                ) {
                                    Icon(Icons.Default.SkipNext, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Text("Skip")
                                }
                            }
                            if (userSquadCount >= 11) {
                                OutlinedButton(
                                    onClick = onAutoComplete,
                                    border = BorderStroke(1.dp, TurfEmerald.copy(alpha = 0.7f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TurfEmerald),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("auction_finish_enter_button")
                                ) {
                                    Text("Finish Auction & Start Tournament ($userSquadCount Players)")
                                }
                            }
                        }
                    }
                }
            }
        }

        // All 10 Teams Purse Tracker
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader(
                    title = "Franchise Purses",
                    subtitle = "Remaining budget & squad size",
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.teams, key = { it.id }) { team ->
                        val isUser = team.id == state.userTeamId
                        Surface(
                            color = if (isUser) CardSurfaceHigh else CardSurface,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (isUser) TrophyGold else CardBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FranchiseBadge(team = team, size = 30.dp)
                                Column {
                                    Text(team.shortName, style = MaterialTheme.typography.labelLarge, color = FloodlightWhite)
                                    Text(
                                        text = "₹${String.format(java.util.Locale.US, "%.1f", team.purseRemainingCr)}Cr • ${state.squadOf(team.id).size}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TrophyGold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Recent Hammer Log
        item {
            SectionHeader(
                title = "Hammer Log",
                subtitle = "${auc.logs.count { it.status == "SOLD" }} sold • ${auc.logs.count { it.status == "UNSOLD" }} unsold",
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        if (auc.logs.isEmpty()) {
            item {
                Text(
                    text = "Bids and completed hammer calls will appear here.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        } else {
            items(auc.logs.take(20), key = { it.playerId }) { entry ->
                val winner = state.teamById(entry.winningTeamId)
                Surface(
                    color = CardSurface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            RolePill(role = entry.role)
                            Text(
                                text = entry.playerName,
                                style = MaterialTheme.typography.titleSmall,
                                color = FloodlightWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (entry.status == "SOLD" && winner != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "₹${String.format(java.util.Locale.US, "%.1f", entry.soldPriceCr)} Cr",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TurfEmerald
                                )
                                FranchiseBadge(team = winner, size = 26.dp)
                            }
                        } else {
                            Text(
                                text = "UNSOLD",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = BoundaryCrimson
                            )
                        }
                    }
                }
            }
        }
    }
}
