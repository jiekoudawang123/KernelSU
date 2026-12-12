package me.weishu.kernelsu.ui

import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                var isVerified by remember { mutableStateOf(false) }
                var inputKey by remember { mutableStateOf("") }
                var statusMsg by remember { mutableStateOf("") }
                var isLoading by remember { mutableStateOf(false) }
                val coroutineScope = rememberCoroutineScope()

                if (!isVerified) {
                    // === 卡密验证界面 ===
                    Column(
                        modifier = Modifier.fillMaxSize().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(text = "NIGHT", style = MaterialTheme.typography.displayMedium)
                        Text(text = "独立卡密验证", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(32.dp))
                        
                        OutlinedTextField(
                            value = inputKey,
                            onValueChange = { inputKey = it },
                            label = { Text("Night 卡密") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Button(
                            onClick = {
                                isLoading = true
                                coroutineScope.launch {
                                    val result = verifyCardKey(inputKey)
                                    isVerified = result.first
                                    statusMsg = result.second
                                    isLoading = false
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !isLoading
                        ) {
                            if (isLoading) Text("验证中...") else Text("激活并进入")
                        }
                        if (statusMsg.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(text = statusMsg, color = MaterialTheme.colorScheme.error)
                        }
                    }
                } else {
                    // === 验证成功后的界面 ===
                    // 注意：这里为了测试，做成了简易的成功页。
                    // 如果你要真正的KSU主界面，后续需要把原版界面的代码放回这里。
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("验证成功！欢迎进入借口。", style = MaterialTheme.typography.titleLarge)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("（KSU 主界面已被隐藏，请重启 APP）")
                    }
                }
            }
        }
    }

    // === 网络验证逻辑（连接 Supabase） ===
    private suspend fun verifyCardKey(key: String): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        if (key.isBlank()) return@withContext Pair(false, "卡密不能为空")
        
        val supabaseUrl = "https://zwztppzesngwqvpujhoe.supabase.co"
        val supabaseAnonKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Inp3enRwcHplc25nd3F2cHVqaG9lIiwicm9sZSI6ImFub24iLCJpYXQiOjE3OTcwNDEzMzYsImV4cCI6MjExMjYxNzMzNn0.jGRusORrQS26zZNFVpsdu2A2NSXuLD1j0B1Szv2vg7w"
        
        val deviceId = Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID)
        
        try {
            // 查询 Supabase 表
            val url = URL("$supabaseUrl/rest/v1/activation_keys?card_key=eq.$key")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.setRequestProperty("apikey", supabaseAnonKey)
            conn.setRequestProperty("Authorization", "Bearer $supabaseAnonKey")
            conn.setRequestProperty("Content-Type", "application/json")
            
            if (conn.responseCode == 200) {
                val response = conn.inputStream.bufferedReader().readText()
                val jsonArray = JSONArray(response)
                
                if (jsonArray.length() > 0) {
                    val record = jsonArray.getJSONObject(0)
                    val boundDevice = record.optString("device_id", "")
                    
                    if (boundDevice.isEmpty()) {
                        return@withContext Pair(true, "激活成功！")
                    } else if (boundDevice == deviceId) {
                        return@withContext Pair(true, "设备验证通过！")
                    } else {
                        return@withContext Pair(false, "该卡密已绑定其他设备")
                    }
                } else {
                    return@withContext Pair(false, "卡密不存在，请检查后重试")
                }
            } else {
                return@withContext Pair(false, "网络请求失败: ${conn.responseCode}")
            }
        } catch (e: Exception) {
            return@withContext Pair(false, "网络异常: ${e.message}")
        }
    }
}
