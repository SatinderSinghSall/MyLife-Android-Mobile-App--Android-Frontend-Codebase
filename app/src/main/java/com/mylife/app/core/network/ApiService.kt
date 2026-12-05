package com.mylife.app.core.network

import com.mylife.app.feature.home.data.model.ApiResponse
import com.mylife.app.feature.home.data.model.DashboardDto
import com.mylife.app.feature.home.data.model.ProfileDto

import com.mylife.app.feature.notifications.data.model.NotificationDto
import com.mylife.app.feature.notifications.data.model.NotificationListDataDto
import com.mylife.app.feature.notifications.data.model.UnreadCountDto
import com.mylife.app.feature.notifications.data.model.NotificationActionResultDto

import com.mylife.app.feature.tasks.data.model.TaskDto
import com.mylife.app.feature.tasks.data.model.TaskCreateRequest
import com.mylife.app.feature.tasks.data.model.TaskListResponse

import com.mylife.app.feature.reminders.data.model.ReminderDto
import com.mylife.app.feature.reminders.data.model.ReminderCreateRequest
import com.mylife.app.feature.reminders.data.model.ReminderListResponse

import com.mylife.app.feature.calendar.data.model.EventCreateRequest
import com.mylife.app.feature.calendar.data.model.EventDto
import com.mylife.app.feature.calendar.data.model.EventListResponse

import com.mylife.app.feature.habits.data.model.HabitDto
import com.mylife.app.feature.habits.data.model.HabitCreateRequest
import com.mylife.app.feature.habits.data.model.HabitListResponse
import com.mylife.app.feature.habits.data.model.HabitLogDto
import com.mylife.app.feature.habits.data.model.HabitLogCreateRequest
import com.mylife.app.feature.habits.data.model.HabitLogUpdateRequest
import com.mylife.app.feature.habits.data.model.HabitHistoryResponse
import com.mylife.app.feature.habits.data.model.HabitStatsDto

import com.mylife.app.feature.goals.data.model.GoalDto
import com.mylife.app.feature.goals.data.model.GoalCreateRequest
import com.mylife.app.feature.goals.data.model.GoalListResponse

import com.mylife.app.feature.finance.data.model.CategoryBreakdownDto
import com.mylife.app.feature.finance.data.model.CategoryCreateRequest
import com.mylife.app.feature.finance.data.model.CategoryListResponse
import com.mylife.app.feature.finance.data.model.FinanceCategoryDto
import com.mylife.app.feature.finance.data.model.FinanceSummaryDto
import com.mylife.app.feature.finance.data.model.FinanceTransactionDto
import com.mylife.app.feature.finance.data.model.FinanceTrendDto
import com.mylife.app.feature.finance.data.model.MonthlyReportDto
import com.mylife.app.feature.finance.data.model.TransactionCreateRequest
import com.mylife.app.feature.finance.data.model.TransactionListResponse

import com.mylife.app.feature.profile.data.model.UpdateProfileRequest

import com.mylife.app.feature.settings.data.model.SettingsDto
import com.mylife.app.feature.settings.data.model.UpdateSettingsRequest

import com.mylife.app.feature.devices.data.model.DeviceApiResponse
import com.mylife.app.feature.devices.data.model.DeviceDto
import com.mylife.app.feature.devices.data.model.DeviceRegisterRequest
import com.mylife.app.feature.devices.data.model.DeviceUpdateRequest
import com.mylife.app.feature.devices.data.model.SessionDto

import com.mylife.app.feature.notes.data.model.NoteCreateRequest
import com.mylife.app.feature.notes.data.model.NoteDto
import com.mylife.app.feature.notes.data.model.NoteListResponse

import com.mylife.app.feature.journal.data.model.JournalCreateRequest
import com.mylife.app.feature.journal.data.model.JournalDto
import com.mylife.app.feature.journal.data.model.JournalListResponse

import com.mylife.app.feature.documents.data.model.DocumentDto
import com.mylife.app.feature.documents.data.model.DocumentListResponse
import com.mylife.app.feature.documents.data.model.DocumentUploadResponse
import com.mylife.app.feature.documents.data.model.DocumentDetailsResponse
import com.mylife.app.feature.documents.data.model.DocumentDeleteResponse
import com.mylife.app.feature.documents.data.model.DocumentUpdateRequest
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.http.Multipart
import retrofit2.http.Part
import retrofit2.http.Streaming

import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    // -----------------------------------------
    // HEALTH CHECK
    // -----------------------------------------

    @GET("health/live")
    suspend fun checkServerHealth(): Response<Unit>


    // -----------------------------------------
    // DASHBOARD
    // -----------------------------------------

    @GET("dashboard/")
    suspend fun getDashboard(
        @Query("timezone") timezone: String = "Asia/Kolkata"
    ): Response<ApiResponse<DashboardDto>>


    // -----------------------------------------
    // USER PROFILE
    // -----------------------------------------

    @GET("users/me")
    suspend fun getMyProfile(): Response<ApiResponse<ProfileDto>>


    // -----------------------------------------
    // NOTIFICATIONS
    // -----------------------------------------

    @GET("notifications/")
    suspend fun getNotifications(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
        @Query("read") read: String? = null,
        @Query("type") type: String? = null
    ): Response<ApiResponse<NotificationListDataDto>>

    @GET("notifications/unread-count")
    suspend fun getUnreadNotificationCount():
            Response<ApiResponse<UnreadCountDto>>

    @PATCH("notifications/{id}/read")
    suspend fun markNotificationRead(
        @Path("id") notificationId: String
    ): Response<ApiResponse<NotificationDto>>

    @PATCH("notifications/read-all")
    suspend fun markAllNotificationsRead():
            Response<ApiResponse<NotificationActionResultDto>>

    @DELETE("notifications/{id}")
    suspend fun deleteNotification(
        @Path("id") notificationId: String
    ): Response<JsonElement>

    @DELETE("notifications/read")
    suspend fun deleteAllReadNotifications():
            Response<ApiResponse<NotificationActionResultDto>>


    // -----------------------------------------
    // TASKS
    // -----------------------------------------

    @GET("tasks/")
    suspend fun getTasks(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
        @Query("status") status: String? = null,
        @Query("priority") priority: String? = null,
        @Query("search") search: String? = null,
        @Query("sort") sort: String = "-createdAt"
    ): Response<TaskListResponse>

    @GET("tasks/{id}")
    suspend fun getTask(
        @Path("id") id: String
    ): Response<ApiResponse<TaskDto>>

    @POST("tasks/")
    suspend fun createTask(
        @Body request: TaskCreateRequest
    ): Response<ApiResponse<TaskDto>>

    @PATCH("tasks/{id}")
    suspend fun updateTask(
        @Path("id") id: String,
        @Body request: JsonObject
    ): Response<ApiResponse<TaskDto>>

    @DELETE("tasks/{id}")
    suspend fun deleteTask(
        @Path("id") id: String
    ): Response<JsonElement>


    // -----------------------------------------
    // REMINDERS
    // -----------------------------------------

    @GET("reminders/")
    suspend fun getReminders(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
        @Query("status") status: String? = null,
        @Query("repeat") repeat: String? = null,
        @Query("search") search: String? = null,
        @Query("sort") sort: String = "remindAt",
        @Query("from") from: String? = null,
        @Query("to") to: String? = null
    ): Response<ReminderListResponse>

    @GET("reminders/{id}")
    suspend fun getReminder(
        @Path("id") id: String
    ): Response<ApiResponse<ReminderDto>>

    @POST("reminders/")
    suspend fun createReminder(
        @Body request: ReminderCreateRequest
    ): Response<ApiResponse<ReminderDto>>

    @PATCH("reminders/{id}")
    suspend fun updateReminder(
        @Path("id") id: String,
        @Body changes: JsonObject
    ): Response<ApiResponse<ReminderDto>>

    @DELETE("reminders/{id}")
    suspend fun deleteReminder(
        @Path("id") id: String
    ): Response<JsonElement>

    // CALENDAR / EVENTS
    @GET("events/")
    suspend fun getEvents(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100,
        @Query("search") search: String? = null,
        @Query("allDay") allDay: Boolean? = null,
        @Query("repeat") repeat: String? = null,
        @Query("sort") sort: String = "startAt",
        @Query("from") from: String? = null,
        @Query("to") to: String? = null
    ): Response<EventListResponse>

    @GET("events/{id}")
    suspend fun getEvent(
        @Path("id") id: String
    ): Response<ApiResponse<EventDto>>

    @POST("events/")
    suspend fun createEvent(
        @Body request: EventCreateRequest
    ): Response<ApiResponse<EventDto>>

    @PATCH("events/{id}")
    suspend fun updateEvent(
        @Path("id") id: String,
        @Body changes: JsonObject
    ): Response<ApiResponse<EventDto>>

    @DELETE("events/{id}")
    suspend fun deleteEvent(
        @Path("id") id: String
    ): Response<JsonElement>

    // -----------------------------------------
    // HABITS
    // -----------------------------------------

    // LIST HABITS
    @GET("habits/")
    suspend fun getHabits(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
        @Query("frequency") frequency: String? = null,
        @Query("isArchived") isArchived: String? = null,
        @Query("search") search: String? = null,
        @Query("sort") sort: String = "-createdAt"
    ): Response<HabitListResponse>

    // GET SINGLE HABIT
    @GET("habits/{id}")
    suspend fun getHabit(
        @Path("id") id: String
    ): Response<ApiResponse<HabitDto>>

    // CREATE HABIT
    @POST("habits/")
    suspend fun createHabit(
        @Body request: HabitCreateRequest
    ): Response<ApiResponse<HabitDto>>

    // UPDATE HABIT
    @PATCH("habits/{id}")
    suspend fun updateHabit(
        @Path("id") id: String,
        @Body changes: JsonObject
    ): Response<ApiResponse<HabitDto>>

    // DELETE HABIT
    @DELETE("habits/{id}")
    suspend fun deleteHabit(
        @Path("id") id: String
    ): Response<JsonElement>


    // -----------------------------------------
    // HABIT COMPLETION LOGS
    // -----------------------------------------

    // COMPLETE HABIT
    @POST("habits/{habitId}/logs")
    suspend fun completeHabit(
        @Path("habitId") habitId: String,
        @Body request: HabitLogCreateRequest
    ): Response<ApiResponse<HabitLogDto>>

    // GET HABIT COMPLETION HISTORY
    @GET("habits/{habitId}/logs")
    suspend fun getHabitLogs(
        @Path("habitId") habitId: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 30,
        @Query("from") from: String? = null,
        @Query("to") to: String? = null
    ): Response<HabitHistoryResponse>

    // UPDATE HABIT COMPLETION
    @PATCH("habits/{habitId}/logs/{logId}")
    suspend fun updateHabitLog(
        @Path("habitId") habitId: String,
        @Path("logId") logId: String,
        @Body request: HabitLogUpdateRequest
    ): Response<ApiResponse<HabitLogDto>>

    // DELETE HABIT COMPLETION
    @DELETE("habits/{habitId}/logs/{logId}")
    suspend fun deleteHabitLog(
        @Path("habitId") habitId: String,
        @Path("logId") logId: String
    ): Response<JsonElement>


    // -----------------------------------------
    // HABIT STATISTICS
    // -----------------------------------------

    @GET("habits/{habitId}/stats")
    suspend fun getHabitStats(
        @Path("habitId") habitId: String
    ): Response<ApiResponse<HabitStatsDto>>


    // -----------------------------------------
    // GOALS
    // -----------------------------------------

    // LIST GOALS
    @GET("goals/")
    suspend fun getGoals(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
        @Query("status") status: String? = null,
        @Query("category") category: String? = null,
        @Query("search") search: String? = null,
        @Query("sort") sort: String = "-createdAt",
        @Query("from") from: String? = null,
        @Query("to") to: String? = null
    ): Response<GoalListResponse>

    // GET SINGLE GOAL
    @GET("goals/{id}")
    suspend fun getGoal(
        @Path("id") id: String
    ): Response<ApiResponse<GoalDto>>

    // CREATE GOAL
    @POST("goals/")
    suspend fun createGoal(
        @Body request: GoalCreateRequest
    ): Response<ApiResponse<GoalDto>>

    // UPDATE GOAL
    @PATCH("goals/{id}")
    suspend fun updateGoal(
        @Path("id") id: String,
        @Body changes: JsonObject
    ): Response<ApiResponse<GoalDto>>

    // DELETE GOAL
    @DELETE("goals/{id}")
    suspend fun deleteGoal(
        @Path("id") id: String
    ): Response<JsonElement>


    // -----------------------------------------
    // FINANCE - TRANSACTIONS
    // -----------------------------------------

    @GET("transactions/")
    suspend fun getFinanceTransactions(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
        @Query("type") type: String? = null,
        @Query("paymentMethod") paymentMethod: String? = null,
        @Query("categoryId") categoryId: String? = null,
        @Query("search") search: String? = null,
        @Query("sort") sort: String = "-date",
        @Query("from") from: String? = null,
        @Query("to") to: String? = null
    ): Response<TransactionListResponse>

    @GET("transactions/{id}")
    suspend fun getFinanceTransaction(
        @Path("id") id: String
    ): Response<ApiResponse<FinanceTransactionDto>>

    @POST("transactions/")
    suspend fun createFinanceTransaction(
        @Body request: TransactionCreateRequest
    ): Response<ApiResponse<FinanceTransactionDto>>

    @PATCH("transactions/{id}")
    suspend fun updateFinanceTransaction(
        @Path("id") id: String,
        @Body changes: JsonObject
    ): Response<ApiResponse<FinanceTransactionDto>>

    @DELETE("transactions/{id}")
    suspend fun deleteFinanceTransaction(
        @Path("id") id: String
    ): Response<JsonElement>


    // -----------------------------------------
    // FINANCE - CATEGORIES
    // -----------------------------------------

    @GET("categories/")
    suspend fun getFinanceCategories(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100,
        @Query("type") type: String? = null,
        @Query("isArchived") isArchived: String? = "false",
        @Query("search") search: String? = null,
        @Query("sort") sort: String = "name"
    ): Response<CategoryListResponse>

    @POST("categories/")
    suspend fun createFinanceCategory(
        @Body request: CategoryCreateRequest
    ): Response<ApiResponse<FinanceCategoryDto>>

    @PATCH("categories/{id}")
    suspend fun updateFinanceCategory(
        @Path("id") id: String,
        @Body changes: JsonObject
    ): Response<ApiResponse<FinanceCategoryDto>>

    @DELETE("categories/{id}")
    suspend fun deleteFinanceCategory(
        @Path("id") id: String
    ): Response<JsonElement>


    // -----------------------------------------
    // FINANCE - ANALYTICS
    // -----------------------------------------

    @GET("transactions/analytics/")
    suspend fun getFinanceSummary(
        @Query("from") from: String? = null,
        @Query("to") to: String? = null,
        @Query("timezone") timezone: String = "Asia/Kolkata"
    ): Response<ApiResponse<FinanceSummaryDto>>

    @GET("transactions/analytics/monthly")
    suspend fun getMonthlyFinanceReport(
        @Query("year") year: Int,
        @Query("timezone") timezone: String = "Asia/Kolkata"
    ): Response<ApiResponse<MonthlyReportDto>>

    @GET("transactions/analytics/categories")
    suspend fun getFinanceCategoryBreakdown(
        @Query("from") from: String? = null,
        @Query("to") to: String? = null,
        @Query("type") type: String = "expense",
        @Query("timezone") timezone: String = "Asia/Kolkata"
    ): Response<ApiResponse<CategoryBreakdownDto>>

    @GET("transactions/analytics/trend")
    suspend fun getFinanceTrend(
        @Query("from") from: String,
        @Query("to") to: String,
        @Query("type") type: String? = null,
        @Query("timezone") timezone: String = "Asia/Kolkata"
    ): Response<ApiResponse<FinanceTrendDto>>

    // USER PROFILE
    @PATCH("users/me")
    suspend fun updateMyProfile(
        @Body request: UpdateProfileRequest
    ): Response<ApiResponse<ProfileDto>>

    @GET("users/me/settings")
    suspend fun getMySettings(): Response<ApiResponse<SettingsDto>>

    @PATCH("users/me/settings")
    suspend fun updateMySettings(
        @Body request: UpdateSettingsRequest
    ): Response<ApiResponse<SettingsDto>>

    // -----------------------------------------
    // DEVICES
    // -----------------------------------------

    @POST("devices/register")
    suspend fun registerDevice(
        @Body request: DeviceRegisterRequest
    ): Response<DeviceApiResponse<DeviceDto>>

    @GET("devices")
    suspend fun getDevices(): Response<DeviceApiResponse<List<DeviceDto>>>

    @GET("devices/{id}")
    suspend fun getDevice(
        @Path("id") id: String
    ): Response<DeviceApiResponse<DeviceDto>>

    @PATCH("devices/{id}")
    suspend fun updateDevice(
        @Path("id") id: String,
        @Body request: DeviceUpdateRequest
    ): Response<DeviceApiResponse<DeviceDto>>

    @DELETE("devices/{id}")
    suspend fun removeDevice(
        @Path("id") id: String
    ): Response<DeviceApiResponse<Unit>>

    // -----------------------------------------
    // ACCOUNT SESSIONS
    // -----------------------------------------

    @GET("users/me/sessions")
    suspend fun getMySessions():
            Response<DeviceApiResponse<List<SessionDto>>>

    @DELETE("users/me/sessions")
    suspend fun logoutAllSessions():
            Response<DeviceApiResponse<Unit>>


    // -----------------------------------------
    // NOTES
    // -----------------------------------------
    @GET("notes/")
    suspend fun getNotes(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
        @Query("search") search: String? = null,
        @Query("isPinned") isPinned: String? = null,
        @Query("isArchived") isArchived: String? = null,
        @Query("sort") sort: String = "-updatedAt"
    ): Response<NoteListResponse>

    @GET("notes/{id}")
    suspend fun getNote(
        @Path("id") id: String
    ): Response<ApiResponse<NoteDto>>

    @POST("notes/")
    suspend fun createNote(
        @Body request: NoteCreateRequest
    ): Response<ApiResponse<NoteDto>>

    @PATCH("notes/{id}")
    suspend fun updateNote(
        @Path("id") id: String,
        @Body changes: JsonObject
    ): Response<ApiResponse<NoteDto>>

    @DELETE("notes/{id}")
    suspend fun deleteNote(
        @Path("id") id: String
    ): Response<JsonElement>

    // ---------------------------------------------------------
// JOURNAL
// ---------------------------------------------------------

    @GET("journal/")
    suspend fun getJournalEntries(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
        @Query("search") search: String? = null,
        @Query("mood") mood: String? = null,
        @Query("from") from: String? = null,
        @Query("to") to: String? = null,
        @Query("sort") sort: String = "-entryDate"
    ): Response<JournalListResponse>

    @GET("journal/{id}")
    suspend fun getJournalEntry(
        @Path("id") id: String
    ): Response<ApiResponse<JournalDto>>

    @POST("journal/")
    suspend fun createJournalEntry(
        @Body request: JournalCreateRequest
    ): Response<ApiResponse<JournalDto>>

    @PATCH("journal/{id}")
    suspend fun updateJournalEntry(
        @Path("id") id: String,
        @Body changes: JsonObject
    ): Response<ApiResponse<JournalDto>>

    @DELETE("journal/{id}")
    suspend fun deleteJournalEntry(
        @Path("id") id: String
    ): Response<JsonElement>

    // ----------------------------------------------------
// DOCUMENTS
// ----------------------------------------------------

    @Multipart
    @POST("documents/upload")
    suspend fun uploadDocument(
        @Part file: MultipartBody.Part,
        @Part("category") category: RequestBody,
        @Part("description") description: RequestBody
    ): Response<DocumentUploadResponse>

    @GET("documents/")
    suspend fun getDocuments(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
        @Query("category") category: String? = null
    ): Response<DocumentListResponse>

    @GET("documents/{id}")
    suspend fun getDocumentDetails(
        @Path("id") id: String
    ): Response<DocumentDetailsResponse>

    @PATCH("documents/{id}")
    suspend fun updateDocument(
        @Path("id") id: String,
        @Body request: DocumentUpdateRequest
    ): Response<DocumentDetailsResponse>

    @Streaming
    @GET("documents/{id}/download")
    suspend fun downloadDocument(
        @Path("id") id: String
    ): Response<ResponseBody>

    @DELETE("documents/{id}")
    suspend fun deleteDocument(
        @Path("id") id: String
    ): Response<DocumentDeleteResponse>
}
