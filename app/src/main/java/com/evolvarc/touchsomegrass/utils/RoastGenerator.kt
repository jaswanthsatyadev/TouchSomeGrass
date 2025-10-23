package com.evolvarc.touchsomegrass.utils

import com.evolvarc.touchsomegrass.utils.Constants.RoastIntensity

/**
 * Generate roast messages based on usage and intensity
 */
object RoastGenerator {
    
    /**
     * Get limit warning message
     */
    fun getLimitWarningMessage(intensity: String): String {
        return when (intensity) {
            RoastIntensity.MILD -> "You've reached your limit. Maybe take a break? 😊"
            RoastIntensity.MEDIUM -> "Hey, touch some grass and upload an image! 🌱"
            RoastIntensity.SAVAGE -> "LIMIT REACHED. Go outside NOW. 💀"
            else -> "You've reached your limit."
        }
    }
    
    /**
     * Get barrage messages (progressive)
     */
    fun getBarrageMessage(attemptNumber: Int, intensity: String): String {
        return when (intensity) {
            RoastIntensity.MILD -> getMildBarrageMessages()[attemptNumber.coerceIn(0, getMildBarrageMessages().size - 1)]
            RoastIntensity.MEDIUM -> getMediumBarrageMessages()[attemptNumber.coerceIn(0, getMediumBarrageMessages().size - 1)]
            RoastIntensity.SAVAGE -> getSavageBarrageMessages()[attemptNumber.coerceIn(0, getSavageBarrageMessages().size - 1)]
            else -> "Please go outside."
        }
    }
    
    private fun getMildBarrageMessages() = listOf(
        "Still scrolling? Seriously? 🤔",
        "The outdoors are nice this time of year 🌤️",
        "This is getting excessive... 😅",
        "Please consider touching grass 🌱",
        "We're worried about you 💚"
    )
    
    private fun getMediumBarrageMessages() = listOf(
        "Still scrolling? Seriously?",
        "Your ancestors are watching 👀",
        "This is an intervention 💀",
        "Touch grass bro. 🌱",
        "Are you even real anymore? 👻"
    )
    
    private fun getSavageBarrageMessages() = listOf(
        "STILL HERE? Pathetic.",
        "Your ancestors are ASHAMED 👀",
        "This is BEYOND an intervention 💀",
        "You have officially lost the plot.",
        "Grass exists. Touch it. NOW."
    )
    
    /**
     * Get random meme notification during usage
     */
    fun getMemeNotification(intensity: String): String {
        val messages = when (intensity) {
            RoastIntensity.MILD -> listOf(
                "Remember sunlight? ☀️",
                "The sun is out today 🌤️",
                "Birds are chirping outside 🐦",
                "Fresh air is nice 🌬️"
            )
            RoastIntensity.MEDIUM -> listOf(
                "Remember sunlight?",
                "POV: You've been scrolling for 20 minutes",
                "The algorithm has you now 👀",
                "Touch grass challenge (impossible)",
                "When was the last time you saw a real bird?"
            )
            RoastIntensity.SAVAGE -> listOf(
                "POV: Another 20 minutes wasted",
                "The screen goblin claims another victim",
                "Your phone is judging you",
                "Real life called. You declined.",
                "Touch grass speedrun (world record: never)"
            )
            else -> listOf("Take a break!")
        }
        return messages.random()
    }
    
    /**
     * Get reality check message
     */
    fun getRealityCheckMessage(): List<String> {
        return listOf(
            "When was the last time you saw a real bird? 🐦",
            "The sun is out btw ☀️",
            "Real grass > digital grass 🌱",
            "Your neck misses looking up 🦒",
            "Clouds are free to watch ☁️",
            "Trees don't have ads 🌳",
            "Your legs remember walking 🚶",
            "Outside has better graphics 🎮"
        )
    }
    
    /**
     * Get widget roast based on screen time
     */
    fun getWidgetRoast(screenTimeMillis: Long, intensity: String, hourOfDay: Int): String {
        val hours = screenTimeMillis.toDouble() / Constants.Time.HOUR_IN_MILLIS
        
        return when {
            hours < 0.5 -> when (hourOfDay) {
                in 6..11 -> "Good morning! Not bad so far. ☀️"
                in 12..17 -> "Impressive restraint today 👏"
                else -> "You're doing great! 🌟"
            }
            hours < 1.0 -> "Under an hour. Decent. 😐"
            hours < 2.0 -> if (intensity == RoastIntensity.SAVAGE) {
                "2 hours. Weak. 💀"
            } else {
                "2 hours already... 📱"
            }
            hours < 3.0 -> if (intensity == RoastIntensity.SAVAGE) {
                "3 HOURS. Go outside."
            } else {
                "3 hours? Touch grass bro."
            }
            hours < 6.0 -> if (intensity == RoastIntensity.SAVAGE) {
                "${hours.toInt()} HOURS. Your phone is filing for divorce."
            } else {
                "${hours.toInt()} hours. This is concerning 😬"
            }
            else -> "6+ HOURS. Certified Screen Goblin 👹"
        }
    }
    
    /**
     * Get grass touch success message
     */
    fun getGrassTouchSuccessMessage(intensity: String): String {
        return when (intensity) {
            RoastIntensity.MILD -> "Great job! Keep it up! 🌱"
            RoastIntensity.MEDIUM -> "Grass touched! Your ancestors are proud. 🌱"
            RoastIntensity.SAVAGE -> "GRASS TOUCHED. About time. +1hr granted."
            else -> "Grass touched successfully!"
        }
    }
    
    /**
     * Get level up message
     */
    fun getLevelUpMessage(newLevel: Int): String {
        val levelName = RankCalculator.getLevelName(newLevel)
        val emoji = RankCalculator.getLevelEmoji(newLevel)
        return "LEVEL UP! You're now a $levelName $emoji"
    }
    
    /**
     * Get demotion message
     */
    fun getDemotionMessage(newLevel: Int): String {
        val levelName = RankCalculator.getLevelName(newLevel)
        return "Streak broken. Demoted to $levelName 💀"
    }
}
