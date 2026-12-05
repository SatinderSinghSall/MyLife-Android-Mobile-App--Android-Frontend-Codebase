package com.mylife.app.core.navigation

object AppDestination {
    // Startup
    const val SPLASH = "splash"
    const val LANDING = "landing"
    const val ONBOARDING = "onboarding"

    // Authentication
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val OTP_VERIFICATION = "otp_verification"
    const val FORGOT_PASSWORD = "forgot_password"
    const val RESET_PASSWORD = "reset_password"

    // Main navigation
    const val DASHBOARD = "dashboard"
    const val TASKS = "tasks"
    const val TASK_CREATE = "task_create"
    const val TASK_DETAIL = "task_detail/{taskId}"
    const val CALENDAR = "calendar"
    const val EVENT_CREATE = "event_create"
    const val FINANCE = "finance"
    const val TRANSACTION_CREATE = "transaction_create"
    const val TRANSACTION_DETAIL = "transaction_detail"
    const val CATEGORY_MANAGEMENT = "category_management"
    const val FINANCE_ANALYTICS = "finance_analytics"

    const val MORE = "more"

    // Additional modules
    const val REMINDERS = "reminders"
    const val REMINDER_CREATE = "reminder_create"
    const val HABITS = "habits"
    const val HABIT_CREATE = "habit_create"
    const val HABIT_DETAIL = "habit_detail"

    // GOALS
    const val GOALS = "goals"
    const val GOAL_CREATE = "goal_create"
    const val GOAL_DETAIL = "goal_detail"

    const val NOTES = "notes"
    const val NOTE_CREATE = "note_create"
    const val JOURNAL = "journal"
    const val JOURNAL_CREATE = "journal_create"
    const val DOCUMENTS = "documents"
    const val DOCUMENT_UPLOAD = "document_upload"
    const val DOCUMENT_DETAIL = "document_detail"
    const val NOTIFICATIONS = "notifications"
    const val PROFILE = "profile"
    const val EDIT_PROFILE = "edit_profile"
    const val DEVICES = "devices"
    const val SECURITY = "security"
    const val SETTINGS = "settings"
}
