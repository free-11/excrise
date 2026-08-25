package com.fitness.personal.core.steps

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.google.gson.Gson
import org.json.JSONObject
import java.time.LocalDate

internal data class VivoStepResult(
    val steps: Int? = null,
    val authorizationRequired: Boolean = false
)

/** Reads and requests access to the daily step total exposed by vivo/Jovi. */
internal class VivoHealthStepRepository(context: Context) {
    private val appContext = context.applicationContext
    private val providerUri = Uri.parse("content://$STEP_AUTHORITY")

    val isAvailable: Boolean
        get() = runCatching {
            appContext.packageManager.getPackageInfo(VIVO_ASSISTANT_PACKAGE, 0)
        }.isSuccess

    fun readTodaySteps(): VivoStepResult {
        if (!isAvailable) return VivoStepResult()

        val today = LocalDate.now().toString()
        val query = JSONObject()
            .put("startDate", today)
            .put("endDate", today)
            .put("queryType", QUERY_DAILY_STEPS)
            .put("appId", appContext.packageName)
            .toString()

        return runCatching {
            appContext.contentResolver.query(providerUri, null, query, null, null)?.use { cursor ->
                if (!cursor.moveToFirst()) return@use VivoStepResult()
                val returnCodeColumn = cursor.getColumnIndex(COLUMN_RETURN_CODE)
                val stepsColumn = cursor.getColumnIndex(COLUMN_STEP_COUNT)
                val dateColumn = cursor.getColumnIndex(COLUMN_STEP_DATE)
                if (returnCodeColumn < 0 || stepsColumn < 0 || dateColumn < 0) {
                    return@use VivoStepResult()
                }
                do {
                    when (cursor.getInt(returnCodeColumn)) {
                        ERROR_NOT_AUTHORIZED -> return@use VivoStepResult(authorizationRequired = true)
                        ERROR_NONE -> if (cursor.getString(dateColumn) == today) {
                            return@use VivoStepResult(steps = cursor.getInt(stepsColumn).coerceAtLeast(0))
                        }
                    }
                } while (cursor.moveToNext())
                VivoStepResult()
            } ?: VivoStepResult()
        }.getOrDefault(VivoStepResult())
    }

    fun requestAuthorization(): Boolean {
        if (!isAvailable) return false

        val request = buildVivoStepAuthorizationRequest(
            appId = appContext.packageName,
            appDisplayName = appContext.applicationInfo.loadLabel(appContext.packageManager).toString(),
            requestTime = System.currentTimeMillis()
        )
        val intent = Intent(Intent.ACTION_VIEW)
            .setClassName(VIVO_ASSISTANT_PACKAGE, AUTHORIZATION_ACTIVITY)
            .putStringArrayListExtra(EXTRA_PERMISSION_REQUEST, arrayListOf(request))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        return runCatching {
            if (intent.resolveActivity(appContext.packageManager) == null) return@runCatching false
            appContext.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    private companion object {
        const val STEP_AUTHORITY = "com.vivo.assistant.step.provider"
        const val VIVO_ASSISTANT_PACKAGE = "com.vivo.assistant"
        const val AUTHORIZATION_ACTIVITY =
            "com.vivo.assistant.securitypermiss.AbsSecurityPermissionsCompatActivity"
        const val EXTRA_PERMISSION_REQUEST = "permission_request"
        const val QUERY_DAILY_STEPS = 1
        const val ERROR_NONE = 0
        const val ERROR_NOT_AUTHORIZED = -7
        const val COLUMN_RETURN_CODE = "ret_code"
        const val COLUMN_STEP_COUNT = "step_count"
        const val COLUMN_STEP_DATE = "step_date"
    }
}

internal fun buildVivoStepAuthorizationRequest(
    appId: String,
    appDisplayName: String,
    requestTime: Long
): String = Gson().toJson(
    VivoStepAuthorizationRequest(
        appId = appId,
        requestTime = requestTime,
        appDisplayName = appDisplayName
    )
)

private data class VivoStepAuthorizationRequest(
    val appId: String,
    val requestTime: Long,
    val permissionName: String = "permission_step",
    val permissionGroup: Int = 1,
    val appDisplayName: String,
    val appType: Int = 0
)
