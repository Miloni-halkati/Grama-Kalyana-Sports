# Firebase Setup for Grama Kalyana Sports

The app currently works as a complete local demo. To make live scores sync between different phones, connect Firebase Realtime Database.

## 1. Create Firebase Project

1. Go to Firebase Console.
2. Create a project named `Grama Kalyana Sports`.
3. Add an Android app.
4. Use package name:

```text
com.gramakalyana.sports
```

5. Download `google-services.json`.
6. Put it inside:

```text
app/google-services.json
```

## 2. Realtime Database Structure

Use this structure:

```json
{
  "tournaments": {
    "grama-kalyana-cup-2026": {
      "name": "Grama Kalyana Cup 2026",
      "matches": {
        "match-1": {
          "sport": "Kabaddi",
          "teamA": "Veera Warriors",
          "teamB": "Rising Bulls",
          "scoreA": 22,
          "scoreB": 19,
          "status": "Live",
          "updatedAt": 1770000000000
        }
      }
    }
  }
}
```

## 3. Suggested Database Rule for Demo

For a college/student demo, you can temporarily use:

```json
{
  "rules": {
    ".read": true,
    ".write": true
  }
}
```

For a real app, scoring writes should be protected with scorer login.

## 4. Project Status

Already completed:

- Tournament setup UI
- Add team UI
- Create match schedule UI
- Live fan scoreboard
- Scorer console
- Kabaddi, Volleyball, Cricket support
- Player career stats
- WhatsApp scorecard sharing

Remaining Firebase task:

- Add Firebase Android SDK dependencies.
- Add `google-services.json`.
- Replace local match list updates with Realtime Database listeners.
