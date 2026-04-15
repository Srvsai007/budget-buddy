# Budget Buddy Android

Budget Buddy is a native Android expense tracking app built with Kotlin, Jetpack Compose, Room, and SharedPreferences.

The current implementation is local-first: user accounts, payments, and generated insights are stored on-device in the app database, and login state is persisted locally.

## Feature Summary

### Authentication and Access

- Login with username and password
- Signup with first name, last name, username, password, and monthly salary
- Forgot password flow with 3 steps:
   - Check whether the username exists
   - Validate the stored monthly salary
   - Set a new password
- Session persistence using SharedPreferences so previously logged-in users land directly on the dashboard
- Logout from the dashboard top bar

### Dashboard

- Personalized greeting using the logged-in user's name
- Monthly salary display
- Weekly budget utilization card at the top of the dashboard
   - Default weekly budget for a new user: `3500`
   - Shows spent amount, configured weekly budget, and a progress bar
   - Uses current-week payments only
- Month selector
- Year selector
- Refresh action
- Upload / Add shortcut to the expense entry screen

### Payments and Insights

- View payments for a selected month and year
- Day-level filter inside the Payments section
   - Defaults to today's day when the selected month/year is the current month/year
   - Resets to day `1` for non-current periods
- Spending insights section above payments
- Category pie chart for the selected month's payments
- Generated textual insights including:
   - Total spent
   - Top category
   - Average per transaction
   - Top spends summary

### Expense Capture

- Manual expense entry with:
   - Transaction date picker
   - Payment mode selector
   - Item name
   - Item type selector
   - Amount
- PDF bill upload flow
   - Choose a PDF from device storage
   - Extract text locally
   - Parse bill details locally
   - Save an expense record from extracted values

### Payment Editing

- Edit action available on payment cards
- Edit is enabled only for payments whose transaction date is equal to the current date
- Edit dialog supports updating:
   - Transaction date
   - Payment mode
   - Item name
   - Item type
   - Amount

### User Profile

- View and update user profile details
- Editable fields:
   - First name
   - Last name
   - Username
   - Monthly salary
   - Budget per week
   - Password change using current password verification

## Screen Flow

The app navigation is implemented with six routes:

- `login`
- `signup`
- `forgot_password`
- `dashboard`
- `upload_bill`
- `user_details`

Typical user flow:

1. User signs up or logs in
2. App stores the session locally
3. User lands on dashboard
4. User reviews monthly payments and insights
5. User adds expenses manually or through PDF upload
6. User updates profile details or weekly budget from the profile screen

## Storage Model

### Local Database (Room)

The app persists data in a Room database with three main entities:

- `users`
- `payments`
- `spending_insights`

Current stored user fields include:

- Username
- First name
- Last name
- Password hash
- Monthly salary
- Weekly budget
- Created timestamp

Current stored payment fields include:

- Payment ID
- Username
- Transaction date
- Payment mode
- Item name
- Item type
- Amount
- Created timestamp

### Session Storage

SharedPreferences is used to persist:

- Username
- First name
- Last name

This is used for session restoration and dashboard greeting.

## Current Technical Architecture

The app follows a simple layered structure:

- UI: Compose screens and navigation
- Repository: `AppRepository`
- Domain services:
   - `AuthService`
   - `PaymentService`
   - `BillService`
   - `SpendingInsightService`
- Persistence: Room DAOs and entities
- Session: SharedPreferences-backed `SessionManager`

Important runtime behavior:

- Authentication is validated against local Room data
- Passwords are stored as hashes
- Payment filtering by month/year is performed in the domain layer based on stored transaction dates
- Spending insights are generated from local payment data and also cached in the `spending_insights` table
- PDF bill processing is local and uses text extraction plus heuristic parsing utilities

## UI and UX Notes

- The app uses Jetpack Compose with Material 3
- UI has been styled with a warm, cozy theme and polished cards, top bars, and dashboard surfaces
- Dropdown and date selection controls are implemented using button-triggered dialogs for reliable Android interaction behavior

## Project Structure

- `app/src/main/java/com/budgetbuddy/android/ui`
   - App composition, navigation, and screens
- `app/src/main/java/com/budgetbuddy/android/domain/service`
   - Authentication, payments, bill processing, and insight generation logic
- `app/src/main/java/com/budgetbuddy/android/data`
   - Entities, DAOs, models, repository, API definitions
- `app/src/main/java/com/budgetbuddy/android/session`
   - Session persistence
- `app/src/main/java/com/budgetbuddy/android/util`
   - Password hashing, PDF text extraction, and bill parsing helpers

## Build and Run

### Android Studio

1. Open `budget-buddy-android`
2. Let Gradle sync finish
3. Run the app on an emulator or Android device

### Command Line

```powershell
cd "C:\Users\RaviVenkataSaiKumarS\Budget Buddy App\budget-buddy-android"
.\gradlew.bat :app:assembleDebug
```

Generated APK:

- Debug: `app/build/outputs/apk/debug/app-debug.apk`

## Release Signing

Release signing is configured through:

- `keystore.properties`
- `app/release-keystore/budget-buddy-release.jks`

To build the signed release APK:

```powershell
cd "C:\Users\RaviVenkataSaiKumarS\Budget Buddy App\budget-buddy-android"
.\gradlew.bat clean assembleRelease
```

## Documentation Notes

This README documents the current Android implementation as verified from the codebase.

If new features are added, update these sections first:

- `Feature Summary`
- `Screen Flow`
- `Storage Model`
- `Current Technical Architecture`
