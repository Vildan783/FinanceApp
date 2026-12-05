# Практические работы №4, 7, 8 и 9

Проект: `D:\FinanceApp`  
Ветка: `practice-11-13` (в ней собраны все работы, включая ПР11 и ПР13)  
Эмулятор: `Medium_Phone_API_37.0` (Android 17)

## Практика №4. Доход, расход и reducer

### Что реализовано

- `practice04/MainUiState.kt`:
  - `MainUiState` с начальным балансом `25_000` и счётчиком операций;
  - `TransactionType` (`INCOME`, `EXPENSE`);
  - `Transaction(amount, type)`;
  - `MainUiEvent.AddTransaction`;
  - чистая функция `reduce(state, event)` с `require(amount > 0)`,
    изменением баланса через `when` и увеличением счётчика на 1.
- `practice04/Practice04Screen.kt`:
  - стартовый экран `Баланс: 25000 ₽ / Операций: 0`;
  - кнопки «Добавить доход 500 ₽» и «Добавить расход 250 ₽»;
  - состояние хранится в `remember { mutableStateOf(MainUiState()) }`,
    все изменения проходят только через `reduce`.

### Проверка

- доход: `25 500 ₽`, одна операция;
- расход: `25 250 ₽`, две операции;
- unit-тест `practice04/MainUiStateTest` — 2 теста.

Экран открывается на главном экране кнопкой **«Практика 4»**.

## Практика №7. Экран транзакции с ViewModel

### Что реализовано

- `practice07/MainUiState.kt`:
  - `TransactionType`, `TransactionError` (`INVALID_INPUT`, `AMOUNT_TOO_LARGE`);
  - `Transaction(amount, type, description)`;
  - `MainUiState` с черновиком формы, балансом, счётчиком, историей и ошибкой;
  - события `AmountChanged`, `DescriptionChanged`, `TypeChanged`,
    `AddTransaction`, `InvalidTransaction`, `AmountTooLarge`;
  - reducer: фильтрация нецифрового ввода, отдельные ошибки, расчёт баланса
    через `Long` с проверкой диапазона `Int`.
- `practice07/TransactionViewModel.kt`:
  - `uiState` через `mutableStateOf`;
  - `onEvent()` и `addTransaction()`;
  - пустое описание и сумма `0` дают `INVALID_INPUT`;
  - число больше `Int.MAX_VALUE` даёт `AMOUNT_TOO_LARGE`;
  - после успешного добавления поля очищаются, запись попадает в историю.
- `practice07/Practice07Screen.kt`:
  - заголовок, баланс и количество операций;
  - поля описания и суммы, выбор «Расход/Доход»;
  - отдельные сообщения ошибок;
  - кнопка добавления и история (новые записи сверху).
- Состояние хранится в `ViewModel`, поэтому переживает поворот экрана.

### Проверка

- расход `250` → баланс `-250 ₽`, одна операция, история `Coffee: -250 ₽`;
- `0` → «Введите описание и сумму больше нуля»;
- `2147483648` → «Сумма слишком велика»;
- поворот экрана → введённые данные и ошибка сохраняются;
- unit-тесты `practice07/TransactionViewModelTest` — 5 тестов;
- UI-тест `Practice04And07Test` проходит оба экрана.

Экран открывается на главном экране кнопкой **«Практика 7»**.

## Практика №8. Сохранение операций через Room

Функциональность реализована в основном приложении:

- `TransactionEntity` — таблица `transactions` с автоинкрементным `id`;
- `TransactionTypeConverter` — преобразование enum в строку и обратно;
- `TransactionDao` — `observeAll(): Flow<List<TransactionEntity>>` с сортировкой
  `id DESC` и `suspend insert`;
- `TransactionDatabase` — база `finance.db`;
- `data/RoomTransactionRepository` — конвертация Entity ↔ domain, обработка
  `SQLiteException`;
- `HistoryViewModel` — состояния `Loading / Ready / LoadFailed`,
  реактивная подписка на Room и баланс через `Long`;
- `EditorViewModel` — состояния `SAVING / SAVED / SAVE_FAILED`, повторная
  запись блокируется;
- строки `history_loading`, `history_error`, `editor_save_error`.

### Проверка

- после добавления доходов и расходов записи видны в истории;
- после полного закрытия и повторного запуска приложения данные и баланс
  сохраняются;
- в авиарежиме добавление работает локально;
- UI-тест `MviPracticeTest` проверяет запись дохода и расхода через Room.

Экран ПР8 — это стартовый экран **«История операций»**.

## Практика №9. Навигация и настройки

- `FinanceApp.kt` — единый `NavHost` с маршрутами истории, формы, настроек,
  асинхронной загрузки и учебных экранов;
- кнопка **«Настройки»** открывает `SettingsScreen`;
- `showBalance` хранится в `rememberSaveable` выше `NavHost`, поэтому
  переключатель действует на экран истории;
- при выключенном балансе показывается «Операций: N»;
- возврат работает и кнопкой «Назад», и системной кнопкой Back;
- состояние формы хранится во ViewModel и не теряется при переходе
  в настройки и обратно.

### Проверка

- выключение баланса → «Операций: 3»;
- включение обратно → «Баланс: 1250 ₽»;
- форма, открытая до перехода в настройки, сохраняет введённые значения.

## Итоговые проверки

- `:app:detekt` — без замечаний;
- `:app:testDebugUnitTest` — 9 тестов, 0 ошибок;
- `:app:lintDebug` — без ошибок;
- `:app:assembleDebug` и `:app:assembleDebugAndroidTest` — успешно;
- `:app:connectedDebugAndroidTest` — 5 тестов, 0 ошибок.

Скриншоты:

- `docs/screenshots/practice04_initial.png`
- `docs/screenshots/practice04_after.png`
- `docs/screenshots/practice07_success.png`
- `docs/screenshots/practice07_invalid.png`
- `docs/screenshots/practice07_too_large.png`
- `docs/screenshots/practice08_room_history.png`
- `docs/screenshots/practice09_settings.png`
- `docs/screenshots/practice09_balance_hidden.png`

## Как показать преподавателю

1. Запустить `app` на эмуляторе.
2. **ПР4:** «Практика 4» → нажать доход и расход → баланс `25250 ₽`,
   операций `2`.
3. **ПР7:** «Практика 7» → ввести `Кофе`, `250`, «Расход» → добавить:
   баланс `-250 ₽`, в истории `Кофе: -250 ₽`.
4. Ввести `0` → ошибка ввода; ввести `2147483648` → ошибка «Сумма слишком
   велика». Повернуть экран — данные сохраняются.
5. Вернуться назад. **ПР8:** стартовый экран истории показывает операции
   из Room. Закрыть приложение и открыть снова — записи на месте.
6. **ПР9:** «Настройки» → выключить баланс → «Назад»: виден счётчик
   операций. Включить обратно.
7. Консольные задания ПР11 и MVI-сценарий ПР13 описаны в
   `PRACTICE_11_13_REPORT.md`.

## Команды

```powershell
$env:JAVA_HOME="D:\AndroidStudio\jbr"
$env:Path="D:\AndroidStudio\jbr\bin;D:\android\platform-tools;$env:Path"
$env:GRADLE_USER_HOME="D:\gradle-home"
$env:TEMP="D:\temp"; $env:TMP="D:\temp"

.\gradlew.bat :app:detekt :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleDebugAndroidTest
.\gradlew.bat :app:connectedDebugAndroidTest
```
