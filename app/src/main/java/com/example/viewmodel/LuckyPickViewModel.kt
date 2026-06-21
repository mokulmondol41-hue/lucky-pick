package com.example.viewmodel

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.ResultHistory
import com.example.data.repository.LuckyPickRepository
import com.example.util.LuckySoundManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random
import kotlin.math.sin
import kotlin.math.cos

class LuckyPickViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: LuckyPickRepository
    val soundManager = LuckySoundManager(application)

    // Room Database Flows
    val resultHistory: StateFlow<List<ResultHistory>>
    val favoriteToolsFlow: StateFlow<List<String>>

    // General app settings
    var isSoundEnabled by mutableStateOf(true)
    var isVibrationEnabled by mutableStateOf(true)

    // Current navigation state
    var currentScreen by mutableStateOf("dashboard")
    var previousScreen by mutableStateOf("dashboard")

    // Tool ID constants
    companion object {
        const val ID_NAME_PICKER = "name_picker"
        const val ID_NUMBER_GEN = "number_generator"
        const val ID_SPIN_WHEEL = "spin_wheel"
        const val ID_COIN_FLIP = "coin_flip"
        const val ID_DICE_ROLLER = "dice_roller"
        const val ID_YES_NO = "yes_no"
        const val ID_GIVEAWAY = "giveaway"
        const val ID_TEAM_GEN = "team_generator"
        const val ID_LUCKY_DRAW = "lucky_draw"
    }

    init {
        val database = AppDatabase.getDatabase(application)
        repository = LuckyPickRepository(database.resultDao)
        resultHistory = repository.allHistory.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
        
        // Transform the list of FavoriteTool into convenience String IDs
        favoriteToolsFlow = MutableStateFlow<List<String>>(emptyList())
        viewModelScope.launch {
            repository.favoriteTools.collect { favorites ->
                (favoriteToolsFlow as MutableStateFlow).value = favorites.map { it.toolId }
            }
        }
    }

    // Settings adjustments
    fun toggleSound() {
        isSoundEnabled = !isSoundEnabled
        soundManager.setSoundEnabled(isSoundEnabled)
        soundManager.playClick()
    }

    fun toggleVibration() {
        isVibrationEnabled = !isVibrationEnabled
        soundManager.playClick()
    }

    // Toggle Favorite
    fun toggleFavorite(toolId: String, currentFavorites: List<String>) {
        viewModelScope.launch {
            soundManager.playClick()
            if (currentFavorites.contains(toolId)) {
                repository.deleteFavorite(toolId)
            } else {
                repository.insertFavorite(toolId)
            }
        }
    }

    // Navigation helper
    fun navigateTo(screenId: String) {
        soundManager.playClick()
        previousScreen = currentScreen
        currentScreen = screenId
    }

    fun navigateBack() {
        soundManager.playClick()
        currentScreen = previousScreen
        previousScreen = "dashboard"
    }

    // Delete a history log
    fun deleteHistoryId(id: Int) {
        viewModelScope.launch {
            soundManager.playClick()
            repository.deleteHistoryItem(id)
        }
    }

    // Clear whole history
    fun clearAllHistory() {
        viewModelScope.launch {
            soundManager.playClick()
            repository.clearHistory()
        }
    }

    // ----------------------------------------------------
    // TOOL STATES & ACTIONS
    // ----------------------------------------------------

    // 1. RANDOM NAME PICKER
    var nameInputText by mutableStateOf("Oliver, Sophia, Jackson, Isabella, Lucas, Mia, Logan, Lily, Ethan")
    var isNameRolling by mutableStateOf(false)
    var nameWinnerStr by mutableStateOf<String?>(null)

    fun startNameSelection() {
        if (isNameRolling) return
        val parsedNames = nameInputText.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        
        if (parsedNames.isEmpty()) return

        viewModelScope.launch {
            isNameRolling = true
            nameWinnerStr = null
            
            // Whirring ticking loop
            var rollDuration = 2200L
            val stepTime = 120L
            val stepsCount = (rollDuration / stepTime).toInt()
            
            for (i in 0 until stepsCount) {
                val tempIdx = Random.nextInt(parsedNames.size)
                nameWinnerStr = parsedNames[tempIdx]
                soundManager.playWheelTick()
                kotlinx.coroutines.delay(stepTime + (i * 10).toLong()) // decelerate naturally
            }

            val finalWinnerIdx = Random.nextInt(parsedNames.size)
            nameWinnerStr = parsedNames[finalWinnerIdx]
            isNameRolling = false
            soundManager.playWinFanfare()
            
            // Persist to history
            repository.insertHistory(
                ResultHistory(
                    toolId = ID_NAME_PICKER,
                    toolName = "Lucky Name Picker",
                    result = nameWinnerStr ?: "",
                    details = "Pool: ${parsedNames.take(8).joinToString(", ")}${if(parsedNames.size > 8) "..." else ""}"
                )
            )
        }
    }

    // 2. RANDOM NUMBER GENERATOR
    var numMinStr by mutableStateOf("1")
    var numMaxStr by mutableStateOf("100")
    var numQtyStr by mutableStateOf("1")
    var numAllowDuplicates by mutableStateOf(false)
    var generatedNumbersResult by mutableStateOf<List<Int>>(emptyList())
    var isNumRolling by mutableStateOf(false)

    fun rollNumbers() {
        if (isNumRolling) return
        val minVal = numMinStr.toIntOrNull() ?: 1
        val maxVal = numMaxStr.toIntOrNull() ?: 100
        val qty = (numQtyStr.toIntOrNull() ?: 1).coerceIn(1, 100)

        if (minVal > maxVal) return

        viewModelScope.launch {
            isNumRolling = true
            
            // Rapid slot-digit cycle sound logic
            repeat(12) { step ->
                val tempNumbers = List(qty) { Random.nextInt(minVal, maxVal + 1) }
                generatedNumbersResult = tempNumbers
                soundManager.playDiceRattle()
                kotlinx.coroutines.delay(80)
            }

            // True final draw with uniqueness consideration
            val rangeSize = maxVal - minVal + 1
            val finalNumbers = if (!numAllowDuplicates && rangeSize >= qty) {
                val pool = (minVal..maxVal).toList().shuffled()
                pool.take(qty)
            } else {
                List(qty) { Random.nextInt(minVal, maxVal + 1) }
            }.sorted()

            generatedNumbersResult = finalNumbers
            isNumRolling = false
            soundManager.playWinFanfare()

            val textResult = finalNumbers.joinToString(", ")
            repository.insertHistory(
                ResultHistory(
                    toolId = ID_NUMBER_GEN,
                    toolName = "Random Number Generator",
                    result = textResult,
                    details = "Range: $minVal to $maxVal (Count: $qty)"
                )
            )
        }
    }

    // 3. LUCKY SPIN WHEEL
    var spinWheelItemsText by mutableStateOf("Prize A, $10 Giftcard, Try Again, Free Ticket, Bonus Spinx2, Star Badge")
    var isWheelSpinning by mutableStateOf(false)
    var wheelWinnerStr by mutableStateOf<String?>(null)
    var wheelRotationAngle by mutableStateOf(0f)

    fun startSpinWheel() {
        if (isWheelSpinning) return
        val segments = spinWheelItemsText.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        
        if (segments.isEmpty()) return

        viewModelScope.launch {
            isWheelSpinning = true
            wheelWinnerStr = null
            
            // Compute spins and ending target angle
            val rotations = 5 + Random.nextInt(4) // 5 to 8 full spins
            val targetSegmentIdx = Random.nextInt(segments.size)
            
            val segmentAngle = 360f / segments.size
            // Angle 0 at top is usually offset. Let's make sure the selected wedge lands under the top arrow peg
            // Segment 0 spans from -segmentAngle/2 to +segmentAngle/2 etc.
            // Let's compute exact target angle
            val targetWedgeCenterAngle = 360f - (targetSegmentIdx * segmentAngle)
            val finalTargetAngle = (rotations * 360f) + targetWedgeCenterAngle

            val durationMs = 3500L
            val startTime = System.currentTimeMillis()
            
            var lastTickAngle = 0f
            
            while (true) {
                val elapsed = System.currentTimeMillis() - startTime
                if (elapsed >= durationMs) break
                
                // Exponential deceleration easing function (Decelerate)
                val progress = elapsed.toFloat() / durationMs
                val easedProgress = 1f - (1f - progress) * (1f - progress) * (1f - progress) // cubic ease out
                
                wheelRotationAngle = easedProgress * finalTargetAngle
                
                // Clicking sound peg ticks during border crossings
                val deltaAngle = wheelRotationAngle - lastTickAngle
                if (deltaAngle >= segmentAngle / 2f) {
                    soundManager.playWheelTick()
                    lastTickAngle = wheelRotationAngle
                }
                
                kotlinx.coroutines.delay(16) // ~60fps step
            }

            wheelRotationAngle = finalTargetAngle % 360f
            wheelWinnerStr = segments[targetSegmentIdx]
            isWheelSpinning = false
            soundManager.playWinFanfare()

            repository.insertHistory(
                ResultHistory(
                    toolId = ID_SPIN_WHEEL,
                    toolName = "Lucky Spin Wheel",
                    result = wheelWinnerStr ?: "",
                    details = "Segments: ${segments.size} selections"
                )
            )
        }
    }

    // 4. COIN FLIP
    var coinFaceResult by mutableStateOf("Heads")
    var isCoinFlipping by mutableStateOf(false)
    var coinRotationAngleX by mutableStateOf(0f)

    fun flipCoin() {
        if (isCoinFlipping) return
        
        viewModelScope.launch {
            isCoinFlipping = true
            soundManager.playWhoosh()
            
            val durationMs = 1800
            val steps = 45
            val sleepTime = durationMs / steps
            
            repeat(steps) { step ->
                val progress = step.toFloat() / steps
                // Slower flips near the apex
                val sinSpeed = sin(progress * Math.PI)
                val angleDelta = 40f + (sinSpeed * 50f).toFloat()
                coinRotationAngleX += angleDelta
                
                if (step % 5 == 0) {
                    soundManager.playCoinClink()
                }
                
                kotlinx.coroutines.delay(sleepTime.toLong())
            }
            
            val isHeads = Random.nextBoolean()
            coinFaceResult = if (isHeads) "Heads" else "Tails"
            
            // Snaps rotation back cleanly
            coinRotationAngleX = if (isHeads) 0f else 180f
            isCoinFlipping = false
            soundManager.playWinFanfare()

            repository.insertHistory(
                ResultHistory(
                    toolId = ID_COIN_FLIP,
                    toolName = "Coin Flip",
                    result = coinFaceResult,
                    details = "A classic 3D metallic coin toss"
                )
            )
        }
    }

    // 5. DICE ROLLER
    var selectDiceCount by mutableStateOf(1)
    var diceRollResults by mutableStateOf(listOf(6))
    var isDiceRolling by mutableStateOf(false)

    fun rollDice() {
        if (isDiceRolling) return
        viewModelScope.launch {
            isDiceRolling = true
            
            repeat(15) { step ->
                diceRollResults = List(selectDiceCount) { Random.nextInt(1, 7) }
                soundManager.playDiceRattle()
                kotlinx.coroutines.delay((65 + (step * 8)).toLong()) // slows down
            }
            
            val finalValues = List(selectDiceCount) { Random.nextInt(1, 7) }
            diceRollResults = finalValues
            isDiceRolling = false
            soundManager.playWinFanfare()

            val textResult = finalValues.joinToString(" + ") + " = ${finalValues.sum()}"
            repository.insertHistory(
                ResultHistory(
                    toolId = ID_DICE_ROLLER,
                    toolName = "3D Dice Roller",
                    result = textResult,
                    details = "Count: $selectDiceCount dice rolled"
                )
            )
        }
    }

    // 6. YES / NO PICKER
    var yesNoAskQuestionText by mutableStateOf("")
    var yesNoDecisionResult by mutableStateOf<String?>(null)
    var isYesNoPicking by mutableStateOf(false)

    fun startYesNoPicker() {
        if (isYesNoPicking) return
        viewModelScope.launch {
            isYesNoPicking = true
            yesNoDecisionResult = null
            
            repeat(10) { step ->
                yesNoDecisionResult = if (step % 2 == 0) "Yes" else "No"
                soundManager.playWheelTick()
                kotlinx.coroutines.delay(100)
            }
            
            yesNoDecisionResult = if (Random.nextBoolean()) "Yes" else "No"
            isYesNoPicking = false
            soundManager.playWinFanfare()

            repository.insertHistory(
                ResultHistory(
                    toolId = ID_YES_NO,
                    toolName = "Yes / No Oracle",
                    result = yesNoDecisionResult ?: "",
                    details = if (yesNoAskQuestionText.isNotEmpty()) "Q: \"$yesNoAskQuestionText\"" else "Quick Choice"
                )
            )
        }
    }

    // 7. GIVEAWAY WINNER PICKER
    var giveawayInputText by mutableStateOf("User1, User2, User3, User4, User5, User6, User7, User8, User9, User10")
    var giveawayWinnerRequiredCount by mutableStateOf("1")
    var giveawayWinnersList by mutableStateOf<List<String>>(emptyList())
    var isGiveawayPicking by mutableStateOf(false)

    fun startGiveawayDrawing() {
        if (isGiveawayPicking) return
        val entrants = giveawayInputText.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        
        val requiredCount = (giveawayWinnerRequiredCount.toIntOrNull() ?: 1).coerceIn(1, entrants.size.coerceAtLeast(1))

        if (entrants.isEmpty()) return

        viewModelScope.launch {
            isGiveawayPicking = true
            giveawayWinnersList = emptyList()
            
            // Rapid shuffle roll
            repeat(15) { step ->
                giveawayWinnersList = entrants.shuffled().take(requiredCount.coerceAtMost(entrants.size))
                soundManager.playWheelTick()
                kotlinx.coroutines.delay(100)
            }
            
            val winners = entrants.shuffled().take(requiredCount.coerceAtMost(entrants.size))
            giveawayWinnersList = winners
            isGiveawayPicking = false
            soundManager.playWinFanfare()

            val textResult = winners.joinToString(", ")
            repository.insertHistory(
                ResultHistory(
                    toolId = ID_GIVEAWAY,
                    toolName = "Giveaway Winner Picker",
                    result = textResult,
                    details = "Participants: ${entrants.size} total"
                )
            )
        }
    }

    // 8. TEAM GENERATOR
    var teamPlayersText by mutableStateOf("Alpha, Beta, Gamma, Delta, Epsilon, Zeta, Eta, Theta, Iota, Kappa")
    var teamRequiredCountByNumber by mutableStateOf("2")
    var teamOutcomeGroups by mutableStateOf<Map<Int, List<String>>>(emptyMap())
    var isTeamGenerating by mutableStateOf(false)

    fun generateTeams() {
        if (isTeamGenerating) return
        val players = teamPlayersText.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        
        val teamsCount = (teamRequiredCountByNumber.toIntOrNull() ?: 2).coerceIn(2, players.size.coerceAtLeast(2))

        if (players.isEmpty()) return

        viewModelScope.launch {
            isTeamGenerating = true
            
            repeat(10) {
                // Shuffle players map
                val shuffledTemp = players.shuffled()
                val tempGroups = mutableMapOf<Int, MutableList<String>>()
                shuffledTemp.forEachIndexed { index, player ->
                    val teamIdx = (index % teamsCount) + 1
                    if (tempGroups[teamIdx] == null) tempGroups[teamIdx] = mutableListOf()
                    tempGroups[teamIdx]?.add(player)
                }
                teamOutcomeGroups = tempGroups
                soundManager.playDiceRattle()
                kotlinx.coroutines.delay(120)
            }
            
            val finalShuffled = players.shuffled()
            val finalGroups = mutableMapOf<Int, MutableList<String>>()
            finalShuffled.forEachIndexed { index, player ->
                val teamIdx = (index % teamsCount) + 1
                if (finalGroups[teamIdx] == null) finalGroups[teamIdx] = mutableListOf()
                finalGroups[teamIdx]?.add(player)
            }

            teamOutcomeGroups = finalGroups
            isTeamGenerating = false
            soundManager.playWinFanfare()

            // Save details
            val textSummary = finalGroups.entries.joinToString(" | ") { entry ->
                "Team ${entry.key}: [${entry.value.joinToString(", ")}]"
            }
            repository.insertHistory(
                ResultHistory(
                    toolId = ID_TEAM_GEN,
                    toolName = "Team List Generator",
                    result = "Successfully organized $teamsCount teams",
                    details = textSummary
                )
            )
        }
    }

    // 9. LUCKY DRAW SYSTEM (Weighted Mystery Boxes!)
    var luckyDrawInputItemsText by mutableStateOf("Super Prize:10, Common Prize:50, Small Bonus:40")
    var drawWinnersResultStr by mutableStateOf<String?>(null)
    var isBoxOpening by mutableStateOf(false)
    var luckyDrawBoxOpened by mutableStateOf(-1) // -1 means none

    fun selectMysteryBox(boxIdx: Int) {
        if (isBoxOpening) return
        
        val pairs = luckyDrawInputItemsText.split(",")
            .map { it.trim() }
            .filter { it.contains(":") }
            .map {
                val splitItem = it.split(":")
                val name = splitItem[0].trim()
                val weight = splitItem[1].trim().toIntOrNull() ?: 1
                name to weight
            }
            
        if (pairs.isEmpty()) return

        viewModelScope.launch {
            luckyDrawBoxOpened = boxIdx
            isBoxOpening = true
            drawWinnersResultStr = null
            
            // Dramatic shaking vibration ticks
            repeat(11) { step ->
                soundManager.playDiceRattle()
                kotlinx.coroutines.delay(110)
            }

            // Weighted item lottery selector
            // Total weight
            val totalWeight = pairs.sumOf { it.second }
            val roll = Random.nextInt(totalWeight)
            var currentAccumulator = 0
            var matchedWinner = pairs.first().first
            
            for (pair in pairs) {
                currentAccumulator += pair.second
                if (roll < currentAccumulator) {
                    matchedWinner = pair.first
                    break
                }
            }

            drawWinnersResultStr = matchedWinner
            isBoxOpening = false
            soundManager.playWinFanfare()

            repository.insertHistory(
                ResultHistory(
                    toolId = ID_LUCKY_DRAW,
                    toolName = "Weighted Mystery Box Draw",
                    result = matchedWinner,
                    details = "Tapped Box ${boxIdx + 1} | Probabilities: $luckyDrawInputItemsText"
                )
            )
        }
    }
}
