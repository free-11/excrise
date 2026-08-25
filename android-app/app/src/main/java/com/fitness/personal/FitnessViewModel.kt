package com.fitness.personal

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fitness.personal.core.model.AddSetValidation
import com.fitness.personal.core.model.CreateExerciseRequest
import com.fitness.personal.core.model.CreatePlanRequest
import com.fitness.personal.core.model.CreateWeightRequest
import com.fitness.personal.core.model.DailyCalories
import com.fitness.personal.core.model.DailyVolume
import com.fitness.personal.core.model.Dashboard
import com.fitness.personal.core.model.Exercise
import com.fitness.personal.core.model.ExerciseSetInput
import com.fitness.personal.core.model.OneRm
import com.fitness.personal.core.model.LoginRequest
import com.fitness.personal.core.model.PlanDetail
import com.fitness.personal.core.model.RegisterRequest
import com.fitness.personal.core.model.SessionDetail
import com.fitness.personal.core.model.StartSessionRequest
import com.fitness.personal.core.model.StatsOverview
import com.fitness.personal.core.model.UpdateProfileRequest
import com.fitness.personal.core.model.UpdateSetRequest
import com.fitness.personal.core.model.User
import com.fitness.personal.core.model.Weight
import com.fitness.personal.core.model.toAddSetRequest
import com.fitness.personal.core.network.createApi
import com.fitness.personal.core.network.isUnauthorized
import com.fitness.personal.core.network.requireData
import com.fitness.personal.core.network.requireSuccess
import com.fitness.personal.core.network.userMessage
import com.fitness.personal.core.session.SessionStore
import com.fitness.personal.core.steps.StepCounterRepository
import com.fitness.personal.core.steps.StepReading
import com.fitness.personal.core.steps.StepSource
import com.fitness.personal.core.steps.StepStatus
import com.fitness.personal.core.steps.HealthConnectStepRepository
import com.fitness.personal.core.steps.VivoHealthStepRepository
import com.fitness.personal.core.steps.bestStepReading
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.Job
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.math.BigDecimal
import java.util.Calendar

data class FitnessState(
    val loggedIn: Boolean = false,
    val loading: Boolean = false,
    val error: String? = null,
    val user: User? = null,
    val todaySteps: Int? = null,
    val stepSource: StepSource? = null,
    val stepStatus: StepStatus = StepStatus.UNKNOWN,
    val healthConnectAvailable: Boolean = false,
    val healthConnectPermissionGranted: Boolean = false,
    val vivoHealthAvailable: Boolean = false,
    val vivoHealthAuthorizationRequired: Boolean = false,
    val overview: StatsOverview? = null,
    val dashboard: Dashboard? = null,
    val exercises: List<Exercise> = emptyList(),
    val current: SessionDetail? = null,
    val finishedWorkout: SessionDetail? = null,
    val setSaveVersion: Int = 0,
    val history: List<SessionDetail> = emptyList(),
    val plans: List<com.fitness.personal.core.model.Plan> = emptyList(),
    val activePlan: PlanDetail? = null,
    val planEditor: PlanDetail? = null,
    val planSaveVersion: Int = 0,
    val weights: List<Weight> = emptyList(),
    val volume: List<DailyVolume> = emptyList(),
    val calendar: List<DailyCalories> = emptyList(),
    val oneRm: List<OneRm> = emptyList()
)

class FitnessViewModel(application: Application) : AndroidViewModel(application) {
    private val store = SessionStore(application)
    private val api = createApi(store)
    private val _state = MutableStateFlow(FitnessState(loggedIn = store.token() != null))
    val state: StateFlow<FitnessState> = _state.asStateFlow()
    private var calendarLoadJob: Job? = null
    private var stepAutoRefreshJob: Job? = null
    private var requestedCalendar: Pair<Int, Int>? = null
    private var addSetInFlight = false
    private var healthStepReading: StepReading? = null
    private var vivoStepReading: StepReading? = null
    private val stepCounter = StepCounterRepository(application) { steps ->
        val reading = bestStepReading(
            healthStepReading,
            vivoStepReading,
            StepReading(steps, StepSource.SENSOR)
        )
        _state.value = _state.value.copy(
            todaySteps = reading?.steps,
            stepSource = reading?.source,
            stepStatus = StepStatus.READY
        )
    }
    private val healthConnect = HealthConnectStepRepository(application)
    private val vivoHealth = VivoHealthStepRepository(application)

    init {
        if (store.token() != null) refresh()
    }

    fun login(username: String, password: String) {
        if (username.isBlank() || password.isBlank()) {
            setError("请输入用户名和密码")
            return
        }
        viewModelScope.launch {
            setLoading(true)
            runCatching { api.login(LoginRequest(username.trim(), password)).requireData() }
                .onSuccess {
                    store.saveToken(it.token)
                    _state.value = _state.value.copy(loggedIn = true, user = it.user, error = null, loading = false)
                    refresh()
                }
                .onFailure { setError(it.userMessage()) }
        }
    }

    fun register(username: String, password: String, nickname: String? = null) {
        if (username.isBlank() || password.isBlank()) {
            setError("请输入用户名和密码")
            return
        }
        viewModelScope.launch {
            setLoading(true)
            runCatching { api.register(RegisterRequest(username.trim(), password, nickname?.trim()?.takeIf { it.isNotEmpty() })).requireData() }
                .onSuccess {
                    store.saveToken(it.token)
                    _state.value = _state.value.copy(loggedIn = true, user = it.user, error = null, loading = false)
                    refresh()
                }
                .onFailure { setError(it.userMessage()) }
        }
    }

    fun logout() {
        stepAutoRefreshJob?.cancel()
        stepAutoRefreshJob = null
        stepCounter.stop()
        healthStepReading = null
        vivoStepReading = null
        calendarLoadJob?.cancel()
        requestedCalendar = null
        store.clear()
        _state.value = FitnessState()
    }

    fun refresh() {
        if (store.token() == null) return
        viewModelScope.launch {
            setLoading(true)
            val userResult = runCatching { api.me().requireData() }
            val user = userResult.getOrNull()
            if (userResult.isFailure) {
                val failure = userResult.exceptionOrNull()!!
                // 仅当登录确实失效（401）才登出；网络/服务器错误保留登录态
                if (failure.isUnauthorized()) {
                    store.clear()
                    _state.value = FitnessState(error = "登录已失效，请重新登录")
                } else {
                    _state.value = _state.value.copy(loading = false, error = failure.userMessage())
                }
                return@launch
            }
            val overview = runCatching { api.overview().requireData() }.getOrNull() ?: _state.value.overview
            val dashboard = runCatching { api.dashboard().requireData() }.getOrNull() ?: _state.value.dashboard
            val exercises = runCatching { api.exercises().requireData() }.getOrDefault(_state.value.exercises)
            val current = runCatching { api.currentSession().requireData() }.getOrNull() ?: _state.value.current
            val history = runCatching { api.history().requireData().records }.getOrDefault(_state.value.history)
            val plans = runCatching { api.plans().requireData() }.getOrDefault(_state.value.plans)
            val activePlan = runCatching { api.activePlan().requireData() }.getOrNull() ?: _state.value.activePlan
            val weights = runCatching { api.weights(size = 30).requireData().records }.getOrDefault(_state.value.weights)
            _state.value = _state.value.copy(
                loggedIn = true,
                loading = false,
                error = null,
                user = user,
                overview = overview,
                dashboard = dashboard,
                exercises = exercises,
                current = current,
                history = history,
                plans = plans,
                activePlan = activePlan,
                weights = weights
            )
            refreshSteps()
        }
    }

    fun onAppResume() {
        refreshSteps()
        stepAutoRefreshJob?.cancel()
        stepAutoRefreshJob = viewModelScope.launch {
            while (true) {
                delay(STEP_AUTO_REFRESH_INTERVAL_MS)
                refreshSteps()
            }
        }
    }

    fun onAppPause() {
        stepAutoRefreshJob?.cancel()
        stepAutoRefreshJob = null
        stepCounter.stop()
    }

    fun onStepPermissionResult(granted: Boolean) {
        if (granted) {
            refreshSteps()
        } else {
            stepCounter.stop()
            _state.value = _state.value.copy(stepStatus = StepStatus.NEEDS_PERMISSION)
        }
    }

    fun healthConnectPermissions() = healthConnect.readPermissions

    fun onHealthConnectPermissionResult() {
        refreshSteps()
    }

    fun requestVivoStepAuthorization() {
        if (!vivoHealth.requestAuthorization()) {
            setError("无法打开 vivo 健康步数授权页")
        }
    }

    private fun refreshSteps() {
        viewModelScope.launch {
            val activityPermissionMissing = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q &&
                androidx.core.content.ContextCompat.checkSelfPermission(
                    getApplication(),
                    android.Manifest.permission.ACTIVITY_RECOGNITION
                ) != android.content.pm.PackageManager.PERMISSION_GRANTED
            val healthPermissionGranted = healthConnect.isAvailable && healthConnect.hasReadPermission()
            val sensorStarted = if (!activityPermissionMissing) {
                stepCounter.start()
            } else {
                stepCounter.stop()
                false
            }
            val sensorSteps = stepCounter.cachedTodaySteps() ?: 0
            val healthSteps = if (healthPermissionGranted) {
                runCatching {
                    healthConnect.readTodaySteps().coerceIn(0L, Int.MAX_VALUE.toLong()).toInt()
                }.getOrNull()
            } else {
                null
            }
            val vivoResult = withContext(Dispatchers.IO) {
                vivoHealth.readTodaySteps()
            }
            healthStepReading = healthSteps?.let { StepReading(it, StepSource.HEALTH_CONNECT) }
            vivoStepReading = vivoResult.steps?.let { StepReading(it, StepSource.VIVO_HEALTH) }
            val reading = bestStepReading(
                healthStepReading,
                vivoStepReading,
                if (sensorStarted) StepReading(sensorSteps, StepSource.SENSOR) else null
            )
            val status = when {
                reading != null || healthPermissionGranted || sensorStarted -> StepStatus.READY
                activityPermissionMissing && stepCounter.isAvailable -> StepStatus.NEEDS_PERMISSION
                else -> StepStatus.SENSOR_UNAVAILABLE
            }
            _state.value = _state.value.copy(
                todaySteps = reading?.steps ?: stepCounter.cachedTodaySteps(),
                stepSource = reading?.source,
                stepStatus = status,
                healthConnectAvailable = healthConnect.isAvailable,
                healthConnectPermissionGranted = healthPermissionGranted,
                vivoHealthAvailable = vivoHealth.isAvailable,
                vivoHealthAuthorizationRequired = vivoResult.authorizationRequired
            )
        }
    }

    override fun onCleared() {
        stepAutoRefreshJob?.cancel()
        stepCounter.stop()
        super.onCleared()
    }

    private companion object {
        const val STEP_AUTO_REFRESH_INTERVAL_MS = 15_000L
    }

    fun startWorkout(name: String? = null) {
        _state.value = _state.value.copy(finishedWorkout = null)
        viewModelScope.launch {
            val ok = request {
                api.startSession(StartSessionRequest(note = name?.trim()?.takeIf { it.isNotEmpty() })).requireData()
            }
            if (ok) refresh()
        }
    }

    fun addSet(
        exercise: Exercise,
        weight: String,
        reps: String,
        durationMinutes: String,
        distanceKm: String
    ) {
        val sessionId = _state.value.current?.id ?: return setError("请先开始训练")
        val input = ExerciseSetInput(weight, reps, durationMinutes, distanceKm)
        val request = when (val validation = input.toAddSetRequest(exercise)) {
            is AddSetValidation.Valid -> validation.request
            is AddSetValidation.Invalid -> {
                setError(validation.message)
                return
            }
            }
        if (addSetInFlight) return
        addSetInFlight = true
        viewModelScope.launch {
            val ok = request {
                api.addSet(sessionId, request).requireData()
            }
            val refreshed = runCatching { api.currentSession().requireData() }.getOrNull()
            // 失败时保留原 current，避免训练界面误变为"未开始"
            val current = refreshed ?: _state.value.current
            _state.value = if (ok) {
                _state.value.copy(
                    current = current,
                    setSaveVersion = _state.value.setSaveVersion + 1,
                    error = null
                )
            } else {
                _state.value.copy(current = current)
            }
            addSetInFlight = false
        }
    }

    fun finishWorkout() {
        val sessionId = _state.value.current?.id ?: return
        viewModelScope.launch {
            setLoading(true)
            runCatching {
                api.finishSession(sessionId).requireData()
                api.sessionDetail(sessionId).requireData()
            }.onSuccess { detail ->
                _state.value = _state.value.copy(
                    current = null,
                    finishedWorkout = detail,
                    loading = false,
                    error = null
                )
                refresh()
            }.onFailure { setError(it.userMessage()) }
        }
    }

    fun updateSet(
        set: com.fitness.personal.core.model.SessionSetView,
        exercise: Exercise,
        weight: String,
        reps: String,
        durationMinutes: String,
        distanceKm: String
    ) {
        val sessionId = _state.value.current?.id ?: return setError("请先开始训练")
        val setId = set.id ?: return setError("组记录不存在")
        val input = ExerciseSetInput(weight, reps, durationMinutes, distanceKm)
        val request = when (val validation = input.toAddSetRequest(exercise)) {
            is AddSetValidation.Valid -> validation.request
            is AddSetValidation.Invalid -> {
                setError(validation.message)
                return
            }
        }
        viewModelScope.launch {
            val ok = request {
                api.updateSet(
                    sessionId,
                    setId,
                    UpdateSetRequest(
                        weightKg = request.weightKg,
                        reps = request.reps,
                        rpe = request.rpe,
                        durationSec = request.durationSec,
                        distanceKm = request.distanceKm,
                        note = set.note
                    )
                ).requireData()
            }
            if (ok) refreshCurrentSession()
        }
    }

    fun deleteSet(setId: Long) {
        val sessionId = _state.value.current?.id ?: return
        viewModelScope.launch {
            val ok = request { api.deleteSet(sessionId, setId).requireSuccess() }
            if (ok) {
                val current = _state.value.current
                _state.value = current?.let {
                    _state.value.copy(current = it.removeSet(setId), error = null)
                } ?: _state.value
            }
        }
    }

    private fun SessionDetail.removeSet(setId: Long): SessionDetail {
        val nextSetNumbers = mutableMapOf<String, Int>()
        val remaining = sets.orEmpty()
            .filterNot { it.id == setId }
            .map { set ->
                val key = "${set.exerciseId}:${set.groupType ?: "training"}"
                val nextSetNo = (nextSetNumbers[key] ?: 0) + 1
                nextSetNumbers[key] = nextSetNo
                set.copy(setNo = nextSetNo)
            }
        val totalVolume = remaining
            .filter { it.weightKg != null && it.reps != null }
            .fold(BigDecimal.ZERO) { total, set ->
                total + set.weightKg!!.multiply(BigDecimal.valueOf(set.reps!!.toLong()))
            }
        return copy(
            sets = remaining,
            totalSets = remaining.size,
            exerciseCount = remaining.mapNotNull { it.exerciseId }.distinct().size,
            totalVolume = totalVolume
        )
    }

    private suspend fun refreshCurrentSession() {
        val current = runCatching { api.currentSession().requireData() }.getOrNull()
        _state.value = _state.value.copy(current = current, error = null)
    }

    fun clearFinishedWorkout() {
        _state.value = _state.value.copy(finishedWorkout = null)
    }

    fun newPlan() {
        _state.value = _state.value.copy(planEditor = null)
    }

    fun loadPlanForEdit(planId: Long) {
        viewModelScope.launch {
            setLoading(true)
            runCatching { api.planDetail(planId).requireData() }
                .onSuccess { _state.value = _state.value.copy(planEditor = it, error = null) }
                .onFailure { setError(it.userMessage()) }
            setLoading(false)
        }
    }

    fun clearPlanEditor() {
        _state.value = _state.value.copy(planEditor = null)
    }

    fun savePlan(planId: Long?, request: CreatePlanRequest) {
        if (request.name.isBlank()) {
            setError("请输入计划名称")
            return
        }
        viewModelScope.launch {
            setLoading(true)
            runCatching {
                if (planId == null) api.createPlan(request).requireData()
                else api.updatePlan(planId, request).requireData()
            }.onSuccess {
                _state.value = _state.value.copy(
                    planEditor = null,
                    planSaveVersion = _state.value.planSaveVersion + 1,
                    error = null
                )
                refreshPlans()
            }.onFailure { setError(it.userMessage()) }
            setLoading(false)
        }
    }

    fun activatePlan(planId: Long) {
        viewModelScope.launch {
            setLoading(true)
            runCatching { api.activatePlan(planId).requireData() }
                .onSuccess { refreshPlans() }
                .onFailure { setError(it.userMessage()) }
            setLoading(false)
        }
    }

    fun deletePlan(planId: Long) {
        viewModelScope.launch {
            setLoading(true)
            runCatching { api.deletePlan(planId).requireSuccess() }
                .onSuccess { refreshPlans() }
                .onFailure { setError(it.userMessage()) }
            setLoading(false)
        }
    }

    private suspend fun refreshPlans() {
        val plans = runCatching { api.plans().requireData() }.getOrDefault(_state.value.plans)
        val activePlan = runCatching { api.activePlan().requireData() }.getOrNull()
        _state.value = _state.value.copy(plans = plans, activePlan = activePlan, error = null)
    }

    fun updateProfile(nickname: String, height: String, goal: String): Boolean {
        val heightValue = height.toBigDecimalOrNull()
        if (height.isNotBlank() && heightValue == null) {
            setError("身高格式不正确")
            return false
        }
        viewModelScope.launch {
            val ok = request {
                api.updateMe(UpdateProfileRequest(nickname.trim(), heightCm = heightValue, targetGoal = goal.trim()))
                .requireData()
            }
            if (ok) {
                _state.value = _state.value.copy(user = runCatching { api.me().requireData() }.getOrNull() ?: _state.value.user, error = null)
            }
        }
        return true
    }

    fun addWeight(weight: String): Boolean {
        val value = weight.toBigDecimalOrNull()
        if (value == null || value <= BigDecimal.ZERO) {
            setError("请输入有效体重")
            return false
        }
        viewModelScope.launch {
            val ok = request { api.addWeight(CreateWeightRequest(value)).requireData() }
            if (ok) {
                _state.value = _state.value.copy(weights = runCatching { api.weights(size = 30).requireData().records }.getOrDefault(_state.value.weights))
            }
        }
        return true
    }

    fun loadStats() {
        if (store.token() == null) return
        val cal = Calendar.getInstance()
        loadCalendar(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
        viewModelScope.launch {
            val volume = runCatching { api.volumeTrend(30).requireData() }.getOrDefault(emptyList())
            _state.value = _state.value.copy(volume = volume, error = null)
        }
    }

    fun loadCalendar(year: Int, month: Int) {
        val request = year to month
        requestedCalendar = request
        calendarLoadJob?.cancel()
        calendarLoadJob = viewModelScope.launch {
            val calendar = runCatching { api.calendar(year, month).requireData() }.getOrDefault(emptyList())
            if (requestedCalendar == request) {
                _state.value = _state.value.copy(calendar = calendar, error = null)
            }
        }
    }

    fun loadDaySessions(
        date: String,
        onResult: (List<SessionDetail>) -> Unit,
        onFailure: (Throwable) -> Unit = {}
    ) {
        viewModelScope.launch {
            runCatching { api.daySessions(date).requireData() }
                .onSuccess(onResult)
                .onFailure(onFailure)
        }
    }

    fun loadOneRm(exerciseId: Long) {
        viewModelScope.launch {
            val oneRm = runCatching { api.oneRm(exerciseId, 90).requireData() }.getOrDefault(emptyList())
            _state.value = _state.value.copy(oneRm = oneRm, error = null)
        }
    }

    fun createExercise(name: String, category: String, muscleGroup: String, trackingType: String, equipment: String, description: String) {
        if (name.isBlank()) {
            setError("请输入动作名称")
            return
        }
        viewModelScope.launch {
            request { api.createExercise(buildExerciseRequest(name, category, muscleGroup, trackingType, equipment, description)).requireData() }
            refreshExercises()
        }
    }

    fun updateExercise(exercise: Exercise, name: String, category: String, muscleGroup: String, trackingType: String, equipment: String, description: String) {
        if (name.isBlank()) {
            setError("请输入动作名称")
            return
        }
        viewModelScope.launch {
            request { api.updateExercise(exercise.id, buildExerciseRequest(name, category, muscleGroup, trackingType, equipment, description)).requireData() }
            refreshExercises()
        }
    }

    fun deleteExercise(exercise: Exercise) {
        viewModelScope.launch {
            request { api.deleteExercise(exercise.id).requireSuccess() }
            refreshExercises()
        }
    }

    private fun buildExerciseRequest(name: String, category: String, muscleGroup: String, trackingType: String, equipment: String, description: String) =
        CreateExerciseRequest(
            name = name.trim(),
            category = category.trim().ifBlank { null },
            muscleGroup = muscleGroup.trim().ifBlank { null },
            trackingType = trackingType.trim().ifBlank { null },
            equipment = equipment.trim().ifBlank { null },
            description = description.trim().ifBlank { null }
        )

    private suspend fun refreshExercises() {
        _state.value = _state.value.copy(exercises = runCatching { api.exercises().requireData() }.getOrDefault(_state.value.exercises))
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }

    /** 执行请求并统一错误提示，返回是否成功 */
    private suspend fun request(block: suspend () -> Unit): Boolean {
        setLoading(true)
        val ok = runCatching { block() }
            .onFailure { setError(it.userMessage()) }
            .isSuccess
        _state.value = _state.value.copy(loading = false)
        return ok
    }

    private fun setLoading(value: Boolean) {
        _state.value = _state.value.copy(loading = value)
    }

    private fun setError(message: String) {
        _state.value = _state.value.copy(loading = false, error = message)
    }
}
