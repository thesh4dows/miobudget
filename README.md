<p align="center">
  <img src="logo-rounded.png" width="110" alt="MioBudget Logo" />
</p>
<img width="1280" height="640" alt="github-social-preview" src="https://github.com/user-attachments/assets/913f9982-257a-4bcd-b353-88abce656342" />
# MioBudget — Offline Personal Finance & Savings Tracker

**MioBudget** is a privacy-first, 100% offline personal finance Android application designed with a **Nothing OS** aesthetic (OLED pitch-black background, dot-matrix textures, monochrome SVG icons, and Nothing Red `#D71921` accents).

It lets you track income and expenses, understand exactly how much money you have left to spend each day and month, manage automatic savings plans, and compare months with detailed reports—**without ever connecting to your bank app or the internet**.

---

## Key Features

### 1. Privacy & Offline Architecture
* **Zero Bank Connection:** Manual tracking with zero bank credentials or third-party APIs.
* **Zero Network Permissions:** The `INTERNET` permission is intentionally omitted from `AndroidManifest.xml`, guaranteeing that your financial data never leaves your device.
* **Local Persistence:** All transactions, recurring rules, savings plans, and preferences are stored locally on your device.

### 2. Budget Dashboard (`Budget` Tab)
* **Available to Spend:** Real-time calculation of your remaining spendable budget:
  $$\text{Available} = \text{Carryover} + \text{Income} - \text{Expenses} - \text{Savings Allocations}$$
* **Daily Allowance:** Automatically divides your remaining available budget by the days left in the current month.
* **Interactive Monthly Trend Chart:** Switch between **Balance** (cumulative daily trend starting from the previous month's carryover) and **Daily Expenses** (bar chart). Tap any day on the chart to inspect exact figures.
* **Expense Breakdown & Recent Activity:** Dotted category progress bars and a quick overview of your latest entries.

### 3. Activity & Multi-Month Reports (`Activity` Tab)
* **Month Activity:** View and filter all transactions (`All`, `Expenses`, `Income`, `Savings`).
* **Compare Report:** Switch to **Report Comparison** to select **2 or more months** and view:
  * Grouped bar chart comparing Income, Expenses, and Savings.
  * Month-over-month deltas (`€` and `%`).
  * Single-month summary table and category-by-category expense comparison.
  * **Export Text Report** button to copy a formatted plain-text summary.

### 4. Automated & Flexible Savings Plans (`Savings` Tab)
* **Auto Monthly Quota:** Set a monthly auto-saving amount when creating a plan; it is automatically deducted from your available budget each month until your goal reaches 100%.
* **Extra Deposits & Withdrawals:** Use **`+ Add Extra`** to load additional money anytime during the month, or **`Withdraw`** to return funds to your spendable budget.
* **Full Editing & Pause Control:** Tap **`Edit`** to update the goal name, total target, or monthly quota (set to `0` for manual-only mode), or use **`Pause Auto` / `Resume Auto`**.

### 5. Automated Monthly Recurring Items
* Mark any income or expense as **"Repeat monthly"** using the custom Nothing-styled calendar and category picker.
* **Auto-Applied on the Scheduled Day:** Transactions are generated automatically when their scheduled day of the month arrives (automatically adjusted for shorter months, e.g., day 31 becomes 28/29 in February).
* **Forward-Only Editing:** Editing a recurring rule in **More → Monthly Recurring Items** only affects **future months** after the current one; past and already-recorded transactions stay intact.

### 6. Native 2x2 Home Screen Widget & Custom Icon
* Includes a **2x2 Nothing-style Home Screen Widget** showing your current month, available budget, daily average, and monthly Income / Expenses / Savings totals.
* Custom red **`B`** on black adaptive vector icon (with Android 13+ monochrome icon support) and matching splash screen on launch.

---

## System Requirements

* **Minimum Android Version:** Android 7.0 (Nougat — API 24)
* **Adaptive Icon Support:** Android 8.0+ (API 26+)
* **2x2 Cell Sizing & Splash Integration:** Android 12+ (API 31+)
* **Monochrome Themed Icon:** Android 13+ (API 33+)
* **Permissions Required:** None.

---

## How to Install

### Option A: Install the Compiled `.apk` on Your Phone
1. Copy `app-debug.apk` to your Android phone (via USB, Bluetooth, or local transfer).
2. Open your phone's file manager and tap `app-debug.apk`.
3. If prompted, allow installation from unknown sources (**Allow from this source**).
4. If Google Play Protect shows an "Unknown app" warning (normal for locally signed debug APKs), tap **More details → Install anyway**.
5. Open **MioBudget** once to initialize local storage.
6. **Add the 2x2 Widget:** Long-press an empty space on your Home Screen → tap **Widgets** → find **MioBudget 2x2** → drag it onto your Home Screen.

### Option B: Build from Source in Android Studio
1. Open **Android Studio** → **New Project** → **Empty Views Activity**.
2. Set:
   * **Name:** `MioBudget`
   * **Package name:** `com.miobudget.app`
   * **Language:** `Kotlin`
   * **Minimum SDK:** `API 24 (Android 7.0)`
3. Place the project files inside `app/src/main/`:
   ```text
   app/src/main/
    ├── AndroidManifest.xml
    ├── assets/
    │    └── index.html
    ├── java/com/miobudget/app/
    │    ├── BudgetWidgetProvider.kt
    │    └── MainActivity.kt
    └── res/
         ├── drawable/
         │    ├── ic_b_mark.xml
         │    ├── ic_launcher_background.xml
         │    ├── ic_launcher_foreground.xml
         │    └── widget_bg.xml
         ├── layout/
         │    └── widget_budget.xml
         ├── mipmap-anydpi-v26/
         │    ├── ic_launcher.xml
         │    └── ic_launcher_round.xml
         ├── values/
         │    ├── strings.xml
         │    └── themes.xml
         └── xml/
              └── budget_widget_info.xml
   ```
   > **Note:** If Android Studio generated `res/drawable-v24/ic_launcher_foreground.xml` or `res/values-night/themes.xml` by default, delete them so your custom red `B` icon and pitch-black theme take effect on all devices.
4. Click **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
5. Click **locate** in the notification popup to get `app-debug.apk`.

---

## How to Configure Settings to Make It Work Best

Open the **More** tab (gear icon on the bottom-right) to customize how the app behaves:

### 1. Language (`Language` button)
* **Default:** `Auto (Phone)` — automatically detects your smartphone's system language (**Italian, English, German, Spanish, or Portuguese**; defaults to English for unsupported locales).
* **How to change:** Tap the **Language** button and pick `Auto`, `Italiano`, `English`, `Deutsch`, `Español`, or `Português`. The interface, calendar, categories, reports, and widget sync update immediately.

### 2. Previous Month Carryover (`Previous Month Carryover`)
Controls how leftover money from one month rolls over into the next month:
* **`Surplus Only (+)` *(Default)*:** Positive unspent balances carry forward automatically (e.g., if you finish October with `+50 €` left, November starts with `+50 €` added on top of your salary). Months ending below `0 €` reset to `0 €`.
* **`Full (+/-)`:** Both positive surpluses and negative deficits carry forward cumulatively across months.
* **`Off`:** Every month starts strictly at `0 €` with no carryover.

### 3. Appearance (`Appearance`)
* **Default:** Dark Theme (OLED `#000000`).
* Tap **Switch to Light Theme** / **Switch to Dark Theme (OLED)** to toggle at any time.

### 4. Monthly Recurring Items (`Monthly Recurring Items`)
* Lists all recurring salaries, rent, bills, and subscriptions.
* Tap **Edit** on any entry to modify its type, description, amount, category, or scheduled day of the month. Changes take effect starting from **next month** (leaving past and current-month records untouched).
* Tap **✕** to stop future automatic entries (previously created transactions remain in your history).

### 5. Backup & Restore (`.json` File — Important!)
Because there is no cloud server, **uninstalling the app or clearing app data erases your local database**.
* **Export Backup (`.json`):** Opens Android's native file picker so you can save `miobudget-backup-YYYY-MM-DD.json` to `Downloads`, `Documents`, or Google Drive. Includes all transactions, plans, recurring rules, and settings.
* **Import Backup (`.json`):** After reinstalling the app or switching phones, tap this button and select your `.json` file to restore everything and refresh the 2x2 widget.
* **Copy / Restore Text Backup:** Alternative plain-text JSON backup via clipboard.

---

## Important Usage Notes

* **Start of a New Month / Scheduled Days:** Automatic recurring entries, savings plan deductions, and monthly carryover updates are processed when the app opens. Open **MioBudget** at least once at the beginning of a new month (or on a recurring day) to keep the **2x2 widget** updated.
* **Updating vs. Uninstalling:** Installing a newer APK with the same `com.miobudget.app` package ID over an existing installation preserves all your data. Always export a `.json` backup before uninstalling.
