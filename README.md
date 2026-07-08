# EduTrack Android App

IBM4203E Mobile Apps Development Using Android  
Coursework #2 — Study Progress Tracker App

## Important Rules

1. Do not edit the `main` branch directly.
2. Each member only work on their own branch.
3. Do not delete or rename files created.
4. Before changing shared files such as `MainActivity.kt`, `AppNavigation.kt`, or Gradle files, inform first.
5. Push your work to your own branch only!!!!

## Branches

| Member | Branch | Responsibility |
|---|---|---|
| Member 1 | `member1-dashboard-addedit-navigation` | Home Dashboard, Add/Edit Study Session, Navigation |
| Member 2 | `member2-history-detail-room` | Session History, Session Detail, Subject Manager, Room Database |

## Member 1 Instructions
 work only on this branch:

```bash
git checkout member1-dashboard-addedit-navigation


Member 1 should create these files:

ui/screens/HomeDashboardScreen.kt
ui/screens/AddEditStudySessionScreen.kt
navigation/AppNavigation.kt

Member 1 mainly handle:

Home Dashboard screen
Add/Edit Study Session screen
Navigation setup
Buttons to move between screens

Please avoid editing:

ui/screens/SessionHistoryScreen.kt
ui/screens/SessionDetailScreen.kt
data/
viewmodel/






########
Member 2 Instructions

Member 2 should work on this branch only:

git checkout member2-history-detail-room

Member 2 should create or manage these files:

ui/screens/SessionHistoryScreen.kt
ui/screens/SessionDetailScreen.kt
data/
viewmodel/

Member 2  mainly handle:

Session History screen
Session Detail screen
Subject Manager
Room Database
ViewModel
Integration and testing notes
