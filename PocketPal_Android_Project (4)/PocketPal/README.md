# PocketPal — Android Budgeting App

> **Your Money, Your Control**

A clean, modern Android budgeting application built for students and young adults who want simple, effective personal finance management.

---

## 📋 Project Structure

```
PocketPal/
├── app/
│   ├── build.gradle
│   ├── proguard-rules.pro
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/pocketpal/
│       │   ├── SplashActivity.java
│       │   ├── LoginActivity.java
│       │   ├── RegisterActivity.java
│       │   ├── MainActivity.java
│       │   ├── AddTransactionActivity.java
│       │   ├── TransactionDetailActivity.java
│       │   ├── AddGoalActivity.java
│       │   ├── SetBudgetActivity.java
│       │   ├── NotificationReceiver.java
│       │   ├── adapter/
│       │   │   ├── TransactionAdapter.java
│       │   │   ├── GoalAdapter.java
│       │   │   └── CategoryBreakdownAdapter.java
│       │   ├── database/
│       │   │   ├── AppDatabase.java
│       │   │   ├── UserDao.java
│       │   │   ├── TransactionDao.java
│       │   │   └── SavingsGoalDao.java
│       │   ├── model/
│       │   │   ├── User.java
│       │   │   ├── Transaction.java
│       │   │   └── SavingsGoal.java
│       │   ├── ui/
│       │   │   ├── dashboard/DashboardFragment.java
│       │   │   ├── transactions/TransactionsFragment.java
│       │   │   ├── reports/ReportsFragment.java
│       │   │   ├── goals/GoalsFragment.java
│       │   │   └── settings/SettingsFragment.java
│       │   └── util/
│       │       ├── AppUtils.java
│       │       ├── SessionManager.java
│       │       ├── PasswordUtils.java
│       │       └── NotificationHelper.java
│       └── res/
│           ├── layout/          (14 layout files)
│           ├── drawable/        (21 vector drawables)
│           ├── values/          (colors, strings, themes, dimens)
│           ├── menu/            (bottom_nav_menu)
│           └── navigation/      (nav_graph)
├── build.gradle
├── settings.gradle
└── gradle.properties
```

---

## 🚀 How to Open in Android Studio

1. **Extract** the zip file to your desired location
2. **Open Android Studio** (Electric Eel or newer recommended)
3. Click **File → Open** and select the `PocketPal` folder
4. Wait for Gradle sync to complete (first time may take a few minutes)
5. Add the **JitPack** repo is already configured in `build.gradle` for MPAndroidChart
6. Click **Run ▶** or press `Shift+F10` to build and run

### Minimum Requirements
- Android Studio Hedgehog (2023.1.1) or newer
- JDK 8 or higher
- Android SDK 26+ (Android 8.0 Oreo minimum)
- Emulator or physical device running Android 8.0+

---

## 📦 Dependencies

| Library | Version | Purpose |
|---------|---------|---------|
| AndroidX AppCompat | 1.6.1 | Base Activity support |
| Material Components | 1.11.0 | UI components (cards, buttons, chips) |
| Room (SQLite) | 2.6.1 | Local database |
| MPAndroidChart | 3.1.0 | Pie and bar charts |
| Navigation Component | 2.7.6 | Fragment navigation |
| ConstraintLayout | 2.1.4 | Responsive layouts |
| RecyclerView | 1.3.2 | Transaction/goal lists |

---

## 🏗️ Architecture

The app follows a **3-Layer Architecture** as per the PocketPal design document:

```
┌─────────────────────────────────┐
│     Presentation Layer (UI)     │  Activities, Fragments, Adapters
├─────────────────────────────────┤
│   Business Logic Layer          │  ViewModels, Utils, Validation
├─────────────────────────────────┤
│   Data Layer (Room Database)    │  DAOs, Entities, AppDatabase
└─────────────────────────────────┘
```

---

## ✨ Features Implemented

- ✅ Splash screen with animated loading dots
- ✅ User registration with SHA-256 password hashing
- ✅ Secure login with session management (SharedPreferences)
- ✅ Dashboard with balance card, income/expense summary, budget progress bar
- ✅ Add income or expense transactions with category, date picker, description
- ✅ Attach receipt photos from gallery
- ✅ Full transaction history with date/period filters
- ✅ Transaction detail view with edit and delete
- ✅ Pie chart (spending by category) and Bar chart (7-day trend)
- ✅ Period filters: This Week / This Month / Last Month / 3 Months
- ✅ Savings goals with progress tracking and completion notifications
- ✅ Monthly budget limit with real-time progress indicator
- ✅ Push notifications at 80% and 100% of budget usage
- ✅ Settings screen with budget management and logout
- ✅ 5-tab bottom navigation with central FAB

---

## 🎨 Design

- **Primary colour**: Navy `#0D1B3E` + Blue `#2E86C1`
- **Accent colour**: Green `#27AE60`
- **Typography**: System sans-serif (Roboto on Android)
- **Card radius**: 16dp throughout
- **Min SDK**: 26 (Android 8.0)

---

## 📝 Notes for Submission

- All data is stored **locally on-device** using SQLite via Room
- Passwords are **never stored in plain text** — SHA-256 hashing applied
- The app follows the **functional and non-functional requirements** outlined in the PocketPal Planning & Design document
- Category colours match the Reports pie chart colours for consistency
