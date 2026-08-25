package com.fitness.personal.core.network

import com.fitness.personal.core.model.ApiResponse
import org.junit.Test

class ApiResponseTest {

    @Test
    fun successfulVoidResponseDoesNotRequireData() {
        ApiResponse<Unit>(code = 0, data = null, message = "ok").requireSuccess()
    }

    @Test(expected = IllegalStateException::class)
    fun failedVoidResponseThrows() {
        ApiResponse<Unit>(code = 400, data = null, message = "invalid").requireSuccess()
    }
}
