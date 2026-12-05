package com.example.financeapp.practice

import java.io.IOException
import kotlin.math.abs
import kotlin.time.measureTime
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.yield

private const val INCOME_DELAY_MS = 600L
private const val EXPENSES_DELAY_MS = 900L
private const val OPERATIONS_DELAY_MS = 600L
private const val CACHE_DELAY_MS = 400L

fun main(args: Array<String>) {
    runBlocking {
        when (args.singleOrNull()) {
            "demo" -> delayDemo()
            "1" -> exercise1()
            "2" -> exercise2()
            "3" -> exercise3()
            "4" -> exercise4()
            "5" -> exercise5()
            "6" -> exercise6()
            "7" -> exercise7()
            "8" -> exercise8()
            else -> println("Передайте demo или номер консольного задания от 1 до 8.")
        }
    }
}

/** Показывает, что вторая корутина успевает выполниться, пока первая ждёт. */
private suspend fun delayDemo(): Unit = coroutineScope {
    launch {
        println("Запрос начался")
        delay(600)
        println("Запрос завершился")
    }
    launch {
        delay(200)
        println("Другая корутина выполнилась во время ожидания")
    }
}

/** Задание 1. Последовательные suspend-вызовы и баланс. */
private suspend fun exercise1() {
    println("Начало")
    val balance = loadBalance()
    println("Баланс: $balance ₽")
    println("Готово")
}

private suspend fun loadBalance(): Int {
    val income = loadIncome()
    val expenses = loadExpenses()
    return income - expenses
}

/** Задание 2. launch и join: дождаться фоновой задачи. */
private suspend fun exercise2(): Unit = coroutineScope {
    val job = launch {
        val income = loadIncome()
        println("Доход: $income ₽")
    }
    println("Запрос запущен")
    job.join()
    println("Все задачи завершены")
}

/** Задание 3. Последовательная и конкурентная загрузка через async. */
private suspend fun exercise3() {
    val sequentialTime = measureTime {
        val balance = loadIncome() - loadExpenses()
        println("Баланс: $balance ₽")
    }
    println("Последовательно: $sequentialTime")

    val concurrentTime = measureTime {
        val balance = coroutineScope {
            val income = async { loadIncome() }
            val expenses = async { loadExpenses() }
            income.await() - expenses.await()
        }
        println("Баланс: $balance ₽")
    }
    println("Конкурентно: $concurrentTime")
}

/** Задание 4. Блокирующее чтение кеша на Dispatchers.IO. */
private suspend fun exercise4() {
    println("Поток вызывающего кода: ${Thread.currentThread().name}")
    val balance = withContext(Dispatchers.IO) {
        readCachedBalance()
    }
    println("Поток после возврата: ${Thread.currentThread().name}")
    println("Баланс из кеша: $balance ₽")
}

/** Задание 5. Отмена корутины и освобождение ресурса в finally. */
private suspend fun exercise5(): Unit = coroutineScope {
    val job = launch {
        try {
            repeat(5) { step ->
                delay(200)
                println("Шаг ${step + 1}")
            }
        } finally {
            println("Ресурс освобождён")
        }
    }
    delay(450)
    job.cancelAndJoin()
    println("Отмена завершена")
}

/** Задание 6. Таймауты и восстановление после ожидаемой ошибки. */
private suspend fun exercise6() {
    val fast = withTimeoutOrNull(300) {
        loadOperations(shouldFail = false)
    }
    if (fast == null) {
        println("300 мс. Время ожидания истекло.")
    } else {
        println("300 мс. Загружено операций: ${fast.size}.")
    }

    val slow = withTimeoutOrNull(1_200) {
        loadOperations(shouldFail = false)
    }
    if (slow == null) {
        println("1200 мс. Время ожидания истекло.")
    } else {
        println("1200 мс. Загружено операций: ${slow.size}.")
    }

    val retried = try {
        loadOperations(shouldFail = true)
    } catch (error: IOException) {
        println("Ошибка: ${error.message}")
        loadOperations(shouldFail = false)
    }
    println("После повтора загружено операций: ${retried.size}.")
}

/** Задание 7. Холодный Flow и его операторы. */
private suspend fun exercise7() {
    val updates = operationUpdates()
    updates.collect { println(it) }

    updates
        .filter { it.amount < 0 }
        .map { "${it.title} — ${abs(it.amount)} ₽" }
        .collect { println(it) }
}

/** Задание 8. StateFlow и take. */
private suspend fun exercise8(): Unit = coroutineScope {
    val mutableState = MutableStateFlow("Ожидание")
    val state = mutableState.asStateFlow()

    launch(start = CoroutineStart.UNDISPATCHED) {
        state.take(3).collect { println(it) }
    }

    yield()
    mutableState.value = "Загрузка"
    val items = loadOperations(shouldFail = false)
    mutableState.value = "Загружено: ${items.size}"
}

private suspend fun loadIncome(): Int {
    delay(INCOME_DELAY_MS)
    return 4_000
}

private suspend fun loadExpenses(): Int {
    delay(EXPENSES_DELAY_MS)
    return 900
}

private fun readCachedBalance(): Int {
    println("Поток чтения кеша: ${Thread.currentThread().name}")
    Thread.sleep(CACHE_DELAY_MS)
    return 3_100
}

private data class Operation(val title: String, val amount: Int) {
    override fun toString(): String = "$title: $amount ₽"
}

private val operations = listOf(
    Operation("Подработка", 4_000),
    Operation("Продукты", -650),
    Operation("Кофе", -250),
)

private suspend fun loadOperations(shouldFail: Boolean): List<Operation> {
    delay(OPERATIONS_DELAY_MS)
    if (shouldFail) {
        throw IOException("Учебная ошибка загрузки")
    }
    return operations
}

private fun operationUpdates() = flow {
    println("Источник запущен")
    for (operation in operations) {
        delay(200)
        emit(operation)
    }
}
