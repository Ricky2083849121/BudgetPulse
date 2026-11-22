# BudgetPulse

BudgetPulse is an Android app (Kotlin + Jetpack Compose) that helps you track
income and expenses, see daily / weekly / monthly summaries, and get budgeting
tips from an online AI model.

Team: Yang Rui Qi & Jeremy Yap Keng Yeung

## What the app does

- **Accounts:** sign up and log in on the phone. The app remembers you are
  logged in and opens on the Dashboard next time. Log out is in Settings.
- **Transactions:** add, view, edit and delete income and expenses. Deleting asks
  for confirmation first. Each account has its own transactions.
- **Summaries:** Dashboard and Analytics show income, expenses and the balance
  (income minus expenses) for the day, week or month, plus a chart and spending
  by category.
- **Savings goal:** a progress bar (animated) compares this month's net income
  with your monthly savings target.
- **Insights (online):**
  - USD/MYR exchange rate from the Frankfurter API.
  - A photo loaded from the internet.
  - **Budget coach chat** with an open-source model (`openai/gpt-oss-20b`)
    running on Groq.
- **Settings:** theme (Light / Dark / System), preferred currency (USD / MYR)
  and monthly savings target. They are saved on the phone with DataStore.
- **Phone and tablet:** bottom navigation on phones, side navigation on wide
  screens.

## How to run it

1. Install **Android Studio** and open the `BudgetPulse` folder. Let Gradle sync.
2. **Add the chat key** (only the chat needs it). Open `local.properties` in the
   project root and add this line:

   ```
   GROQ_API_KEY=your_key_here
   ```

   - Get a free key at https://console.groq.com/keys
   - No quotes, no spaces. Then sync Gradle again and rebuild.
   - Without a key the app still works. The chat just shows
     "The chat key is missing."
   - `local.properties` is ignored by Git. Never commit your key.
3. Run the app on an emulator or a phone (Android 7.0 / API 24 or newer).
4. Create an account on the first screen, then use the tabs at the bottom.

## How to run the tests

Unit tests (no emulator needed):

```
gradlew.bat :app:testDebugUnitTest        (Windows)
./gradlew :app:testDebugUnitTest          (Mac / Linux)
```

Emulator tests (start an emulator or plug in a phone first):

```
gradlew.bat :app:connectedDebugAndroidTest
```

You can also right-click any test file in Android Studio and choose **Run**.

| Test | What it checks |
|---|---|
| `BalanceCalculatorTest` | Balance, daily/weekly/monthly totals, category percentages, chart bars |
| `AuthRulesTest` | Email and password rules, password hashing |
| `GroqChatRepositoryTest` | Chat requests and friendly errors (fake API, no internet) |
| `ExchangeRepositoryTest` | Exchange-rate checks and errors (fake API) |
| `AccountDatabaseNameTest` | Each account gets its own database file |
| `PreferencesAndExchangeTest` | Savings progress and the exchange response format |
| `TransactionDaoTest` (emulator) | Room: add, read, edit, delete, date filter |
| `AuthStoreTest` (emulator) | Accounts and the logged-in flag saved with DataStore |
| `AuthScreenUiTest` (emulator) | Login and Sign Up screens |

Note: `AuthStoreTest` uses the emulator's real app data, so it can log you out
of the app there.

## How the code is organised

```
data/         local database (Room), DataStore, network (Retrofit), repositories
domain/       models and the money math (BalanceCalculator)
di/           AppContainer: creates the app's main objects once (manual DI)
navigation/   screens and routes
ui/           Compose screens, components and theme
```

- Screens never create their own database or network objects. They get them from
  `AppContainer`.
- Repositories sit between the screens and the data sources.
- Network calls use coroutines, so the main thread is never blocked.
- Key actions write log lines. In Logcat, search for `TransactionRepo`,
  `ChatRepo`, `ChatViewModel`, `ExchangeRepo`, `AuthStore`, `AuthViewModel`
  and `AppNavigation`. Emails and passwords are never logged.

## Known limitations

- Accounts are **local to one phone**. There is no online account or sync.
  Passwords are saved as a salted hash, never as plain text.
- Each account has its own transactions, but **theme, currency and savings
  target are shared** by all accounts on the phone.
- Transactions saved before accounts were added (`budgetpulse.db`) are not shown
  to any account.
- All amounts are in **USD**. The currency setting only changes the exchange-rate
  summary on the Insights screen. It does not convert your transactions.
- The Groq key is built into the app, which is fine for a school project but not
  for a published app.
- The coach gives general tips, not personal financial advice.
