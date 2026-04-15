package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.MyApplicationTheme
import kotlinx.coroutines.delay
import kotlin.math.sqrt
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Color(0xFFF5F5F5)
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
                        ScratchCardGame()
                    }
                }
            }
        }
    }
}

// --- Multi-language Support ---
enum class Language {
    TRADITIONAL_CHINESE, ENGLISH, SIMPLIFIED_CHINESE
}

data class Translatables(
    val title: String,
    val startBtn: String,
    val balance: String,
    val brushSize: String,
    val brushLabels: List<String>,
    val buyTicket: String,
    val reveal: String,
    val collect: String,
    val gameOver: String,
    val restart: String,
    val prompt: String,
    val winningSymbolsHint: String,
    val userSymbols: String,
    val directBonus: String,
    val totalPrize: String,
    val none: String,
    val bankruptMsg: String,
    val achUnlocked: String
)

val translations = mapOf(
    Language.TRADITIONAL_CHINESE to Translatables(
        title = "幸運刮刮樂", startBtn = "開始遊戲", balance = "我的餘額", brushSize = "刷子大小",
        brushLabels = listOf("小", "中", "巨無霸"), buyTicket = "購買彩票", reveal = "直接揭曉",
        collect = "領取獎金並繼續", gameOver = "餘額不足！", restart = "重新開始",
        prompt = "購買一張彩票開始遊戲", winningSymbolsHint = "中獎符號 (出現3次即中獎)",
        userSymbols = "您的符號", directBonus = "直接獎金", totalPrize = "總獎金", none = "無",
        bankruptMsg = "看來運氣用完了，要再試一次嗎？", achUnlocked = "解鎖成就！"
    ),
    Language.ENGLISH to Translatables(
        title = "Lucky Scratch", startBtn = "Start Game", balance = "Balance", brushSize = "Brush Size",
        brushLabels = listOf("S", "M", "XL"), buyTicket = "Buy Ticket", reveal = "Reveal All",
        collect = "Collect & Next", gameOver = "Bankrupt!", restart = "Restart",
        prompt = "Buy a ticket to start", winningSymbolsHint = "Winning Symbols (Need 3)",
        userSymbols = "Your Symbols", directBonus = "Direct Bonus", totalPrize = "Total Prize", none = "None",
        bankruptMsg = "Out of luck? Try again!", achUnlocked = "Achievement Unlocked!"
    ),
    Language.SIMPLIFIED_CHINESE to Translatables(
        title = "幸运刮刮乐", startBtn = "开始游戏", balance = "我的余额", brushSize = "刷子大小",
        brushLabels = listOf("小", "中", "巨无霸"), buyTicket = "购买彩票", reveal = "直接揭晓",
        collect = "领取奖金并继续", gameOver = "余额不足！", restart = "重新开始",
        prompt = "购买一张彩票开始游戏", winningSymbolsHint = "中奖符号 (出现3次即中奖)",
        userSymbols = "您的符号", directBonus = "直接奖金", totalPrize = "总奖金", none = "无",
        bankruptMsg = "看来运气用完了，要再试一次吗？", achUnlocked = "解锁成就！"
    )
)

// --- Achievement System ---
data class Achievement(
    val id: String,
    val icon: String,
    val title: Map<Language, String>,
    val description: Map<Language, String>
)

val allAchievements = listOf(
    Achievement("first_win", "🎉", 
        mapOf(Language.TRADITIONAL_CHINESE to "初露鋒芒", Language.ENGLISH to "First Blood", Language.SIMPLIFIED_CHINESE to "初露锋芒"),
        mapOf(Language.TRADITIONAL_CHINESE to "獲得第一次中獎", Language.ENGLISH to "Win for the first time", Language.SIMPLIFIED_CHINESE to "获得第一次中奖")),
    Achievement("big_win", "💰", 
        mapOf(Language.TRADITIONAL_CHINESE to "大發橫財", Language.ENGLISH to "Big Win", Language.SIMPLIFIED_CHINESE to "大发横财"),
        mapOf(Language.TRADITIONAL_CHINESE to "單張獎金超過 200 元", Language.ENGLISH to "Single prize over $200", Language.SIMPLIFIED_CHINESE to "单张奖金超过 200 元")),
    Achievement("bankrupt", "💸", 
        mapOf(Language.TRADITIONAL_CHINESE to "千金散盡", Language.ENGLISH to "Broke", Language.SIMPLIFIED_CHINESE to "千金散尽"),
        mapOf(Language.TRADITIONAL_CHINESE to "體驗一次破產", Language.ENGLISH to "Go bankrupt once", Language.SIMPLIFIED_CHINESE to "体验一次破产")),
    Achievement("loyal_player", "🎖️", 
        mapOf(Language.TRADITIONAL_CHINESE to "忠實玩家", Language.ENGLISH to "Loyal Player", Language.SIMPLIFIED_CHINESE to "忠实玩家"),
        mapOf(Language.TRADITIONAL_CHINESE to "累積購買 10 張彩票", Language.ENGLISH to "Buy 10 tickets", Language.SIMPLIFIED_CHINESE to "累积购买 10 张彩票"))
)

enum class GameState { START, PLAYING }

@Composable
fun ScratchCardGame() {
    var gameState by remember { mutableStateOf(GameState.START) }
    var lang by remember { mutableStateOf(Language.TRADITIONAL_CHINESE) }
    val t = translations[lang]!!

    var userMoney by remember { mutableStateOf(200) }
    var selectedDenomination by remember { mutableStateOf(Denomination.D20) }
    var selectedBrush by remember { mutableStateOf(BrushSize.MEDIUM) }
    var cardData by remember { mutableStateOf<ScratchCardData?>(null) }
    var key by remember { mutableStateOf(0) }
    var isRevealed by remember { mutableStateOf(false) }
    var showWinEffect by remember { mutableStateOf(false) }

    // Achievements stats
    var unlockedAchievements by remember { mutableStateOf(setOf<String>()) }
    var currentAchievement by remember { mutableStateOf<Achievement?>(null) }
    var ticketsBoughtCount by remember { mutableStateOf(0) }

    fun unlock(id: String) {
        if (id !in unlockedAchievements) {
            unlockedAchievements = unlockedAchievements + id
            currentAchievement = allAchievements.find { it.id == id }
        }
    }

    if (gameState == GameState.START) {
        StartScreen(lang, { lang = it }, { gameState = GameState.PLAYING })
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. Header
            Surface(shadowElevation = 4.dp, color = Color.White, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(text = t.balance, fontSize = 12.sp, color = Color.Gray)
                        Text(text = "$$userMoney", fontSize = 28.sp, fontWeight = FontWeight.Black, color = Color(0xFF2E7D32))
                    }
                    Text(text = t.title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }

            // 2. Main Game Area
            Box(modifier = Modifier.weight(1f).fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                if (cardData != null) {
                    ScratchCard(isRevealed, key, selectedBrush.size, Modifier.fillMaxHeight().aspectRatio(0.7f, true), { 
                        isRevealed = true 
                        if (cardData!!.totalPrize > 0) showWinEffect = true
                    }) {
                        ScratchCardContent(cardData!!, t, isRevealed)
                    }
                } else {
                    Card(modifier = Modifier.fillMaxHeight().aspectRatio(0.7f, true), colors = CardDefaults.cardColors(containerColor = Color(0xFFE0E0E0)), shape = RoundedCornerShape(16.dp)) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(t.prompt, color = Color.Gray, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // 3. Control Panel
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        Text(t.brushSize + "：", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        BrushSize.values().forEachIndexed { index, b ->
                            Box(modifier = Modifier.padding(horizontal = 6.dp).size(44.dp).clip(CircleShape).background(if (selectedBrush == b) MaterialTheme.colorScheme.primary else Color(0xFFF0F0F0)).clickable { selectedBrush = b }, contentAlignment = Alignment.Center) {
                                Text(t.brushLabels[index], color = if (selectedBrush == b) Color.White else Color.Black, fontSize = 11.sp)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Denomination.values().forEach { d ->
                            val isSelected = selectedDenomination == d
                            Button(onClick = { selectedDenomination = d }, colors = ButtonDefaults.buttonColors(containerColor = if (isSelected) Color(0xFFFFA000) else Color(0xFFEEEEEE), contentColor = if (isSelected) Color.White else Color.Black), modifier = Modifier.weight(1f).height(40.dp), shape = RoundedCornerShape(8.dp), contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)) {
                                Text(text = d.label, fontSize = 12.sp)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    if (cardData == null) {
                        Button(onClick = {
                            if (userMoney >= selectedDenomination.value) {
                                userMoney -= selectedDenomination.value
                                cardData = generateCard(selectedDenomination)
                                isRevealed = false
                                showWinEffect = false
                                key++
                                ticketsBoughtCount++
                                if (ticketsBoughtCount >= 10) unlock("loyal_player")
                            }
                        }, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(12.dp), enabled = userMoney >= selectedDenomination.value) {
                            Text("${t.buyTicket} (${selectedDenomination.label})", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(onClick = {
                            if (isRevealed) {
                                val prize = cardData!!.totalPrize
                                if (prize > 0) unlock("first_win")
                                if (prize >= 200) unlock("big_win")
                                userMoney += prize
                                cardData = null
                                isRevealed = false
                                showWinEffect = false
                            } else {
                                isRevealed = true
                                if (cardData!!.totalPrize > 0) showWinEffect = true
                            }
                        }, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = if (isRevealed) Color(0xFF2E7D32) else Color(0xFFD32F2F))) {
                            Text(if (isRevealed) t.collect else t.reveal, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // --- Overlays (Top-most layers) ---

        if (showWinEffect) {
            WinConfetti()
        }

        // Game Over Overlay
        if (userMoney <= 0 && cardData == null) {
            unlock("bankrupt")
            GameOverScreen(t) {
                userMoney = 200
                cardData = null
                isRevealed = false
            }
        }

        // Achievement Notification (放在最後確保在最頂層)
        AchievementBanner(currentAchievement, lang, t) { currentAchievement = null }
    }
}

@Composable
fun WinConfetti() {
    val infiniteTransition = rememberInfiniteTransition(label = "confetti")
    
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val width = maxWidth
        val height = maxHeight
        
        val particles = remember {
            List(30) {
                val startX = Random.nextFloat()
                val delay = Random.nextInt(0, 1500)
                val duration = Random.nextInt(2500, 4500)
                val size = Random.nextInt(20, 35)
                val emoji = listOf("🎊", "🎉", "✨", "💰", "🧧", "⭐").random()
                ParticleData(startX, delay, duration, size, emoji)
            }
        }

        particles.forEach { particle ->
            val yPos by infiniteTransition.animateFloat(
                initialValue = -100f,
                targetValue = height.value + 100f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = particle.duration, delayMillis = particle.delay, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "yPos"
            )
            
            val rotation by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 1500, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "rotation"
            )

            Text(
                text = particle.emoji,
                fontSize = particle.size.sp,
                modifier = Modifier
                    .offset(x = (particle.startX * width.value).dp, y = yPos.dp)
                    .graphicsLayer(rotationZ = rotation)
            )
        }
    }
}

data class ParticleData(val startX: Float, val delay: Int, val duration: Int, val size: Int, val emoji: String)

@Composable
fun StartScreen(currentLang: Language, onLangChange: (Language) -> Unit, onStart: () -> Unit) {
    val t = translations[currentLang]!!
    Column(modifier = Modifier.fillMaxSize().background(Color.White), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text("🧧", fontSize = 100.sp)
        Text(t.title, fontSize = 36.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(48.dp))
        
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Language.values().forEach { lang ->
                val label = when(lang) {
                    Language.TRADITIONAL_CHINESE -> "繁體"
                    Language.ENGLISH -> "EN"
                    Language.SIMPLIFIED_CHINESE -> "简体"
                }
                Button(onClick = { onLangChange(lang) }, colors = ButtonDefaults.buttonColors(containerColor = if (currentLang == lang) MaterialTheme.colorScheme.primary else Color.LightGray)) {
                    Text(label)
                }
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        Button(onClick = onStart, modifier = Modifier.width(200.dp).height(56.dp), shape = RoundedCornerShape(28.dp)) {
            Text(t.startBtn, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun AchievementBanner(achievement: Achievement?, lang: Language, t: Translatables, onDismiss: () -> Unit) {
    AnimatedVisibility(visible = achievement != null, enter = slideInVertically { -it } + fadeIn(), exit = slideOutVertically { -it } + fadeOut()) {
        if (achievement != null) {
            LaunchedEffect(achievement) {
                delay(3000)
                onDismiss()
            }
            Surface(modifier = Modifier.fillMaxWidth().padding(16.dp), color = Color(0xFF323232), shape = RoundedCornerShape(12.dp), shadowElevation = 8.dp) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(achievement.icon, fontSize = 32.sp)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(t.achUnlocked, color = Color(0xFFFFA000), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(achievement.title[lang]!!, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(achievement.description[lang]!!, color = Color.LightGray, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun GameOverScreen(t: Translatables, onRestart: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.8f)), contentAlignment = Alignment.Center) {
        Card(modifier = Modifier.padding(32.dp), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(modifier = Modifier.padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("💸", fontSize = 64.sp)
                Text(t.gameOver, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))
                Text(t.bankruptMsg, textAlign = TextAlign.Center, color = Color.Gray)
                Spacer(modifier = Modifier.height(24.dp))
                Button(onClick = onRestart, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                    Text("${t.restart} ($200)")
                }
            }
        }
    }
}

enum class Denomination(val value: Int, val label: String) {
    D5(5, "5元"), D10(10, "10元"), D20(20, "20元"), D30(30, "30元"), D50(50, "50元")
}

enum class BrushSize(val size: Float, val label: String) {
    SMALL(30f, "小"), MEDIUM(75f, "中"), LARGE(350f, "巨無霸")
}

enum class ScratchSymbol(val emoji: String, val isSpecial: Boolean = false) {
    COIN("💰"), STAR("⭐"), FIRE("🔥"), TREASURE("🎁"),
    DIAMOND("💎"), LUCKY_SEVEN("7️⃣"), CROWN("👑"), BELL("🔔"),
    X2("×2", true), X5("×5", true), WIN("🧧", true);

    companion object {
        fun randomNormal() = values().filter { !it.isSpecial }.random()
    }
}

data class WinningSymbolInfo(val symbol: ScratchSymbol, val amount: Int)

data class ScratchCardData(
    val denomination: Denomination,
    val winningSymbols: List<WinningSymbolInfo>,
    val userSymbols: List<ScratchSymbol>,
    val directBonus: Int = 0,
    val multiplier: Int = 1,
    val totalPrize: Int = 0
)

@Composable
fun ScratchCard(isRevealed: Boolean, key: Int, brushSize: Float, modifier: Modifier = Modifier, onScratchedEnough: () -> Unit, baseContent: @Composable () -> Unit) {
    var currentPath by remember(key) { mutableStateOf(Path()) }
    val movedPath = remember(key) { Path() }
    val gridRows = 15
    val gridCols = 15
    val scratchedCells = remember(key) { mutableStateListOf<Boolean>().apply { repeat(gridRows * gridCols) { add(false) } } }

    Card(modifier = modifier, shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)) {
        Box(modifier = Modifier.fillMaxSize()) {
            baseContent()
            if (!isRevealed) {
                Canvas(modifier = Modifier.fillMaxSize().pointerInput(key, brushSize) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            val position = event.changes.first().position
                            if (event.changes.first().pressed) {
                                if (movedPath.isEmpty) movedPath.moveTo(position.x, position.y)
                                else movedPath.lineTo(position.x, position.y)
                                currentPath = Path().apply { addPath(movedPath) }
                                val cellW = size.width / gridCols
                                val cellH = size.height / gridRows
                                val radiusInCells = (brushSize / 2) / cellW
                                val centerX = (position.x / cellW).toInt()
                                val centerY = (position.y / cellH).toInt()
                                for (r in (centerY - radiusInCells.toInt())..(centerY + radiusInCells.toInt())) {
                                    for (c in (centerX - radiusInCells.toInt())..(centerX + radiusInCells.toInt())) {
                                        if (r in 0 until gridRows && c in 0 until gridCols) {
                                            val dist = sqrt(((r - centerY) * (r - centerY) + (c - centerX) * (c - centerX)).toDouble())
                                            if (dist <= radiusInCells) { scratchedCells[r * gridCols + c] = true }
                                        }
                                    }
                                }
                                if (scratchedCells.count { it }.toFloat() / (gridRows * gridCols) > 0.6f) { onScratchedEnough() }
                            }
                        }
                    }
                }) {
                    val canvasWidth = size.width
                    val canvasHeight = size.height
                    with(drawContext.canvas.nativeCanvas) {
                        val checkPoint = saveLayer(0f, 0f, canvasWidth, canvasHeight, null)
                        drawRect(color = Color(0xFFBDBDBD))
                        drawPath(path = currentPath, color = Color.Transparent, style = Stroke(width = brushSize, cap = StrokeCap.Round, join = StrokeJoin.Round), blendMode = BlendMode.Clear)
                        restoreToCount(checkPoint)
                    }
                }
            }
        }
    }
}

@Composable
fun ScratchCardContent(data: ScratchCardData, t: Translatables, isRevealed: Boolean = false) {
    val infiniteTransition = rememberInfiniteTransition(label = "prize_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(600),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    val scale = if (isRevealed && data.totalPrize > 0) pulseScale else 1f

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFFFF9C4)).padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = "${data.denomination.label} ${t.title}", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD32F2F))
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color(0xFFFFD54F), thickness = 2.dp)
        Text(t.winningSymbolsHint, fontSize = 12.sp, color = Color.Gray)
        Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            data.winningSymbols.forEach { info ->
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 8.dp)) {
                    SymbolItem(symbol = info.symbol, size = 44)
                    Text("$${info.amount}", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color(0xFFFFD54F), thickness = 2.dp)
        Text(t.userSymbols, fontSize = 12.sp, color = Color.Gray)
        Box(modifier = Modifier.weight(1f)) {
            LazyVerticalGrid(columns = GridCells.Fixed(3), modifier = Modifier.fillMaxSize(), userScrollEnabled = false) {
                items(data.userSymbols) { symbol ->
                    val isMatch = data.winningSymbols.any { it.symbol == symbol } && data.userSymbols.count { it == symbol } >= 3
                    SymbolItem(symbol = symbol, size = 48, isWinning = isMatch || symbol.isSpecial)
                }
            }
        }
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color(0xFFFFD54F))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text(t.directBonus, fontSize = 12.sp, color = Color.Gray)
                Text(text = if (data.directBonus > 0) "$${data.directBonus}" else t.none, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF388E3C))
            }
            if (data.multiplier > 1) {
                Box(modifier = Modifier.size(40.dp).background(Color.Red, CircleShape), contentAlignment = Alignment.Center) {
                    Text("x${data.multiplier}", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
            Column(horizontalAlignment = Alignment.End, modifier = Modifier.graphicsLayer(scaleX = scale, scaleY = scale)) {
                Text(t.totalPrize, fontSize = 12.sp, color = Color.Gray)
                Text(text = if (data.totalPrize > 0) "$${data.totalPrize}" else "$0", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Color(0xFFD32F2F))
            }
        }
    }
}

@Composable
fun SymbolItem(symbol: ScratchSymbol, size: Int, isWinning: Boolean = false) {
    Box(modifier = Modifier.padding(4.dp).size(size.dp).background(if (isWinning) Color(0xFFFFEB3B) else Color.White, RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
        Text(text = symbol.emoji, fontSize = (size * 0.6).sp)
    }
}

fun generateCard(denomination: Denomination): ScratchCardData {
    val randomVal = Random.nextInt(10000)
    val winningSymbolsBase = ScratchSymbol.values().filter { !it.isSpecial }.shuffled().take(3)
    val userSymbols = mutableListOf<ScratchSymbol>()
    var prizeAmount = 0
    var directBonus = 0
    var multiplier = 1

    val (jackpotProb, bigProb, midProb, smallProb) = when (denomination) {
        Denomination.D5 -> listOf(8, 160, 800, 2000)
        Denomination.D10 -> listOf(6, 240, 960, 1600)
        Denomination.D20 -> listOf(4, 320, 1200, 1440)
        Denomination.D30 -> listOf(2, 400, 1200, 1200)
        Denomination.D50 -> listOf(1, 480, 1200, 960)
    }

    when {
        randomVal < jackpotProb -> prizeAmount = denomination.value * 25
        randomVal < jackpotProb + bigProb -> prizeAmount = denomination.value * Random.nextInt(5, 11)
        randomVal < jackpotProb + bigProb + midProb -> prizeAmount = denomination.value * Random.nextInt(2, 4)
        randomVal < jackpotProb + bigProb + midProb + smallProb -> prizeAmount = denomination.value
    }

    val winningInfos = winningSymbolsBase.map { WinningSymbolInfo(it, 0) }.toMutableList()
    if (prizeAmount > 0) {
        val winType = Random.nextInt(10)
        when {
            winType < 6 -> {
                val winIdx = Random.nextInt(3)
                winningInfos[winIdx] = winningInfos[winIdx].copy(amount = prizeAmount)
                repeat(3) { userSymbols.add(winningInfos[winIdx].symbol) }
            }
            winType < 8 -> {
                directBonus = prizeAmount
                userSymbols.add(ScratchSymbol.WIN)
            }
            else -> {
                multiplier = if (Random.nextBoolean()) 2 else 5
                val base = prizeAmount / multiplier
                if (base > 0) {
                    val winIdx = Random.nextInt(3)
                    winningInfos[winIdx] = winningInfos[winIdx].copy(amount = base)
                    repeat(3) { userSymbols.add(winningInfos[winIdx].symbol) }
                } else directBonus = prizeAmount
                userSymbols.add(if (multiplier == 2) ScratchSymbol.X2 else ScratchSymbol.X5)
            }
        }
    }

    while (userSymbols.size < 9) {
        val sym = ScratchSymbol.randomNormal()
        if (userSymbols.count { it == sym } < 2) userSymbols.add(sym)
    }
    userSymbols.shuffle()

    return ScratchCardData(denomination, winningInfos, userSymbols, directBonus, multiplier, prizeAmount)
}
