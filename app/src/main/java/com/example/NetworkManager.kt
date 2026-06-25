package com.example

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.Inet4Address
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.ConcurrentHashMap

data class GameState(
    val redScore: Int = 0,
    val blueScore: Int = 0,
    val currentQuestion: Question? = null,
    val buzzedTeam: String? = null, // "RED" or "BLUE"
    val timerRemaining: Int = 10,
    val winner: String? = null
) {
    fun toJson(): String {
        val json = JSONObject()
        json.put("redScore", redScore)
        json.put("blueScore", blueScore)
        if (currentQuestion != null) {
            val qJson = JSONObject()
            qJson.put("text", currentQuestion.text)
            qJson.put("answer", currentQuestion.answer)
            qJson.put("category", currentQuestion.category.name)
            json.put("currentQuestion", qJson)
        }
        json.put("buzzedTeam", buzzedTeam ?: JSONObject.NULL)
        json.put("timerRemaining", timerRemaining)
        json.put("winner", winner ?: JSONObject.NULL)
        return json.toString()
    }

    companion object {
        fun fromJson(str: String): GameState {
            val json = JSONObject(str)
            var currentQuestion: Question? = null
            if (json.has("currentQuestion") && !json.isNull("currentQuestion")) {
                val qJson = json.getJSONObject("currentQuestion")
                currentQuestion = Question(
                    text = qJson.getString("text"),
                    answer = qJson.getString("answer"),
                    category = Category.valueOf(qJson.getString("category"))
                )
            }
            return GameState(
                redScore = json.optInt("redScore", 0),
                blueScore = json.optInt("blueScore", 0),
                currentQuestion = currentQuestion,
                buzzedTeam = if (json.isNull("buzzedTeam")) null else json.getString("buzzedTeam"),
                timerRemaining = json.optInt("timerRemaining", 10),
                winner = if (json.isNull("winner")) null else json.getString("winner")
            )
        }
    }
}

object NetworkManager {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var serverSocket: ServerSocket? = null
    private var clientSocket: Socket? = null
    private var clientWriter: PrintWriter? = null
    
    private val clients = ConcurrentHashMap<Socket, PrintWriter>()
    
    private val _gameState = MutableStateFlow(GameState())
    val gameState = _gameState.asStateFlow()
    
    var localIp: String = ""
    var isServer = false
    
    private var timerJob: Job? = null

    fun getLocalIpAddress(): String {
        try {
            val interfaces = NetworkInterface.getNetworkInterfaces()
            for (intf in interfaces) {
                val addrs = intf.inetAddresses
                for (addr in addrs) {
                    if (!addr.isLoopbackAddress && addr is Inet4Address) {
                        return addr.hostAddress ?: ""
                    }
                }
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
        return "127.0.0.1"
    }

    fun startServer() {
        isServer = true
        localIp = getLocalIpAddress()
        _gameState.value = GameState()
        
        scope.launch {
            try {
                serverSocket?.close()
                serverSocket = ServerSocket(8080)
                while (isActive) {
                    val socket = serverSocket!!.accept()
                    val writer = PrintWriter(socket.getOutputStream(), true)
                    clients[socket] = writer
                    
                    writer.println(_gameState.value.toJson())
                    
                    scope.launch {
                        try {
                            val reader = BufferedReader(InputStreamReader(socket.getInputStream()))
                            while (isActive) {
                                val line = reader.readLine() ?: break
                                handleAction(line)
                            }
                        } catch (e: Exception) {
                        } finally {
                            clients.remove(socket)
                            socket.close()
                        }
                    }
                }
            } catch (e: Exception) {}
        }
    }

    fun connectClient(ip: String) {
        isServer = false
        localIp = ip
        scope.launch {
            try {
                clientSocket?.close()
                clientSocket = Socket(ip, 8080)
                clientWriter = PrintWriter(clientSocket!!.getOutputStream(), true)
                
                val reader = BufferedReader(InputStreamReader(clientSocket!!.getInputStream()))
                while (isActive) {
                    val line = reader.readLine() ?: break
                    _gameState.value = GameState.fromJson(line)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun sendAction(actionJson: JSONObject) {
        if (isServer) {
            handleAction(actionJson.toString())
        } else {
            scope.launch {
                clientWriter?.println(actionJson.toString())
            }
        }
    }

    private fun handleAction(actionStr: String) {
        try {
            val json = JSONObject(actionStr)
            val action = json.getString("action")
            
            val currentState = _gameState.value
            
            var newState = currentState
            
            when (action) {
                "BUZZ" -> {
                    if (newState.buzzedTeam == null && newState.currentQuestion != null && newState.winner == null) {
                        newState = newState.copy(
                            buzzedTeam = json.getString("team"),
                            timerRemaining = 10
                        )
                        _gameState.value = newState
                        broadcastState()
                        startTimer()
                        return
                    }
                }
                "SELECT_QUESTION" -> {
                    val q = Question(
                        json.getString("text"),
                        json.getString("answer"),
                        Category.valueOf(json.getString("category"))
                    )
                    newState = newState.copy(currentQuestion = q, buzzedTeam = null, timerRemaining = 10)
                    stopTimer()
                }
                "JUDGE" -> {
                    val correct = json.getBoolean("correct")
                    val team = newState.buzzedTeam
                    if (team != null) {
                        stopTimer()
                        if (correct) {
                            if (team == "RED") newState = newState.copy(redScore = newState.redScore + 1)
                            if (team == "BLUE") newState = newState.copy(blueScore = newState.blueScore + 1)
                            newState = newState.copy(buzzedTeam = null, currentQuestion = null)
                        } else {
                            if (team == "RED") newState = newState.copy(redScore = newState.redScore - 1)
                            if (team == "BLUE") newState = newState.copy(blueScore = newState.blueScore - 1)
                            newState = newState.copy(buzzedTeam = null)
                        }
                    }
                }
                "CANCEL_BUZZ" -> {
                    newState = newState.copy(buzzedTeam = null, timerRemaining = 10)
                    stopTimer()
                }
                "UPDATE_SCORE" -> {
                    val team = json.getString("team")
                    val delta = json.getInt("delta")
                    if (team == "RED") newState = newState.copy(redScore = newState.redScore + delta)
                    if (team == "BLUE") newState = newState.copy(blueScore = newState.blueScore + delta)
                }
                "ADD_TIME" -> {
                    newState = newState.copy(timerRemaining = newState.timerRemaining + 5)
                }
                "NEW_GAME" -> {
                    newState = GameState()
                    stopTimer()
                }
            }
            
            if (newState.redScore >= 10) newState = newState.copy(winner = "RED")
            if (newState.blueScore >= 10) newState = newState.copy(winner = "BLUE")
            
            _gameState.value = newState
            broadcastState()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = scope.launch {
            while (isActive) {
                delay(1000)
                val current = _gameState.value
                if (current.buzzedTeam != null && current.timerRemaining > 0 && current.winner == null) {
                    val newTime = current.timerRemaining - 1
                    var newState = current.copy(timerRemaining = newTime)
                    if (newTime <= 0) {
                        // Timeout
                        if (newState.buzzedTeam == "RED") newState = newState.copy(redScore = newState.redScore - 1)
                        if (newState.buzzedTeam == "BLUE") newState = newState.copy(blueScore = newState.blueScore - 1)
                        newState = newState.copy(buzzedTeam = null)
                        
                        if (newState.redScore >= 10) newState = newState.copy(winner = "RED")
                        if (newState.blueScore >= 10) newState = newState.copy(winner = "BLUE")
                    }
                    _gameState.value = newState
                    broadcastState()
                    if (newTime <= 0) break
                } else {
                    break
                }
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
    }

    private fun broadcastState() {
        val stateJson = _gameState.value.toJson()
        clients.values.forEach { 
            try { it.println(stateJson) } catch (e: Exception) {}
        }
    }

    fun stop() {
        timerJob?.cancel()
        try { serverSocket?.close() } catch(e: Exception){}
        try { clientSocket?.close() } catch(e: Exception){}
    }
}
