# Setup Firebase Community Habits

## 1. Go to Firebase Console
- Open your Firebase project
- Go to Firestore Database

## 2. Create communityHabits collection
Create documents with these exact IDs and data:

### Document ID: `habit_1`
```json
{
  "id": "habit_1",
  "title": "Wake up at 6 AM",
  "description": "Start your day early and productive",
  "category": "HEALTH",
  "frequency": "DAILY",
  "reminderTime": "06:00",
  "userId": "system",
  "createdAt": 1700000000000,
  "isActive": true,
  "isPublic": true,
  "participantCount": 1247,
  "todayCompletions": 892
}
```

### Document ID: `habit_2`
```json
{
  "id": "habit_2",
  "title": "Read 10 pages",
  "description": "Build a daily reading habit",
  "category": "LEARNING",
  "frequency": "DAILY",
  "reminderTime": "20:00",
  "userId": "system",
  "createdAt": 1700000000000,
  "isActive": true,
  "isPublic": true,
  "participantCount": 856,
  "todayCompletions": 623
}
```

### Document ID: `habit_3`
```json
{
  "id": "habit_3",
  "title": "30-minute workout",
  "description": "Stay fit with daily exercise",
  "category": "FITNESS",
  "frequency": "DAILY",
  "reminderTime": "07:00",
  "userId": "system",
  "createdAt": 1700000000000,
  "isActive": true,
  "isPublic": true,
  "participantCount": 2103,
  "todayCompletions": 1456
}
```

## 3. Create indexes
- Go to Firestore → Indexes
- Create composite index for `communityHabits` collection:
  - Fields: `isActive` (Ascending), `participantCount` (Descending)