# Thyme

> Know what's in your fridge. Cook healthy. Waste nothing.

Thyme is a Kotlin Multiplatform app (Android + iOS) for fridge inventory tracking, macro-aware recipe suggestions, expiry alerts, and a smart shopping list — no account, no cloud, no subscription.

The name is a double meaning: **thyme** the herb and **time** (expiry tracking).

## Features

| Feature | Tier |
|---|---|
| Fridge inventory — barcode scan, name search, manual entry | Free |
| Expiry alerts — push notification N days before | Free |
| Shopping list — manual add + buy links | Free |
| Recipe suggestions based on what's in your fridge (Spoonacular) | Premium |
| Macros per item and per recipe | Premium |
| Auto-add missing recipe ingredients to shopping list | Premium |
| Daily Macro Goal tracking | Premium |
| Premium expiry alerts with recipe deep-link | Premium |

Premium is a one-time €3.99 in-app purchase — no subscription.

## Screens

<!-- 
  To add screenshots:
  1. Run the app on a device or emulator
  2. Take screenshots and save them to docs/screenshots/
     - docs/screenshots/fridge.png
     - docs/screenshots/recipes.png
     - docs/screenshots/shopping.png
     - docs/screenshots/bottomsheet.png  ← the "Add Item" sheet (3 entry options)
     - docs/screenshots/settings.png
  3. Commit the folder: git add docs/screenshots && git commit -m "docs: add screenshots"
-->

| Fridge | Recipes | Shopping | Add Item | Settings |
|:---:|:---:|:---:|:---:|:---:|
| ![Fridge](docs/screenshots/fridge.png) | ![Recipes](docs/screenshots/recipes.png) | ![Shopping](docs/screenshots/shopping.png) | ![Add Item](docs/screenshots/bottomsheet.png) | ![Settings](docs/screenshots/settings.png) |

## Progress

All planned MVP tickets are **complete**. Full issue history on GitHub.

**[View all issues →](https://github.com/golnaaz/thyme-app/issues)**

| # | Ticket | Status |
|---|---|---|
| [#1](https://github.com/golnaaz/thyme-app/issues/1) | SQLDelight database — FridgeItem schema and CRUD | ✅ done |
| [#2](https://github.com/golnaaz/thyme-app/issues/2) | App shell — 4-tab navigation | ✅ done |
| [#3](https://github.com/golnaaz/thyme-app/issues/3) | Barcode Scan to add a Fridge Item | ✅ done |
| [#4](https://github.com/golnaaz/thyme-app/issues/4) | Name search + manual entry for Fridge Items | ✅ done |
| [#5](https://github.com/golnaaz/thyme-app/issues/5) | Fridge Item detail — edit, delete, used-up prompt | ✅ done |
| [#6](https://github.com/golnaaz/thyme-app/issues/6) | Expiry push notifications — Free Tier | ✅ done |
| [#7](https://github.com/golnaaz/thyme-app/issues/7) | Settings screen | ✅ done |
| [#8](https://github.com/golnaaz/thyme-app/issues/8) | Premium Gate + €3.99 one-time IAP | ✅ done |
| [#9](https://github.com/golnaaz/thyme-app/issues/9) | Recipes tab — Spoonacular suggestions | ✅ done |
| [#10](https://github.com/golnaaz/thyme-app/issues/10) | Shopping List with REWE + Amazon Fresh DE | ✅ done |
| [#11](https://github.com/golnaaz/thyme-app/issues/11) | Macros per Fridge Item + Daily Macro Goal | ✅ done |
| [#12](https://github.com/golnaaz/thyme-app/issues/12) | Premium expiry notifications with Recipe deep-link | ✅ done |

## How the design was created

The product was designed through a structured interview process that asked questions in rounds — each round settling decisions that unblocked the next set of questions. Every key decision is recorded in `docs/adr/` and domain vocabulary is captured in `GLOSSARY.md`.

- [`GLOSSARY.md`](./GLOSSARY.md) — canonical terms for the project
- [`docs/adr/`](./docs/adr/) — key decisions and why they were made

## Tech stack

- **Language**: Kotlin Multiplatform (Android + iOS)
- **UI**: Compose Multiplatform
- **Database**: SQLDelight (local only, no cloud)
- **Barcode data**: Open Food Facts (free, open-source)
- **Recipes**: Spoonacular API
- **Notifications**: WorkManager (Android) + UserNotifications (iOS)
- **IAP**: Google Play Billing + StoreKit 2

## Running the apps

- Android: `./gradlew :androidApp:assembleDebug`
- iOS: open `/iosApp` in Xcode and run

## Running tests

- Android: `./gradlew :shared:testAndroidHostTest`
- iOS: `./gradlew :shared:iosSimulatorArm64Test`
