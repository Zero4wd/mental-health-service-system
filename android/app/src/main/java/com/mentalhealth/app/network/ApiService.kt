package com.mentalhealth.app.network

import com.mentalhealth.app.model.*
import retrofit2.http.*

/**
 * 与后端 com.mentalhealth.controller 各接口一一对应。
 * BaseUrl 由 Gradle 按构建类型注入（见 ApiClient.BASE_URL）。
 */
interface ApiService {

    // ===== 认证 /api/auth/* =====
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): ApiResponse<LoginResult>

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): ApiResponse<Unit>

    @POST("auth/logout")
    suspend fun logout(): ApiResponse<Unit>

    @POST("auth/password")
    suspend fun updatePassword(@Body body: UpdatePasswordRequest): ApiResponse<Unit>

    @POST("auth/forgot-password")
    suspend fun forgotPassword(@Body body: ForgotPasswordRequest): ApiResponse<ForgotPasswordResult>

    @POST("auth/reset-password")
    suspend fun resetPassword(@Body body: ResetPasswordRequest): ApiResponse<Unit>

    @GET("auth/me")
    suspend fun me(): ApiResponse<UserInfo>

    @GET("auth/role")
    suspend fun role(): ApiResponse<String>

    // ===== 心情打卡 /api/mood/* =====
    @POST("mood/checkin")
    suspend fun moodCheckin(@Body body: MoodCheckinRequest): ApiResponse<Unit>

    @GET("mood/today")
    suspend fun moodToday(): ApiResponse<MoodRecord?>

    @GET("mood/history")
    suspend fun moodHistory(@Query("page") page: Int, @Query("size") size: Int): ApiResponse<PageResult<MoodRecord>>

    @GET("mood/trend")
    suspend fun moodTrend(@Query("days") days: Int): ApiResponse<List<MoodTrendItem>>

    @GET("mood/trend/period")
    suspend fun moodPeriod(
        @Query("period") period: String,
        @Query("start") start: String,
        @Query("end") end: String
    ): ApiResponse<List<MoodPeriodItem>>

    @GET("mood/trend/summary")
    suspend fun moodSummary(
        @Query("start") start: String,
        @Query("end") end: String
    ): ApiResponse<MoodSummary>

    // ===== 测评 /api/scale/* =====
    @GET("scale/list")
    suspend fun scaleList(): ApiResponse<List<Scale>>

    @GET("scale/{id}")
    suspend fun scaleDetail(@Path("id") id: Long): ApiResponse<ScaleDetail>

    @POST("scale/submit")
    suspend fun scaleSubmit(@Body body: AssessmentSubmitRequest): ApiResponse<AssessmentRecord>

    @GET("scale/records")
    suspend fun scaleRecords(@Query("page") page: Int, @Query("size") size: Int): ApiResponse<PageResult<AssessmentRecord>>

    @GET("scale/records/{id}")
    suspend fun scaleRecordDetail(@Path("id") id: Long): ApiResponse<AssessmentRecordDetail>

    @GET("scale/latest")
    suspend fun scaleLatest(): ApiResponse<AssessmentRecord?>

    // ===== 知识 /api/knowledge/* =====
    @GET("knowledge/categories")
    suspend fun knowledgeCategories(): ApiResponse<List<KnowledgeCategory>>

    @GET("knowledge/list")
    suspend fun knowledgeList(
        @Query("categoryId") categoryId: Long?,
        @Query("page") page: Int,
        @Query("size") size: Int
    ): ApiResponse<PageResult<Knowledge>>

    @GET("knowledge/{id}")
    suspend fun knowledgeDetail(@Path("id") id: Long): ApiResponse<KnowledgeDetail>

    // 收藏 / 取消收藏 / 我的收藏
    @POST("knowledge/{id}/favorite")
    suspend fun knowledgeFavorite(@Path("id") id: Long): ApiResponse<Unit>

    @DELETE("knowledge/{id}/favorite")
    suspend fun knowledgeUnfavorite(@Path("id") id: Long): ApiResponse<Unit>

    @GET("knowledge/my/favorites")
    suspend fun knowledgeMyFavorites(): ApiResponse<List<Knowledge>>

    @GET("knowledge/my/views")
    suspend fun knowledgeMyViews(@Query("limit") limit: Int = 20): ApiResponse<List<KnowledgeViewItem>>

    // ===== 自助工具 /api/tool/* =====
    @GET("tool/list")
    suspend fun toolList(@Query("type") type: Int?): ApiResponse<List<SelfHelpTool>>

    /** Tool detail: the backend returns the tool object itself, without a {tool} wrapper */
    @GET("tool/{id}")
    suspend fun toolDetail(@Path("id") id: Long): ApiResponse<SelfHelpTool>

    /** Record a tool use, so usage shows up in the archive (duration in seconds, optional) */
    @POST("tool/use")
    suspend fun toolUse(@Query("toolId") toolId: Long, @Query("duration") duration: Int?): ApiResponse<Unit>

    // ===== 个性化推荐 /api/recommend/* =====
    @POST("recommend/generate")
    suspend fun recommendGenerate(@Query("count") count: Int): ApiResponse<List<Recommendation>>

    @GET("recommend/my")
    suspend fun recommendMy(): ApiResponse<List<Recommendation>>

    // ===== 咨询预约 /api/appointment/* =====
    @POST("appointment/book")
    suspend fun appointmentBook(@Body body: AppointmentRequest): ApiResponse<Appointment>

    @GET("appointment/my")
    suspend fun appointmentMy(): ApiResponse<PageResult<Appointment>>

    @GET("appointment/{id}")
    suspend fun appointmentDetail(@Path("id") id: Long): ApiResponse<Appointment>

    @POST("appointment/{id}/cancel")
    suspend fun appointmentCancel(@Path("id") id: Long, @Query("cancelReason") reason: String?): ApiResponse<Unit>

    /** 可预约咨询师列表（后端返回 COUNSELOR 角色用户列表） */
    @GET("appointment/counselors")
    suspend fun counselors(): ApiResponse<List<CounselorInfo>>

    // ===== 咨询记录 /api/consultation/* =====
    @GET("consultation/my")
    suspend fun consultationMy(): ApiResponse<PageResult<ConsultationRecord>>

    @GET("consultation/{id}")
    suspend fun consultationDetail(@Path("id") id: Long): ApiResponse<ConsultationDetail>

    @POST("consultation/message")
    suspend fun consultationMessage(@Body body: MessageRequest): ApiResponse<ConsultationMessage>

    @GET("consultation/{id}/messages")
    suspend fun consultationMessages(@Path("id") id: Long): ApiResponse<List<ConsultationMessage>>

    @POST("consultation/{id}/read")
    suspend fun consultationRead(@Path("id") id: Long): ApiResponse<Unit>

    // ===== 求助 /api/help/* =====
    @POST("help/submit")
    suspend fun helpSubmit(@Body body: HelpSubmitRequest): ApiResponse<Unit>

    @GET("help/my")
    suspend fun helpMy(): ApiResponse<List<HelpRequest>>

    // ===== 隐私授权 /api/authorization/* =====
    @GET("authorization/my")
    suspend fun authorizationMy(): ApiResponse<List<DataAuthorization>>

    @POST("authorization/set")
    suspend fun authorizationSet(@Body body: AuthorizationRequest): ApiResponse<Unit>

    // ===== 心理健康档案 /api/archive/* =====
    @GET("archive/mine")
    suspend fun archiveMine(): ApiResponse<ArchiveInfo>


    // ===== AI 心理助手 /api/ai/* =====
    @POST("ai/chat/session")
    suspend fun aiCreateSession(@Body body: AiSessionRequest): ApiResponse<AiSession>

    @GET("ai/chat/sessions")
    suspend fun aiSessions(): ApiResponse<List<AiSession>>

    @POST("ai/chat")
    suspend fun aiChat(@Body body: AiChatRequest): ApiResponse<AiMessage>

    @GET("ai/chat/sessions/{sessionId}/messages")
    suspend fun aiMessages(@Path("sessionId") sessionId: Long): ApiResponse<List<AiMessage>>

    @DELETE("ai/chat/sessions/{sessionId}")
    suspend fun aiDeleteSession(@Path("sessionId") sessionId: Long): ApiResponse<Unit>

    @GET("ai/chat/quota")
    suspend fun aiQuota(): ApiResponse<AiQuota>

    // ===== AI 成长计划 /api/ai/plan/* =====
    @GET("ai/plan/my")
    suspend fun aiPlanMy(): ApiResponse<AiPlan>

    @POST("ai/plan/regenerate")
    suspend fun aiPlanRegenerate(@Body body: PlanGenerateRequest): ApiResponse<AiPlan>

    @POST("ai/plan/item/{itemId}/complete")
    suspend fun aiPlanCompleteItem(@Path("itemId") itemId: Long): ApiResponse<AiPlanItem>
}