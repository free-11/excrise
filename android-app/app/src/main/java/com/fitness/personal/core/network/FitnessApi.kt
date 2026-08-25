package com.fitness.personal.core.network

import com.fitness.personal.core.model.AddSetRequest
import com.fitness.personal.core.model.ApiResponse
import com.fitness.personal.core.model.CreateExerciseRequest
import com.fitness.personal.core.model.CreatePlanRequest
import com.fitness.personal.core.model.CreateWeightRequest
import com.fitness.personal.core.model.DailyCalories
import com.fitness.personal.core.model.DailyVolume
import com.fitness.personal.core.model.Dashboard
import com.fitness.personal.core.model.Exercise
import com.fitness.personal.core.model.OneRm
import com.fitness.personal.core.model.LoginRequest
import com.fitness.personal.core.model.LoginResponse
import com.fitness.personal.core.model.RegisterRequest
import com.fitness.personal.core.model.PageResult
import com.fitness.personal.core.model.Plan
import com.fitness.personal.core.model.PlanDetail
import com.fitness.personal.core.model.Session
import com.fitness.personal.core.model.SessionDetail
import com.fitness.personal.core.model.SessionSet
import com.fitness.personal.core.model.ShareLink
import com.fitness.personal.core.model.StartSessionRequest
import com.fitness.personal.core.model.StatsOverview
import com.fitness.personal.core.model.UpdateProfileRequest
import com.fitness.personal.core.model.User
import com.fitness.personal.core.model.Weight
import com.fitness.personal.core.model.UpdateSetRequest
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface FitnessApi {
    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequest): ApiResponse<LoginResponse>

    @POST("api/v1/auth/register")
    suspend fun register(@Body request: RegisterRequest): ApiResponse<LoginResponse>

    @GET("api/v1/users/me")
    suspend fun me(): ApiResponse<User>

    @PUT("api/v1/users/me")
    suspend fun updateMe(@Body request: UpdateProfileRequest): ApiResponse<User>

    @GET("api/v1/stats/overview")
    suspend fun overview(): ApiResponse<StatsOverview>

    @GET("api/v1/stats/dashboard")
    suspend fun dashboard(): ApiResponse<Dashboard>

    @GET("api/v1/exercises")
    suspend fun exercises(): ApiResponse<List<Exercise>>

    @POST("api/v1/sessions")
    suspend fun startSession(@Body request: StartSessionRequest = StartSessionRequest()): ApiResponse<Session>

    @GET("api/v1/sessions/current")
    suspend fun currentSession(): ApiResponse<SessionDetail>

    @GET("api/v1/sessions/{id}")
    suspend fun sessionDetail(@Path("id") sessionId: Long): ApiResponse<SessionDetail>

    @POST("api/v1/shares/sessions/{sessionId}")
    suspend fun createShareLink(@Path("sessionId") sessionId: Long): ApiResponse<ShareLink>

    @POST("api/v1/sessions/{id}/sets")
    suspend fun addSet(@Path("id") sessionId: Long, @Body request: AddSetRequest): ApiResponse<SessionSet>

    @PUT("api/v1/sessions/{id}/sets/{setId}")
    suspend fun updateSet(
        @Path("id") sessionId: Long,
        @Path("setId") setId: Long,
        @Body request: UpdateSetRequest
    ): ApiResponse<SessionSet>

    @DELETE("api/v1/sessions/{id}/sets/{setId}")
    suspend fun deleteSet(@Path("id") sessionId: Long, @Path("setId") setId: Long): ApiResponse<Unit>

    @POST("api/v1/sessions/{id}/finish")
    suspend fun finishSession(@Path("id") sessionId: Long): ApiResponse<Session>

    @GET("api/v1/sessions")
    suspend fun history(@Query("page") page: Int = 1, @Query("size") size: Int = 30): ApiResponse<PageResult<SessionDetail>>

    @GET("api/v1/plans")
    suspend fun plans(): ApiResponse<List<Plan>>

    @POST("api/v1/plans")
    suspend fun createPlan(@Body request: CreatePlanRequest): ApiResponse<Plan>

    @GET("api/v1/plans/{id}")
    suspend fun planDetail(@Path("id") planId: Long): ApiResponse<PlanDetail>

    @PUT("api/v1/plans/{id}")
    suspend fun updatePlan(@Path("id") planId: Long, @Body request: CreatePlanRequest): ApiResponse<Plan>

    @POST("api/v1/plans/{id}/activate")
    suspend fun activatePlan(@Path("id") planId: Long): ApiResponse<Unit>

    @DELETE("api/v1/plans/{id}")
    suspend fun deletePlan(@Path("id") planId: Long): ApiResponse<Unit>

    @GET("api/v1/plans/active")
    suspend fun activePlan(): ApiResponse<PlanDetail>

    @GET("api/v1/weights")
    suspend fun weights(@Query("page") page: Int = 1, @Query("size") size: Int = 10): ApiResponse<PageResult<Weight>>

    @POST("api/v1/weights")
    suspend fun addWeight(@Body request: CreateWeightRequest): ApiResponse<Weight>

    @GET("api/v1/stats/volume")
    suspend fun volumeTrend(@Query("days") days: Int = 30): ApiResponse<List<DailyVolume>>

    @GET("api/v1/stats/calendar")
    suspend fun calendar(@Query("year") year: Int, @Query("month") month: Int): ApiResponse<List<DailyCalories>>

    @GET("api/v1/stats/day")
    suspend fun daySessions(@Query("date") date: String): ApiResponse<List<SessionDetail>>

    @GET("api/v1/stats/one-rm")
    suspend fun oneRm(@Query("exerciseId") exerciseId: Long, @Query("days") days: Int = 90): ApiResponse<List<OneRm>>

    @POST("api/v1/exercises")
    suspend fun createExercise(@Body request: CreateExerciseRequest): ApiResponse<Exercise>

    @PUT("api/v1/exercises/{id}")
    suspend fun updateExercise(@Path("id") id: Long, @Body request: CreateExerciseRequest): ApiResponse<Exercise>

    @DELETE("api/v1/exercises/{id}")
    suspend fun deleteExercise(@Path("id") id: Long): ApiResponse<Unit>
}
