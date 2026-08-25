package com.fitness.personal.core.steps

import java.math.BigDecimal
import com.google.gson.JsonParser
import org.junit.Assert.assertEquals
import org.junit.Test

class StepMetricsTest {

    @Test
    fun sensorUpdateDoesNotReplaceHigherSystemTotal() {
        val result = bestStepReading(
            StepReading(6_320, StepSource.VIVO_HEALTH),
            StepReading(12, StepSource.SENSOR)
        )

        assertEquals(6_320, result?.steps)
        assertEquals(StepSource.VIVO_HEALTH, result?.source)
    }

    @Test
    fun dailySystemTotalWinsOverBootRelativeSensorCounter() {
        val result = bestStepReading(
            StepReading(2_006, StepSource.VIVO_HEALTH),
            StepReading(67_192, StepSource.SENSOR)
        )

        assertEquals(2_006, result?.steps)
        assertEquals(StepSource.VIVO_HEALTH, result?.source)
    }

    @Test
    fun healthConnectWinsWhenItHasTheHighestTotal() {
        val result = bestStepReading(
            StepReading(7_500, StepSource.HEALTH_CONNECT),
            StepReading(7_420, StepSource.VIVO_HEALTH),
            StepReading(80, StepSource.SENSOR)
        )

        assertEquals(7_500, result?.steps)
        assertEquals(StepSource.HEALTH_CONNECT, result?.source)
    }

    @Test
    fun walkingCaloriesScaleWithStepsAndWeight() {
        assertEquals(40, estimatedWalkingCalories(1_000, BigDecimal("80")))
        assertEquals(160, estimatedWalkingCalories(4_000, BigDecimal("80")))
    }

    @Test
    fun totalCaloriesAddTrainingAndWalkingEnergy() {
        assertEquals(281, totalTodayCalories(241, 1_000, BigDecimal("80")))
    }

    @Test
    fun vivoAuthorizationRequestTargetsCallingPackageAndStepPermission() {
        val request = JsonParser.parseString(
            buildVivoStepAuthorizationRequest("com.fitness.personal", "MyLife", 123L)
        ).asJsonObject

        assertEquals("com.fitness.personal", request["appId"].asString)
        assertEquals("permission_step", request["permissionName"].asString)
        assertEquals(1, request["permissionGroup"].asInt)
        assertEquals("MyLife", request["appDisplayName"].asString)
        assertEquals(0, request["appType"].asInt)
        assertEquals(123L, request["requestTime"].asLong)
    }
}
