package com.qingmei.drops.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.compose.ui.graphics.Color

// @Entity 告诉 Room，这是一张名为 "drops_table" 的数据库表
@Entity(tableName = "drops_table")
data class DropEntity(
    // @PrimaryKey(autoGenerate = true) 告诉 Room，这个 ID 由它自动生成，绝对不会重复
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val aiTitle: String,     // 👉 新增：AI生成的8字总结（永远保留）
    val content: String,     // 真实内容（可以被修改，或者清空变成 ""）
    val time: String,

    // 数据库存不了 Compose 的 Color 对象，所以我们存它的 ARGB 整数值
    val colorArgb: Int,

    var isErased: Boolean = false // 核心标识：内容是否已被主人抹去
) {
    // 这是一个小工具，方便我们把存入数据库的整数值变回界面的颜色
    val moodColor: Color
        get() = Color(colorArgb)
}