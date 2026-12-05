# Практические работы №11 и №13

Проект: `D:\FinanceApp`  
Рабочая ветка: `practice-11-13` (создана от `master`)

Практики №4, 7, 8 и 9 описаны в `PRACTICE_04_07_08_09_REPORT.md`.

## Практика №11. Асинхронность в Kotlin и Compose

### Консольные задания

Добавлен модуль `coroutine-practice` с `CoroutinePractice.kt`. Реализованы все 8 заданий:

1. `loadBalance()` — последовательные `loadIncome()` и `loadExpenses()`, баланс `3100 ₽`.
2. `launch` + `join` — ожидание фоновой загрузки дохода.
3. `async` — последовательная и конкурентная загрузка, замер времени.
4. `withContext(Dispatchers.IO)` — блокирующее чтение кеша вне main-потока.
5. `cancelAndJoin()` — отмена корутины, освобождение ресурса в `finally`.
6. `withTimeoutOrNull` — таймауты 300/1200 мс и повтор после `IOException`.
7. `flow` + `filter` + `map` — холодный поток обновлений операций.
8. `StateFlow` + `asStateFlow` + `take(3)` — наблюдаемое состояние загрузки.

Запуск:

```powershell
# короткая демонстрация параллельного выполнения корутин
.\gradlew.bat :coroutine-practice:run --args=demo

# все восемь заданий по отдельности
for ($i = 1; $i -le 8; $i++) { .\gradlew.bat :coroutine-practice:run --args=$i }
```

Проверенный вывод соответствует требованиям: баланс `3100 ₽`, последовательно ~1,5 с,
конкурентно ~0,9 с, при таймауте 300 мс — `null`, после повтора — 3 операции.

### UI-часть

Добавлен учебный экран «Асинхронная загрузка»:

- `coroutines/FakeTransactionsRepository.kt` — задержка 1200 мс и флаг ошибки;
- `coroutines/AsyncTransactionsViewModel.kt` — `StateFlow` с состояниями
  `Idle / Loading / Content / Error`, защита от повторного запуска, `retry()`;
- `coroutines/AsyncTransactionsScreen.kt` — кнопки загрузки и имитации ошибки,
  список операций, сообщение об ошибке и кнопка «Повторить».

UI-тесты: `app/src/androidTest/.../AsyncTransactionsPracticeTest.kt`.

## Практика №13. Два экрана FinanceApp на MVI

### Архитектура

- `domain/Transaction.kt` — модель с `id`, положительной суммой, типом и `signedAmount: Long`.
- `domain/TransactionRepository.kt` — контракт `observeTransactions(): Flow<List<Transaction>>`
  и `suspend fun add(transaction)`.
- `data/RoomTransactionRepository.kt` — реализация поверх Room DAO.
- `TransactionDao` — реактивный `observeAll(): Flow<List<TransactionEntity>>`
  (сортировка `id DESC`) и `suspend insert`.
- `ui/history` — `HistoryState` (`Loading / Ready / LoadFailed`), `HistoryIntent.Retry`,
  подписка на Room, баланс через `sumOf(Transaction::signedAmount)`.
- `ui/editor` — `EditorState`, `EditorIntent`, статусы
  `EDITING / SAVING / SAVED / SAVE_FAILED`, валидация суммы и описания,
  защита от повторного сохранения.
- `FinanceApp.kt` — `NavHost`: история — стартовый экран, форма открывается по кнопке,
  после `SAVED` выполняется `popBackStack()`.
- Один экземпляр `RoomTransactionRepository` создаётся в `MainActivity` и передаётся
  обеим ViewModel через фабрики.
- Сохранены экраны предыдущих работ: настройки (ПР9) и асинхронная загрузка (ПР11).

### Проверка

Unit-тест `TransactionTest` проверяет отсутствие переполнения:
два дохода `Int.MAX_VALUE` и расход `1 ₽` дают `4_294_967_293L`.

UI-тест `MviPracticeTest` проходит сценарий:

1. добавить доход `1000 ₽`;
2. проверить появление записи в истории;
3. ввести расход `0 ₽` и увидеть ошибку валидации;
4. исправить сумму на `250 ₽`, сохранить;
5. проверить появление записи «Обед: -250 ₽».

### Результаты проверки

Выполнено на эмуляторе `Medium_Phone_API_37.0` (Android 17):

- `:app:detekt` — без замечаний;
- `:app:testDebugUnitTest` — 2 теста, 0 ошибок (включая `TransactionTest`);
- `:app:lintDebug` — без ошибок;
- `:app:assembleDebug` и `:app:assembleDebugAndroidTest` — успешно;
- `:app:connectedDebugAndroidTest` — 4 теста, 0 ошибок
  (`AsyncTransactionsPracticeTest`, `MviPracticeTest`, `ExampleInstrumentedTest`);
- ручной сценарий: доход `1000` + расход `250` → баланс `750 ₽`; после полного
  перезапуска приложения записи и баланс сохранились; в авиарежиме добавлена
  операция `+500 ₽` → баланс `1250 ₽`; настройки скрывают/показывают баланс;
  асинхронный экран показывает список, ошибку и успешный повтор.

Для запуска тестов на API 37 обновлены `androidx.test.ext:junit` до `1.3.0`
и `espresso-core` до `3.7.0` (старая версия Espresso несовместима с Android 17).

Скриншоты: `docs/screenshots/pr13_history.png`, `pr13_validation.png`,
`pr13_restart.png`, `pr13_offline.png`, `pr11_async.png`, `pr11_error.png`.

## Команды проверки

```powershell
$env:JAVA_HOME="D:\AndroidStudio\jbr"
$env:Path="D:\AndroidStudio\jbr\bin;D:\android\platform-tools;$env:Path"
$env:GRADLE_USER_HOME="D:\gradle-home"
$env:TEMP="D:\temp"; $env:TMP="D:\temp"

.\gradlew.bat :coroutine-practice:run --args=1
.\gradlew.bat :app:detekt :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleDebugAndroidTest
.\gradlew.bat :app:connectedDebugAndroidTest
```

## Демонстрация преподавателю

1. Запустить эмулятор `Medium_Phone_API_37.0` (AVD перенесён в `D:\avd`).
2. Установить приложение:
   ```powershell
   adb install -r app\build\outputs\apk\debug\app-debug.apk
   ```
   Для чистой демонстрации можно предварительно очистить данные:
   `adb shell pm clear com.example.financeapp`.
3. Открыть FinanceApp. Стартовый экран — «История операций».
4. Нажать «Добавить операцию», выбрать «Доход», ввести `1000` и «Стипендия», сохранить.
5. Убедиться, что запись появилась первой, баланс увеличился.
6. Снова открыть форму, выбрать «Расход», ввести `0` и «Обед» — появится ошибка.
7. Исправить сумму на `250`, сохранить — запись «Обед: -250 ₽» появится выше.
8. Полностью закрыть и снова открыть приложение — записи и баланс сохранились (Room).
9. Включить авиарежим и повторить добавление — данные сохраняются локально.
10. На экране истории нажать «Асинхронная загрузка»: «Загрузить операции» показывает
    список, «Имитировать ошибку» — сообщение и кнопку «Повторить».
11. Показать консольные задания:
    ```powershell
    for ($i = 1; $i -le 8; $i++) { .\gradlew.bat :coroutine-practice:run --args=$i }
    ```
