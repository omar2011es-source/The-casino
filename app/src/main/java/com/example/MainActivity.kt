package com.example

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.theme.MyApplicationTheme
import org.json.JSONObject

enum class AppRole(val title: String, val host: Boolean, val red: Boolean, val blue: Boolean) {
    HOST("الحكم", true, false, false),
    RED("الفريق الأحمر", false, true, false),
    BLUE("الفريق الأزرق", false, false, true),
    TWO_TEAMS("فريقين في جهاز واحد", false, true, true),
    LOCAL_ALL("لعب محلي (حكم + فريقين)", true, true, true)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "home",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("home") { HomeScreen(navController) }
                        composable("create_room") { CreateRoomScreen(navController) }
                        composable("join_room") { JoinRoomScreen(navController) }
                        composable("game/{roleName}") { backStackEntry ->
                            val roleName = backStackEntry.arguments?.getString("roleName") ?: AppRole.HOST.name
                            val role = AppRole.valueOf(roleName)
                            GameScreen(navController, role)
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        NetworkManager.stop()
    }
}

@Composable
fun HomeScreen(navController: NavController) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("كازينو الألعاب", style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(bottom = 48.dp))

        Button(
            onClick = { navController.navigate("create_room") },
            modifier = Modifier.fillMaxWidth().height(64.dp).padding(bottom = 16.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("إنشاء غرفة", fontSize = 20.sp)
        }

        Button(
            onClick = { navController.navigate("join_room") },
            modifier = Modifier.fillMaxWidth().height(64.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("الانضمام لغرفة", fontSize = 20.sp)
        }
    }
}

@Composable
fun CreateRoomScreen(navController: NavController) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("إنشاء غرفة", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(32.dp))
        Text("ما هو دورك في هذا الهاتف؟", fontSize = 20.sp, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(24.dp))

        AppRole.values().forEach { role ->
            Button(
                onClick = {
                    NetworkManager.startServer()
                    navController.navigate("game/${role.name}")
                },
                modifier = Modifier.fillMaxWidth().height(60.dp).padding(bottom = 8.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(role.title, fontSize = 18.sp)
            }
        }
    }
}

@Composable
fun JoinRoomScreen(navController: NavController) {
    var ip by remember { mutableStateOf("") }
    
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("الانضمام لغرفة", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = ip,
            onValueChange = { ip = it },
            label = { Text("رقم الغرفة (IP)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(32.dp))
        Text("ما هو دورك؟", fontSize = 20.sp, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(16.dp))

        AppRole.values().filter { it != AppRole.LOCAL_ALL }.forEach { role ->
            Button(
                onClick = {
                    if (ip.isNotBlank()) {
                        NetworkManager.connectClient(ip.trim())
                        navController.navigate("game/${role.name}")
                    }
                },
                modifier = Modifier.fillMaxWidth().height(60.dp).padding(bottom = 8.dp),
                enabled = ip.isNotBlank(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(role.title, fontSize = 18.sp)
            }
        }
    }
}

@Composable
fun GameScreen(navController: NavController, role: AppRole) {
    val state by NetworkManager.gameState.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        // Top Bar
        Surface(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(role.title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                if (NetworkManager.localIp.isNotEmpty() && NetworkManager.isServer) {
                    Text("رقم الغرفة: ${NetworkManager.localIp}", fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        if (state.winner != null) {
            WinnerView(state.winner!!)
        } else {
            if (role.host) {
                HostCategoriesRow()
            }

            Box(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.fillMaxSize()) {
                    if (role.host) {
                        Box(modifier = Modifier.weight(1f)) {
                            HostCentralView(state, role)
                        }
                    }

                    if (role.red || role.blue) {
                        BuzzerArea(role, state, modifier = Modifier.weight(1f))
                    }
                }
            }

            if (role.host) {
                HostBottomControls(state)
            }
        }
    }
}

@Composable
fun WinnerView(winner: String) {
    val teamName = if (winner == "RED") "الفريق الأحمر" else "الفريق الأزرق"
    val color = if (winner == "RED") Color.Red else Color.Blue
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("🎉 انتهت اللعبة 🎉", fontSize = 48.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(32.dp))
        Text("الفائز هو", fontSize = 24.sp)
        Text(teamName, fontSize = 48.sp, fontWeight = FontWeight.Bold, color = color)
        Spacer(modifier = Modifier.height(48.dp))
        Button(onClick = {
            NetworkManager.sendAction(JSONObject().apply { put("action", "NEW_GAME") })
        }) {
            Text("لعبة جديدة", fontSize = 24.sp)
        }
    }
}

@Composable
fun HostCategoriesRow() {
    LazyRow(
        modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.secondaryContainer).padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(Category.values()) { cat ->
            OutlinedButton(
                onClick = {
                    val q = QuestionsData.getRandomQuestion(cat)
                    NetworkManager.sendAction(JSONObject().apply {
                        put("action", "SELECT_QUESTION")
                        put("text", q.text)
                        put("answer", q.answer)
                        put("category", q.category.name)
                    })
                },
                colors = ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Text(cat.displayName, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun HostCentralView(state: GameState, role: AppRole) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        if (state.currentQuestion != null) {
            Card(modifier = Modifier.fillMaxWidth().weight(1f)) {
                Column(modifier = Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Text(state.currentQuestion!!.category.displayName, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    if (state.currentQuestion!!.category == Category.REVERSED_WORDS) {
                        Text("الكلمة المعكوسة (اقرأها للاعبين):", fontSize = 20.sp, color = Color.Gray, textAlign = TextAlign.Center)
                    }
                    Text(state.currentQuestion!!.text, fontSize = 32.sp, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, letterSpacing = if(state.currentQuestion!!.category == Category.REVERSED_WORDS) 4.sp else 0.sp)
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    Text("الإجابة:", color = Color.Gray)
                    Text(state.currentQuestion!!.answer, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                }
            }

            if (state.buzzedTeam != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🚨 ضغط الزر: ${if (state.buzzedTeam == "RED") "الفريق الأحمر" else "الفريق الأزرق"}", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("الوقت: ${state.timerRemaining} ثواني", fontSize = 24.sp, color = Color.Red, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Button(onClick = { NetworkManager.sendAction(JSONObject().apply { put("action", "JUDGE"); put("correct", true) }) }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))) {
                                Icon(Icons.Default.Check, contentDescription = null)
                                Text("صحيح")
                            }
                            Button(onClick = { NetworkManager.sendAction(JSONObject().apply { put("action", "JUDGE"); put("correct", false) }) }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF44336))) {
                                Icon(Icons.Default.Close, contentDescription = null)
                                Text("خاطئ")
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            OutlinedButton(onClick = { NetworkManager.sendAction(JSONObject().apply { put("action", "ADD_TIME") }) }) {
                                Text("+5 ثواني")
                            }
                            OutlinedButton(onClick = { NetworkManager.sendAction(JSONObject().apply { put("action", "CANCEL_BUZZ") }) }) {
                                Text("إلغاء الضغطة")
                            }
                        }
                    }
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("اختر قسماً من الأعلى لعرض سؤال", color = Color.Gray, fontSize = 18.sp)
            }
        }
    }
}

@Composable
fun HostBottomControls(state: GameState) {
    Surface(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("الأحمر: ${state.redScore}", fontWeight = FontWeight.Bold, color = Color.Red, fontSize = 18.sp)
                Row {
                    IconButton(onClick = { NetworkManager.sendAction(JSONObject().apply { put("action", "UPDATE_SCORE"); put("team", "RED"); put("delta", 1) }) }) { Text("+", fontSize = 24.sp) }
                    IconButton(onClick = { NetworkManager.sendAction(JSONObject().apply { put("action", "UPDATE_SCORE"); put("team", "RED"); put("delta", -1) }) }) { Text("-", fontSize = 24.sp) }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("الأزرق: ${state.blueScore}", fontWeight = FontWeight.Bold, color = Color.Blue, fontSize = 18.sp)
                Row {
                    IconButton(onClick = { NetworkManager.sendAction(JSONObject().apply { put("action", "UPDATE_SCORE"); put("team", "BLUE"); put("delta", 1) }) }) { Text("+", fontSize = 24.sp) }
                    IconButton(onClick = { NetworkManager.sendAction(JSONObject().apply { put("action", "UPDATE_SCORE"); put("team", "BLUE"); put("delta", -1) }) }) { Text("-", fontSize = 24.sp) }
                }
            }
        }
    }
}

@Composable
fun BuzzerArea(role: AppRole, state: GameState, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        if (role.red) {
            BuzzerButton(
                team = "RED",
                color = Color.Red,
                score = state.redScore,
                state = state,
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }
        if (role.blue) {
            BuzzerButton(
                team = "BLUE",
                color = Color.Blue,
                score = state.blueScore,
                state = state,
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }
    }
}

@Composable
fun BuzzerButton(team: String, color: Color, score: Int, state: GameState, modifier: Modifier) {
    val isBuzzed = state.buzzedTeam == team
    val otherBuzzed = state.buzzedTeam != null && state.buzzedTeam != team
    val canBuzz = state.currentQuestion != null && state.buzzedTeam == null

    val containerColor = when {
        isBuzzed -> color
        otherBuzzed -> Color.Gray
        canBuzz -> color.copy(alpha = 0.8f)
        else -> Color.DarkGray
    }

    Button(
        onClick = {
            if (canBuzz) {
                NetworkManager.sendAction(JSONObject().apply { put("action", "BUZZ"); put("team", team) })
            }
        },
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(containerColor = containerColor, disabledContainerColor = containerColor),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text("نقاط: $score", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            if (isBuzzed) {
                Text(state.timerRemaining.toString(), fontSize = 64.sp, fontWeight = FontWeight.Bold)
            } else if (otherBuzzed) {
                Text("مغلق", fontSize = 32.sp)
            } else {
                Text(if (team == "RED") "أحمر" else "أزرق", fontSize = 48.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
