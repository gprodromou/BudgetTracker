<p align="center">
  <img src="docs/app_icon.png" width="96" alt="Budget Tracker icon">
</p>

<h1 align="center">Budget Tracker</h1>

<p align="center">
  A simple Android app for students to log daily expenses, see where they were spent on a map,
  and understand their month at a glance.
</p>

<p align="center">
  Java - XML layouts - Room - Google Maps - MPAndroidChart - Min SDK 24
</p>

---

## Screenshots

| Expenses | Add expense | Map | Summary |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/expenses.jpg" width="200"> | <img src="docs/screenshots/add_expense.jpg" width="200"> | <img src="docs/screenshots/map.jpg" width="200"> | <img src="docs/screenshots/summary.jpg" width="200"> |

| Dark mode | Dark summary | Monthly budget | About |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/expenses_dark.jpg" width="200"> | <img src="docs/screenshots/summary_dark.jpg" width="200"> | <img src="docs/screenshots/monthly_budget.jpg" width="200"> | <img src="docs/screenshots/about.jpg" width="200"> |

| Landscape - Expenses | Landscape - Summary |
|:---:|:---:|
| <img src="docs/screenshots/expenses_landscape.jpg" width="400"> | <img src="docs/screenshots/summary_landscape.jpg" width="400"> |

## Features

**Three tabs** (TabLayout + ViewPager2 with fragments)
- **Expenses** - monthly total card, "vs last month" line, expense list with round category icons, month arrows to move between months, and a floating button to add an expense.
- **Map** - a Google Map with one pin per expense that has a place, coloured by category, for the month on screen.
- **Summary** - donut chart of spending per category (MPAndroidChart), category bars with percentages, and essential vs non-essential spending.

**Expenses**
- Add, view, edit and delete expenses: amount, date (calendar picker), note, category (Food, Transport, Fun, Uni, Other), payment method, Essential switch and a "Repeats every month" tag.
- Optional place picked by long-pressing on a map.
- Input checks for amount and budget, and confirm pop-ups before deleting.

**Data**
- Saved on the device with **Room** (SQLite), so nothing is lost when the app closes.
- **CSV export**: share a real `my_expenses.csv` file (FileProvider), or save it to the device.
- **CSV import** to load expenses back in.
- Clear this month, or clear everything.

**Budget and look**
- Monthly budget per month, with spent / left shown under the total.
- Light and dark mode.
- Landscape layouts for the Expenses and Summary tabs.
- About screen (ScrollView + WebView) with money tips and credits; links open inside the app and survive screen rotation.

## Built with

- Java and XML views, Android Studio
- AndroidX: AppCompat, Material Components, ConstraintLayout, ViewPager2
- Room for local storage
- Google Maps SDK for Android (`play-services-maps`)
- [MPAndroidChart](https://github.com/PhilJay/MPAndroidChart) for the donut chart

## How to build and run

1. Clone the repository and open the folder in **Android Studio**.
2. Get a **Google Maps API key**: in the [Google Cloud Console](https://console.cloud.google.com/), create a project, enable **Maps SDK for Android**, and create an API key.
3. Open `local.properties` in the project root (Android Studio creates it on first sync) and add your key:
   ```properties
   MAPS_API_KEY=your_key_here
   ```
   This file is ignored by git, so your key stays on your computer. The build reads it in `app/build.gradle.kts` and passes it to `AndroidManifest.xml`.
4. Sync Gradle and run the app on an emulator or phone (Android 7.0, API 24, or newer).

Without a key the app still runs, but the Map tab and the place picker stay blank.

## Project structure

```
app/src/main/java/com/example/budgettracker/
  MainActivity.java        tabs, top menu (export, import, clear, about)
  TabsAdapter.java         connects the three fragments to ViewPager2
  ExpensesFragment.java    Expenses tab: total card, budget, list
  MapTabFragment.java      Map tab: pins for the month
  SummaryFragment.java     Summary tab: donut chart and bars
  AddExpenseActivity.java  add / edit form
  DetailsActivity.java     one expense, with edit and delete
  PickPlaceActivity.java   pick a place on the map
  AboutActivity.java       tips and credits in a WebView
  Expense.java             Room entity
  ExpenseDao.java          Room queries
  ExpenseDb.java           Room database
  ExpenseStore.java        in-memory list + database access
  ExpenseAdapter.java      list rows with category icons
  Categories.java          category colours and icons
```

## Credits

- **[MPAndroidChart](https://github.com/PhilJay/MPAndroidChart)** by Philipp Jahoda - Apache License 2.0. Used for the donut chart.
- **Design ideas** for the total card, category bars and list rows came from [MyEksoda](https://github.com/tsaklidis/MyEksoda) by tsaklidis (GPL-3.0). No code was reused; this app is written from scratch in Java with XML layouts.

## License

Released under the [MIT License](LICENSE).

## Author

Giorgos Prodromou
