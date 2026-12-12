package me.weishu.kernelsu.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // 使用最基础的主题，确保不报错
            MaterialTheme {
                var isVerified by remember { mutableStateOf(false) }
                var inputKey by remember { mutableStateOf("") }
                var statusMsg by remember { mutableStateOf("") }

                if (!isVerified) {
                    // === 卡密验证界面 ===
                    Column(
                        modifier = Modifier.fillMaxSize().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(text = "借口", style = MaterialTheme.typography.displayMedium)
                        Text(text = "借口专属授权", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(32.dp))
                        
                        OutlinedTextField(
                            value = inputKey,
                            onValueChange = { inputKey = it },
                            label = { Text("请输入借口卡密") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Button(
                            onClick = {
                                // 本地写死验证：输入 jiekounb666 即可通过
                                if (inputKey.trim() == "jiekounb666") {
                                    isVerified = true
                                    statusMsg = ""
                                } else {
                                    statusMsg = "卡密错误，请输入 jiekounb666 测试"
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("激活并进入")
                        }
                        
                        if (statusMsg.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(text = statusMsg, color = MaterialTheme.colorScheme.error)
                        }
                    }
                } else {
                    // === 验证成功后的界面 ===
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("验证成功！欢迎进入借口。", style = MaterialTheme.typography.titleLarge)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("（这是极简测试版，主界面暂时被替换）")
                    }
                }
            }
        }
    }
}
