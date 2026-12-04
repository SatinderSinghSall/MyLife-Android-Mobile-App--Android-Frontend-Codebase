# MyLife Android - Personal Life Manager

- Android Mobile App

**Your life, organized in one place.**

A modern native Android personal assistant built with Kotlin, Jetpack
Compose and Material 3 Expressive.

![Android](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF?logo=kotlin&logoColor=white)
![Jetpack
Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white)
![Material
3](https://img.shields.io/badge/Design-Material%203%20Expressive-6750A4)
![Architecture](https://img.shields.io/badge/Architecture-MVVM%20%2B%20Repository-blue)

---

# 👨‍💻 About Me

Hi, I'm **Satinder Singh Sall**, a Full-Stack Developer, AI Enthusiast, and MCA student passionate about building scalable digital products, intelligent software systems, and meaningful user experiences.

My journey spans across **Web Development, Mobile Applications, Artificial Intelligence, Cloud Technologies, and Creative Writing**. I enjoy transforming ideas into production-ready solutions using modern technologies while continuously exploring emerging fields like Machine Learning, Computer Vision, and Automation.

Currently, I'm pursuing my **Master of Computer Applications (MCA)** while actively developing full-stack applications, AI-powered solutions, and open-source learning resources. My work focuses on creating software that is not only functional but also scalable, maintainable, and impactful.

## 🚀 What I'm Building

- 🤖 AI-Powered Attendance System using Face Recognition & Voice Biometrics
- 🌐 Modern Full-Stack Web Applications
- 📱 Cross-Platform Mobile Applications
- 🎮 Exploring Game Development & Interactive Experiences
- 📚 Open-Source Learning Roadmaps and Technical Resources
- ✍️ Satinder Poetry — A platform for original poetry, essays, and creative writing

## 🛠️ Core Technologies

**Frontend:** React, Next.js, TypeScript, Tailwind CSS
**Backend:** Node.js, Express.js, REST APIs
**Databases:** MongoDB, PostgreSQL, MySQL, Firebase, Supabase
**DevOps & Cloud:** Docker, GitHub Actions, Vercel, Render
**Programming:** Python, Java, JavaScript, C++, C#, Kotlin
**AI / ML:** Python, Computer Vision, Face Recognition, Automation
**Mobile Apps:** High-Performance Android, iOS, Cross-Platform & Native Development

## 🌍 Connect With Me

🌐 Portfolio: https://satinder-portfolio.vercel.app

💻 GitHub: https://github.com/SatinderSinghSall

💼 LinkedIn: https://www.linkedin.com/in/satinder-singh-sall-b62049204/

🎥 YouTube: https://www.youtube.com/@satindersinghsall.3841

✍️ Satinder Poetry: https://satinderpoetry.com

🤖 AI Attendance Project: https://ai-attendance-app-satinder.vercel.app/

---

> _"I believe great software is built at the intersection of engineering excellence, continuous learning, creativity, and real-world problem solving."_

⭐ Always learning. Always building. Always improving.

---

## About MyLife

**MyLife** is an all-in-one personal assistant application designed to
bring everyday planning and personal management into one place.

The Android frontend provides a native mobile experience for managing
tasks, reminders, calendar events, finances, goals, habits,
notifications, personal notes, journal entries and documents. It
connects to the MyLife backend through a versioned REST API.

This repository contains the Android application codebase. The wider
MyLife project is organized as a full-stack monorepo:

---

Project directory Responsibility Technology

---

`mylife-android/` Native Android client Kotlin, Jetpack Compose

`mylife-backend/` REST API and business Node.js, Express.js,
logic JavaScript

`documentation/` Shared technical and Markdown and project
product documentation resources

---

> **Implementation note:** This README documents the Android project
> structure and the complete intended MyLife feature set. Some feature
> directories are currently foundations or placeholders. A feature being
> listed here does not mean its complete UI, API integration or testing
> is finished.

## Contents

- [Features](#features)
- [Technology stack](#technology-stack)
- [Application architecture](#application-architecture)
- [Android project structure](#android-project-structure)
- [Feature module guide](#feature-module-guide)
- [Navigation and app flow](#navigation-and-app-flow)
- [Networking and backend
  integration](#networking-and-backend-integration)
- [Authentication and session
  handling](#authentication-and-session-handling)
- [UI and design principles](#ui-and-design-principles)
- [Local data and storage](#local-data-and-storage)
- [Getting started](#getting-started)
- [Configuration](#configuration)
- [Build and run](#build-and-run)
- [Testing](#testing)
- [Development conventions](#development-conventions)
- [Monorepo relationship](#monorepo-relationship)
- [Roadmap](#roadmap)
- [Security and privacy](#security-and-privacy)
- [Contributing](#contributing)
- [License](#license)

---

## Features

MyLife is organized around everyday personal workflows. The following
list describes the application scope; implementation maturity varies by
feature.

### Account access and onboarding

- Welcome and landing experience.
- First-run onboarding.
- Email and password registration.
- Login.
- Email OTP verification.
- Forgot-password flow.
- Password reset.
- Authentication state handling.
- Access-token and refresh-token support.
- Logout and session management.

**Authentication scope:** Email and password with email OTP
verification. Google Sign-In is not part of the current scope.

### Dashboard

- Personal productivity overview.
- Summary information from app modules.
- Quick access to frequently used features.
- At-a-glance daily information.

### Task management

- View task lists.
- Create and edit tasks.
- View task details.
- Organize and track task status and priority, according to
  backend-supported fields.

### Reminders and notifications

- Create and edit reminders.
- View reminder information.
- Access notification records.
- Support reminder and notification workflows through backend APIs.

### Calendar and events

- Calendar screen.
- View scheduled events.
- Create and edit events.
- Access event details and upcoming schedule information.

### Finance and expense tracking

- View financial transactions.
- Create and edit transactions.
- View transaction details.
- Manage transaction categories.
- Review finance analytics.

### Goals

- Browse goals.
- Create and edit goals.
- View goal details.
- Track goal progress.

### Habits

- Browse habits.
- Create and edit habits.
- View habit details.
- Record and review habit activity where supported by the connected
  API.

### Notes

Planned personal information capture capabilities:

- Create, edit and delete notes.
- Browse and search notes.
- Organize notes.
- View note details.

The current Android `feature/notes/` directory is a placeholder in the
supplied project tree; the complete feature UI and integration remain to
be implemented.

### Journal

Planned personal journaling capabilities:

- Create and edit journal entries.
- Browse previous entries.
- View an individual entry.
- Keep personal reflections organized.

The current Android `feature/journal/` directory is a placeholder in the
supplied project tree; the complete feature UI and integration remain to
be implemented.

### Documents

Planned document-management capabilities:

- Upload personal documents.
- Browse stored documents.
- View document information.
- Download or retrieve documents.
- Delete documents.

The current Android `feature/documents/` directory is a placeholder in
the supplied project tree; the complete feature UI and integration
remain to be implemented.

### Profile, settings and personalization

- View profile.
- Edit profile.
- Manage application settings.
- Choose light, dark or system theme preferences.
- Access account-related options.

### Devices and sessions

- View registered devices.
- Review device information.
- Manage supported device records.
- View active or known account sessions.
- Use the session-management operations supported by the backend.

---

## Technology stack

Area Technology

---

Programming language Kotlin
UI toolkit Jetpack Compose
Design system Material 3 Expressive
Android architecture MVVM and Repository pattern
State and asynchronous work Kotlin Coroutines and Flow
Navigation Navigation Compose
Networking Retrofit and OkHttp
Serialization Kotlin Serialization
Local preferences Preferences DataStore
Authentication token storage Token DataStore implementation
Dependency injection See the app's Gradle configuration
Build system Gradle with Kotlin DSL
Dependency versions `gradle/libs.versions.toml`

The Gradle version catalog and module build files are the source of
truth for the exact dependency versions.

---

## Application architecture

The Android client uses a feature-oriented structure with shared
application infrastructure.

```text
┌──────────────────────────────────────────────┐
│                Compose UI                    │
│        Screens • Components • Theme          │
└──────────────────────┬───────────────────────┘
                       │ user actions / state
┌──────────────────────▼───────────────────────┐
│                  ViewModels                  │
│       UI state • Validation • Actions        │
└──────────────────────┬───────────────────────┘
                       │
┌──────────────────────▼───────────────────────┐
│                 Repositories                 │
│       Data access • API coordination         │
└──────────────────────┬───────────────────────┘
                       │
┌──────────────────────▼───────────────────────┐
│              Retrofit / OkHttp               │
│     API service • Auth interceptor           │
│              Token authenticator             │
└──────────────────────┬───────────────────────┘
                       │ HTTPS / JSON REST API
┌──────────────────────▼───────────────────────┐
│                MyLife Backend                │
│          Node.js • Express • MongoDB         │
└──────────────────────────────────────────────┘
```

### Typical feature request flow

1.  A user interacts with a Jetpack Compose screen.
2.  The screen invokes an action exposed by its ViewModel.
3.  The ViewModel validates input and coordinates the operation.
4.  The repository requests or updates remote data through the API
    service.
5.  Retrofit and OkHttp execute the network request.
6.  Authentication infrastructure supplies or refreshes credentials
    where configured.
7.  The repository returns the result.
8.  The ViewModel updates observable UI state.
9.  Compose renders the latest state.

### Separation of responsibilities

- **UI:** Displays content and forwards user actions.
- **ViewModel:** Owns screen state and presentation logic.
- **Repository:** Coordinates data sources and API operations.
- **Models:** Represent request, response and feature data.
- **Core:** Provides shared networking, navigation, design and storage
  infrastructure.

---

## Android project structure

The Android project is located in `mylife-android/`.

```text
mylife-android/
├── app/
│   └── src/
│       ├── main/
│       │   ├── java/com/mylife/app/
│       │   │   ├── core/
│       │   │   │   ├── common/
│       │   │   │   ├── datastore/
│       │   │   │   ├── designsystem/
│       │   │   │   │   ├── components/
│       │   │   │   │   ├── theme/
│       │   │   │   │   └── typography/
│       │   │   │   ├── navigation/
│       │   │   │   └── network/
│       │   │   ├── data/
│       │   │   │   ├── local/
│       │   │   │   ├── model/
│       │   │   │   ├── remote/
│       │   │   │   └── repository/
│       │   │   ├── di/
│       │   │   ├── domain/
│       │   │   │   ├── model/
│       │   │   │   ├── repository/
│       │   │   │   └── usecase/
│       │   │   ├── feature/
│       │   │   │   ├── auth/
│       │   │   │   ├── calendar/
│       │   │   │   ├── devices/
│       │   │   │   ├── documents/
│       │   │   │   ├── finance/
│       │   │   │   ├── goals/
│       │   │   │   ├── habits/
│       │   │   │   ├── home/
│       │   │   │   ├── journal/
│       │   │   │   ├── more/
│       │   │   │   ├── notes/
│       │   │   │   ├── notifications/
│       │   │   │   ├── onboarding/
│       │   │   │   ├── profile/
│       │   │   │   ├── reminders/
│       │   │   │   ├── settings/
│       │   │   │   ├── splash/
│       │   │   │   ├── startup/
│       │   │   │   └── tasks/
│       │   │   ├── ui/theme/
│       │   │   ├── MainActivity.kt
│       │   │   ├── MyLifeApp.kt
│       │   │   └── MyLifeApplication.kt
│       │   ├── res/
│       │   └── AndroidManifest.xml
│       ├── test/
│       └── androidTest/
├── gradle/
│   └── wrapper/
├── build.gradle.kts
├── gradle.properties
├── gradlew
├── gradlew.bat
└── settings.gradle.kts
```

### Shared packages

---

Package Responsibility

---

`core/common/` Shared application utilities and
common types

`core/datastore/` Persistent app preferences

`core/designsystem/` Reusable Compose components, theme
and typography

`core/navigation/` Destinations and navigation graph

`core/network/` API configuration, Retrofit
service, interceptors and network
result handling

`data/local/` Local data sources, including token
and onboarding storage

`data/remote/` Remote API definitions

`data/repository/` Shared repository implementations

`data/model/` Shared data models

`domain/` Domain models, repository contracts
and use cases

`di/` Dependency injection configuration

`ui/theme/` App theme resources and Material
theme setup

---

---

## Feature module guide

The following table maps the feature directories present in the supplied
Android project tree to their responsibilities.

---

Directory Main screens / files Responsibility
visible in project tree

---

`feature/auth/` Login, Register, OTP, Account access and
Forgot Password, Reset recovery
Password, AuthViewModel

`feature/onboarding/` LandingScreen, First-run experience
OnboardingScreen,  
 OnboardingViewModel

`feature/startup/` StartupViewModel Startup and initial
routing state

`feature/home/` DashboardScreen, Main dashboard
DashboardViewModel

`feature/tasks/` TaskScreen, Task management
TaskCreateEditScreen,  
 TaskViewModel

`feature/reminders/` ReminderScreen, Reminder management
ReminderCreateEditScreen,  
 ReminderViewModel

`feature/calendar/` CalendarScreen, Calendar and events
EventCreateEditScreen,  
 CalendarViewModel

`feature/finance/` FinanceScreen, Analytics, Finance and
Categories, Transaction transactions
screens

`feature/goals/` GoalsScreen, Goal tracking
GoalCreateEditScreen,  
 GoalDetailScreen,  
 GoalViewModel

`feature/habits/` HabitsScreen, Habit tracking
HabitCreateEditScreen,  
 HabitDetailScreen,  
 HabitViewModel

`feature/notifications/` NotificationScreen, Notifications
NotificationViewModel

`feature/profile/` ProfileScreen, Profile management
EditProfileScreen,  
 ProfileViewModel

`feature/settings/` SettingsScreen, Preferences and
SettingsViewModel settings

`feature/devices/` DevicesScreen, Device and session
SessionsScreen, management
DevicesViewModel

`feature/more/` MoreScreen Additional app
destinations

`feature/notes/` Directory currently present Planned notes feature

`feature/journal/` Directory currently present Planned journal feature

`feature/documents/` Directory currently present Planned document
feature

`feature/splash/` Directory currently present Splash experience
foundation

---

A feature commonly groups its API models, repository, UI state,
ViewModel and Compose screens together. The exact internal organization
can differ where a feature has evolved over time.

---

## Navigation and app flow

Navigation is centralized in:

- `core/navigation/AppDestination.kt`
- `core/navigation/AppNavGraph.kt`

The app-level entry points are:

- `MainActivity.kt`
- `MyLifeApplication.kt`
- `MyLifeApp.kt`

The intended high-level user journey is:

```text
App launch
   ↓
Startup / onboarding decision
   ↓
Landing or authentication
   ↓
Registration / login
   ↓
Email OTP verification when required
   ↓
Authenticated app
   ↓
Dashboard
   ├── Tasks
   ├── Reminders
   ├── Calendar
   ├── Finance
   ├── Goals
   ├── Habits
   ├── Notifications
   ├── Notes
   ├── Journal
   ├── Documents
   └── Profile / Settings / Devices
```

Actual route availability depends on the current navigation graph and
feature implementation.

---

## Networking and backend integration

The shared networking layer is under `core/network/`.

Files visible in the current project structure include:

- `ApiConfig.kt` --- API configuration.
- `ApiService.kt` --- shared API service definitions.
- `AuthInterceptor.kt` --- authentication header handling.
- `NetworkModule.kt` --- network client configuration.
- `NetworkResult.kt` --- network result representation.
- `TokenAuthenticator.kt` --- authentication recovery support.

Authentication API and repository files are also present under
`data/remote/` and `data/repository/`.

### API base path

The backend API is versioned with:

```text
/api/v1/
```

### Local development URLs

---

Environment Base URL

---

Android emulator → backend on `http://10.0.2.2:5000/api/v1/`
development computer

Backend accessed from the same `http://localhost:5000/api/v1/`
computer

Production Your deployed HTTPS API base URL

---

`10.0.2.2` is the Android emulator's special route to the development
computer's loopback interface. A physical device needs a reachable host
address or deployed API URL.

Do not use a development HTTP URL for production. Configure secure HTTPS
networking for deployed environments.

---

## Authentication and session handling

The current authentication plan is email/password with email OTP
verification.

### Android authentication responsibilities

- Collect and validate authentication form input.
- Call registration and login APIs.
- Display OTP verification flow.
- Support forgot-password and reset-password screens.
- Maintain authentication state.
- Store and retrieve tokens through the token-storage implementation.
- Attach access credentials to authenticated requests.
- Support refresh-token handling through the configured network
  authenticator.
- Clear local tokens on logout.

### Local authentication storage

The current project includes:

```text
data/local/auth/TokenDataStore.kt
```

The app also includes onboarding preference storage:

```text
data/local/OnboardingDataStore.kt
```

Use platform-appropriate secure handling for sensitive credentials. Do
not store passwords or OTP values in plain preferences.

---

## UI and design principles

MyLife uses **Jetpack Compose** with a **Material 3 Expressive** visual
direction.

Shared theme files are located under:

```text
ui/theme/
├── Color.kt
├── Shape.kt
├── Theme.kt
└── Type.kt
```

The design system also has dedicated component, theme and typography
directories under `core/designsystem/`.

### UI standards

- Consistent color, typography, shape and spacing systems.
- Light, dark and system theme support.
- Responsive layouts across supported device sizes.
- Correct scrolling and system insets.
- Clear visual hierarchy and readable content.
- Reusable Compose components.
- Accessible semantics and touch targets.
- Consistent navigation and interaction patterns.

### Screen state standards

Feature screens should account for:

- Initial loading.
- Content loaded successfully.
- Empty content.
- Recoverable errors and retry.
- Form validation.
- Submission progress.
- Success feedback.
- Destructive-action confirmation where appropriate.

---

## Local data and storage

The application follows a cloud-backed data approach for primary
personal records.

### Stored locally

- Authentication tokens through the token-storage implementation.
- Onboarding completion state.
- App preferences such as theme selection.
- Other small client-side preferences where appropriate.

### Stored through the backend

- User profile and account data.
- Tasks and reminders.
- Calendar events.
- Transactions and categories.
- Goals and habits.
- Notifications.
- Notes and journal entries.
- Document metadata and uploaded files.

The Android app should not become the authoritative store for primary
personal records. The backend is responsible for persistence and
user-level access control.

---

## Getting started

### Prerequisites

Install:

- Android Studio.
- Android SDK required by the project.
- JDK version required by the Gradle configuration.
- Git.
- A running MyLife backend and accessible MongoDB environment for
  API-backed features.
- Android emulator or a compatible physical Android device.

### Clone the repository

If using the standalone Android repository:

```bash
git clone <YOUR_ANDROID_REPOSITORY_URL>
cd <YOUR_ANDROID_REPOSITORY_DIRECTORY>
```

If using the complete MyLife monorepo:

```bash
cd "MyLife App/mylife-android"
```

Replace placeholders with the actual repository URL and directory name.

### Open in Android Studio

1.  Open Android Studio.
2.  Select **Open**.
3.  Choose the `mylife-android/` directory.
4.  Wait for Gradle sync to complete.
5.  Review the API base URL configuration.
6.  Start an emulator or connect a device.
7.  Select the `app` run configuration.
8.  Click **Run**.

---

## Configuration

### Development API URL

For an Android emulator connecting to a backend running on the same
development computer, configure:

```text
http://10.0.2.2:5000/api/v1/
```

Check the actual configuration in `core/network/ApiConfig.kt` and use
the appropriate development or production base URL.

### Backend availability

API-backed screens require the MyLife backend to be running and
reachable. The Android app repository does not contain the backend
runtime or MongoDB database.

See the backend repository's README for server setup, environment
variables, database configuration and API details.

---

## Build and run

From the `mylife-android/` directory, build a debug APK:

**Windows PowerShell:**

```powershell
.\gradlew.bat assembleDebug
```

**macOS / Linux:**

```bash
./gradlew assembleDebug
```

Run unit tests:

**Windows PowerShell:**

```powershell
.\gradlew.bat test
```

**macOS / Linux:**

```bash
./gradlew test
```

Run connected Android tests:

**Windows PowerShell:**

```powershell
.\gradlew.bat connectedAndroidTest
```

**macOS / Linux:**

```bash
./gradlew connectedAndroidTest
```

The generated debug APK is normally located under:

```text
app/build/outputs/apk/debug/
```

Build outputs are generated files and should not be committed.

---

## Testing

The project contains Android test source sets:

```text
app/src/test/
app/src/androidTest/
```

### Unit testing

Use unit tests for:

- ViewModel state transitions.
- Input validation.
- Repository result handling.
- Domain logic and use cases.
- Error and cancellation behavior.

### Instrumented testing

Use instrumented tests for:

- Compose UI behavior.
- Navigation flows.
- Form interactions.
- Device-specific UI behavior.
- Integration paths that require Android framework components.

### Manual feature verification

Before considering a feature complete, verify:

- Correct API request and response mapping.
- Loading and empty states.
- Validation and server error handling.
- Retry behavior.
- Authentication expiry and logout behavior.
- Navigation and back-stack behavior.
- Layout on different screen sizes.
- Light and dark themes.

---

## Development conventions

### Adding a new feature

Use this workflow to keep the Android frontend aligned with the backend
API:

1.  Review the backend model, validation, route and response contract.
2.  Confirm the endpoint using API documentation or an API client.
3.  Add Android request and response models.
4.  Add or update the Retrofit API service.
5.  Implement the repository.
6.  Define UI state.
7.  Implement ViewModel actions.
8.  Build Compose screens and reusable components.
9.  Add navigation routes.
10. Handle loading, empty, error, retry and success states.
11. Build and test on an emulator.
12. Update this README if the project structure or setup changes.

### Code organization

- Keep feature-specific code inside its feature package.
- Keep shared reusable UI in the design system.
- Keep API calls out of composable UI functions.
- Keep business and presentation logic out of `MainActivity`.
- Use ViewModels for screen state and actions.
- Use repositories for data access.
- Keep API request and response models aligned with the backend
  contract.
- Avoid unrelated refactoring while implementing an isolated feature.

### Naming

Prefer descriptive names:

- `FeatureScreen.kt`
- `FeatureViewModel.kt`
- `FeatureUiState.kt`
- `FeatureRepository.kt`
- `FeatureModels.kt`

Follow the established naming and package conventions in the relevant
feature when extending existing code.

---

## Monorepo relationship

The Android frontend is one part of the wider MyLife system.

```text
MyLife App/
├── documentation/
├── mylife-android/     # This Android frontend codebase
├── mylife-backend/     # Node.js + Express REST API
├── .gitignore
└── README.md           # Full-stack project overview
```

### Responsibilities

---

Layer Owns

---

Android frontend Screens, navigation, local
preferences, input handling and
presentation state

Backend Authentication, authorization,
business rules, validation and API
responses

MongoDB Persistent application records

Backend storage service Uploaded document storage and
retrieval

Shared documentation Architecture, API contracts and
development guidance

---

Keep API contracts synchronized between `mylife-android/` and
`mylife-backend/`. A change to a backend request or response may require
corresponding Android model, repository and UI updates.

---

## Roadmap

The overall product roadmap includes the following workstreams:

---

Stage Scope

---

Foundation Android project setup, shared UI,
navigation and networking

Authentication Onboarding, registration, login,
OTP and password recovery

Core productivity Dashboard, tasks, reminders,
calendar, goals and habits

Finance Transactions, categories and
analytics

Account management Profile, settings, theme, devices
and sessions

Personal workspace Notes, Journal and Documents

Quality and release Testing, accessibility,
performance, security and
production release

---

The roadmap is a planning overview, not a completion checklist. Verify
each feature's UI, API integration and tests independently.

---

## Security and privacy

- Never commit API secrets, signing keys or credentials.
- Do not hardcode production API credentials in the Android app.
- Use HTTPS for production API communication.
- Do not log passwords, OTPs, access tokens or refresh tokens.
- Store authentication tokens using an appropriate secure
  implementation.
- Request only permissions required by the feature.
- Keep document access behind backend authorization.
- Avoid placing sensitive personal records in logs or analytics.
- Review Android backup and data-extraction rules for sensitive app
  data.
- Keep dependencies updated and review security advisories.

---

## Contributing

Contributions should preserve the existing architecture and user
experience.

1.  Keep changes focused and feature-oriented.
2.  Follow the established Kotlin and Compose conventions.
3.  Match backend API contracts.
4.  Include appropriate tests for new behavior.
5.  Handle loading, empty, error and success states.
6.  Avoid committing generated build files, local configuration or
    secrets.
7.  Update documentation when setup or architecture changes.

For larger changes, describe the problem, implementation approach and
verification performed in the pull request.

---

## License

No license has been specified for this repository yet. Unless a license
is added, all rights are reserved by the project owner.

---

**MyLife Android**

_Your life, organized in one place._

Built with Kotlin, Jetpack Compose and Material 3 Expressive.
