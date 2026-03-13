package com.qingmei.drops.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.filled.Lock // 别忘了导入锁的图标
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import com.qingmei.drops.R

// 导入我们统一管理的颜色 (根据你的具体包名，可能需要调整)
import com.qingmei.drops.ui.theme.themeQingMei
import com.qingmei.drops.ui.theme.themeWuAi
import com.qingmei.drops.ui.theme.themeMorandi

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropInputScreen(
    existingDrop: DropItem? = null,
    onSave: (content: String, color: Color, isErased: Boolean) -> Unit,
    onCancel: () -> Unit,
    // 👉 接收外部传进来的“判决器”
    checkCanErase: (String) -> Boolean
) {
    val context = LocalContext.current

    var content by remember(existingDrop) { mutableStateOf(existingDrop?.content ?: "") }
    val haptic = LocalHapticFeedback.current
    // 用 Map 把它们分类装起来
    val moodColorCategories = mapOf(
        "青梅集" to themeQingMei,
        "物哀集" to themeWuAi,
        "莫兰迪" to themeMorandi
    )

    val cangkaiFont = FontFamily(Font(R.font.cangkai))

    // 默认选青梅集的第一个颜色
    var selectedMoodColor by remember(existingDrop) { mutableStateOf(existingDrop?.color ?: themeQingMei[0]) }
    // 👉 新增：控制调色盘弹窗的开关
    var showColorPicker by remember { mutableStateOf(false) }

    var showEraseConfirm by remember { mutableStateOf(false) }

    BackHandler { onCancel() }

    // 👉 1. 换成 Days 同款极浅米灰色底
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFBFBFA))
    ) {
        // 👉 2. 这里的背景色块变薄，像一层水雾
        Box(modifier = Modifier.fillMaxSize().background(selectedMoodColor.copy(alpha = 0.12f)))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()      // 只让文字避开顶部状态栏
                .navigationBarsPadding()  // 只让底部避开导航栏
                .imePadding()             // 避开键盘
                .padding(horizontal = 24.dp)
        ) {

            // ==========================================
            // 👉 A区：顶部操作栏 (更轻、更有呼吸感)
            // ==========================================
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // [左侧]：当前颜色指示器 (点击打开调色盘)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            showColorPicker = true
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        .padding(end = 8.dp, top = 4.dp, bottom = 4.dp)
                ) {
                    // 当前选中的颜色圆圈
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(selectedMoodColor)
                            .border(1.dp, Color.Black.copy(alpha = 0.1f), CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    // 小提示文字
                    Text(
                        text = "情绪基调",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.Gray.copy(alpha = 0.7f)
                    )
                }

                // [右侧]：垃圾桶或取消按钮
                if (existingDrop != null && !existingDrop.isErased) {

                    // 👉 界面很聪明，它不自己算，而是直接问传进来的判决器！
                    val isUnlocked = checkCanErase(existingDrop.time)

                    IconButton(onClick = {
                        if (isUnlocked) {
                            showEraseConfirm = true
                        } else {
                            // 没解锁，提示用户
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            Toast.makeText(context, "让情绪再飞一会儿，24小时后再决定去留吧", Toast.LENGTH_SHORT).show()
                        }
                    }) {
                        // 没解锁就显示小锁
                        Icon(
                            imageVector = if (isUnlocked) Icons.Filled.Delete else Icons.Filled.Lock,
                            contentDescription = "抹去",
                            tint = Color.Gray.copy(alpha = 0.5f),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                } else if (existingDrop == null) {
                    Text("取消", modifier = Modifier.clickable { onCancel() }.padding(8.dp), style = MaterialTheme.typography.labelLarge, color = Color.Gray.copy(alpha = 0.6f))
                }
            }

            // ==========================================
            // 🌟 新增区：专属 AI 标题 (只在回顾旧卡片时显示)
            // ==========================================
            if (existingDrop != null && existingDrop.aiTitle.isNotBlank()) {
                Spacer(modifier = Modifier.height(16.dp)) // 给顶部留一点呼吸感

                // 👉 1. 在这里处理一下 AI 传过来的字符串
                val formattedTitle = existingDrop.aiTitle
                    .replace("\r\n", " · ") // 兼容 Windows 风格换行
                    .replace("\n", " · ")   // 替换常规换行符为点
                    .trim(' ', '·')         // 去掉开头和结尾可能多余的空格或点

                Text(
                    text = "「 $formattedTitle 」",
                    fontSize = 26.sp, // 书法体可以再稍微放大一点点
                    fontFamily = cangkaiFont, // 使用你导入的苍楷体
                    color = Color(0xFF4E342E).copy(alpha = 0.85f), // 类似干枯墨水的深褐色
                    modifier = Modifier.padding(bottom = 16.dp) // 距离下方输入框的距离
                )
            }


            // ==========================================
            // 👉 B区：输入区 (模拟信纸感)
            // ==========================================
            TextField(
                value = content,
                onValueChange = { content = it },
                modifier = Modifier.fillMaxWidth().weight(1f),
                placeholder = {
                    Text("此刻的想法...", color = Color.Gray.copy(alpha = 0.4f), fontSize = 19.sp, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                textStyle = LocalTextStyle.current.copy(
                    fontSize = 19.sp,
                    lineHeight = 28.sp,
                    color = Color(0xFF424242) // 深灰色文字，比纯黑更温润
                )
            )

            // ==========================================
            // 👉 C区：底部发送 (复刻 Days 悬浮按钮风格)
            // ==========================================
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp, top = 12.dp),
                horizontalArrangement = Arrangement.End
            ) {
                // 👉 核心：鹅黄色大圆角矩形按钮
                Surface(
                    onClick = {
                        if (content.isNotBlank()) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSave(content, selectedMoodColor, false)
                        }
                    },
                    color = if (content.isNotBlank()) Color(0xFFFFF9C4) else Color(0xFFF5F5F5),
                    shape = RoundedCornerShape(18.dp), // Squircle 风格
                    shadowElevation = if (content.isNotBlank()) 2.dp else 0.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "发送",
                            tint = if (content.isNotBlank()) Color(0xFF795548) else Color.Gray.copy(alpha = 0.3f),
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (existingDrop == null) "落下" else "更新",
                            fontWeight = FontWeight.Bold,
                            color = if (content.isNotBlank()) Color(0xFF795548) else Color.Gray.copy(alpha = 0.3f)
                        )
                    }
                }
            }
        }

        // ==========================================
        // 👉 升级版：底部调色面板 (Bottom Sheet)
        // ==========================================
        if (showColorPicker) {
            ModalBottomSheet(
                onDismissRequest = { showColorPicker = false },
                containerColor = Color(0xFFFBFBFA), // 保持和主页一样的极简底色
                dragHandle = { BottomSheetDefaults.DragHandle() }, // 顶部自带一个可爱的灰色小抓手
                // 可以加一点圆角，显得更温润
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            ) {
                // 面板内部的内容布局
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        // 底部加 48.dp 是为了给 Android 系统的导航小白条留出安全距离，防止误触
                        .padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 48.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp) // 稍微拉开一点间距
                ) {
                    Text(
                        text = "选择情绪基调",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color(0xFF424242)
                    )

                    // 遍历字典，画出三个分类
                    moodColorCategories.forEach { (categoryName, colors) ->
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = categoryName,
                                fontSize = 13.sp,
                                color = Color.Gray.copy(alpha = 0.8f),
                                fontWeight = FontWeight.Medium
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                colors.forEach { color ->
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp) // 放在底部热区，圆圈可以再大一点点，点按更爽
                                            .clip(CircleShape)
                                            .background(color)
                                            .border(
                                                width = if (color == selectedMoodColor) 3.dp else 1.dp,
                                                color = if (color == selectedMoodColor) Color.Black.copy(alpha = 0.2f) else Color.Black.copy(alpha = 0.05f),
                                                shape = CircleShape
                                            )
                                            .clickable {
                                                selectedMoodColor = color
                                                showColorPicker = false // 选完自动收起面板
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 确认弹窗 (保持圆润)
        if (showEraseConfirm) {
            AlertDialog(
                onDismissRequest = { showEraseConfirm = false },
                title = { Text("抹去字迹", fontWeight = FontWeight.Bold) },
                text = { Text("确定要抹去这段情绪吗？", color = Color.Gray) },
                confirmButton = {
                    TextButton(onClick = { showEraseConfirm = false; onSave(content, selectedMoodColor, true) }) {
                        Text("确定", color = Color(0xFFEC407A))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showEraseConfirm = false }) {
                        Text("取消", color = Color.Gray)
                    }
                },
                shape = RoundedCornerShape(28.dp),
                containerColor = Color.White
            )
        }
    }
}