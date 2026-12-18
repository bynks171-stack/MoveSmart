# MoveSmart

## Description

- MoveSmart is an Android health and wellness app that combines sleep, activity, heart-rate variability and resting heart-rate data into a daily energy score
- The app includes Firebase email/password authentication, local Room storage, Firestore cloud synchronisation and Health Connect integration
- The dashboard provides a home overview, health summary, generated insights, settings and an AI wellness chat called Lumi
- A separate Wear OS module provides a watch interface for viewing a sample energy score and wellness level

## Languages and Technologies used

- Kotlin
- Jetpack Compose
- Room Database
- Firebase
- Google Health Connect
- Google Gemini AI

## Project requirements

- Android Studio with Android SDK 36 installed
- Health Connect installed on the phone emulator for live health-data access
- A Firebase project with Email/Password Authentication and Cloud Firestore enabled
- A Google Gemini API key for the Lumi chatbot feature

## Project folder structure

```text
MoveSmart/
├── app/
│   └── src/main/
│       ├── java/com/example/movesmart/
│       │   ├── MainActivity.kt
│       │   ├── components/       
│       │   ├── database/        
│       │   ├── health/           
│       │   ├── models/           
│       │   ├── scoring/         
│       │   ├── ui/
│       │   │   ├── screens/      
│       │   │   └── theme/       
│       │   └── viewmodel/        
│       ├── res/                 
│       └── AndroidManifest.xml
├── wear/
│   └── src/main/
│       ├── java/com/example/movesmart/wear/
│       │   └── WearMainActivity.kt
│       ├── res/                 
│       └── AndroidManifest.xml
├── gradle/
│   ├── libs.versions.toml       
│   └── wrapper/                 
├── build.gradle.kts            
├── settings.gradle.kts
├── gradle.properties              
└── README.md            
```

## Installation & setup guide

1. Download this project and open the `MoveSmart` folder in Android Studio
2. Create a new Firebase project and Cloud Firestore database
3. Download the project's `google-services.json` and replace `app/google-services.json` if you are using your own Firebase project
4. Create a Gemini API key in Google AI Studio
5. Replace the API key in `app/src/main/java/com/example/movesmart/viewmodel/LumiChatViewModel.kt`
6. Create two new emulators in Android Studio, one for the mobile app and one for the Wear OS version
7. Run each of the applications in their respective emulators

## Notes:

- The phone app reads sleep sessions, steps, HRV and resting heart rate from Health Connect, then saves the last 30 days of records to Room and synchronises them with Firestore
- The energy score combines sleep (35%), recovery (35%) and activity load (30%). Missing data produces a lower score
- The app currently includes no automated test source files
- Some dashboard and summary values are sample UI data, while the health-score screen uses data from the repository and Health Connect
- The Wear OS module is currently a standalone demonstration UI with fixed sample metrics and it does not yet synchronise with the phone app
- The Gemini API key is currently stored directly in `LumiChatViewModel.kt` and should be moved to a secure configuration before release
