package com.qingmei.drops

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.qingmei.drops.data.DropDatabase
import com.qingmei.drops.data.DropEntity
import com.qingmei.drops.ui.screens.DropItem
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

// 👉 1. 填入你的智谱 API Key
private val ZHIPU_API_KEY = BuildConfig.ZHIPU_API_KEY

// 👉 2. 准备一个发报机 (OkHttpClient)，设置好超时时间防止卡死
private val client = OkHttpClient.Builder()
    .connectTimeout(15, TimeUnit.SECONDS)
    .readTimeout(15, TimeUnit.SECONDS)
    .build()

private val gson = Gson()

// 专门负责帮界面和数据库“传话”的指挥官
class DropViewModel(application: Application) : AndroidViewModel(application) {
    // 拿到我们刚才建的数据库操作台
    private val dao = DropDatabase.getDatabase(application).dropDao()

    // 核心黑科技：把底层数据库的数据，翻译成主页认识的 DropItem 格式。
    val dropsFlow = dao.getAllDrops().map { entities ->
        entities.map { entity ->
            DropItem(entity.id, entity.aiTitle, entity.content, entity.time, entity.moodColor, entity.isErased)
        }
    }

//    // 模拟 AI 生成 8 字以内的总结
//    private fun generateAiTitleMock(content: String): String {
//        // 以后这里替换成真实的 NLP 或大模型网络请求
//        val mockTitles = listOf(
//            "深夜的片刻内耗",
//            "突然的灵光一闪",
//            "情绪的自我消化",
//            "关于未来的碎片",
//            "一阵无名火",
//            "平静的旁观者"
//        )
//        // 假装 AI 思考了，根据内容长度随便返回一个
//        return mockTitles.random()
//    }

    // 👉 真正的 AI 情绪总结魔法
    private suspend fun generateAiTitle(content: String): String {
        // 网络请求必须在 IO 线程进行，不能在主线程阻塞 UI
        return withContext(Dispatchers.IO) {
            try {
                // 1. 定义 Prompt（随便换行，不用管转义）
                val promptText = """
                    你是一个情绪总结助手。浓缩心事为4-6字标题。
                    要求：极致简约，像短诗；严禁堆砌名词；严禁标点。
                """.trimIndent()

                // 2. 用 Map 构造结构
                val requestData = mapOf(
                    "model" to "glm-4-flash-250414",
                    "messages" to listOf(
                        mapOf("role" to "system", "content" to promptText),
                        mapOf("role" to "user", "content" to content) // 这里 content 哪怕有双引号、换行，Gson 都会自动处理
                    ),
                    "max_tokens" to 15,
                    "temperature" to 0.7,
                    "top_p" to 0.7
                )

                // 3. 转化为完美的 JSON
                val jsonBody = gson.toJson(requestData)

                val requestBody = jsonBody.toRequestBody("application/json".toMediaType())

                // 3. 构建 HTTP 请求
                val request = Request.Builder()
                    .url("https://open.bigmodel.cn/api/paas/v4/chat/completions")
                    .addHeader("Authorization", "Bearer $ZHIPU_API_KEY")
                    .post(requestBody)
                    .build()

                // 4. 发送请求并拿到结果
                val response = client.newCall(request).execute()
                val responseString = response.body?.string()

                if (response.isSuccessful && responseString != null) {
                    // 5. 用 Gson 拆开快递盒，把 AI 写的标题剥出来
                    val jsonObject = gson.fromJson(responseString, JsonObject::class.java)
                    val title = jsonObject
                        .getAsJsonArray("choices")
                        .get(0).asJsonObject
                        .getAsJsonObject("message")
                        .get("content").asString

                    // 👉 强化版数据清洗逻辑
                    val cleanTitle = title
                        .trim()
                        // 1. 过滤掉 AI 常见的废话前缀
                        .replace(Regex("^(标题|总结|内容|生成结果)[:：]"), "")
                        // 2. 过滤掉所有中英文标点符号
                        .replace(Regex("[\\p{P}\\p{S}]"), "")
                        // 3. 过滤掉空格
                        .replace(" ", "")

                    // 清理掉可能带回来的多余空白或引号
                    return@withContext if (cleanTitle.isEmpty()) "无名的情绪" else cleanTitle
                } else {
                    Log.e("DropViewModel", "AI 请求失败: $responseString")
                    return@withContext "无名的情绪" // 失败时的保底标题
                }
            } catch (e: Exception) {
                e.printStackTrace()
                return@withContext "风中的碎语" // 断网或异常时的保底标题
            }
        }
    }

    // 修改存入硬盘的方法，把 AI 标题带上
    fun addDrop(content: String, color: Color) {
        viewModelScope.launch {
            val timeString = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(Date())

            // 👉 1. 调用 AI 获取标题
            val generatedTitle = generateAiTitle(content)

            // 👉 2. 一起存入数据库
            dao.insertDrop(
                DropEntity(
                    aiTitle = generatedTitle,
                    content = content,
                    time = timeString,
                    colorArgb = color.toArgb()
                )
            )
        }
    }

    fun updateDrop(
        id: Int,
        newContent: String,
        oldTitle: String,
        oldTime: String,
        color: Color,
        isErased: Boolean
    ) {
        viewModelScope.launch {
            // 👉 这里的逻辑变简单了：无论怎么改内容，标题永远不变
            // 这样就保证了“主题是不变的”，避免了 AI 每次生成的细微偏差导致标题乱跳
            val finalTitle = oldTitle

            // 将更新后的状态写回硬盘
            dao.updateDrop(
                DropEntity(
                    id = id,
                    aiTitle = finalTitle,
                    content = if (isErased) "" else newContent, // 抹去的话，内容强制清空
                    time = oldTime,
                    colorArgb = color.toArgb(),
                    isErased = isErased
                )
            )
        }
    }

    // 👉 核心业务逻辑：判断这滴情绪是否度过了 24 小时缓冲期
    fun canErase(timeString: String): Boolean {
        return try {
            // 我们的时间格式目前是 "MM-dd HH:mm"，拼上今年年份来计算
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            val currentYear = Calendar.getInstance().get(Calendar.YEAR)

            val dropDate = sdf.parse("$currentYear-$timeString") ?: return true
            val now = Date()

            // 计算相差的小时数
            val diffHours = (now.time - dropDate.time) / (1000 * 60 * 60)

            // ⚠️ 调试小提示：你现在测试可以把它改成 diffHours >= 0，测完再改回 24
            diffHours >= 24
        } catch (e: Exception) {
            // 万一解析失败，默认允许删除，别把数据卡死了
            true
        }
    }

}