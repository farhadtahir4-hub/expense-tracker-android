# Expense Tracker (Android)

![Android CI](https://github.com/farhadtahir4-hub/expense-tracker-android/actions/workflows/android.yml/badge.svg)
![Kotlin](https://img.shields.io/badge/Kotlin-2.2-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Min SDK](https://img.shields.io/badge/minSdk-26-3DDC84?logo=android&logoColor=white)

A clean, offline-first personal expense tracker built with **Kotlin** and **Jetpack Compose (Material 3)**, following the **MVVM** pattern. It is the mobile companion to my [Spring Boot Expense Tracker API](https://github.com/farhadtahir4-hub/expense-tracker-api).

<p align="center">
  <img src="docs/screenshot-home.jpg" width="280" alt="Home screen with monthly summary and category breakdown" />
  &nbsp;&nbsp;
  <img src="docs/screenshot-empty.jpg" width="280" alt="Empty state" />
</p>

## Features

- **Monthly overview** – total spent, number of transactions and a month switcher
- **Category breakdown** – spending per category with progress bars and percentages
- **Add / edit / delete expenses** – amount, description, category and date (Material 3 date picker)
- **Input validation** – positive amounts, max 2 decimals, no empty descriptions, no future dates
- **Offline-first** – data is stored on the device and survives app restarts
- **Accurate money handling** – amounts use `BigDecimal`, never `Double`
- **Light & dark theme** with a custom teal colour scheme and an adaptive launcher icon

## Tech stack

| Layer | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Architecture | MVVM (ViewModel + StateFlow), repository pattern |
| Async | Kotlin Coroutines & Flow |
| Storage | Local JSON file (repository can be swapped for the REST API) |
| Build | Gradle (Kotlin DSL), version catalog, GitHub Actions CI |

## Project structure

```
app/src/main/java/com/farhad/expensetracker/android/
├── MainActivity.kt          # entry point + simple screen navigation
├── data/
│   ├── Expense.kt           # Expense model and Category enum
│   └── ExpenseRepository.kt # persistence, exposes a StateFlow of expenses
└── ui/
    ├── ExpenseViewModel.kt  # UI state, monthly totals, validation
    ├── Format.kt            # money and date formatting
    ├── home/HomeScreen.kt   # summary card, breakdown, transaction list
    ├── edit/EditExpenseScreen.kt  # add / edit form with date picker
    └── theme/               # colours, typography, Material theme
```

## Run it

1. Clone the repo and open it in **Android Studio**.
2. Let Gradle sync, then press **Run** on an emulator or a device (Android 8.0+).

Or download the latest debug APK from the **Actions** tab (artifact `expense-tracker-debug-apk`).

## Roadmap

- Sync with the Spring Boot REST API (JWT login, Retrofit)
- Monthly budgets with alerts
- Charts and CSV export

## Author

**Farhad Tahir** – Full Stack Developer (Java Spring Boot, Android, React)
GitHub: [@farhadtahir4-hub](https://github.com/farhadtahir4-hub)
