# Deutsch Journey — Android Offline Project

এটি German শেখার Android app-এর প্রাথমিক Offline project। GitHub Actions দিয়ে debug APK তৈরি হবে।

## GitHub build
1. এই repository-তে source files রাখা হয়েছে।
2. Actions tab খুলে **Build Deutsch Journey APK** workflow দেখো।
3. Build সফল হলে run-এর Artifacts থেকে `DeutschJourney-debug-apk` download করো।
4. ZIP extract করে `app-debug.apk` install করো।

## এখন যা বাস্তবায়িত
- Jetpack Compose dashboard
- DW lesson tracker (starter list; DW-এর সাথে auto-sync নয়)
- Local rule-based Herr Deutsch helper (LLM নয়)
- German vocabulary notes
- Study session manual logging
- Sample exam question
- Google News RSS fetch (internet required; official news guarantee নয়)
- Android Usage Access settings shortcut
- JSON backup/restore
- Language/theme preference storage

## সীমাবদ্ধতা
এটি প্রাথমিক 0.1.0 starter app, পূর্ণাঙ্গ A1–B2 course নয়। Full course, exam bank, spaced repetition, voice practice, screen-time analytics এবং AI tutor এখনো নেই।

## Privacy
Notes, logs ও lesson progress local SharedPreferences-এ থাকে। Internet permission শুধু News RSS-এর জন্য। Usage Access ব্যবহারকারীকে Settings-এ enable করতে হবে।

## Build
- Android Gradle Plugin 8.7.3
- Gradle 8.9
- Kotlin 2.0.21
- JDK 17
- compileSdk 35
- Package: `com.deutschjourney.app`
