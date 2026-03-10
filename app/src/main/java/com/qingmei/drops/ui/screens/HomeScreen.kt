package com.qingmei.drops.ui.screens

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qingmei.drops.R


// 1. 数据结构
data class DropItem(
    val id: Int,
    val aiTitle: String,
    val content: String,
    val time: String,
    val color: Color,
    val isErased: Boolean
)

// 2. 主界面
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HomeScreen(
    drops: List<DropItem>,
    onNavigateToInput: () -> Unit,
    onDropClick: (DropItem) -> Unit
) {
    Scaffold(
        // 👉 A. 撤掉顶栏，改用 Days 同款淡黄色 Squircle 悬浮按钮
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToInput,
                containerColor = Color(0xFFFFF9C4).copy(alpha = 0.9f), // Days 同款淡黄
                shape = RoundedCornerShape(18.dp), // 这里的圆角更有设计感
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 2.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = "记一笔", tint = Color(0xFF795548))
            }
        },
        containerColor = Color(0xFFFBFBFA) // 极淡的米灰色背景，比纯白更清新
    ) { paddingValues ->

        // 👉 B. 使用 Column 包裹 Header 和瀑布流
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .padding(bottom = paddingValues.calculateBottomPadding())
                .fillMaxSize()
        ) {
            // 调用你定义的 DropsHeader
            DropsHeader(dropCount = drops.size)

            // 瀑布流内容
            // 👉 新增：空状态 vs 瀑布流的判断逻辑
            if (drops.isEmpty()) {
                // 空状态：没有情绪记录时的唯美留白
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        // 👉 核心操作 1：向上平移 40dp，打破死板的绝对居中，达到“视觉居中”
                        modifier = Modifier.offset(y = (-40).dp)
                    ) {
                        // 👉 使用 Image 组件来原汁原味地展示你的彩色 PNG
                        Image(
                            painter = painterResource(id = R.drawable.quill_pen), // 你刚才放进去的图片名字
                            contentDescription = "空状态",
                            modifier = Modifier
                                .size(100.dp) // 可以稍微放大一点点
                                .alpha(0.6f) // 👉 重点：用 alpha 让它变半透明，融入背景，而不是用 tint 染色
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "此刻风平浪静\n还没有落下任何情绪...",
                        )
                    }
                }
            } else {
                LazyVerticalStaggeredGrid(
                    columns = StaggeredGridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 80.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalItemSpacing = 14.dp
                ) {
                    items(drops) { drop ->
                        val cardModifier = if (!drop.isErased) {
                            Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { onDropClick(drop) }
                        } else {
                            Modifier.clip(RoundedCornerShape(20.dp))
                        }

                        Box(modifier = cardModifier) {
                            DropCard(drop)
                        }
                    }
                }
            }
        }
    }
}

// 3. 升级版 DropCard：更清淡、更圆润
@Composable
fun DropCard(drop: DropItem) {
    // 👉 核心视觉：正常卡片浓度调高 (0.4f) 更显色，抹去的卡片变淡 (0.12f)
    val cardAlpha = if (drop.isErased) 0.12f else 0.4f

    Column(
        modifier = Modifier
            .background(drop.color.copy(alpha = cardAlpha)) // 应用动态透明度
            .padding(20.dp)
            .fillMaxWidth()
    ) {
        Text(
            text = drop.aiTitle,
            fontSize = 14.sp,
            // 细节：抹去后的标题颜色也稍微变灰一点，配合整体“褪色”感
            color = if (drop.isErased) Color.Gray.copy(alpha = 0.8f) else Color.DarkGray,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(10.dp)) // 给标题和正文之间加点呼吸感

        // 👉 完全保留你的结构和文案！
        if (!drop.isErased) {
            Text(
                text = drop.content,
                fontSize = 12.sp,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                lineHeight = 18.sp // 增加行高，让长文段更易读
            )
        } else {
            Text(
                text = "—— 情绪已随风散去 ——",
                fontSize = 8.sp,
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray.copy(alpha = 0.6f),
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = drop.time,
            style = MaterialTheme.typography.labelSmall,
            color = Color.Gray.copy(alpha = 0.5f)
        )
    }
}

// 4. 你刚才写的 DropsHeader (修复了导入报错)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun DropsHeader(dropCount: Int) {
    // 确保 R.font.art_font 和 R.font.pacifico_regular 已经存在于 res/font 下
    val artisticFont = FontFamily(Font(R.font.art_font, weight = FontWeight.Normal))
    val PacificoFont = FontFamily(Font(R.font.pacifico_regular, weight = FontWeight.Normal))

    val today = java.time.LocalDate.now()
    val dateString = "${today.year}年${today.monthValue}月${today.dayOfMonth}日"
    val weekString = when(today.dayOfWeek.value) {
        1 -> "周一"; 2 -> "周二"; 3 -> "周三"; 4 -> "周四"; 5 -> "周五"; 6 -> "周六"; else -> "周日"
    }

    val emptyStateQuotes = listOf(
        "笔尖轻颤，在等一个想说话的瞬间。",
        "湖面平静，只等一滴情绪荡起涟漪。",
        "那些没说出口的话，可以落在这里。",
        "此刻风平浪静，心事还未落笔。",
        "纸页尚白，唯有心事待落笔。",
        "世界很吵，这里只想听你的碎碎念。"
    )

    Column(modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 24.dp, vertical = 24.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier
                .size(4.dp, 16.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color(0xFF00BCD4)))
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "$dateString · $weekString", fontSize = 13.sp, color = Color(0xFF616161), letterSpacing = 1.sp)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
            Text(text = "轻", fontSize = 42.sp, fontFamily = artisticFont, color = Color(0xFF00BCD4))
            Text(text = "梅", fontSize = 42.sp, fontFamily = artisticFont, color = Color(0xFFEC407A))
            Spacer(modifier = Modifier.width(12.dp))

            Text(text = "Drops", fontSize = 32.sp, fontFamily = PacificoFont, color = Color(0xFF9E9E9E))

            Spacer(modifier = Modifier.weight(1f))

            Surface(
                color = Color(0xFF00BCD4).copy(alpha = 0.05f),
                shape = CircleShape,
                border = BorderStroke(1.dp, Color.White)
            ) {
                Text(
                    text = "$dropCount 滴情绪",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFFEC407A).copy(alpha = 0.8f),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = emptyStateQuotes.random(),
            fontSize = 10.sp,
            color = Color(0xFF757575),
            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
        )
    }
}