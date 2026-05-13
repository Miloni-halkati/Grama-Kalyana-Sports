# Grama Kalyana Sports

Grama Kalyana Sports is an Android app for village-level sports tournaments. It provides a digital scoreboard for Kabaddi, Volleyball, and Cricket.

## Problem Statement

Village-level sports tournaments are usually scored on paper. People from nearby villages cannot follow live scores remotely, and players do not have a digital record of their achievements.

## Solution

This app provides tournament setup, live score updates, scorer controls, public fan view, player statistics, and Firebase Realtime Database support.

## Features

- Tournament setup
- Add teams
- Create match schedule
- Live scoreboard
- Scorer console
- Public fan view
- Player career stats
- Man of the Match tracking
- WhatsApp scorecard sharing
- Supports Kabaddi, Volleyball, and Cricket
- Firebase Realtime Database integration

## Technologies Used

- Android Studio
- Kotlin
- Jetpack Compose
- Firebase Realtime Database
- Material Design 3
- Gradle

## Firebase Setup

This repository does not include google-services.json for security reasons.

To run Firebase features:

1. Create a Firebase project.
2. Register Android app with package name com.gramakalyana.sports.
3. Download google-services.json.
4. Place it inside the app folder.
5. Enable Firebase Realtime Database.

## How to Run

1. Open project in Android Studio.
2. Add google-services.json inside app folder.
3. Sync Gradle.
4. Connect Android phone or emulator.
5. Click Run.

## Project Status

Completed Android app with frontend, scorer flow, live scoreboard, player stats, scorecard sharing, and Firebase integration.
