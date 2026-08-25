package com.fitness.personal.core.steps

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.time.TimeRangeFilter
import java.time.Instant
import java.time.ZoneId

internal class HealthConnectStepRepository(context: Context) {
    private val appContext = context.applicationContext
    private val client: HealthConnectClient? = runCatching {
        if (HealthConnectClient.getSdkStatus(appContext) == HealthConnectClient.SDK_AVAILABLE) {
            HealthConnectClient.getOrCreate(appContext)
        } else {
            null
        }
    }.getOrNull()

    val isAvailable: Boolean
        get() = client != null

    val readPermissions = setOf(
        HealthPermission.getReadPermission(StepsRecord::class)
    )

    suspend fun hasReadPermission(): Boolean =
        client?.permissionController?.getGrantedPermissions()?.containsAll(readPermissions) == true

    suspend fun readTodaySteps(): Long {
        val healthClient = client ?: return 0
        val zone = ZoneId.systemDefault()
        val start = java.time.LocalDate.now(zone).atStartOfDay(zone).toInstant()
        val end = Instant.now()
        val result = healthClient.aggregate(
            AggregateRequest(
                metrics = setOf(StepsRecord.COUNT_TOTAL),
                timeRangeFilter = TimeRangeFilter.between(start, end)
            )
        )
        return result[StepsRecord.COUNT_TOTAL] ?: 0L
    }
}
