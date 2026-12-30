package com.example.data

import com.squareup.moshi.JsonClass
import java.security.SecureRandom

@JsonClass(generateAdapter = true)
data class AuctionHistoryItem(
    val id: String,
    val playerName: String,
    val role: PlayerRole,
    val action: String, // "BOUGHT" or "SOLD"
    val priceCr: Double,
    val teamShortName: String,
    val timestampMs: Long
)

@JsonClass(generateAdapter = true)
data class UserAccount(
    val playerId: String,
    val username: String,
    val email: String = "",
    val passwordHash: String = "",
    val passwordSalt: String = "",
    val avatarIndex: Int = 0,
    val avatarUri: String? = null,
    val coins: Int = 10,
    val totalCoinsEarned: Int = 10,
    val xp: Int = 0,
    val level: Int = 1,
    val matchesPlayed: Int = 0,
    val matchesWon: Int = 0,
    val matchesLost: Int = 0,
    val tournamentsWon: Int = 0,
    val auctionHistory: List<AuctionHistoryItem> = emptyList(),
    val soundEnabled: Boolean = true,
    val commentaryEnabled: Boolean = true,
    val stadiumMusicEnabled: Boolean = false,
    val volume: Float = 0.8f,
    val graphicsQuality: String = "HIGH"
)

@JsonClass(generateAdapter = true)
data class AccountsStore(
    val activePlayerId: String? = null,
    val accounts: List<UserAccount> = emptyList()
)

data class XpGainResult(
    val newLevel: Int,
    val newXp: Int,
    val levelsGained: Int,
    val bonusCoins: Int
)

object LevelSystem {
    fun xpRequiredForLevel(level: Int): Int {
        val lv = level.coerceAtLeast(1)
        return 100 + (lv - 1) * 75
    }

    fun rankTitle(level: Int): String = when {
        level >= 20 -> "Hall of Famer"
        level >= 15 -> "All-Time Icon"
        level >= 10 -> "Captain"
        level >= 7 -> "IPL Pro"
        level >= 5 -> "State Star"
        level >= 3 -> "Club Batter"
        else -> "Rookie"
    }

    fun bonusCoinsForLevel(newLevel: Int): Int = 5 + newLevel.coerceAtMost(10)

    fun progressFraction(level: Int, xp: Int): Float {
        val req = xpRequiredForLevel(level).coerceAtLeast(1)
        return (xp.toFloat() / req.toFloat()).coerceIn(0f, 1f)
    }

    fun applyXp(currentLevel: Int, currentXp: Int, gainedXp: Int): XpGainResult {
        if (gainedXp <= 0) return XpGainResult(currentLevel.coerceAtLeast(1), currentXp.coerceAtLeast(0), 0, 0)
        var level = currentLevel.coerceAtLeast(1)
        var xp = currentXp.coerceAtLeast(0) + gainedXp
        var gained = 0
        var bonusCoins = 0
        while (xp >= xpRequiredForLevel(level)) {
            xp -= xpRequiredForLevel(level)
            level += 1
            gained += 1
            bonusCoins += bonusCoinsForLevel(level)
        }
        return XpGainResult(level, xp, gained, bonusCoins)
    }
}

object PlayerIdGenerator {
    fun generatePlayerId(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val rng = SecureRandom()
        val code = (1..5).map { chars[rng.nextInt(chars.length)] }.joinToString("")
        return "CC27-$code"
    }
}
