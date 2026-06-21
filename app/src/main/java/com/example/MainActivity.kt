package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.animation.core.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.LuckyPickViewModel
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.cos
import kotlin.math.sin

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                // Main surface layout conforming to modern safe edge handling
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val mainViewModel: LuckyPickViewModel = viewModel()
                    LuckyPickApp(mainViewModel)
                }
            }
        }
    }
}

// Data holder representing each premium decision tool
data class ToolItem(
    val id: String,
    val name: String,
    val description: String,
    val icon: ImageVector,
    val themeColor: Color,
    val tag: String
)

@Composable
fun LuckyPickApp(viewModel: LuckyPickViewModel) {
    val context = LocalContext.current
    
    // Tools collection populated with semantic icons
    val toolsList = remember {
        listOf(
            ToolItem(
                id = LuckyPickViewModel.ID_NAME_PICKER,
                name = "Name Picker",
                description = "Draw names from a customized prize pool drum",
                icon = Icons.Default.Badge,
                themeColor = BluePrimary,
                tag = "Popular"
            ),
            ToolItem(
                id = LuckyPickViewModel.ID_NUMBER_GEN,
                name = "Number Draw",
                description = "Generate unique lucky digits with limit ranges",
                icon = Icons.Default.Numbers,
                themeColor = AccentCyan,
                tag = "Math"
            ),
            ToolItem(
                id = LuckyPickViewModel.ID_SPIN_WHEEL,
                name = "Spin the Wheel",
                description = "A classic multi-sector 3D visual fortune wheel",
                icon = Icons.Default.Cached,
                themeColor = AccentTeal,
                tag = "Fun"
            ),
            ToolItem(
                id = LuckyPickViewModel.ID_COIN_FLIP,
                name = "Coin Toss",
                description = "Settle quick disputes with an dynamic flipping coin",
                icon = Icons.Default.MonetizationOn,
                themeColor = BluePrimary,
                tag = "Quick"
            ),
            ToolItem(
                id = LuckyPickViewModel.ID_DICE_ROLLER,
                name = "Dice Roller",
                description = "Tumble and roll multi-dice combinations on a tray",
                icon = Icons.Default.Casino,
                themeColor = AccentCyan,
                tag = "Classic"
            ),
            ToolItem(
                id = LuckyPickViewModel.ID_YES_NO,
                name = "Yes / No Oracle",
                description = "Resolve doubt instantly with simple binary selection",
                icon = Icons.Default.CompareArrows,
                themeColor = BluePrimary,
                tag = "Oracle"
            ),
            ToolItem(
                id = LuckyPickViewModel.ID_GIVEAWAY,
                name = "Giveaway Draw",
                description = "Pick pristine raffle winners from list inputs",
                icon = Icons.Default.EmojiEvents,
                themeColor = AccentTeal,
                tag = "Promo"
            ),
            ToolItem(
                id = LuckyPickViewModel.ID_TEAM_GEN,
                name = "Team Mixer",
                description = "Organize players into balanced team rosters",
                icon = Icons.Default.Groups,
                themeColor = AccentCyan,
                tag = "Social"
            ),
            ToolItem(
                id = LuckyPickViewModel.ID_LUCKY_DRAW,
                name = "Mystery Boxes",
                description = "Pick a special wooden chest with custom odds",
                icon = Icons.Default.Redeem,
                themeColor = BluePrimary,
                tag = "Hot"
            )
        )
    }

    val screen = viewModel.currentScreen

    Crossfade(targetState = screen, label = "ScreenTransition") { currentScreen ->
        when (currentScreen) {
            "dashboard" -> DashboardScreen(viewModel, toolsList)
            LuckyPickViewModel.ID_NAME_PICKER -> NamePickerScreen(viewModel)
            LuckyPickViewModel.ID_NUMBER_GEN -> NumberGeneratorScreen(viewModel)
            LuckyPickViewModel.ID_SPIN_WHEEL -> SpinWheelScreen(viewModel)
            LuckyPickViewModel.ID_COIN_FLIP -> CoinFlipScreen(viewModel)
            LuckyPickViewModel.ID_DICE_ROLLER -> DiceRollerScreen(viewModel)
            LuckyPickViewModel.ID_YES_NO -> YesNoScreen(viewModel)
            LuckyPickViewModel.ID_GIVEAWAY -> GiveawayScreen(viewModel)
            LuckyPickViewModel.ID_TEAM_GEN -> TeamGeneratorScreen(viewModel)
            LuckyPickViewModel.ID_LUCKY_DRAW -> LuckyDrawScreen(viewModel)
            else -> DashboardScreen(viewModel, toolsList)
        }
    }
}

/**
 * 1. THE MAIN DASHBOARD SCREEN
 */
@Composable
fun DashboardScreen(viewModel: LuckyPickViewModel, tools: List<ToolItem>) {
    val history by viewModel.resultHistory.collectAsState()
    val favorites by viewModel.favoriteToolsFlow.collectAsState()
    val context = LocalContext.current
    val isDark = isSystemInDarkTheme()

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Transparent)
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 20.dp)
            ) {
                // Acrylic/blurry Bento style header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "WELCOME TO",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp,
                                color = if (isDark) AccentCyan else BluePrimary
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "LUCKY PICK",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = (-0.5).sp,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                color = if (isDark) Color.White else Color(0xFF0F172A)
                            )
                        )
                    }

                    // Sound & Haptic controllers styled as Bento-compatible rounded boxes
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(
                            onClick = { viewModel.toggleSound() },
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isDark) DarkSurface else Color.White)
                                .border(1.dp, if (isDark) DarkCardBorder else Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                        ) {
                            Icon(
                                imageVector = if (viewModel.isSoundEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                                contentDescription = "Sound Configuration",
                                tint = if (viewModel.isSoundEnabled) (if (isDark) AccentCyan else BluePrimary) else Color.Gray,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = { viewModel.toggleVibration() },
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isDark) DarkSurface else Color.White)
                                .border(1.dp, if (isDark) DarkCardBorder else Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Vibration,
                                contentDescription = "Haptic Vibration Settings",
                                tint = if (viewModel.isVibrationEnabled) (if (isDark) AccentCyan else BluePrimary) else Color.Gray,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {

            // 1. FEATURED BENTO CORE HERO: LUCKY SPIN WHEEL (Col-span 4)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 8.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .clickable { viewModel.navigateTo(LuckyPickViewModel.ID_SPIN_WHEEL) }
                ) {
                    val gradient = if (isDark) {
                        Brush.linearGradient(colors = listOf(Color(0xFF1E293B), Color(0xFF0F172A)))
                    } else {
                        Brush.linearGradient(colors = listOf(BluePrimary, Color(0xFF4338CA)))
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(gradient)
                            .then(
                                if (isDark) Modifier.border(
                                    1.dp,
                                    Color.White.copy(alpha = 0.15f),
                                    RoundedCornerShape(28.dp)
                                ) else Modifier
                            )
                            .padding(24.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1.2f),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Box(
                                    modifier = Modifier
                                        .background(
                                            Color.White.copy(alpha = 0.2f),
                                            RoundedCornerShape(50)
                                        )
                                        .padding(horizontal = 12.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "POPULAR NOW",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp,
                                        color = Color.White
                                    )
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                    text = "Lucky Spin\nWheel",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    lineHeight = 30.sp
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                Box(
                                    modifier = Modifier
                                        .shadow(elevation = 3.dp, shape = RoundedCornerShape(16.dp))
                                        .background(Color.White, RoundedCornerShape(16.dp))
                                        .padding(horizontal = 20.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = "START DRAW",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isDark) Color(0xFF0F172A) else Color(0xFF1D4ED8),
                                        letterSpacing = 0.5.sp
                                    )
                                }
                            }

                            // Rotating decorative elements mirroring the design HTML layout
                            val infiniteTransition = rememberInfiniteTransition(label = "WheelHeroRotation")
                            val rotationAngle by infiniteTransition.animateFloat(
                                initialValue = 0f,
                                targetValue = 360f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(durationMillis = 10000, easing = LinearEasing),
                                    repeatMode = RepeatMode.Restart
                                ),
                                label = "SpinAnim"
                            )

                            Box(
                                modifier = Modifier
                                    .size(110.dp)
                                    .weight(0.8f),
                                contentAlignment = Alignment.Center
                            ) {
                                // Stacked canvas to draw rotating wheel spinner underneath, and stationary needle/pointer on top
                                Box(
                                    modifier = Modifier.size(96.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    // 1. Rotating Wheel disc (spins dynamically)
                                    Canvas(
                                        modifier = Modifier
                                            .size(96.dp)
                                            .rotate(rotationAngle)
                                    ) {
                                        drawCircle(
                                            color = Color.White.copy(alpha = 0.1f),
                                            radius = size.width * 0.48f,
                                            style = Stroke(width = 16f)
                                        )
                                        for (i in 0 until 8) {
                                            val angleRad = Math.toRadians((i * 45).toDouble())
                                            drawLine(
                                                color = Color.White.copy(alpha = 0.25f),
                                                start = center,
                                                end = Offset(
                                                    (center.x + Math.cos(angleRad) * size.width * 0.48).toFloat(),
                                                    (center.y + Math.sin(angleRad) * size.width * 0.48).toFloat()
                                                ),
                                                strokeWidth = 3f
                                            )
                                        }
                                        drawCircle(
                                            color = Color.White.copy(alpha = 0.25f),
                                            radius = size.width * 0.42f,
                                            style = Stroke(
                                                width = 4f,
                                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)
                                            )
                                        )
                                    }

                                    // 2. Stationary core pointer & hub overlay (does not rotate)
                                    Canvas(modifier = Modifier.size(96.dp)) {
                                        drawCircle(
                                            color = Color.White.copy(alpha = 0.15f),
                                            radius = size.width * 0.15f
                                        )
                                        drawCircle(
                                            color = Color.White,
                                            radius = size.width * 0.08f
                                        )

                                        val path = Path().apply {
                                            moveTo(center.x + size.width * 0.08f, center.y)
                                            lineTo(center.x + size.width * 0.22f, center.y - 12f)
                                            lineTo(center.x + size.width * 0.22f, center.y + 12f)
                                            close()
                                        }
                                        drawPath(path = path, color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. ASYMMETRICAL ROW 1: Number Generator (Tall) vs Coin Flip + Dice Roller (Stacked flat)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    val numTool = tools.find { it.id == LuckyPickViewModel.ID_NUMBER_GEN }
                    if (numTool != null) {
                        Box(
                            modifier = Modifier
                                .weight(1.1f)
                                .height(210.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .clickable { viewModel.navigateTo(numTool.id) }
                        ) {
                            ThreeDCard(cornerRadius = 24.dp, useRadialGloss = true) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .graphicsLayer(rotationZ = 12f)
                                            .background(
                                                if (isDark) DarkSurface else Color(0xFFF1F5F9),
                                                RoundedCornerShape(12.dp)
                                            )
                                            .border(
                                                1.5.dp,
                                                if (isDark) AccentCyan else BluePrimary,
                                                RoundedCornerShape(12.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "3",
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Black,
                                            color = if (isDark) AccentCyan else BluePrimary
                                        )
                                    }

                                    val isFav = favorites.contains(numTool.id)
                                    IconButton(
                                        onClick = { viewModel.toggleFavorite(numTool.id, favorites) },
                                        modifier = Modifier.size(24.dp).testTag("fav_btn_${numTool.id}")
                                    ) {
                                        Icon(
                                            imageVector = if (isFav) Icons.Default.Star else Icons.Default.StarOutline,
                                            contentDescription = "Starred Checkbox",
                                            tint = if (isFav) Color(0xFFFBBF24) else Color.Gray,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.weight(1f))

                                Text(
                                    text = "Number\nGenerator",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isDark) Color.White else Color(0xFF1E293B),
                                    lineHeight = 20.sp
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = "DECISION TOOL",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp,
                                    color = if (isDark) AccentCyan else BluePrimary
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1.0f)
                            .height(210.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        val coinTool = tools.find { it.id == LuckyPickViewModel.ID_COIN_FLIP }
                        if (coinTool != null) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(24.dp))
                                    .clickable { viewModel.navigateTo(coinTool.id) }
                            ) {
                                ThreeDCard(cornerRadius = 24.dp, useRadialGloss = false) {
                                    Row(
                                        modifier = Modifier.fillMaxSize(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Start
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .background(
                                                    if (isDark) DarkSurface else Color(0xFFEFF6FF),
                                                    CircleShape
                                                )
                                                .border(2.dp, Color(0xFFFBBF24), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.MonetizationOn,
                                                contentDescription = null,
                                                tint = Color(0xFFFBBF24),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(10.dp))

                                        Text(
                                            text = "Coin Flip",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDark) Color.White else Color(0xFF1E293B)
                                        )
                                    }
                                }
                            }
                        }

                        val diceTool = tools.find { it.id == LuckyPickViewModel.ID_DICE_ROLLER }
                        if (diceTool != null) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(24.dp))
                                    .clickable { viewModel.navigateTo(diceTool.id) }
                            ) {
                                ThreeDCard(cornerRadius = 24.dp, useRadialGloss = false) {
                                    Row(
                                        modifier = Modifier.fillMaxSize(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Start
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .background(
                                                    if (isDark) DarkSurface else Color(0xFFEEF2F6),
                                                    RoundedCornerShape(10.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                                    Box(modifier = Modifier.size(4.dp).background(if (isDark) AccentCyan else BluePrimary, CircleShape))
                                                    Box(modifier = Modifier.size(4.dp).background(if (isDark) AccentCyan else BluePrimary, CircleShape))
                                                }
                                                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                                    Box(modifier = Modifier.size(4.dp).background(if (isDark) AccentCyan else BluePrimary, CircleShape))
                                                    Box(modifier = Modifier.size(4.dp).background(if (isDark) AccentCyan else BluePrimary, CircleShape))
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(10.dp))

                                        Text(
                                            text = "Dice Roller",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDark) Color.White else Color(0xFF1E293B)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. BOOKMARKED FAVORITES SECTION (Tactile Carousel)
            item {
                val favoriteToolsList = remember(favorites, tools) {
                    tools.filter { favorites.contains(it.id) }
                }

                if (favoriteToolsList.isNotEmpty()) {
                    Column(modifier = Modifier.padding(top = 8.dp)) {
                        Text(
                            text = "MY BOOKMARKS",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                letterSpacing = 1.5.sp,
                                color = if (isDark) TextSecondaryDark else Color(0xFF64748B)
                            ),
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                        )

                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 24.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            items(favoriteToolsList) { tool ->
                                Box(
                                    modifier = Modifier
                                        .width(150.dp)
                                        .clickable { viewModel.navigateTo(tool.id) }
                                ) {
                                    ThreeDCard(cornerRadius = 20.dp, useRadialGloss = true) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            ThreeDIconContainer(
                                                icon = tool.icon,
                                                contentDescription = tool.name,
                                                themeColor = tool.themeColor,
                                                size = 38.dp
                                            )
                                            IconButton(
                                                onClick = { viewModel.toggleFavorite(tool.id, favorites) },
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Star,
                                                    contentDescription = "Starred",
                                                    tint = Color(0xFFFBBF24),
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            text = tool.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = if (isDark) TextPrimaryDark else TextPrimaryLight
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = tool.tag,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = tool.themeColor,
                                            modifier = Modifier
                                                .background(
                                                    tool.themeColor.copy(alpha = 0.15f),
                                                    RoundedCornerShape(4.dp)
                                                )
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. GENERAL DECISION DIRECTORY STRUCTURE (Bento Style)
            item {
                Text(
                    text = "DECISION DIRECTORY",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 1.5.sp,
                        color = if (isDark) TextSecondaryDark else Color(0xFF64748B)
                    ),
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp)
                )
            }

            // Bento Row: Name Picker (Wide, custom horizontal hero layout)
            item {
                val nameTool = tools.find { it.id == LuckyPickViewModel.ID_NAME_PICKER }
                if (nameTool != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 6.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .clickable { viewModel.navigateTo(nameTool.id) }
                    ) {
                        ThreeDCard(cornerRadius = 24.dp, useRadialGloss = true) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1.2f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        ThreeDIconContainer(
                                            icon = nameTool.icon,
                                            contentDescription = nameTool.name,
                                            themeColor = nameTool.themeColor,
                                            size = 40.dp
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = nameTool.name,
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (isDark) Color.White else Color(0xFF1E293B)
                                            )
                                            Text(
                                                text = "POPULAR CHOICE",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Black,
                                                color = nameTool.themeColor,
                                                letterSpacing = 0.5.sp
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = nameTool.description,
                                        fontSize = 12.sp,
                                        color = if (isDark) TextSecondaryDark else TextSecondaryLight,
                                        lineHeight = 16.sp
                                    )
                                }

                                val isFav = favorites.contains(nameTool.id)
                                IconButton(
                                    onClick = { viewModel.toggleFavorite(nameTool.id, favorites) },
                                    modifier = Modifier
                                        .size(28.dp)
                                        .testTag("fav_btn_${nameTool.id}")
                                        .align(Alignment.Top)
                                ) {
                                    Icon(
                                        imageVector = if (isFav) Icons.Default.Star else Icons.Default.StarOutline,
                                        contentDescription = "Starred Checkbox",
                                        tint = if (isFav) Color(0xFFFBBF24) else Color.Gray,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bento Row: Yes / No Oracle & Giveaway Draw (Balanced side-by-side squares)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    val yesNoTool = tools.find { it.id == LuckyPickViewModel.ID_YES_NO }
                    val giveTool = tools.find { it.id == LuckyPickViewModel.ID_GIVEAWAY }

                    if (yesNoTool != null) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(150.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .clickable { viewModel.navigateTo(yesNoTool.id) }
                        ) {
                            ThreeDCard(cornerRadius = 24.dp, useRadialGloss = true) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    ThreeDIconContainer(
                                        icon = yesNoTool.icon,
                                        contentDescription = yesNoTool.name,
                                        themeColor = yesNoTool.themeColor,
                                        size = 38.dp
                                    )
                                    val isFav = favorites.contains(yesNoTool.id)
                                    IconButton(
                                        onClick = { viewModel.toggleFavorite(yesNoTool.id, favorites) },
                                        modifier = Modifier.size(24.dp).testTag("fav_btn_${yesNoTool.id}")
                                    ) {
                                        Icon(
                                            imageVector = if (isFav) Icons.Default.Star else Icons.Default.StarOutline,
                                            contentDescription = "Starred Checkbox",
                                            tint = if (isFav) Color(0xFFFBBF24) else Color.Gray,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.weight(1f))
                                Text(
                                    text = yesNoTool.name,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isDark) Color.White else Color(0xFF1E293B)
                                )
                                Text(
                                    text = yesNoTool.tag.uppercase(),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) TextSecondaryDark else Color(0xFF64748B)
                                )
                            }
                        }
                    }

                    if (giveTool != null) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(150.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .clickable { viewModel.navigateTo(giveTool.id) }
                        ) {
                            ThreeDCard(cornerRadius = 24.dp, useRadialGloss = true) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    ThreeDIconContainer(
                                        icon = giveTool.icon,
                                        contentDescription = giveTool.name,
                                        themeColor = giveTool.themeColor,
                                        size = 38.dp
                                    )
                                    val isFav = favorites.contains(giveTool.id)
                                    IconButton(
                                        onClick = { viewModel.toggleFavorite(giveTool.id, favorites) },
                                        modifier = Modifier.size(24.dp).testTag("fav_btn_${giveTool.id}")
                                    ) {
                                        Icon(
                                            imageVector = if (isFav) Icons.Default.Star else Icons.Default.StarOutline,
                                            contentDescription = "Starred Checkbox",
                                            tint = if (isFav) Color(0xFFFBBF24) else Color.Gray,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.weight(1f))
                                Text(
                                    text = giveTool.name,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isDark) Color.White else Color(0xFF1E293B)
                                )
                                Text(
                                    text = giveTool.tag.uppercase(),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) TextSecondaryDark else Color(0xFF64748B)
                                )
                            }
                        }
                    }
                }
            }

            // Bento Row: Team Mixer & Mystery Draw (Balanced side-by-side squares)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    val teamTool = tools.find { it.id == LuckyPickViewModel.ID_TEAM_GEN }
                    val drawTool = tools.find { it.id == LuckyPickViewModel.ID_LUCKY_DRAW }

                    if (teamTool != null) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(150.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .clickable { viewModel.navigateTo(teamTool.id) }
                        ) {
                            ThreeDCard(cornerRadius = 24.dp, useRadialGloss = true) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    ThreeDIconContainer(
                                        icon = teamTool.icon,
                                        contentDescription = teamTool.name,
                                        themeColor = teamTool.themeColor,
                                        size = 38.dp
                                    )
                                    val isFav = favorites.contains(teamTool.id)
                                    IconButton(
                                        onClick = { viewModel.toggleFavorite(teamTool.id, favorites) },
                                        modifier = Modifier.size(24.dp).testTag("fav_btn_${teamTool.id}")
                                    ) {
                                        Icon(
                                            imageVector = if (isFav) Icons.Default.Star else Icons.Default.StarOutline,
                                            contentDescription = "Starred Checkbox",
                                            tint = if (isFav) Color(0xFFFBBF24) else Color.Gray,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.weight(1f))
                                Text(
                                    text = teamTool.name,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isDark) Color.White else Color(0xFF1E293B)
                                )
                                Text(
                                    text = teamTool.tag.uppercase(),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) TextSecondaryDark else Color(0xFF64748B)
                                )
                            }
                        }
                    }

                    if (drawTool != null) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(150.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .clickable { viewModel.navigateTo(drawTool.id) }
                        ) {
                            ThreeDCard(cornerRadius = 24.dp, useRadialGloss = true) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    ThreeDIconContainer(
                                        icon = drawTool.icon,
                                        contentDescription = drawTool.name,
                                        themeColor = drawTool.themeColor,
                                        size = 38.dp
                                    )
                                    val isFav = favorites.contains(drawTool.id)
                                    IconButton(
                                        onClick = { viewModel.toggleFavorite(drawTool.id, favorites) },
                                        modifier = Modifier.size(24.dp).testTag("fav_btn_${drawTool.id}")
                                    ) {
                                        Icon(
                                            imageVector = if (isFav) Icons.Default.Star else Icons.Default.StarOutline,
                                            contentDescription = "Starred Checkbox",
                                            tint = if (isFav) Color(0xFFFBBF24) else Color.Gray,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.weight(1f))
                                Text(
                                    text = drawTool.name,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isDark) Color.White else Color(0xFF1E293B)
                                )
                                Text(
                                    text = drawTool.tag.uppercase(),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) TextSecondaryDark else Color(0xFF64748B)
                                )
                            }
                        }
                    }
                }
            }

            // 5. RECENT RESULTS SECTION (Glassmorphic Container Header)
            item {
                Column(modifier = Modifier.padding(top = 16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "RECENT DRAW WINNERS",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                letterSpacing = 1.5.sp,
                                color = if (isDark) TextSecondaryDark else Color(0xFF64748B)
                            )
                        )

                        if (history.isNotEmpty()) {
                            TextButton(
                                onClick = { viewModel.clearAllHistory() },
                                colors = ButtonDefaults.textButtonColors(contentColor = Color.Red),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Icon(Icons.Default.Delete, "Clear", modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Clear All", fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                            }
                        }
                    }

                    if (history.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 6.dp)
                        ) {
                            GlassyCard(cornerRadius = 24.dp) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.HistoryToggleOff,
                                        contentDescription = "History pending",
                                        tint = if (isDark) TextSecondaryDark else TextSecondaryLight,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "No recent draws saved yet.",
                                        fontSize = 13.sp,
                                        color = if (isDark) TextSecondaryDark else TextSecondaryLight,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Render list of saved item results in DB
            items(history) { log ->
                val timeFormatted = remember(log.timestamp) {
                    val sdf = SimpleDateFormat("HH:mm - MMM d, yyyy", Locale.getDefault())
                    sdf.format(Date(log.timestamp))
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                ) {
                    ThreeDCard(cornerRadius = 16.dp, useRadialGloss = false) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(BlueSecondary)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = log.toolName,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = BluePrimary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = timeFormatted,
                                        fontSize = 11.sp,
                                        color = if (isDark) TextSecondaryDark else TextSecondaryLight
                                    )
                                }
                                
                                Spacer(modifier = Modifier.height(6.dp))
                                
                                Text(
                                    text = log.result,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isDark) TextPrimaryDark else TextPrimaryLight
                                )
                                
                                if (!log.details.isNullOrEmpty()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = log.details,
                                        fontSize = 12.sp,
                                        color = if (isDark) TextSecondaryDark else TextSecondaryLight
                                    )
                                }
                            }

                            // Share and Delete actions
                            Row {
                                IconButton(
                                    onClick = {
                                        val shareText = "Lucky Pick Draw - Tool: ${log.toolName}\nResult: ${log.result}\n${log.details ?: ""}\nGenerated offline via Lucky Pick."
                                        val sendIntent: Intent = Intent().apply {
                                            action = Intent.ACTION_SEND
                                            putExtra(Intent.EXTRA_TEXT, shareText)
                                            type = "text/plain"
                                        }
                                        val shareIntent = Intent.createChooser(sendIntent, null)
                                        context.startActivity(shareIntent)
                                    }
                                ) {
                                    Icon(
                                        Icons.Default.Share,
                                        "Share Results",
                                        tint = if (isDark) AccentCyan else BluePrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                
                                IconButton(onClick = { viewModel.deleteHistoryId(log.id) }) {
                                    Icon(
                                        Icons.Default.Delete,
                                        "Delete Record",
                                        tint = Color.Red.copy(alpha = 0.8f),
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
}

/**
 * COMMON REUSABLE COMPONENT FOR TOOL PAGE HEADERS
 */
@Composable
fun ToolScreenScaffold(
    title: String,
    toolId: String,
    viewModel: LuckyPickViewModel,
    content: @Composable ColumnScope.() -> Unit
) {
    val favorites by viewModel.favoriteToolsFlow.collectAsState()
    val isDark = isSystemInDarkTheme()

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Tactile 3D Back button
                ThreeDButton(
                    onClick = { viewModel.navigateBack() },
                    cornerRadius = 50.dp,
                    bevelHeight = 4.dp,
                    topColor = if (isDark) DarkSurface else Color.White,
                    baseColor = if (isDark) DarkCardBorder else Color(0xFFCBD5E1),
                    modifier = Modifier.size(46.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Go back to main menu",
                        tint = if (isDark) TextPrimaryDark else TextPrimaryLight,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        letterSpacing = 0.5.sp
                    ),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )

                // Favorite Star
                val isFav = favorites.contains(toolId)
                ThreeDButton(
                    onClick = { viewModel.toggleFavorite(toolId, favorites) },
                    cornerRadius = 50.dp,
                    bevelHeight = 4.dp,
                    topColor = if (isDark) DarkSurface else Color.White,
                    baseColor = if (isDark) DarkCardBorder else Color(0xFFCBD5E1),
                    modifier = Modifier.size(46.dp)
                ) {
                    Icon(
                        imageVector = if (isFav) Icons.Default.Star else Icons.Default.StarOutline,
                        contentDescription = "Starred Checkbox",
                        tint = if (isFav) Color(0xFFFBBF24) else Color.Gray,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp),
            content = content
        )
    }
}

/**
 * 2. SCREEN IMPLEMENTATION: NAME PICKER
 */
@Composable
fun NamePickerScreen(viewModel: LuckyPickViewModel) {
    val isDark = isSystemInDarkTheme()

    ToolScreenScaffold(title = "Random Name Picker", toolId = LuckyPickViewModel.ID_NAME_PICKER, viewModel = viewModel) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 3D Visual drum display for names
            ThreeDCard(modifier = Modifier.fillMaxWidth().height(200.dp)) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    val scale by animateFloatAsState(targetValue = if (viewModel.isNameRolling) 1.15f else 1f, label = "ScaleText")
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.background(Color.Transparent)
                    ) {
                        Text(
                            text = if (viewModel.isNameRolling) "Selecting..." else "WINNER",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = BlueSecondary,
                            letterSpacing = 2.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = viewModel.nameWinnerStr ?: "Type names & Draw!",
                            fontSize = if (viewModel.isNameRolling) 28.sp else 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (viewModel.isNameRolling) AccentCyan else (if (isDark) Color.White else BluePrimary),
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .testTag("name_winner_label")
                                .drawBehind {
                                    if (viewModel.isNameRolling) {
                                        drawCircle(
                                            color = AccentCyan.copy(alpha = 0.15f),
                                            radius = drawContext.size.width * scale * 0.45f
                                        )
                                    }
                                }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Control inputs
            Text(
                text = "Enter Names (separated by commas)",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Text input
            OutlinedTextField(
                value = viewModel.nameInputText,
                onValueChange = { viewModel.nameInputText = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .testTag("name_text_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BluePrimary,
                    unfocusedBorderColor = if (isDark) DarkCardBorder else Color(0xFFCBD5E1)
                ),
                shape = RoundedCornerShape(16.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Roll button
            ThreeDButton(
                onClick = { viewModel.startNameSelection() },
                enabled = !viewModel.isNameRolling,
                testTagStr = "draw_name_btn"
            ) {
                Text(
                    text = if (viewModel.isNameRolling) "Picking winner..." else "PICK RANDOM NAME",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }
}

/**
 * 3. SCREEN IMPLEMENTATION: NUMBER GENERATOR
 */
@Composable
fun NumberGeneratorScreen(viewModel: LuckyPickViewModel) {
    val isDark = isSystemInDarkTheme()

    ToolScreenScaffold(title = "Lucky Numbers", toolId = LuckyPickViewModel.ID_NUMBER_GEN, viewModel = viewModel) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Numbers 3D result card
            ThreeDCard(modifier = Modifier.fillMaxWidth().height(180.dp)) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    if (viewModel.generatedNumbersResult.isEmpty()) {
                        Text(
                            text = "Set range and draw",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray
                        )
                    } else {
                        val flowOfIndices = viewModel.generatedNumbersResult
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            items(flowOfIndices) { num ->
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .background(
                                            brush = Brush.radialGradient(
                                                colors = listOf(AccentCyan.copy(alpha = 0.2f), Color.Transparent)
                                            ),
                                            shape = CircleShape
                                        )
                                        .border(2.dp, AccentCyan, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = num.toString(),
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isDark) AccentCyan else BluePrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Bounds setup Box
            GlassyCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedTextField(
                        value = viewModel.numMinStr,
                        onValueChange = { viewModel.numMinStr = it },
                        label = { Text("Min Value") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag("num_min_input"),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = viewModel.numMaxStr,
                        onValueChange = { viewModel.numMaxStr = it },
                        label = { Text("Max Value") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag("num_max_input"),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedTextField(
                        value = viewModel.numQtyStr,
                        onValueChange = { viewModel.numQtyStr = it },
                        label = { Text("Drawn Qty") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag("num_qty_input"),
                        shape = RoundedCornerShape(12.dp)
                    )
                    
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Allow Duplicates?", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Switch(
                            checked = viewModel.numAllowDuplicates,
                            onCheckedChange = { viewModel.numAllowDuplicates = it },
                            modifier = Modifier.testTag("num_dup_switch")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            ThreeDButton(
                onClick = { viewModel.rollNumbers() },
                enabled = !viewModel.isNumRolling,
                testTagStr = "generate_num_btn"
            ) {
                Text(
                    text = if (viewModel.isNumRolling) "Generating..." else "GENERATE NUMBERS",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * 4. SCREEN IMPLEMENTATION: SPIN WHEEL
 */
@Composable
fun SpinWheelScreen(viewModel: LuckyPickViewModel) {
    val isDark = isSystemInDarkTheme()

    ToolScreenScaffold(title = "Lucky Spin Wheel", toolId = LuckyPickViewModel.ID_SPIN_WHEEL, viewModel = viewModel) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            
            // Spinning Wheel layout inside 3D frame Box
            Box(
                modifier = Modifier
                    .size(240.dp)
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                val segments = remember(viewModel.spinWheelItemsText) {
                    viewModel.spinWheelItemsText.split(",")
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                }

                // The Wheel disc (which rotates dynamically)
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .rotate(viewModel.wheelRotationAngle)
                ) {
                    val radius = size.minDimension / 2f
                    val center = Offset(size.width / 2f, size.height / 2f)

                    if (segments.isNotEmpty()) {
                        val sweepAngle = 360f / segments.size
                        val colors = listOf(BluePrimary, AccentCyan, AccentTeal, BlueSecondary, Color(0xFF1D4ED8), Color.White)
                        
                        for (i in segments.indices) {
                            val startAngle = i * sweepAngle
                            
                            // Drawing slices
                            drawArc(
                                color = colors[i % colors.size],
                                startAngle = startAngle,
                                sweepAngle = sweepAngle,
                                useCenter = true,
                                size = Size(radius * 2f, radius * 2f),
                                topLeft = Offset(center.x - radius, center.y - radius)
                            )

                            // Drawing subtle white partition line
                            val rad = Math.toRadians((startAngle).toDouble())
                            val endX = center.x + radius * cos(rad).toFloat()
                            val endY = center.y + radius * sin(rad).toFloat()
                            drawLine(
                                color = Color.White.copy(alpha = 0.5f),
                                start = center,
                                end = Offset(endX, endY),
                                strokeWidth = 2f
                            )
                        }

                        // Gold/silver shiny ring rim
                        drawCircle(
                            color = Color(0xFFFBBF24),
                            radius = radius,
                            style = Stroke(width = 8f)
                        )

                        // Central shiny mechanical cap rivet
                        drawCircle(
                            color = Color(0xFFF59E0B),
                            radius = 20f
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 6f
                        )
                    }
                }

                // The pointer arrow (pointing downwards at 0 angle)
                Canvas(
                    modifier = Modifier
                        .size(28.dp)
                        .align(Alignment.TopCenter)
                        .offset(y = (-5).dp)
                ) {
                    val path = Path().apply {
                        moveTo(size.width / 2f, size.height)
                        lineTo(0f, 0f)
                        lineTo(size.width, 0f)
                        close()
                    }
                    drawPath(
                        path = path,
                        brush = Brush.verticalGradient(listOf(Color.Red, Color(0xFFB91C1C)))
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Target result display
            Text(
                text = viewModel.wheelWinnerStr?.let { "Selected Winner: $it" } ?: "Spin to Pick!",
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isDark) AccentCyan else BluePrimary,
                modifier = Modifier.testTag("wheel_result_label")
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Wheel edit segment tools
            OutlinedTextField(
                value = viewModel.spinWheelItemsText,
                onValueChange = { viewModel.spinWheelItemsText = it },
                label = { Text("Wheel Slices (separated by commas)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("wheel_slices_input"),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            ThreeDButton(
                onClick = { viewModel.startSpinWheel() },
                enabled = !viewModel.isWheelSpinning,
                testTagStr = "spin_wheel_btn"
            ) {
                Text(
                    text = if (viewModel.isWheelSpinning) "Spinning..." else "SPIN THE WHEEL",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * 5. SCREEN IMPLEMENTATION: COIN FLIP
 */
@Composable
fun CoinFlipScreen(viewModel: LuckyPickViewModel) {
    val isDark = isSystemInDarkTheme()

    ToolScreenScaffold(title = "Coin Flip Challenge", toolId = LuckyPickViewModel.ID_COIN_FLIP, viewModel = viewModel) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            
            // Flipping Coin visual container with 3D projection rotation
            val flipOffset by animateDpAsState(
                targetValue = if (viewModel.isCoinFlipping) (-60).dp else 0.dp,
                animationSpec = keyframes {
                    durationMillis = 1800
                    0.dp at 0 with FastOutSlowInEasing
                    (-140).dp at 900 with LinearOutSlowInEasing
                    0.dp at 1800 with FastOutLinearInEasing
                },
                label = "CoinBounceY"
            )

            Spacer(modifier = Modifier.height(32.dp))

            Box(
                modifier = Modifier
                    .height(240.dp)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .offset(y = flipOffset)
                        .graphicsLayer {
                            rotationX = viewModel.coinRotationAngleX
                            cameraDistance = 12f * density
                        }
                        .size(130.dp)
                        .shadow(12.dp, CircleShape)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFFFFD700), Color(0xFFD4AF37))
                            ),
                            shape = CircleShape
                        )
                        .border(
                            width = 4.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(Color.White, Color(0xFFFBBF24), Color.Transparent)
                            ),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    val showingHeads = (viewModel.coinRotationAngleX % 360f).toInt() in 0..90 || (viewModel.coinRotationAngleX % 360f).toInt() in 270..360
                    
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        // Coin face custom vector layout
                        Icon(
                            imageVector = if (showingHeads) Icons.Default.MonetizationOn else Icons.Default.Stars,
                            contentDescription = "Coin Emblem",
                            tint = Color.White,
                            modifier = Modifier.size(46.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (showingHeads) "HEADS" else "TAILS",
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = if (viewModel.isCoinFlipping) "Coin is airborne..." else "LANDED: ${viewModel.coinFaceResult.uppercase()}",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isDark) AccentCyan else BluePrimary,
                modifier = Modifier.testTag("coin_result_label")
            )

            Spacer(modifier = Modifier.height(40.dp))

            ThreeDButton(
                onClick = { viewModel.flipCoin() },
                enabled = !viewModel.isCoinFlipping,
                testTagStr = "flip_coin_btn"
            ) {
                Text(
                    text = if (viewModel.isCoinFlipping) "Flipping..." else "FLIP COIN",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * 6. SCREEN IMPLEMENTATION: DICE ROLLER
 */
@Composable
fun DiceRollerScreen(viewModel: LuckyPickViewModel) {
    val isDark = isSystemInDarkTheme()

    ToolScreenScaffold(title = "3D Dice Tray", toolId = LuckyPickViewModel.ID_DICE_ROLLER, viewModel = viewModel) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            
            // Interactive 3D Dice table box
            ThreeDCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    // Display multiple dice rolled with tumble shakes
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (result in viewModel.diceRollResults) {
                            val shakeOffset by animateDpAsState(
                                targetValue = if (viewModel.isDiceRolling) ((-10)..10).random().dp else 0.dp,
                                animationSpec = spring(stiffness = Spring.StiffnessHigh),
                                label = "DiceShuffle"
                            )

                            Box(
                                modifier = Modifier
                                    .offset(y = shakeOffset, x = shakeOffset)
                                    .size(76.dp)
                                    .shadow(4.dp, RoundedCornerShape(16.dp))
                                    .background(
                                        brush = Brush.verticalGradient(
                                            colors = listOf(Color.White, Color(0xFFF3F4F6))
                                        ),
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .border(2.dp, BluePrimary.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                // Dynamic canvas to draw standard pip positions on dice faces
                                Canvas(modifier = Modifier.size(50.dp)) {
                                    val sizePx = size.width
                                    val margin = sizePx * 0.2f
                                    val center = sizePx * 0.5f
                                    val outer = sizePx * 0.8f
                                    val r = 5f // pip circle radius in px

                                    fun drawPip(x: Float, y: Float) {
                                        drawCircle(color = BluePrimary, radius = r, center = Offset(x, y))
                                    }

                                    when (result) {
                                        1 -> drawPip(center, center)
                                        2 -> {
                                            drawPip(margin, margin)
                                            drawPip(outer, outer)
                                        }
                                        3 -> {
                                            drawPip(margin, margin)
                                            drawPip(center, center)
                                            drawPip(outer, outer)
                                        }
                                        4 -> {
                                            drawPip(margin, margin)
                                            drawPip(outer, margin)
                                            drawPip(margin, outer)
                                            drawPip(outer, outer)
                                        }
                                        5 -> {
                                            drawPip(margin, margin)
                                            drawPip(outer, margin)
                                            drawPip(center, center)
                                            drawPip(margin, outer)
                                            drawPip(outer, outer)
                                        }
                                        6 -> {
                                            drawPip(margin, margin)
                                            drawPip(outer, margin)
                                            drawPip(margin, center)
                                            drawPip(outer, center)
                                            drawPip(margin, outer)
                                            drawPip(outer, outer)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Configuration for quantities
            ThreeDCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Select Dice Count", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { if (viewModel.selectDiceCount > 1) viewModel.selectDiceCount-- },
                            modifier = Modifier.testTag("dec_dice_btn")
                        ) {
                            Icon(Icons.Default.RemoveCircleOutline, "Decrement")
                        }
                        Text(
                            text = viewModel.selectDiceCount.toString(),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                        IconButton(
                            onClick = { if (viewModel.selectDiceCount < 4) viewModel.selectDiceCount++ },
                            modifier = Modifier.testTag("inc_dice_btn")
                        ) {
                            Icon(Icons.Default.AddCircleOutline, "Increment")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            ThreeDButton(
                onClick = { viewModel.rollDice() },
                enabled = !viewModel.isDiceRolling,
                testTagStr = "roll_dice_btn"
            ) {
                Text(
                    text = if (viewModel.isDiceRolling) "Tumbling Dice..." else "ROLL DICE",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * 7. SCREEN IMPLEMENTATION: YES / NO
 */
@Composable
fun YesNoScreen(viewModel: LuckyPickViewModel) {
    val isDark = isSystemInDarkTheme()

    ToolScreenScaffold(title = "Yes / No Oracle", toolId = LuckyPickViewModel.ID_YES_NO, viewModel = viewModel) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Yes/no plasma core drawing card
            ThreeDCard(modifier = Modifier.fillMaxWidth().height(180.dp)) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    val res = viewModel.yesNoDecisionResult
                    if (res == null) {
                        Text("Ready to judge", fontSize = 16.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = res.uppercase(),
                                fontSize = 48.sp,
                                fontWeight = FontWeight.Black,
                                color = if (res == "Yes") AccentCyan else Color.Red,
                                modifier = Modifier
                                    .testTag("yes_no_result_label")
                                    .drawBehind {
                                        drawCircle(
                                            color = (if (res == "Yes") AccentCyan else Color.Red).copy(alpha = 0.15f),
                                            radius = drawContext.size.width * 0.95f
                                        )
                                    }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Question typing box
            OutlinedTextField(
                value = viewModel.yesNoAskQuestionText,
                onValueChange = { viewModel.yesNoAskQuestionText = it },
                label = { Text("Ask your doubt question here... (Optional)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("yes_no_question_input"),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            ThreeDButton(
                onClick = { viewModel.startYesNoPicker() },
                enabled = !viewModel.isYesNoPicking,
                testTagStr = "pick_yes_no_btn"
            ) {
                Text(
                    text = if (viewModel.isYesNoPicking) "Judging..." else "SPEAK ORACLE ANSWER",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * 8. SCREEN IMPLEMENTATION: GIVEAWAY WINNER PICKER
 */
@Composable
fun GiveawayScreen(viewModel: LuckyPickViewModel) {
    val isDark = isSystemInDarkTheme()

    ToolScreenScaffold(title = "Winner Draw", toolId = LuckyPickViewModel.ID_GIVEAWAY, viewModel = viewModel) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            
            // Visual ticket output area
            ThreeDCard(modifier = Modifier.fillMaxWidth().height(185.dp)) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    val winners = viewModel.giveawayWinnersList
                    if (winners.isEmpty()) {
                        Text("Add candidates & draw", fontSize = 15.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.Celebration, "Winners celebrate icon", tint = Color(0xFFFBBF24), modifier = Modifier.size(36.dp))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Drawn Winners", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BlueSecondary)
                            Spacer(modifier = Modifier.height(6.dp))
                            
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(winners) { candidate ->
                                    Box(
                                        modifier = Modifier
                                            .border(1.dp, Color(0xFFFBBD23), RoundedCornerShape(8.dp))
                                            .background(Color(0xFFFEF3C7), RoundedCornerShape(8.dp))
                                            .padding(horizontal = 14.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = candidate,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFF92400E),
                                            fontSize = 16.sp,
                                            modifier = Modifier.testTag("giveaway_winner_item")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Fields inside Glassmorphism card
            GlassyCard {
                OutlinedTextField(
                    value = viewModel.giveawayInputText,
                    onValueChange = { viewModel.giveawayInputText = it },
                    label = { Text("Participants List (comma split)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(95.dp)
                        .testTag("giveaway_text_input"),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.height(14.dp))
                OutlinedTextField(
                    value = viewModel.giveawayWinnerRequiredCount,
                    onValueChange = { viewModel.giveawayWinnerRequiredCount = it },
                    label = { Text("Numbers of Winners to Pick") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("giveaway_count_input"),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            ThreeDButton(
                onClick = { viewModel.startGiveawayDrawing() },
                enabled = !viewModel.isGiveawayPicking,
                testTagStr = "trigger_giveaway_btn"
            ) {
                Text(
                    text = if (viewModel.isGiveawayPicking) "Drawing..." else "DRAW WINNERS",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * 9. SCREEN IMPLEMENTATION: TEAM MIXER
 */
@Composable
fun TeamGeneratorScreen(viewModel: LuckyPickViewModel) {
    val isDark = isSystemInDarkTheme()

    ToolScreenScaffold(title = "Team Mixer Generator", toolId = LuckyPickViewModel.ID_TEAM_GEN, viewModel = viewModel) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            
            // Render created teams as beautiful cards
            if (viewModel.teamOutcomeGroups.isNotEmpty()) {
                Text(
                    text = "Formed Roster Teams",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(modifier = Modifier.height(8.dp))
                
                // Show teams side-by-side or scrollable list
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    viewModel.teamOutcomeGroups.forEach { (index, players) ->
                        GlassyCard {
                            Text(
                                text = "TEAM $index",
                                fontWeight = FontWeight.Black,
                                color = BluePrimary,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = players.joinToString(", "),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color.White else TextPrimaryLight
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }

            GlassyCard {
                OutlinedTextField(
                    value = viewModel.teamPlayersText,
                    onValueChange = { viewModel.teamPlayersText = it },
                    label = { Text("Players list (comma-split)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(95.dp)
                        .testTag("team_players_input"),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.height(14.dp))
                OutlinedTextField(
                    value = viewModel.teamRequiredCountByNumber,
                    onValueChange = { viewModel.teamRequiredCountByNumber = it },
                    label = { Text("Numbers of Teams to Compose") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("team_count_input"),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            ThreeDButton(
                onClick = { viewModel.generateTeams() },
                enabled = !viewModel.isTeamGenerating,
                testTagStr = "generate_teams_btn"
            ) {
                Text(
                    text = if (viewModel.isTeamGenerating) "Mixing Teams..." else "GENERATE TEAMS",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * 10. SCREEN IMPLEMENTATION: LUCKY MYSTERY DRAW BOXES
 */
@Composable
fun LuckyDrawScreen(viewModel: LuckyPickViewModel) {
    val isDark = isSystemInDarkTheme()

    ToolScreenScaffold(title = "Lucky Mystery Boxes", toolId = LuckyPickViewModel.ID_LUCKY_DRAW, viewModel = viewModel) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            
            Text(
                text = "Tap on any Mystery Box to draw a reward card!",
                fontWeight = FontWeight.Medium,
                color = if (isDark) TextSecondaryDark else TextSecondaryLight,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Layout row matching 3 physical boxes
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                for (boxIdx in 0..2) {
                    val openedThisBox = viewModel.luckyDrawBoxOpened == boxIdx
                    
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { viewModel.selectMysteryBox(boxIdx) }
                    ) {
                        ThreeDCard(
                            glowColor = if (openedThisBox) AccentCyan else BluePrimary.copy(alpha = 0.1f)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)
                            ) {
                                // Dynamic 3D gift box drawing representation
                                Icon(
                                    imageVector = if (openedThisBox && !viewModel.isBoxOpening) Icons.Default.CardGiftcard else Icons.Default.Redeem,
                                    contentDescription = "Riddle Prize Box",
                                    tint = if (openedThisBox) AccentCyan else BluePrimary,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .rotate(if (viewModel.isBoxOpening && openedThisBox) (-10..10).random().toFloat() else 0f)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Box ${boxIdx + 1}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isDark) TextPrimaryDark else TextPrimaryLight
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Announcement card displaying the chosen prize
            ThreeDCard(modifier = Modifier.fillMaxWidth().height(150.dp)) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    val res = viewModel.drawWinnersResultStr
                    if (res == null) {
                        Text(
                            text = if (viewModel.isBoxOpening) "Opening box..." else "Tap a box to open",
                            color = Color.Gray,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Celebration, "Celebrate winner", tint = Color(0xFFFBBF24))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("REWARD COMMITTED", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AccentCyan)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = res,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isDark) Color.White else BluePrimary,
                                modifier = Modifier.testTag("mystery_draw_winner")
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Odds configurability box
            GlassyCard {
                Text(
                    text = "Configure Rewards & Weights",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = viewModel.luckyDrawInputItemsText,
                    onValueChange = { viewModel.luckyDrawInputItemsText = it },
                    label = { Text("Prizes (Format Name:Probability)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mystery_odd_input"),
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }
    }
}
