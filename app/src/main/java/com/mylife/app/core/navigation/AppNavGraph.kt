package com.mylife.app.core.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

import com.mylife.app.feature.auth.AuthUiState
import com.mylife.app.feature.auth.AuthViewModel
import com.mylife.app.feature.auth.login.LoginScreen
import com.mylife.app.feature.auth.otp.OtpVerificationScreen
import com.mylife.app.feature.auth.password.ForgotPasswordScreen
import com.mylife.app.feature.auth.password.ResetPasswordScreen
import com.mylife.app.feature.auth.register.RegisterScreen

import com.mylife.app.feature.onboarding.LandingScreen
import com.mylife.app.feature.onboarding.OnboardingScreen
import com.mylife.app.feature.onboarding.OnboardingViewModel

import com.mylife.app.feature.startup.StartupState
import com.mylife.app.feature.startup.StartupViewModel

import com.mylife.app.feature.home.DashboardScreen
import com.mylife.app.feature.notifications.NotificationScreen

import com.mylife.app.feature.tasks.TaskScreen
import com.mylife.app.feature.tasks.TaskCreateEditScreen
import com.mylife.app.feature.tasks.data.model.TaskDto

import com.mylife.app.feature.more.MoreScreen

import com.mylife.app.feature.reminders.ReminderCreateEditScreen
import com.mylife.app.feature.reminders.data.model.ReminderDto
import com.mylife.app.feature.reminders.ReminderScreen

import com.mylife.app.feature.calendar.CalendarScreen
import com.mylife.app.feature.calendar.CalendarViewModel
import com.mylife.app.feature.calendar.data.model.EventDto
import com.mylife.app.feature.calendar.EventCreateEditScreen

import com.mylife.app.feature.habits.HabitsScreen
import com.mylife.app.feature.habits.HabitViewModel
import com.mylife.app.feature.habits.HabitCreateEditScreen
import com.mylife.app.feature.habits.data.model.HabitDto
import com.mylife.app.feature.habits.HabitDetailScreen

import com.mylife.app.feature.goals.data.model.GoalDto
import com.mylife.app.feature.goals.presentation.viewmodel.GoalViewModel
import com.mylife.app.feature.goals.presentation.screens.GoalsScreen
import com.mylife.app.feature.goals.presentation.screens.GoalCreateEditScreen
import com.mylife.app.feature.goals.presentation.screens.GoalDetailScreen

import com.mylife.app.feature.finance.FinanceScreen
import com.mylife.app.feature.finance.FinanceViewModel
import com.mylife.app.feature.finance.TransactionCreateEditScreen
import com.mylife.app.feature.finance.TransactionDetailScreen
import com.mylife.app.feature.finance.data.model.FinanceTransactionDto
import com.mylife.app.feature.finance.CategoryManagementScreen

import com.mylife.app.feature.finance.FinanceAnalyticsScreen
import com.mylife.app.feature.finance.FinanceAnalyticsViewModel

import com.mylife.app.feature.profile.presentation.screens.ProfileScreen
import com.mylife.app.feature.profile.presentation.screens.EditProfileScreen
import com.mylife.app.feature.profile.presentation.viewmodel.ProfileViewModel
import com.mylife.app.feature.settings.ui.SettingsScreen

import com.mylife.app.feature.notes.NotesScreen
import com.mylife.app.feature.notes.data.model.NoteDto
import com.mylife.app.feature.notes.NoteCreateEditScreen

import com.mylife.app.feature.journal.JournalScreen
import com.mylife.app.feature.journal.JournalCreateEditScreen
import com.mylife.app.feature.journal.JournalViewModel
import com.mylife.app.feature.journal.data.model.JournalDto

import com.mylife.app.feature.documents.presentation.DocumentScreen
import com.mylife.app.feature.documents.presentation.DocumentViewModel
import com.mylife.app.feature.documents.presentation.DocumentUploadScreen
import com.mylife.app.feature.documents.data.model.DocumentDto
import com.mylife.app.feature.documents.presentation.DocumentDetailScreen

import com.mylife.app.feature.devices.presentation.DevicesScreen
import com.mylife.app.feature.devices.presentation.SessionsScreen


private data class BottomDestination(
    val route: String,
    val label: String,
    val symbol: String
)

private val bottomDestinations = listOf(
    BottomDestination(AppDestination.DASHBOARD, "Home", "⌂"),
    BottomDestination(AppDestination.TASKS, "Tasks", "✓"),
    BottomDestination(AppDestination.CALENDAR, "Calendar", "▦"),
    BottomDestination(AppDestination.FINANCE, "Finance", "₹"),
    BottomDestination(AppDestination.MORE, "More", "•••")
)


@Composable
fun AppNavGraph(
    navController: NavHostController = rememberNavController()
) {
    val authViewModel: AuthViewModel = hiltViewModel()
    val startupViewModel: StartupViewModel = hiltViewModel()
    val onboardingViewModel: OnboardingViewModel = hiltViewModel()

    val authState by authViewModel.uiState.collectAsState()
    val pendingEmail by authViewModel.pendingEmail.collectAsState()
    val startupState by startupViewModel.state.collectAsState()

    val logoutCompleted by authViewModel.logoutCompleted.collectAsState()
    val isLoggingOut by authViewModel.isLoggingOut.collectAsState()

    // Holds the task being edited.
    // Null means that the user is creating a new task.
    var taskToEdit by remember {
        mutableStateOf<TaskDto?>(null)
    }

    var eventToEdit by remember {
        mutableStateOf<EventDto?>(null)
    }

    var reminderToEdit by remember {
        mutableStateOf<ReminderDto?>(null)
    }

    var habitToEdit by remember {
        mutableStateOf<HabitDto?>(null)
    }

    var habitToView by remember {
        mutableStateOf<HabitDto?>(null)
    }

    var goalToEdit by remember {
        mutableStateOf<GoalDto?>(null)
    }

    var goalToView by remember {
        mutableStateOf<GoalDto?>(null)
    }

    var transactionToEdit by remember {
        mutableStateOf<FinanceTransactionDto?>(null)
    }

    var transactionToView by remember {
        mutableStateOf<FinanceTransactionDto?>(null)
    }

    var noteToEdit by remember {
        mutableStateOf<NoteDto?>(null)
    }

    var journalToEdit by remember {
        mutableStateOf<JournalDto?>(null)
    }

    var documentToView by remember {
        mutableStateOf<DocumentDto?>(null)
    }

    LaunchedEffect(Unit) {
        startupViewModel.checkStartup()
    }

    LaunchedEffect(logoutCompleted) {
        if (logoutCompleted) {
            navController.navigate(AppDestination.LOGIN) {
                popUpTo(AppDestination.DASHBOARD) {
                    inclusive = true
                }
                launchSingleTop = true
            }

            authViewModel.resetLogoutState()
        }
    }

    LaunchedEffect(startupState) {
        val destination = when (startupState) {
            StartupState.Loading -> null
            StartupState.Onboarding -> AppDestination.ONBOARDING
            StartupState.Landing -> AppDestination.LANDING
            StartupState.Authenticated -> AppDestination.DASHBOARD
        }

        if (destination != null) {
            navController.navigate(destination) {
                popUpTo(AppDestination.SPLASH) {
                    inclusive = true
                }
                launchSingleTop = true
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = AppDestination.SPLASH
    ) {

        // SPLASH
        composable(AppDestination.SPLASH) {
            FullScreenLoading()
        }

        // LANDING
        composable(AppDestination.LANDING) {
            LandingScreen(
                onGetStarted = {
                    authViewModel.resetState()
                    navController.navigate(AppDestination.REGISTER)
                },
                onLogin = {
                    authViewModel.resetState()
                    navController.navigate(AppDestination.LOGIN)
                }
            )
        }

        // ONBOARDING
        composable(AppDestination.ONBOARDING) {
            OnboardingScreen(
                onFinished = {
                    onboardingViewModel.completeOnboarding {
                        navController.navigate(AppDestination.LANDING) {
                            popUpTo(AppDestination.ONBOARDING) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                }
            )
        }

        // LOGIN
        composable(AppDestination.LOGIN) {
            val isLoading = authState is AuthUiState.Loading
            val errorMessage = (authState as? AuthUiState.Error)?.message

            LaunchedEffect(authState) {
                if (authState is AuthUiState.Success) {
                    navController.navigate(AppDestination.DASHBOARD) {
                        popUpTo(AppDestination.LOGIN) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                    authViewModel.resetState()
                }
            }

            LoginScreen(
                isLoading = isLoading,
                errorMessage = errorMessage,
                onLogin = { email, password ->
                    authViewModel.login(email, password)
                },
                onRegister = {
                    authViewModel.resetState()
                    navController.navigate(AppDestination.REGISTER)
                },
                onForgotPassword = {
                    authViewModel.resetState()
                    navController.navigate(AppDestination.FORGOT_PASSWORD)
                }
            )
        }

        // REGISTER
        composable(AppDestination.REGISTER) {
            val isLoading = authState is AuthUiState.Loading
            val errorMessage = (authState as? AuthUiState.Error)?.message

            LaunchedEffect(authState) {
                if (authState is AuthUiState.Success) {
                    navController.navigate(AppDestination.OTP_VERIFICATION) {
                        popUpTo(AppDestination.REGISTER) {
                            inclusive = true
                        }
                    }
                    authViewModel.resetState()
                }
            }

            RegisterScreen(
                isLoading = isLoading,
                errorMessage = errorMessage,
                onRegister = { name, email, password, confirmPassword ->
                    authViewModel.register(
                        name,
                        email,
                        password,
                        confirmPassword
                    )
                },
                onLogin = {
                    authViewModel.resetState()
                    navController.navigate(AppDestination.LOGIN)
                }
            )
        }

        // EMAIL OTP
        composable(AppDestination.OTP_VERIFICATION) {
            val isLoading = authState is AuthUiState.Loading
            val errorMessage = (authState as? AuthUiState.Error)?.message

            LaunchedEffect(authState) {
                if (authState is AuthUiState.Success) {
                    navController.navigate(AppDestination.LOGIN) {
                        popUpTo(AppDestination.OTP_VERIFICATION) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                    authViewModel.resetState()
                }
            }

            OtpVerificationScreen(
                email = pendingEmail,
                isLoading = isLoading,
                errorMessage = errorMessage,
                onVerify = { otp ->
                    authViewModel.verifyEmail(otp)
                },
                onResend = {
                    authViewModel.resendOtp()
                }
            )
        }

        // FORGOT PASSWORD
        composable(AppDestination.FORGOT_PASSWORD) {
            val isLoading = authState is AuthUiState.Loading
            val errorMessage = (authState as? AuthUiState.Error)?.message

            LaunchedEffect(authState) {
                if (authState is AuthUiState.Success) {
                    navController.navigate(AppDestination.RESET_PASSWORD) {
                        popUpTo(AppDestination.FORGOT_PASSWORD) {
                            inclusive = true
                        }
                    }
                    authViewModel.resetState()
                }
            }

            ForgotPasswordScreen(
                isLoading = isLoading,
                errorMessage = errorMessage,
                onSubmit = { email ->
                    authViewModel.forgotPassword(email)
                },
                onBackToLogin = {
                    authViewModel.resetState()
                    navController.popBackStack()
                }
            )
        }

        // RESET PASSWORD
        composable(AppDestination.RESET_PASSWORD) {
            val isLoading = authState is AuthUiState.Loading
            val errorMessage = (authState as? AuthUiState.Error)?.message

            LaunchedEffect(authState) {
                if (authState is AuthUiState.Success) {
                    navController.navigate(AppDestination.LOGIN) {
                        popUpTo(AppDestination.RESET_PASSWORD) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                    authViewModel.resetState()
                }
            }

            ResetPasswordScreen(
                isLoading = isLoading,
                errorMessage = errorMessage,
                onReset = { otp, password, confirmPassword ->
                    authViewModel.resetPassword(
                        otp,
                        password,
                        confirmPassword
                    )
                }
            )
        }

        // MAIN APP: DASHBOARD
        composable(AppDestination.DASHBOARD) {
            MainAppScaffold(
                currentRoute = AppDestination.DASHBOARD,
                navController = navController
            ) {
                DashboardScreen(
                    onNotificationsClick = {
                        navController.navigate(AppDestination.NOTIFICATIONS)
                    },
                    onProfileClick = {
                        navController.navigate(AppDestination.PROFILE)
                    },
                    onTasksClick = {
                        navController.navigate(AppDestination.TASKS)
                    },
                    onCalendarClick = {
                        navController.navigate(AppDestination.CALENDAR)
                    },
                    onRemindersClick = {
                        navController.navigate(AppDestination.REMINDERS)
                    },
                    onAddTaskClick = {
                        taskToEdit = null
                        navController.navigate(AppDestination.TASK_CREATE)
                    },
                    onAddReminderClick = {
                        reminderToEdit = null
                        navController.navigate(AppDestination.REMINDER_CREATE)
                    },
                    onAddExpenseClick = {
                        navController.navigate(AppDestination.FINANCE)
                    },
                    onAddNoteClick = {
                        navController.navigate(AppDestination.NOTES)
                    },
                    onTaskClick = {
                        navController.navigate(AppDestination.TASKS)
                    }
                )
            }
        }

        // MAIN APP: TASKS
        composable(AppDestination.TASKS) {
            MainAppScaffold(
                currentRoute = AppDestination.TASKS,
                navController = navController
            ) {
                TaskScreen(
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onAddTaskClick = {
                        taskToEdit = null
                        navController.navigate(AppDestination.TASK_CREATE)
                    },
                    onEditTaskClick = { task ->
                        taskToEdit = task
                        navController.navigate(AppDestination.TASK_CREATE)
                    }
                )
            }
        }

        // CREATE OR EDIT TASK
        composable(AppDestination.TASK_CREATE) {
            TaskCreateEditScreen(
                task = taskToEdit,
                onBackClick = {
                    taskToEdit = null
                    navController.popBackStack()
                },
                onSaved = {
                    taskToEdit = null
                    navController.popBackStack()
                }
            )
        }

        // MAIN APP: CALENDAR
        composable(AppDestination.CALENDAR) {
            val calendarViewModel: CalendarViewModel = hiltViewModel()

            MainAppScaffold(
                currentRoute = AppDestination.CALENDAR,
                navController = navController
            ) {
                CalendarScreen(
                    viewModel = calendarViewModel,
                    onAddEvent = {
                        eventToEdit = null
                        navController.navigate(AppDestination.EVENT_CREATE)
                    },
                    onEventClick = { event ->
                        eventToEdit = event
                        navController.navigate(AppDestination.EVENT_CREATE)
                    }
                )
            }
        }

        // CREATE OR EDIT EVENT
        composable(AppDestination.EVENT_CREATE) {
            val calendarEntry = remember {
                navController.getBackStackEntry(AppDestination.CALENDAR)
            }
            val calendarViewModel: CalendarViewModel = hiltViewModel(calendarEntry)

            EventCreateEditScreen(
                viewModel = calendarViewModel,
                event = eventToEdit,
                onBackClick = {
                    eventToEdit = null
                    navController.popBackStack()
                },
                onSaved = {
                    eventToEdit = null
                    navController.popBackStack()
                }
            )
        }

        // MAIN APP: FINANCE
        composable(AppDestination.FINANCE) {

            val financeViewModel: FinanceViewModel = hiltViewModel()

            MainAppScaffold(
                currentRoute = AppDestination.FINANCE,
                navController = navController
            ) {
                FinanceScreen(
                    viewModel = financeViewModel,

                    onAddTransaction = {
                        transactionToEdit = null
                        navController.navigate(AppDestination.TRANSACTION_CREATE)
                    },

                    onTransactionClick = { transaction ->
                        transactionToView = transaction
                        navController.navigate(AppDestination.TRANSACTION_DETAIL)
                    },

                    onManageCategories = {
                        navController.navigate(AppDestination.CATEGORY_MANAGEMENT)
                    },

                    onAnalyticsClick = {
                        navController.navigate(AppDestination.FINANCE_ANALYTICS)
                    }
                )
            }
        }

        // CREATE OR EDIT TRANSACTION
        composable(AppDestination.TRANSACTION_CREATE) {

            val financeEntry = remember {
                navController.getBackStackEntry(AppDestination.FINANCE)
            }

            val financeViewModel: FinanceViewModel = hiltViewModel(financeEntry)

            TransactionCreateEditScreen(
                viewModel = financeViewModel,
                transaction = transactionToEdit,

                onBackClick = {
                    transactionToEdit = null
                    navController.popBackStack()
                },

                onSaved = {
                    transactionToEdit = null
                    navController.popBackStack()
                }
            )
        }

        // TRANSACTION DETAIL
        composable(AppDestination.TRANSACTION_DETAIL) {

            val financeEntry = remember {
                navController.getBackStackEntry(AppDestination.FINANCE)
            }

            val financeViewModel: FinanceViewModel = hiltViewModel(financeEntry)

            transactionToView?.let { transaction ->

                TransactionDetailScreen(
                    transaction = transaction,
                    categories = financeViewModel.uiState.collectAsState().value.categories,

                    onBackClick = {
                        transactionToView = null
                        navController.popBackStack()
                    },

                    onEditClick = { selectedTransaction ->
                        transactionToEdit = selectedTransaction
                        navController.navigate(AppDestination.TRANSACTION_CREATE)
                    },

                    onDelete = { selectedTransaction ->
                        financeViewModel.deleteTransaction(selectedTransaction)
                        transactionToView = null
                        navController.popBackStack()
                    }
                )
            }
        }

        composable(AppDestination.FINANCE_ANALYTICS) {
            val analyticsViewModel: FinanceAnalyticsViewModel = hiltViewModel()

            FinanceAnalyticsScreen(
                viewModel = analyticsViewModel,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // CATEGORY MANAGEMENT
        composable(AppDestination.CATEGORY_MANAGEMENT) {

            val financeEntry = remember {
                navController.getBackStackEntry(AppDestination.FINANCE)
            }

            val financeViewModel: FinanceViewModel =
                hiltViewModel(financeEntry)

            CategoryManagementScreen(
                viewModel = financeViewModel,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // MAIN APP: MORE
        composable(AppDestination.MORE) {
            MainAppScaffold(
                currentRoute = AppDestination.MORE,
                navController = navController
            ) {
                MoreScreen(
                    onNavigate = { route ->
                        navController.navigate(route) {
                            launchSingleTop = true
                        }
                    }
                )
            }
        }

        // ADDITIONAL MODULES
        composable(AppDestination.REMINDERS) {
            ReminderScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onAddReminderClick = {
                    reminderToEdit = null
                    navController.navigate(AppDestination.REMINDER_CREATE)
                },
                onEditReminder = { reminder ->
                    reminderToEdit = reminder
                    navController.navigate(AppDestination.REMINDER_CREATE)
                }
            )
        }

        composable(AppDestination.REMINDER_CREATE) {
            ReminderCreateEditScreen(
                reminder = reminderToEdit,
                onBackClick = {
                    reminderToEdit = null
                    navController.popBackStack()
                },
                onSaved = {
                    reminderToEdit = null
                    navController.popBackStack()
                }
            )
        }

        // HABITS
        composable(AppDestination.HABITS) {
            val habitViewModel: HabitViewModel = hiltViewModel()

            MainAppScaffold(
                currentRoute = AppDestination.MORE,
                navController = navController
            ) {
                HabitsScreen(
                    viewModel = habitViewModel,

                    onCreateHabit = {
                        habitToEdit = null
                        navController.navigate(AppDestination.HABIT_CREATE)
                    },

                    onEditHabit = { habit ->
                        habitToEdit = habit
                        navController.navigate(AppDestination.HABIT_CREATE)
                    },

                    onHabitClick = { habit ->
                        habitToView = habit
                        navController.navigate(AppDestination.HABIT_DETAIL)
                    }
                )
            }
        }

        // HABIT DETAIL
        composable(AppDestination.HABIT_DETAIL) {
            val habitEntry = remember {
                navController.getBackStackEntry(AppDestination.HABITS)
            }

            val habitViewModel: HabitViewModel = hiltViewModel(habitEntry)

            habitToView?.let { habit ->
                HabitDetailScreen(
                    viewModel = habitViewModel,
                    habit = habit,
                    onBackClick = {
                        habitToView = null
                        navController.popBackStack()
                    },
                    onEditClick = { selectedHabit ->
                        habitToEdit = selectedHabit
                        navController.navigate(AppDestination.HABIT_CREATE)
                    }
                )
            }
        }

        // CREATE OR EDIT HABIT
        composable(AppDestination.HABIT_CREATE) {

            // Reuse the Habits screen ViewModel.
            val habitEntry = remember {
                navController.getBackStackEntry(AppDestination.HABITS)
            }

            val habitViewModel: HabitViewModel = hiltViewModel(habitEntry)

            HabitCreateEditScreen(
                viewModel = habitViewModel,
                habit = habitToEdit,

                onBackClick = {
                    habitToEdit = null
                    navController.popBackStack()
                },

                onSaved = {
                    habitToEdit = null
                    navController.popBackStack()
                }
            )
        }

        // ----------------------------------------------------
        // GOALS
        // ----------------------------------------------------

        composable(AppDestination.GOALS) {

            val goalViewModel: GoalViewModel = hiltViewModel()

            MainAppScaffold(
                currentRoute = AppDestination.MORE,
                navController = navController
            ) {
                GoalsScreen(
                    viewModel = goalViewModel,

                    onCreateGoal = {
                        goalToEdit = null
                        navController.navigate(AppDestination.GOAL_CREATE)
                    },

                    onGoalClick = { goal ->
                        goalToView = goal
                        navController.navigate(AppDestination.GOAL_DETAIL)
                    },

                    onEditGoal = { goal ->
                        goalToEdit = goal
                        navController.navigate(AppDestination.GOAL_CREATE)
                    }
                )
            }
        }

        // ----------------------------------------------------
        // GOAL DETAIL
        // ----------------------------------------------------

        composable(AppDestination.GOAL_DETAIL) {

            val goalEntry = remember {
                navController.getBackStackEntry(AppDestination.GOALS)
            }

            val goalViewModel: GoalViewModel = hiltViewModel(goalEntry)

            goalToView?.let { goal ->
                GoalDetailScreen(
                    viewModel = goalViewModel,
                    goal = goal,

                    onBackClick = {
                        goalToView = null
                        navController.popBackStack()
                    },

                    onEditClick = { selectedGoal ->
                        goalToEdit = selectedGoal
                        navController.navigate(AppDestination.GOAL_CREATE)
                    }
                )
            }
        }

        // ----------------------------------------------------
        // CREATE OR EDIT GOAL
        // ----------------------------------------------------
        composable(AppDestination.GOAL_CREATE) {

            val goalEntry = remember {
                navController.getBackStackEntry(AppDestination.GOALS)
            }

            val goalViewModel: GoalViewModel = hiltViewModel(goalEntry)

            GoalCreateEditScreen(
                viewModel = goalViewModel,
                goal = goalToEdit,

                onBackClick = {
                    goalToEdit = null
                    navController.popBackStack()
                },

                onSaved = {
                    goalToEdit = null
                    navController.popBackStack()
                }
            )
        }

        composable(AppDestination.NOTES) {
            MainAppScaffold(
                currentRoute = AppDestination.MORE,
                navController = navController
            ) {
                NotesScreen(
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onAddNoteClick = {
                        noteToEdit = null
                        navController.navigate(AppDestination.NOTE_CREATE)
                    },
                    onEditNoteClick = { note ->
                        noteToEdit = note
                        navController.navigate(AppDestination.NOTE_CREATE)
                    }
                )
            }
        }

        composable(AppDestination.NOTE_CREATE) {
            NoteCreateEditScreen(
                note = noteToEdit,
                onBackClick = {
                    navController.popBackStack()
                },
                onSaved = {
                    noteToEdit = null
                    navController.popBackStack()
                }
            )
        }

        // JOURNAL
        composable(AppDestination.JOURNAL) {

            val journalViewModel: JournalViewModel = hiltViewModel()
            val journalState by journalViewModel.uiState.collectAsState()

            MainAppScaffold(
                currentRoute = AppDestination.MORE,
                navController = navController
            ) {
                JournalScreen(
                    state = journalState,

                    onSearchChange = { query ->
                        journalViewModel.search(query)
                    },

                    onSearch = {
                        journalViewModel.submitSearch()
                    },

                    onMoodSelected = { mood ->
                        journalViewModel.setMood(mood)
                    },

                    onSortChange = { sort ->
                        journalViewModel.setSortOrder(sort)
                    },

                    onRefresh = {
                        journalViewModel.refresh()
                    },

                    onLoadMore = {
                        journalViewModel.loadMore()
                    },

                    onEntryClick = { entry ->
                        journalToEdit = entry
                        navController.navigate(AppDestination.JOURNAL_CREATE)
                    },

                    onAddClick = {
                        journalToEdit = null
                        navController.navigate(AppDestination.JOURNAL_CREATE)
                    },

                    onRetry = {
                        journalViewModel.loadEntries()
                    }
                )
            }
        }

        // CREATE OR EDIT JOURNAL ENTRY
        composable(AppDestination.JOURNAL_CREATE) {

            // Reuse the Journal screen's ViewModel.
            val journalEntry = remember {
                navController.getBackStackEntry(AppDestination.JOURNAL)
            }

            val journalViewModel: JournalViewModel =
                hiltViewModel(journalEntry)

            JournalCreateEditScreen(
                entry = journalToEdit,
                viewModel = journalViewModel,

                onBackClick = {
                    journalToEdit = null
                    navController.popBackStack()
                },

                onSaved = {
                    journalToEdit = null
                    navController.popBackStack()
                }
            )
        }

        // DOCUMENTS
        composable(AppDestination.DOCUMENTS) {

            val documentViewModel: DocumentViewModel = hiltViewModel()

            MainAppScaffold(
                currentRoute = AppDestination.MORE,
                navController = navController
            ) {
                DocumentScreen(
                    viewModel = documentViewModel,

                    onUploadClick = {
                        navController.navigate(AppDestination.DOCUMENT_UPLOAD)
                    },

                    onDocumentClick = { document ->
                        documentToView = document
                        navController.navigate(AppDestination.DOCUMENT_DETAIL)
                    }
                )
            }
        }

        // DOCUMENT DETAIL
        composable(AppDestination.DOCUMENT_DETAIL) {

            val documentsEntry = remember {
                navController.getBackStackEntry(AppDestination.DOCUMENTS)
            }

            val documentViewModel: DocumentViewModel =
                hiltViewModel(documentsEntry)

            documentToView?.let { document ->

                DocumentDetailScreen(
                    document = document,
                    viewModel = documentViewModel,

                    onBackClick = {
                        documentToView = null
                        navController.popBackStack()
                    },

                    onDownloadClick = { selectedDocument ->
                        // Download integration will be added next.
                    },

                    onDeleted = {
                        documentToView = null
                        navController.popBackStack()
                    }
                )
            }
        }

        // DOCUMENT UPLOAD
        composable(AppDestination.DOCUMENT_UPLOAD) {

            val documentsEntry = remember {
                navController.getBackStackEntry(AppDestination.DOCUMENTS)
            }

            val documentViewModel: DocumentViewModel =
                hiltViewModel(documentsEntry)

            DocumentUploadScreen(
                viewModel = documentViewModel,

                onBackClick = {
                    navController.popBackStack()
                },

                onUploaded = {
                    navController.popBackStack()
                }
            )
        }

        // NOTIFICATIONS
        composable(AppDestination.NOTIFICATIONS) {
            MainAppScaffold(
                currentRoute = AppDestination.NOTIFICATIONS,
                navController = navController
            ) {
                NotificationScreen(
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }
        }

        // PROFILE
        composable(AppDestination.PROFILE) {

            val profileViewModel: ProfileViewModel = hiltViewModel()

            ProfileScreen(
                viewModel = profileViewModel,
                onBackClick = {
                    navController.popBackStack()
                },
                onEditClick = {
                    navController.navigate(AppDestination.EDIT_PROFILE)
                },
                onSettingsClick = {
                    navController.navigate(AppDestination.SETTINGS) {
                        launchSingleTop = true
                    }
                },
                onDevicesClick = {
                    navController.navigate(AppDestination.DEVICES) {
                        launchSingleTop = true
                    }
                },
                onSecurityClick = {
                    navController.navigate(AppDestination.SECURITY) {
                        launchSingleTop = true
                    }
                },
                onLogoutClick = {
                    authViewModel.logout()
                },
                isLoggingOut = isLoggingOut
            )
        }

        // EDIT PROFILE
        composable(AppDestination.EDIT_PROFILE) {

            val profileEntry = remember {
                navController.getBackStackEntry(AppDestination.PROFILE)
            }

            val profileViewModel: ProfileViewModel =
                hiltViewModel(profileEntry)

            EditProfileScreen(
                viewModel = profileViewModel,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // SETTINGS
        composable(AppDestination.SETTINGS) {
            SettingsScreen(
                onBack = { navController.popBackStack() }
            )
        }

        // DEVICES
        composable(AppDestination.DEVICES) {
            DevicesScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // SECURITY / SESSIONS
        composable(AppDestination.SECURITY) {
            SessionsScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onLoggedOut = {
                    navController.navigate(AppDestination.LOGIN) {
                        popUpTo(AppDestination.DASHBOARD) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }
    }
}


// ----------------------------------------------------
// MAIN APP SCAFFOLD
// ----------------------------------------------------

@Composable
private fun MainAppScaffold(
    currentRoute: String,
    navController: NavHostController,
    content: @Composable () -> Unit
) {
    Scaffold(
        bottomBar = {
            NavigationBar {
                bottomDestinations.forEach { destination ->
                    NavigationBarItem(
                        selected = currentRoute == destination.route,
                        onClick = {
                            navController.navigate(destination.route) {
                                popUpTo(AppDestination.DASHBOARD) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Text(
                                text = destination.symbol,
                                style = MaterialTheme.typography.titleLarge
                            )
                        },
                        label = {
                            Text(destination.label)
                        },
                        alwaysShowLabel = true
                    )
                }
            }
        }
    ) { innerPadding ->
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            content()
        }
    }
}


// ----------------------------------------------------
// MORE SCREEN
// ----------------------------------------------------

@Composable
private fun MoreContent(
    onNavigate: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "More",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Explore all your MyLife tools.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        val items = listOf(
            "Reminders" to AppDestination.REMINDERS,
            "Habits" to AppDestination.HABITS,
            "Goals" to AppDestination.GOALS,
            "Notes" to AppDestination.NOTES,
            "Journal" to AppDestination.JOURNAL,
            "Documents" to AppDestination.DOCUMENTS,
            "Notifications" to AppDestination.NOTIFICATIONS,
            "Profile" to AppDestination.PROFILE,
            "Settings" to AppDestination.SETTINGS
        )

        items.forEach { (label, route) ->
            OutlinedButton(
                onClick = { onNavigate(route) },
                modifier = Modifier.fillMaxSize()
            ) {
                Text(label)
            }
        }
    }
}


// ----------------------------------------------------
// ADDITIONAL MODULE PLACEHOLDER
// ----------------------------------------------------

@Composable
private fun AdditionalModuleScreen(
    title: String,
    navController: NavHostController
) {
    MainAppScaffold(
        currentRoute = AppDestination.MORE,
        navController = navController
    ) {
        PlaceholderContent(title)
    }
}


// ----------------------------------------------------
// PLACEHOLDER CONTENT
// ----------------------------------------------------

@Composable
private fun PlaceholderContent(title: String) {
    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium
        )
    }
}


// ----------------------------------------------------
// FULL SCREEN LOADING
// ----------------------------------------------------

@Composable
private fun FullScreenLoading() {
    androidx.compose.foundation.layout.Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}
