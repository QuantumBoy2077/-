package com.weeklyquest.app.data.repository

import androidx.room.withTransaction

/**
 * 事务抽象接口。生产环境由 [RoomTransactionRunner] 实现，
 * 单元测试用「直接执行」的伪实现替代。
 *
 * 注意：不能声明为 `fun interface`（Kotlin 不允许 fun interface
 * 的抽象方法携带类型参数），因此使用匿名对象或实现类。
 */
interface TransactionRunner {
    suspend fun <T> run(block: suspend () -> T): T
}

/**
 * 基于 [RoomDatabase.withTransaction] 的生产实现。
 */
class RoomTransactionRunner(
    private val db: androidx.room.RoomDatabase
) : TransactionRunner {
    override suspend fun <T> run(block: suspend () -> T): T =
        db.withTransaction { block() }
}
