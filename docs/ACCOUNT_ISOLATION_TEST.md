# Account isolation and animation test (BIT219)

The app now keeps transactions in a separate local Room database file for each
registered account. It does not need an online server or a complicated
multi-user database. Existing legacy records in `budgetpulse.db` are not
deleted or silently assigned to any newly registered account; they stay in
the original file and are not shown in the new account databases.

## Manual test

1. Sign in as Account A, add an expense named "Account A lunch".
2. Log out. Register or sign in as Account B.
3. Confirm Account B's History, Dashboard and Analytics do not show A's expense.
4. Add an income to Account B and log out.
5. Sign back in as Account A. A's expense should still appear, not B's income.
6. Close/restart the app and confirm the saved account's transactions are still there.
7. On Dashboard, change the savings target or add transactions so the goal changes.
   The progress bar should animate smoothly to its new value.

## Notes

- Theme, currency and savings target are still *device-wide* settings in DataStore,
  not individual account settings.
- This is a local demo login system, not cloud-based account syncing.
- To run basic account-name unit tests: `./gradlew :app:testDebugUnitTest`.
- Do not wipe the emulator; doing so erases local accounts and transaction files.
