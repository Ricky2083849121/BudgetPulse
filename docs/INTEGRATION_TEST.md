# Settings, theme and online Insights verification

This change is confined to `integration-test`. Room schema, DAO, repository and transaction calculations are preserved. The Insights exchange rate needs no API key. The AI budget coach chat (added later) needs a Groq key, see README.md.

## Behaviour

- Preferences DataStore stores USD/MYR preference, Light/Dark/System appearance and a finite positive monthly savings target in USD. Currency and theme save when selected; the target has an explicit save button and write error feedback.
- MainActivity observes settings; Material 3 and custom page, sidebar, authentication, form and dashboard colours use the same theme. System mode follows device appearance. System bar icon contrast and safe drawing insets follow the theme.
- Dashboard compares this calendar month's Room income minus expenses with the stored USD target. Negative cashflow shows zero progress; progress above the target is capped at 100%.
- Existing ledger amounts and input remain USD. Currency preference changes the direction of the separate, explicitly labelled exchange summary only. It does not reinterpret existing entries or pretend to convert the ledger.
- Insights uses Retrofit's suspend endpoint with coroutines, a ViewModel, timeout and loading/error/refresh states. Frankfurter provides dated daily USD/MYR reference data: `https://api.frankfurter.dev/v2/rate/USD/MYR`. It is not an intraday trading feed. Response currency and rate are checked before display.
- Coil loads a real HTTPS Unsplash photograph with loading, failure and image retry UI. Static educational tips remain. The original fake AI coach was removed here; a real chat with an open-source model on Groq was added later on the Insights screen (see README.md).

## Checks performed

The endpoint returned a valid USD/MYR response and the photograph returned HTTP 200 with image/jpeg on 2026-10-25. Provider documentation: https://frankfurter.dev/ . Network availability can change.

Run from the repository using the Android Studio JDK and installed Android SDK:

```text
gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

Unit tests cover goal progress boundaries and the actual exchange response shape, including numeric conversion in both directions. Lint may still report pre-existing dependency update and manifest warnings. A successful build does not substitute for the device checks below.

## Android Studio device checks still required

1. Fetch and checkout `integration-test`, sync Gradle, then run on an emulator or device. Do not clear app storage: saved accounts and their transactions must remain (each account has its own transaction database).
2. In Settings choose Light, Dark, then System. Inspect Dashboard, Analytics, Insights, Settings, History, Add/Edit forms, tablet sidebar and Login/Sign Up after logout. In System mode change the device's theme and verify the app follows it.
3. Choose MYR and save a target such as 2000 USD. Force-stop and reopen the app: theme, currency and target must remain. Confirm the ledger still labels amounts as USD and Insights shows the MYR preference with actual multiplication by the displayed dated rate.
4. Add current-month income of 500 USD and an expense of 100 USD, with target 2000 USD: in an otherwise empty month the Dashboard should show 20%. Edit/delete an entry and check both Dashboard and Analytics update. Test negative net cashflow and net above target. Also check Daily/Weekly/Monthly filters.
5. Enter empty, zero, or malformed target values and verify rejection without changing the saved target.
6. Open Insights online: observe rate loading, dated data, photograph, and Refresh. Rotate the device and check that an in-flight rate load is retained by the ViewModel.
7. Disable internet, reopen Insights or tap Refresh, and wait for the timeout: an error and enabled retry must appear without fabricated rates. Restore internet and refresh. Test image retry separately (an already cached photo may remain available offline).
8. Run the existing `TransactionDaoTest` on the emulator through Android Studio, or `gradlew.bat :app:connectedDebugAndroidTest`, to recheck Room CRUD. Device/instrumentation tests have not been executed by this change.

The implementation targets the Part 3 network/API/image requirements described in the task. The original assignment rubric was not available in the referenced conversation's readable text.
