package com.qingmei.drops.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// @Database 告诉系统这是一个数据库。里面包含了哪些表（entities），以及当前的版本号。
@Database(entities = [DropEntity::class], version = 1, exportSchema = false)
abstract class DropDatabase : RoomDatabase() {

    // 暴露我们刚才写的 Dao 操作台，让外部可以通过它来增删改查
    abstract fun dropDao(): DropDao

    // 这是一个标准的单例模式（Singleton）写法
    // 确保整个 App 运行期间，只有这一个数据库实例在工作，避免内存泄漏
    companion object {
        @Volatile
        private var Instance: DropDatabase? = null

        fun getDatabase(context: Context): DropDatabase {
            // 如果 Instance 不为空，就直接返回它；如果为空，就新建一个
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    DropDatabase::class.java,
                    "drop_database" // 这是真正存在你手机存储里的数据库文件名！
                )
                    // 如果以后我们改了表结构（比如加了新字段），允许销毁重建（开发阶段很实用）
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { Instance = it }
            }
        }
    }
}