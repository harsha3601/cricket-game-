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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SeedData
import com.example.data.Team
import com.example.ui.components.FranchiseBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceHigh
import com.example.ui.theme.FloodlightCyan
import com.example.ui.theme.FloodlightWhite
import com.example.ui.theme.StadiumMidnight
import com.example.ui.theme.TrophyGold
import com.example.ui.theme.TurfEmerald

@Composable
fun OnboardingScreen(
    teams: List<Team>,
    initialSelectedTeamId: String,
    totalPlayersCount: Int,
    onStartMegaAuction: (teamId: String, allPlayersMode: Boolean) -> Unit,
    onSkipToTournament: (teamId: String, allPlayersMode: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTeamId by remember(initialSelectedTeamId) { mutableStateOf(initialSelectedTeamId) }
    var allPlayersMode by remember { mutableStateOf(true) }
    val selectedTeam = teams.find { it.id == selectedTeamId } ?: teams.firstOrNull()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(StadiumMidnight)
            .navigationBarsPadding(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_user_logo),
                    contentDescription = "Cricket Champions 27 logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    StadiumMidnight.copy(alpha = 0.25f),
                                    StadiumMidnight.copy(alpha = 0.65f),
                                    StadiumMidnight
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Surface(
                        color = TrophyGold.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, TrophyGold.copy(alpha = 0.7f))
                    ) {
                        Text(
                            text = "IPL 2027 • ₹${SeedData.MEGA_AUCTION_PURSE_CR.toInt()} CR PURSE PER TEAM",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = TrophyGold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.brand_title),
                        style = MaterialTheme.typography.displayLarge,
                        color = FloodlightWhite
                    )
                    Text(
                        text = "Pick your IPL team, bid for all players with ₹90 Cr, or skip straight to the tournament.",
                        style = MaterialTheme.typography.bodySmall,
                        color = FloodlightWhite.copy(alpha = 0.85f)
                    )
                }
            }
        }

        // Step 1: Franchise Picker Grid (2 columns of 5 rows)
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(
                    title = "1. Choose Your IPL Team",
                    subtitle = "Selected: ${selectedTeam?.name ?: ""}"
                )
                teams.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { team ->
                            val isSelected = team.id == selectedTeamId
                            Surface(
                                color = if (isSelected) CardSurfaceHigh else CardSurface,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) TrophyGold else CardBorder
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedTeamId = team.id }
                                    .testTag("setup_team_${team.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    FranchiseBadge(team = team, size = 38.dp, showBorder = isSelected)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = team.shortName,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (isSelected) TrophyGold else FloodlightWhite,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = team.city,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (isSelected) {
                                        Icon(
                                            Icons.Default.CheckCircle,
                                            contentDescription = "Selected",
                                            tint = TrophyGold,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Step 2: Auction Pool Mode Selector
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(
                    title = "2. Auction & Purse Format",
                    subtitle = "All 10 teams compete under a ₹90.0 Cr cap"
                )
                AuctionModeCard(
                    title = "All Players Mega Auction (₹90 Cr)",
                    subtitle = "All $totalPlayersCount players on the block. Every team starts with ₹90.0 Cr and 0 players — bid to build your dream XI!",
                    badge = "RECOMMENDED",
                    selected = allPlayersMode,
                    onClick = { allPlayersMode = true },
                    modifier = Modifier.testTag("mode_all_players_auction")
                )
                AuctionModeCard(
                    title = "Classic Retained + 30 Star Auction",
                    subtitle = "Each franchise keeps its 10 core players and bids from its remaining purse for 30 marquee stars.",
                    badge = "FAST",
                    selected = !allPlayersMode,
                    onClick = { allPlayersMode = false },
                    modifier = Modifier.testTag("mode_classic_retained")
                )
            }
        }

        // Step 3: Action Buttons (Bid / Skip / 3D Nets)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onStartMegaAuction(selectedTeamId, allPlayersMode) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TrophyGold,
                        contentColor = StadiumMidnight
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("setup_start_auction_button")
                ) {
                    Icon(Icons.Default.Gavel, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (allPlayersMode) "Bid All Players (${selectedTeam?.shortName} • ₹90 Cr)"
                        else "Enter Star Auction (${selectedTeam?.shortName})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                OutlinedButton(
                    onClick = { onSkipToTournament(selectedTeamId, allPlayersMode) },
                    border = BorderStroke(1.5.dp, TurfEmerald.copy(alpha = 0.8f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TurfEmerald),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("setup_skip_auction_button")
                ) {
                    Icon(Icons.Default.FastForward, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Skip Auction & Play Tournament",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
private fun AuctionModeCard(
    title: String,
    subtitle: String,
    badge: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (selected) CardSurfaceHigh else CardSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) TrophyGold else CardBorder),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = if (selected) TrophyGold else CardBorder,
                modifier = Modifier.padding(top = 2.dp).size(22.dp)
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (selected) TrophyGold else FloodlightWhite,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        color = if (selected) TrophyGold.copy(alpha = 0.2f) else StadiumMidnight.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) TrophyGold else FloodlightCyan,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
