package com.qingmei.drops

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.qingmei.drops.ui.screens.DropInputScreen
import com.qingmei.drops.ui.screens.DropItem
import com.qingmei.drops.ui.screens.HomeScreen
import com.qingmei.drops.ui.theme.QingMeiDropsTheme


class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            QingMeiDropsTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // 1. 呼叫我们刚刚新建的指挥官 (ViewModel)
                    val viewModel: DropViewModel = viewModel()

                    // 2. 路由状态：默认在主页
                    var currentScreen by remember { mutableStateOf("Home") }
                    var dropBeingEdited by remember { mutableStateOf<DropItem?>(null) }

                    // 3. 收集数据库里的数据流！(一开始没数据时是个空列表 emptyList)
                    val dropList by viewModel.dropsFlow.collectAsState(initial = emptyList())

                    // 4. 页面切换逻辑
                    if (currentScreen == "Home") {
                        HomeScreen(
                            drops = dropList,
                            onNavigateToInput = {
                                dropBeingEdited = null // 点击悬浮按钮，代表新建
                                currentScreen = "Input"
                            },
                            onDropClick = { clickedDrop ->
                                dropBeingEdited = clickedDrop // 点击卡片，记录下老数据
                                currentScreen = "Input"       // 进入输入页
                            }
                        )
                    } else {
                        DropInputScreen(
                            existingDrop = dropBeingEdited, // 把老数据传进去
                            onSave = { newContent, newColor, isErased ->
                                if (dropBeingEdited == null) {
                                    // 新建模式
                                    viewModel.addDrop(newContent, newColor)
                                } else {
                                    // 编辑模式：调用更新方法！
                                    viewModel.updateDrop(
                                        id = dropBeingEdited!!.id,
                                        newContent = newContent,
                                        oldTitle = dropBeingEdited!!.aiTitle,
                                        oldTime = dropBeingEdited!!.time,
                                        color = newColor,
                                        isErased = isErased
                                    )
                                }
                                currentScreen = "Home"
                            },
                            onCancel = {
                                currentScreen = "Home"
                            },
                            // 👉 把指挥官的判定能力交接给页面
                            checkCanErase = { time ->
                                viewModel.canErase(time)
                            }
                        )
                    }
                }
            }
        }
    }
}