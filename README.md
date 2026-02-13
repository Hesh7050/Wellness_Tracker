# Wellness Tracker Android App

A comprehensive Android wellness app built with Kotlin that helps users manage their daily health routines and track their wellness journey.

## Features

### 🏃‍♂️ Daily Habit Tracker
- Add, edit, and delete daily wellness habits (e.g., drink water, meditate, steps)
- Track completion progress for each day
- Visual progress indicators and completion percentages
- Intuitive + and - buttons for quick progress updates

### 😊 Mood Journal with Emoji Selector
- Log mood entries with date/time and chosen emoji
- 10 different mood types: Happy, Sad, Angry, Calm, Excited, Tired, Neutral, Stressed, Grateful, Lonely
- Add personal notes to mood entries
- Share mood updates with friends and family
- Calendar view of past moods

### 💧 Hydration Reminder
- Customizable notification reminders to drink water
- Configurable reminder intervals (15, 30, 45, 60, 90, 120 minutes)
- Background service for reliable reminders
- Notification channel with sound and vibration options

### 📱 Home Screen Widget
- Real-time habit completion percentage display
- Quick access to open the app
- Beautiful gradient design
- Updates every 30 minutes

### 🏃‍♀️ Sensor Integration
- **Step Counter**: Automatic step counting using device sensors
- **Shake Detection**: Shake your device twice to quickly add a mood entry
- Background service for continuous tracking
- Permission handling for activity recognition

### ⚙️ Comprehensive Settings
- Toggle notifications, step counter, and shake detection
- Customize daily goals and reminder intervals
- Theme selection (Light, Dark, System)
- Data export and management
- About section with app information

### 📱 Responsive Design
- **Phone Support**: Optimized for portrait orientation with bottom navigation
- **Tablet Support**: Side navigation drawer for larger screens
- **Landscape Mode**: Adaptive layout for landscape orientation
- Material Design 3 components throughout

## Technical Architecture

### Data Persistence
- **SharedPreferences**: No database required - all data stored locally
- **JSON Serialization**: Using Gson for complex data structures
- **Data Export**: Full data export functionality for backup

### Architecture Components
- **Fragments/Activities**: Modular UI components
- **Services**: Background services for step counting and notifications
- **Broadcast Receivers**: For notifications and system events
- **Widget Provider**: Home screen widget functionality

### Permissions
- `ACTIVITY_RECOGNITION`: For step counting
- `POST_NOTIFICATIONS`: For hydration reminders
- `VIBRATE`: For notification feedback
- `WAKE_LOCK`: For background services

## Project Structure

```
app/
├── src/main/java/com/wellnessapp/
│   ├── adapters/           # RecyclerView adapters
│   ├── data/              # Data management and persistence
│   ├── fragments/         # UI fragments
│   ├── model/             # Data models
│   ├── notification/      # Notification handling
│   ├── service/           # Background services
│   ├── widget/            # Home screen widget
│   └── MainActivity.kt    # Main activity
├── src/main/res/
│   ├── layout/            # UI layouts
│   ├── layout-land/       # Landscape layouts
│   ├── layout-sw600dp/    # Tablet layouts
│   ├── drawable/          # Icons and graphics
│   ├── values/            # Strings, colors, themes
│   └── xml/               # Configuration files
└── build.gradle           # App dependencies
```

## Getting Started

### Prerequisites
- Android Studio Arctic Fox or later
- Android SDK 24+ (Android 7.0)
- Kotlin 1.9.10+

### Installation
1. Clone the repository
2. Open in Android Studio
3. Sync project with Gradle files
4. Build and run on device or emulator

### Usage
1. **First Launch**: Grant necessary permissions when prompted
2. **Add Habits**: Tap the + button to create your first wellness habit
3. **Track Progress**: Use + and - buttons to update daily progress
4. **Log Moods**: Tap the mood tab and select an emoji to log your current mood
5. **Set Reminders**: Go to Settings to enable hydration reminders
6. **Add Widget**: Long-press home screen to add the wellness widget

## Key Features Implementation

### Habit Tracking
- Real-time progress updates
- Visual progress bars
- Completion percentage calculations
- Persistent storage across app sessions

### Mood Journaling
- Emoji-based mood selection
- Timestamp tracking
- Note-taking capability
- Share functionality

### Notifications
- Custom notification channels
- Configurable intervals
- Background service management
- User preference controls

### Sensor Integration
- Step counter using TYPE_STEP_COUNTER sensor
- Accelerometer for shake detection
- Background service for continuous monitoring
- Permission handling and user controls

## Customization

The app is highly customizable through the Settings screen:
- **Daily Goals**: Set target number of habits to complete
- **Reminder Intervals**: Choose how often to be reminded to drink water
- **Notifications**: Control sound and vibration preferences
- **Features**: Toggle step counter and shake detection
- **Theme**: Choose between light, dark, or system theme

## Data Privacy

- All data is stored locally on the device
- No data is sent to external servers
- Full data export capability for user control
- Clear data option available in settings

## Future Enhancements

- Cloud backup integration
- Social sharing features
- Advanced analytics and insights
- Integration with fitness trackers
- Custom habit categories
- Achievement system

## License

This project is created for educational and personal use. Feel free to modify and enhance according to your needs.

## Contributing

Contributions are welcome! Please feel free to submit issues, feature requests, or pull requests.

---

**Wellness Tracker** - Your personal companion for a healthier lifestyle! 🌟
