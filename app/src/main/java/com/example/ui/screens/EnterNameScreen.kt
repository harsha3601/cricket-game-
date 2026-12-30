package com.example.ui.screens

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.BoundaryCrimson
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceHigh
import com.example.ui.theme.FloodlightCyan
import com.example.ui.theme.FloodlightWhite
import com.example.ui.theme.StadiumMidnight
import com.example.ui.theme.TrophyGold
import com.example.ui.theme.TurfEmerald

private val NameAvatarGradients = listOf(
    listOf(Color(0xFFF5C542), Color(0xFFEA580C)),
    listOf(Color(0xFF38BDF8), Color(0xFF1D4ED8)),
    listOf(Color(0xFF22C55E), Color(0xFF0F766E)),
    listOf(Color(0xFFEC4899), Color(0xFF7E22CE)),
    listOf(Color(0xFFEF4444), Color(0xFF991B1B))
)

@Composable
fun EnterNameScreen(
    errorMessage: String?,
    onEnterGame: (name: String, avatarIndex: Int) -> Boolean,
    onClearError: () -> Unit,
    modifier: Modifier = Modifier
) {
    var playerName by remember { mutableStateOf("") }
    var selectedAvatarIdx by remember { mutableIntStateOf(0) }
    val initial = playerName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "C"
    val previewColors = NameAvatarGradients[selectedAvatarIdx % NameAvatarGradients.size]

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(StadiumMidnight)
            .imePadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Hero Trophy Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_user_logo),
                contentDescription = stringResource(R.string.cd_trophy_banner),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                StadiumMidnight.copy(alpha = 0.18f),
                                StadiumMidnight.copy(alpha = 0.62f),
                                StadiumMidnight
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Surface(
                    color = TrophyGold.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, TrophyGold.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = stringResource(R.string.brand_subtitle),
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
                    text = "Build your team, play matches, earn XP & level up to Hall of Famer.",
                    style = MaterialTheme.typography.bodySmall,
                    color = FloodlightWhite.copy(alpha = 0.85f)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                color = CardSurface,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, TrophyGold.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(previewColors))
                                .border(2.dp, TrophyGold, CircleShape)
                        ) {
                            Text(
                                text = initial,
                                style = MaterialTheme.typography.headlineLarge,
                                color = StadiumMidnight
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ENTER YOUR NAME",
                                style = MaterialTheme.typography.headlineMedium,
                                color = TrophyGold
                            )
                            Text(
                                text = "No login needed — jump straight into IPL 2027!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    OutlinedTextField(
                        value = playerName,
                        onValueChange = {
                            if (it.length <= 20) {
                                playerName = it
                                onClearError()
                            }
                        },
                        label = { Text("Player Name") },
                        placeholder = { Text("e.g. Virat, Rohit, Captain") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = TrophyGold) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { onEnterGame(playerName, selectedAvatarIdx) }
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = TrophyGold,
                            unfocusedBorderColor = CardBorder,
                            focusedLabelColor = TrophyGold,
                            unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            focusedTextColor = FloodlightWhite,
                            unfocusedTextColor = FloodlightWhite
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("enter_name_input")
                    )

                    if (!errorMessage.isNullOrBlank()) {
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = BoundaryCrimson
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Pick Your Badge Color",
                            style = MaterialTheme.typography.labelMedium,
                            color = FloodlightCyan
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            NameAvatarGradients.forEachIndexed { idx, colors ->
                                val selected = selectedAvatarIdx == idx
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .clickable { selectedAvatarIdx = idx }
                                        .padding(6.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(colors))
                                        .border(
                                            width = if (selected) 2.5.dp else 1.dp,
                                            color = if (selected) FloodlightWhite else CardBorder,
                                            shape = CircleShape
                                        )
                                        .testTag("name_avatar_$idx")
                                )
                            }
                        }
                    }

                    Button(
                        onClick = { onEnterGame(playerName, selectedAvatarIdx) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TrophyGold,
                            contentColor = StadiumMidnight
                        ),
                        contentPadding = PaddingValues(vertical = 14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("enter_game_button")
                    ) {
                        Text(
                            text = "ENTER GAME",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                    }
                }
            }

            // Starter Level & Reward Preview Card
            Surface(
                color = CardSurfaceHigh,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, TurfEmerald.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = TrophyGold.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, TrophyGold.copy(alpha = 0.6f))
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(46.dp)
                        ) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = TrophyGold, modifier = Modifier.size(26.dp))
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "START AT LEVEL 1 • ROOKIE",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TrophyGold
                        )
                        Text(
                            text = "Score runs, win matches, sign players & lift trophies to earn XP, Level Up bonuses & coins.",
                            style = MaterialTheme.typography.bodySmall,
                            color = FloodlightWhite.copy(alpha = 0.8f)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = TurfEmerald, modifier = Modifier.size(22.dp))
                        Text(
                            text = "+10",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = TurfEmerald
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}
