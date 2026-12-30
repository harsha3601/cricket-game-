package com.example.ui.screens

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LevelSystem
import com.example.data.UserAccount
import com.example.ui.components.RolePill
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
import java.io.File

private val AvatarGradients = listOf(
    listOf(Color(0xFFF5C542), Color(0xFFEA580C)),
    listOf(Color(0xFF38BDF8), Color(0xFF1D4ED8)),
    listOf(Color(0xFF22C55E), Color(0xFF0F766E)),
    listOf(Color(0xFFEC4899), Color(0xFF7E22CE)),
    listOf(Color(0xFFEF4444), Color(0xFF991B1B))
)

@Composable
fun ProfileAvatar(
    account: UserAccount?,
    size: Dp = 64.dp,
    modifier: Modifier = Modifier
) {
    val bmp = remember(account?.avatarUri) {
        account?.avatarUri?.let { path ->
            try {
                val f = File(path)
                if (f.exists()) BitmapFactory.decodeFile(f.absolutePath)?.asImageBitmap() else null
            } catch (_: Exception) { null }
        }
    }
    val colors = AvatarGradients[(account?.avatarIndex ?: 0) % AvatarGradients.size]
    val initial = account?.username?.firstOrNull()?.uppercaseChar()?.toString() ?: "P"

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.linearGradient(colors))
            .border(2.dp, TrophyGold, CircleShape)
    ) {
        if (bmp != null) {
            Image(
                bitmap = bmp,
                contentDescription = "Profile photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = initial,
                style = MaterialTheme.typography.headlineLarge,
                color = StadiumMidnight
            )
        }
    }
}

@Composable
fun ProfileScreen(
    account: UserAccount,
    onPickAvatarIndex: (Int) -> Unit,
    onPickPhotoUri: (Uri) -> Unit,
    onUpdateAudio: (Boolean?, Boolean?, Boolean?, Float?) -> Unit,
    onTestCommentary: () -> Unit,
    onUpdateName: (String) -> Boolean,
    onBack: () -> Unit,
    onUpdateGraphics: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showRenameDialog by remember { mutableStateOf(false) }
    var draftName by remember(account.username) { mutableStateOf(account.username) }
    val xpReq = LevelSystem.xpRequiredForLevel(account.level)
    val xpFraction = LevelSystem.progressFraction(account.level, account.xp)
    val rankTitle = LevelSystem.rankTitle(account.level)

    // Zero-permission Android Photo Picker (Play Policy compliant)
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onPickPhotoUri(uri)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(StadiumMidnight)
            .statusBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Bar
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("profile_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = FloodlightWhite)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("MY PROFILE & LEVEL", style = MaterialTheme.typography.headlineMedium, color = FloodlightWhite)
                    Text("ID: ${account.playerId} • LV ${account.level} $rankTitle", style = MaterialTheme.typography.labelSmall, color = TurfEmerald)
                }
            }
        }

        // Identity Card + Avatar Picker
        item {
            Surface(
                color = CardSurface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, TrophyGold.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        ProfileAvatar(account = account, size = 72.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = account.username,
                                style = MaterialTheme.typography.displayMedium,
                                color = FloodlightWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Level ${account.level} • $rankTitle",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = TurfEmerald
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    color = TrophyGold.copy(alpha = 0.18f),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, TrophyGold.copy(alpha = 0.6f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = TrophyGold, modifier = Modifier.size(16.dp))
                                        Text("${account.coins} Coins", style = MaterialTheme.typography.labelMedium, color = TrophyGold)
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AvatarGradients.forEachIndexed { idx, colors ->
                            val selected = account.avatarUri == null && account.avatarIndex == idx
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(colors))
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) FloodlightWhite else CardBorder,
                                        shape = CircleShape
                                    )
                                    .clickable { onPickAvatarIndex(idx) }
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        OutlinedButton(
                            onClick = {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            border = BorderStroke(1.dp, FloodlightCyan.copy(alpha = 0.7f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = FloodlightCyan),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Photo", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // Level Up Progress Card
        item {
            Surface(
                color = CardSurfaceHigh,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, TurfEmerald.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = TrophyGold.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.5.dp, TrophyGold)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(52.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.Star, contentDescription = null, tint = TrophyGold, modifier = Modifier.size(18.dp))
                                    Text("LV ${account.level}", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = TrophyGold)
                                }
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(rankTitle.uppercase(), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = FloodlightWhite)
                            Text(
                                text = "${account.xp} / $xpReq XP to Level ${account.level + 1}",
                                style = MaterialTheme.typography.bodySmall,
                                color = FloodlightCyan
                            )
                            Text(
                                text = "Next level reward: +${LevelSystem.bonusCoinsForLevel(account.level + 1)} Coins",
                                style = MaterialTheme.typography.labelSmall,
                                color = TrophyGold
                            )
                        }
                    }
                    LinearProgressIndicator(
                        progress = { xpFraction },
                        color = TrophyGold,
                        trackColor = FloodlightWhite.copy(alpha = 0.14f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(6.dp))
                    )
                    Text(
                        text = "Earn XP: SIX +12 • FOUR +8 • Auction Sign +25 • Match Win +80 • Trophy +250",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Stats Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatBadgeCard("Coin Balance", "${account.coins}", TrophyGold, Modifier.weight(1f))
                    StatBadgeCard("Total Earned", "${account.totalCoinsEarned}", FloodlightCyan, Modifier.weight(1f))
                    StatBadgeCard("Trophies Won", "${account.tournamentsWon}", TurfEmerald, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatBadgeCard("Matches", "${account.matchesPlayed}", FloodlightWhite, Modifier.weight(1f))
                    StatBadgeCard("Won", "${account.matchesWon}", TurfEmerald, Modifier.weight(1f))
                    StatBadgeCard("Lost", "${account.matchesLost}", BoundaryCrimson, Modifier.weight(1f))
                }
            }
        }

        // Sound & Live Commentary Settings
        item {
            SectionHeader(title = "Sound & Commentary", subtitle = "SFX, stadium ambience & voice commentary")
            Spacer(Modifier.height(8.dp))
            Surface(
                color = CardSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SettingToggleRow(
                        title = "Sound Effects",
                        subtitle = "Bat hit, crowd cheers, six/four & wicket SFX",
                        icon = if (account.soundEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                        checked = account.soundEnabled,
                        onCheckedChange = { onUpdateAudio(it, null, null, null) }
                    )
                    SettingToggleRow(
                        title = "Live Commentary Voice",
                        subtitle = "Spoken match & tournament commentary",
                        icon = Icons.Default.RecordVoiceOver,
                        checked = account.commentaryEnabled,
                        onCheckedChange = { onUpdateAudio(null, it, null, null) }
                    )
                    SettingToggleRow(
                        title = "Stadium Ambience Music",
                        subtitle = "Soft floodlit crowd hum loop",
                        icon = Icons.Default.MusicNote,
                        checked = account.stadiumMusicEnabled,
                        onCheckedChange = { onUpdateAudio(null, null, it, null) }
                    )
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Master Volume", style = MaterialTheme.typography.titleSmall, color = FloodlightWhite)
                            Text("${(account.volume * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = TrophyGold)
                        }
                        Slider(
                            value = account.volume,
                            onValueChange = { onUpdateAudio(null, null, null, it) },
                            colors = SliderDefaults.colors(
                                thumbColor = TrophyGold,
                                activeTrackColor = TrophyGold
                            )
                        )
                    }
                    OutlinedButton(
                        onClick = onTestCommentary,
                        border = BorderStroke(1.dp, FloodlightCyan.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = FloodlightCyan),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("test_commentary_button")
                    ) {
                        Icon(Icons.Default.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Test Commentary & Crowd Sound")
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("Graphics Quality", style = MaterialTheme.typography.titleSmall, color = FloodlightWhite)
                    Text("Lower quality boosts smoothness on older Android phones", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("LOW" to "Low", "MEDIUM" to "Medium", "HIGH" to "High").forEach { (key, label) ->
                            val selected = account.graphicsQuality == key
                            Surface(
                                color = if (selected) TrophyGold.copy(alpha = 0.24f) else CardSurfaceHigh,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (selected) TrophyGold else CardBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clickable { onUpdateGraphics(key) }
                                    .testTag("graphics_${key.lowercase()}")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) TrophyGold else FloodlightWhite
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Auction History
        item {
            SectionHeader(
                title = "Auction History",
                subtitle = "${account.auctionHistory.size} buy/sell transactions"
            )
        }
        if (account.auctionHistory.isEmpty()) {
            item {
                Text(
                    text = "Players you buy or sell in the Auction or Squad market will appear here.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(account.auctionHistory.take(25), key = { it.id }) { item ->
                val isBought = item.action == "BOUGHT"
                Surface(
                    color = CardSurface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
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
                            RolePill(item.role)
                            Column {
                                Text(item.playerName, style = MaterialTheme.typography.titleSmall, color = FloodlightWhite)
                                Text(
                                    text = "${item.teamShortName} • ₹${String.format(java.util.Locale.US, "%.1f", item.priceCr)} Cr",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = item.action,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isBought) TurfEmerald else TrophyGold
                        )
                    }
                }
            }
        }

        // Change Player Name
        item {
            Spacer(Modifier.height(4.dp))
            OutlinedButton(
                onClick = {
                    draftName = account.username
                    showRenameDialog = true
                },
                border = BorderStroke(1.dp, TrophyGold.copy(alpha = 0.7f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TrophyGold),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("change_name_button")
            ) {
                Icon(Icons.Default.Edit, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Change Player Name", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            }
        }
    }

    if (showRenameDialog) {
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            containerColor = CardSurface,
            title = { Text("Change Player Name", color = TrophyGold) },
            text = {
                OutlinedTextField(
                    value = draftName,
                    onValueChange = { if (it.length <= 20) draftName = it },
                    label = { Text("Player Name") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TrophyGold,
                        unfocusedBorderColor = CardBorder,
                        focusedLabelColor = TrophyGold,
                        focusedTextColor = FloodlightWhite,
                        unfocusedTextColor = FloodlightWhite
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rename_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (onUpdateName(draftName)) showRenameDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TrophyGold, contentColor = StadiumMidnight),
                    modifier = Modifier.testTag("rename_save_button")
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) {
                    Text("Cancel", color = FloodlightWhite.copy(alpha = 0.75f))
                }
            }
        )
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, contentDescription = null, tint = if (checked) TrophyGold else MaterialTheme.colorScheme.onSurfaceVariant)
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = FloodlightWhite)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = StadiumMidnight,
                checkedTrackColor = TrophyGold
            )
        )
    }
}
