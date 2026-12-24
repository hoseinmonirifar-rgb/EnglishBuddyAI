# EnglishBuddyAI

Offline-first beginner English speaking practice app for Android.

## Build
Every push to main runs GitHub Actions. Open Actions, select the latest **Build EnglishBuddy APK** run, and download the **EnglishBuddyAI-debug-apk** artifact after success.

## Offline limitations
Lessons and answer checking are local. Speech recognition requests Android's on-device recognizer and prefers offline mode, but support and English language packs depend on the device. Text-to-speech depends on an installed English voice; install an offline voice in Android settings. This guided tutor is not an unrestricted on-device LLM.
