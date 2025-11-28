# Firebase Setup Guide

## 1. Create Firebase Project
1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Click "Create a project"
3. Name it "HabitHive" (or your preferred name)
4. Enable Google Analytics (optional)

## 2. Add Android App
1. Click "Add app" → Android
2. Package name: `com.example.habithive`
3. App nickname: "HabitHive Android"
4. Download `google-services.json`
5. Replace the placeholder file in `app/google-services.json`

## 3. Enable Authentication
1. Go to Authentication → Sign-in method
2. Enable "Email/Password"
3. Enable "Google" (optional, for Google sign-in)

## 4. Setup Firestore Database
1. Go to Firestore Database
2. Click "Create database"
3. Start in "test mode" (for development)
4. Choose your preferred location

## 5. Setup Cloud Messaging (Optional)
1. Go to Cloud Messaging
2. No additional setup needed for basic notifications

## 6. Security Rules (Production)
```javascript
// Firestore Security Rules
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Users can only access their own data
    match /users/{userId} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
    
    // Habits belong to users
    match /habits/{habitId} {
      allow read, write: if request.auth != null && request.auth.uid == resource.data.userId;
    }
    
    // Habit logs belong to users
    match /habitLogs/{logId} {
      allow read, write: if request.auth != null && request.auth.uid == resource.data.userId;
    }
    
    // Groups - members can read, creators can write
    match /groups/{groupId} {
      allow read: if request.auth != null && request.auth.uid in resource.data.members;
      allow write: if request.auth != null && request.auth.uid == resource.data.createdBy;
    }
    
    // Group posts - group members can read/write
    match /groupPosts/{postId} {
      allow read, write: if request.auth != null;
    }
  }
}
```

## 7. Test the Setup
1. Run the app
2. Try signing up with email/password
3. Create a habit
4. Mark it as complete