# Vavy - Period Tracking App

A modern Android period tracking application built with Jetpack Compose, Kotlin, and Room database.

## Features

- **Period Logging**: Track your menstrual cycle with flow intensity (spotting, light, medium, heavy)
- **Cycle Predictions**: View cycle predictions, average length, and period duration
- **Symptom Tracking**: Log mood, energy levels, pain, sleep, cravings, and custom symptoms
- **Calendar View**: Visualize your cycle on a calendar with color-coded days
- **History**: Browse your past periods and symptoms with customizable fields
- **Reminders**: Set custom notifications
- **Settings**: App configuration
  - Daily reminders
  - Weekly reminders (select multiple days)
  - During period reminders
  - Custom date range reminders

## Tech Stack

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose with Material 3
- **Database**: Room (SQLite)
- **Architecture**: MVVM with Clean Architecture principles
- **DI**: Manual dependency injection
- **Async**: Kotlin Coroutines & Flow
- **Preferences**: Jetpack DataStore

## Project Structure

```
app/src/main/java/com/vavy/
├── data/               # Data layer
│   ├── datastore/      # DataStore preferences
│   ├── local/         # Room database, DAOs, entities
│   └── repository/    # Repository implementations
├── domain/            # Domain layer
│   ├── model/         # Domain models
│   ├── repository/    # Repository interfaces
│   └── usecase/       # Business logic use cases
├── presentation/      # UI layer
│   ├── calendar/      # Calendar screen
│   ├── components/    # Reusable composables
│   ├── history/       # History screen
│   ├── home/          # Home screen
│   ├── navigation/    # Navigation setup
│   ├── onboarding/    # Onboarding screen
│   ├── settings/      # Settings & Reminders
│   └── theme/         # Material 3 theming
├── util/              # Utility classes
├── VavyApp.kt         # Application class
├── BootReceiver.kt    # Boot completed receiver
└── ReminderReceiver.kt # Notification receiver
```

## Getting Started

### Prerequisites

- Android Studio Arctic Fox or later
- JDK 11 or higher
- Android SDK 34

### Installation

1. Clone the repository:
   ```bash
   git clone https://github.com/phxxebe/Vavy.git
   ```

2. Open the project in Android Studio:
   ```
   File > Open > select vavy folder
   ```

3. Sync Gradle dependencies when prompted

4. Build and run on an emulator or device:
   ```
   Run > Run 'app'
   ```

### Building

#### Debug Build
```bash
./gradlew assembleDebug
```
Debug APK will be at `app/build/outputs/apk/debug/app-debug.apk`

#### Release Build
```bash
./gradlew assembleRelease
```
Release APK will be at `app/build/outputs/apk/release/app-release.apk`

## Permissions

The app requires the following permissions:
- `POST_NOTIFICATIONS` - For reminder notifications (Android 13+)
- `RECEIVE_BOOT_COMPLETED` - To reschedule reminders after device restart
- `SCHEDULE_EXACT_ALARM` - For precise reminder timing (Android 12+)

## Data Storage

All data is stored locally on the device using Room database. No account or internet connection is required.
