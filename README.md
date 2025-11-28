# HabitHive – Android Habit Accountability App with Peer Groups

**HabitHive** is an Android app that helps users build and maintain habits by tracking their progress and staying accountable with peer groups. Users can create habits, join groups, share progress, and motivate each other through streaks, badges, and notifications.

---

## Features

### Habit Tracking
- Create and manage daily or weekly habits.
- Track completions and streaks.
- Add notes or reflections for each habit.
- Set reminders using Android notifications.

### Peer Groups
- Join or create habit accountability groups.
- Share habit progress with group members.
- View group feed with members' updates.
- React and comment on peers' progress.

### Motivation & Gamification
- Badges and streak highlights.
- Leaderboards (future phase).
- Weekly summaries to track progress.

---

## Screens / User Flow

1. **Login / Signup** – Sign up via email or Google.  
2. **Home / Habits List** – View your habits, mark them complete.  
3. **Habit Details** – See streaks, logs, and notes.  
4. **Groups** – Create or join accountability groups.  
5. **Group Feed** – See peers' habit updates, react, and comment.  
6. **Profile** – View badges, streaks, and app settings.

---

## Tech Stack

- **Language**: Kotlin  
- **UI**: Jetpack Compose  
- **Backend / Database**: Firebase (Auth, Firestore, Cloud Messaging)  
- **Offline Support**: Room DB  
- **Notifications**: WorkManager + Firebase Cloud Messaging  
- **Analytics**: Firebase Analytics  

---

## Project Structure (MVVM)

```
app/src/main/java/com/example/habithive/
├── data/
│   ├── model/
│   │   ├── User.kt
│   │   ├── Habit.kt
│   │   ├── HabitLog.kt
│   │   ├── Group.kt
│   │   └── GroupPost.kt
│   └── repository/
│       ├── AuthRepository.kt
│       ├── HabitRepository.kt
│       └── GroupRepository.kt
├── ui/
│   ├── screen/
│   │   ├── LoginScreen.kt
│   │   ├── HomeScreen.kt
│   │   └── AddHabitDialog.kt
│   └── viewmodel/
│       ├── AuthViewModel.kt
│       └── HabitViewModel.kt
├── di/
│   └── FirebaseModule.kt
├── HabitHiveApplication.kt
└── MainActivity.kt
```

## Setup Instructions

1. **Firebase Setup**: Follow `FIREBASE_SETUP.md` to configure Firebase
2. **Dependencies**: All required dependencies are already added
3. **Build**: Sync project and build
4. **Run**: Install on device/emulator and test

## Current Features (MVP)

✅ **Authentication**
- Email/Password sign up and sign in
- User profile storage in Firestore

✅ **Habit Management**
- Create habits with title, frequency, and reminder time
- View habits list
- Mark habits as complete
- Habit completion logging

✅ **Basic UI**
- Login/Signup screen
- Home screen with habits list
- Add habit dialog
- Material 3 design

## Next Steps (Phase 2)

- [ ] Groups functionality
- [ ] Group feed
- [ ] Streak calculations and display
- [ ] Push notifications
- [ ] Habit details screen
- [ ] Profile screen
- [ ] Offline support with Room
- [ ] WorkManager for reminders