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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.MatchFixture
import com.example.data.MatchStage
import com.example.data.SimulationEngine
import com.example.data.TournamentState
import com.example.ui.components.FranchiseBadge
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
fun TableScreen(
    state: TournamentState,
    onPlayMatch: (String) -> Unit,
    onSimulateMatch: (String) -> Unit,
    onSimulateNextRound: () -> Unit,
    onSimulateToPlayoffs: () -> Unit,
    onSimulateTournament: () -> Unit,
    onReplaySameTeam: () -> Unit,
    onPickAnyTeam: () -> Unit,
    modifier: Modifier = Modifier
) {
    val standings = remember(state.fixtures, state.teams) { SimulationEngine.computeStandings(state) }
    var selectedTab by remember { mutableIntStateOf(0) } // 0=Points Table, 1=Fixtures, 2=Playoffs & Final

    val leagueDone = state.fixtures.filter { it.stage == MatchStage.LEAGUE }.all { it.isCompleted }
    val playoffFixtures = state.fixtures.filter { it.stage != MatchStage.LEAGUE }
    val champion = state.championTeamId?.let { state.teamById(it) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(StadiumMidnight)
            .statusBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "IPL ${state.seasonYear} Standings",
                subtitle = if (leagueDone) "League Complete • Playoffs Live" else "Top 4 qualify for Qualifier 1 & Eliminator"
            )
        }

        // Sim Controls Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onSimulateNextRound,
                    border = BorderStroke(1.dp, FloodlightCyan.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = FloodlightCyan),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("sim_round_button")
                ) {
                    Text("Sim Round", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                }
                OutlinedButton(
                    onClick = onSimulateToPlayoffs,
                    enabled = !leagueDone,
                    border = BorderStroke(1.dp, TrophyGold.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TrophyGold),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("sim_playoffs_button")
                ) {
                    Text("To Playoffs", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                }
                Button(
                    onClick = onSimulateTournament,
                    enabled = state.championTeamId == null,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TrophyGold,
                        contentColor = StadiumMidnight
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("sim_all_button")
                ) {
                    Text("Sim Season", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                }
            }
        }

        // Sub-tabs
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Points Table", "Fixtures", "Playoffs & Final").forEachIndexed { idx, label ->
                    FilterChip(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = TrophyGold.copy(alpha = 0.22f),
                            selectedLabelColor = TrophyGold
                        ),
                        modifier = Modifier.testTag("table_tab_$idx")
                    )
                }
            }
        }

        when (selectedTab) {
            0 -> {
                // Header row
                item {
                    Surface(
                        color = CardSurface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, CardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(CardSurfaceHigh)
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("#", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(24.dp))
                                Text("TEAM", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                                Text("P", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.width(26.dp))
                                Text("W", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.width(26.dp))
                                Text("L", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.width(26.dp))
                                Text("PTS", style = MaterialTheme.typography.labelSmall, color = TrophyGold, textAlign = TextAlign.Center, modifier = Modifier.width(34.dp))
                                Text("NRR", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.End, modifier = Modifier.width(52.dp))
                            }
                            standings.forEachIndexed { idx, row ->
                                val team = state.teamById(row.teamId)
                                val isUser = row.teamId == state.userTeamId
                                val isTop4 = idx < 4
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            when {
                                                isUser -> TrophyGold.copy(alpha = 0.12f)
                                                else -> CardSurface
                                            }
                                        )
                                        .padding(horizontal = 10.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${idx + 1}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isTop4) TurfEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.width(24.dp)
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        FranchiseBadge(team = team, size = 26.dp, showBorder = isTop4)
                                        Column {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = team?.shortName ?: row.teamId,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = if (isUser) TrophyGold else FloodlightWhite
                                                )
                                                if (isTop4 && leagueDone) {
                                                    Text("Q", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = TurfEmerald)
                                                }
                                            }
                                            if (row.form.isNotEmpty()) {
                                                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                                    row.form.forEach { res ->
                                                        Box(
                                                            modifier = Modifier
                                                                .size(7.dp)
                                                                .clip(CircleShape)
                                                                .background(
                                                                    when (res) {
                                                                        "W" -> TurfEmerald
                                                                        "L" -> BoundaryCrimson
                                                                        else -> TrophyGold
                                                                    }
                                                                )
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    Text("${row.played}", style = MaterialTheme.typography.labelMedium, color = FloodlightWhite, textAlign = TextAlign.Center, modifier = Modifier.width(26.dp))
                                    Text("${row.won}", style = MaterialTheme.typography.labelMedium, color = TurfEmerald, textAlign = TextAlign.Center, modifier = Modifier.width(26.dp))
                                    Text("${row.lost}", style = MaterialTheme.typography.labelMedium, color = BoundaryCrimson, textAlign = TextAlign.Center, modifier = Modifier.width(26.dp))
                                    Text("${row.points}", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold), color = TrophyGold, textAlign = TextAlign.Center, modifier = Modifier.width(34.dp))
                                    Text(
                                        text = SimulationEngine.formatNrr(row.nrr),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (row.nrr >= 0) FloodlightCyan else BoundaryCrimson,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.width(52.dp)
                                    )
                                }
                                if (idx == 3) {
                                    HorizontalDivider(thickness = 1.5.dp, color = TurfEmerald.copy(alpha = 0.65f))
                                } else if (idx < standings.lastIndex) {
                                    HorizontalDivider(thickness = 0.5.dp, color = CardBorder.copy(alpha = 0.55f))
                                }
                            }
                        }
                    }
                }
                item {
                    Text(
                        text = "Green cutoff line marks the Top 4 Playoff Qualification Zone.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            1 -> {
                val sorted = state.fixtures.sortedWith(
                    compareBy<MatchFixture> { it.isCompleted }.thenBy { it.matchNumber }
                )
                items(sorted, key = { it.id }) { fix ->
                    FixtureCard(
                        state = state,
                        fixture = fix,
                        onPlay = { onPlayMatch(fix.id) },
                        onSim = { onSimulateMatch(fix.id) }
                    )
                }
            }

            else -> {
                // Playoffs & Final Trophy Banner
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(172.dp)
                            .clip(RoundedCornerShape(18.dp))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_user_logo),
                            contentDescription = "IPL Championship Trophy logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            StadiumMidnight.copy(alpha = 0.15f),
                                            StadiumMidnight.copy(alpha = 0.85f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                        ) {
                            Text(
                                text = if (champion != null) "IPL 2027 CHAMPIONS" else "ROAD TO THE FINAL",
                                style = MaterialTheme.typography.labelSmall,
                                color = TrophyGold
                            )
                            Text(
                                text = champion?.name ?: "Playoff Bracket",
                                style = MaterialTheme.typography.displayMedium,
                                color = FloodlightWhite
                            )
                        }
                    }
                }

                if (champion != null) {
                    item {
                        Surface(
                            color = CardSurface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, TrophyGold.copy(alpha = 0.7f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Play next IPL 2027 season with the same franchise or pick any other team (₹90 Cr purse).",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = onReplaySameTeam,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = TrophyGold,
                                            contentColor = StadiumMidnight
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("table_replay_same_team")
                                    ) {
                                        Text("Replay ${state.teamById(state.userTeamId)?.shortName ?: ""}")
                                    }
                                    OutlinedButton(
                                        onClick = onPickAnyTeam,
                                        border = BorderStroke(1.dp, FloodlightCyan.copy(alpha = 0.8f)),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = FloodlightCyan),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("table_pick_any_team")
                                    ) {
                                        Text("Pick Any Team")
                                    }
                                }
                            }
                        }
                    }
                }

                if (playoffFixtures.isEmpty()) {
                    item {
                        Surface(
                            color = CardSurface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, CardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = TrophyGold, modifier = Modifier.size(36.dp))
                                Text(
                                    text = "Playoffs Unlock After League Stage",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = FloodlightWhite
                                )
                                Text(
                                    text = "Top 4 franchises advance to Qualifier 1 (1v2), Eliminator (3v4), Qualifier 2, and the Grand Final.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                Button(
                                    onClick = onSimulateToPlayoffs,
                                    colors = ButtonDefaults.buttonColors(containerColor = TrophyGold, contentColor = StadiumMidnight),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text("Simulate to Playoffs")
                                }
                            }
                        }
                    }
                } else {
                    itemsIndexed(playoffFixtures, key = { _, f -> f.id }) { _, fix ->
                        FixtureCard(
                            state = state,
                            fixture = fix,
                            onPlay = { onPlayMatch(fix.id) },
                            onSim = { onSimulateMatch(fix.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FixtureCard(
    state: TournamentState,
    fixture: MatchFixture,
    onPlay: () -> Unit,
    onSim: () -> Unit
) {
    val home = state.teamById(fixture.homeTeamId)
    val away = state.teamById(fixture.awayTeamId)
    val isUserMatch = fixture.homeTeamId == state.userTeamId || fixture.awayTeamId == state.userTeamId
    val isFinal = fixture.stage == MatchStage.FINAL

    Surface(
        color = if (isFinal) CardSurfaceHigh else CardSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (isFinal || isUserMatch) 1.5.dp else 1.dp,
            color = when {
                isFinal -> TrophyGold
                isUserMatch -> FloodlightCyan.copy(alpha = 0.65f)
                else -> CardBorder
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${fixture.stage.label.uppercase()} #${fixture.matchNumber}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isFinal) TrophyGold else FloodlightCyan
                )
                Text(
                    text = fixture.venue,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                    FranchiseBadge(team = home, size = 34.dp)
                    Column {
                        Text(home?.shortName ?: "", style = MaterialTheme.typography.titleSmall, color = FloodlightWhite)
                        if (fixture.isCompleted) {
                            Text(
                                text = "${fixture.homeRuns}/${fixture.homeWickets} (${SimulationEngine.formatOvers(fixture.homeBalls)})",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (fixture.winnerId == fixture.homeTeamId) TurfEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Text("VS", style = MaterialTheme.typography.labelMedium, color = TrophyGold)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(away?.shortName ?: "", style = MaterialTheme.typography.titleSmall, color = FloodlightWhite)
                        if (fixture.isCompleted) {
                            Text(
                                text = "${fixture.awayRuns}/${fixture.awayWickets} (${SimulationEngine.formatOvers(fixture.awayBalls)})",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (fixture.winnerId == fixture.awayTeamId) TurfEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    FranchiseBadge(team = away, size = 34.dp)
                }
            }

            if (fixture.isCompleted) {
                Text(
                    text = "${fixture.resultSummary} • PoM: ${fixture.playerOfMatch}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TurfEmerald
                )
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (isUserMatch) {
                        Button(
                            onClick = onPlay,
                            colors = ButtonDefaults.buttonColors(containerColor = TrophyGold, contentColor = StadiumMidnight),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Play Match")
                        }
                    }
                    OutlinedButton(
                        onClick = onSim,
                        border = BorderStroke(1.dp, CardBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Default.FastForward, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Simulate")
                    }
                }
            }
        }
    }
}
