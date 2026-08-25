package com.fitness.personal.core.model

import java.math.BigDecimal
import java.util.UUID

data class ApiResponse<T>(val code: Int, val data: T?, val message: String?)

data class LoginRequest(val username: String, val password: String)
data class RegisterRequest(
    val username: String,
    val password: String,
    val nickname: String? = null
)
data class LoginResponse(val token: String, val user: User)
data class User(
    val id: Long? = null,
    val nickname: String? = null,
    val avatarUrl: String? = null,
    val gender: Int? = null,
    val heightCm: BigDecimal? = null,
    val targetGoal: String? = null
)
data class UpdateProfileRequest(
    val nickname: String?,
    val avatarUrl: String? = null,
    val gender: Int? = null,
    val heightCm: BigDecimal?,
    val targetGoal: String?
)
data class StatsOverview(
    val totalSessions: Int? = 0,
    val totalSets: Int? = 0,
    val totalVolume: BigDecimal? = null,
    val totalDurationMin: Int? = 0,
    val weekSessions: Int? = 0,
    val weekSets: Int? = 0,
    val weekVolume: BigDecimal? = null,
    val totalCalories: Int? = 0,
    val weekCalories: Int? = 0,
    val recent30Days: Int? = 0
)
data class Dashboard(
    val weightKg: BigDecimal? = null,
    val totalDurationMin: Int? = 0,
    val todayDurationMin: Int? = 0,
    val todayCalories: Int? = 0,
    val intakeCalories: Int? = null,
    val steps: Int? = null
)
data class PageResult<T>(
    val records: List<T> = emptyList(),
    val total: Long = 0,
    val page: Long = 1,
    val size: Long = 10
)
data class Exercise(
    val id: Long,
    val name: String,
    val category: String? = null,
    val trackingType: String? = null,
    val muscleGroup: String? = null,
    val muscleSecondary: String? = null,
    val equipment: String? = null,
    val description: String? = null,
    val imageUrl: String? = null,
    val isCustom: Int? = null
)
data class CreateExerciseRequest(
    val name: String,
    val category: String? = null,
    val trackingType: String? = null,
    val muscleGroup: String? = null,
    val equipment: String? = null,
    val description: String? = null,
    val imageUrl: String? = null
)
data class Session(
    val id: Long,
    val status: Int? = null,
    val startedAt: String? = null,
    val endedAt: String? = null
)
data class SessionSet(
    val id: Long? = null,
    val exerciseId: Long? = null,
    val weightKg: BigDecimal? = null,
    val reps: Int? = null,
    val durationSec: Int? = null,
    val distanceKm: BigDecimal? = null
)
data class SessionDetail(
    val id: Long,
    val planId: Long? = null,
    val planDayId: Long? = null,
    val startedAt: String? = null,
    val endedAt: String? = null,
    val durationMin: Int? = null,
    val note: String? = null,
    val status: Int? = null,
    val exerciseCount: Int? = null,
    val totalSets: Int? = null,
    val totalVolume: BigDecimal? = null,
    val calories: Int? = null,
    val muscles: List<String>? = null,
    val primaryMuscles: List<String>? = null,
    val secondaryMuscles: List<String>? = null,
    val muscleStats: List<SessionMuscleStat>? = null,
    val sets: List<SessionSetView>? = null
)
data class SessionMuscleStat(
    val name: String? = null,
    val primarySets: Int? = 0,
    val secondarySets: Int? = 0,
    val totalSets: Int? = 0
)
data class ShareLink(
    val sessionId: Long,
    val token: String,
    val expiresAt: String? = null
)
data class SessionSetView(
    val id: Long? = null,
    val exerciseId: Long? = null,
    val exerciseName: String? = null,
    val trackingType: String? = null,
    val muscleGroup: String? = null,
    val muscleSecondary: String? = null,
    val setNo: Int? = null,
    val groupType: String? = null,
    val weightKg: BigDecimal? = null,
    val reps: Int? = null,
    val rpe: BigDecimal? = null,
    val durationSec: Int? = null,
    val distanceKm: BigDecimal? = null,
    val note: String? = null
)
data class StartSessionRequest(
    val note: String? = null,
    val planId: Long? = null,
    val planDayId: Long? = null
)
data class AddSetRequest(
    val exerciseId: Long,
    val clientId: String = UUID.randomUUID().toString(),
    val groupType: String = "training",
    val weightKg: BigDecimal? = null,
    val reps: Int? = null,
    val rpe: BigDecimal? = null,
    val durationSec: Int? = null,
    val distanceKm: BigDecimal? = null,
    val note: String? = null
)
data class Plan(
    val id: Long,
    val name: String,
    val description: String? = null,
    val frequencyPerWeek: Int? = null,
    val isActive: Int? = null
)
data class PlanDetail(
    val id: Long,
    val name: String,
    val description: String? = null,
    val frequencyPerWeek: Int? = null,
    val isActive: Int? = null,
    val currentDayNo: Int? = null,
    val days: List<PlanDay> = emptyList()
)
data class PlanDay(
    val id: Long,
    val dayNo: Int,
    val name: String?,
    val items: List<PlanItem> = emptyList()
)
data class PlanItem(
    val id: Long,
    val exerciseId: Long,
    val exerciseName: String?,
    val sets: Int?,
    val repsTarget: Int?
)
data class CreatePlanRequest(
    val name: String,
    val description: String? = null,
    val frequencyPerWeek: Int? = null,
    val days: List<CreatePlanDayRequest> = emptyList()
)
data class CreatePlanDayRequest(
    val name: String? = null,
    val items: List<CreatePlanItemRequest> = emptyList()
)
data class CreatePlanItemRequest(
    val exerciseId: Long,
    val sets: Int? = null,
    val repsTarget: Int? = null
)
data class Weight(
    val id: Long? = null,
    val weightKg: BigDecimal,
    val recordDate: String? = null,
    val note: String? = null
)
data class CreateWeightRequest(
    val weightKg: BigDecimal,
    val recordDate: String? = null,
    val note: String? = null
)
data class DailyVolume(
    val date: String,
    val volume: BigDecimal? = null,
    val sessionCount: Int? = 0
)
data class DailyCalories(
    val date: String,
    val calories: Int? = 0,
    val durationMin: Int? = 0,
    val trainingNames: List<String>? = emptyList()
)
data class OneRm(
    val date: String,
    val oneRm: BigDecimal? = null
)
