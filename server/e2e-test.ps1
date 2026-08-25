# Fitness Server E2E Test Script (ASCII only)
$ErrorActionPreference = "Continue"
$base = "http://localhost:8080"
$pass = 0
$fail = 0

function Check([string]$name, [bool]$ok, [string]$detail) {
    if ($ok) { $script:pass++; Write-Host "  [PASS] $name" }
    else { $script:fail++; Write-Host "  [FAIL] $name <- $detail" }
}

function Invoke-Json([string]$method, [string]$path, $body, [string]$token) {
    $headers = @{}
    if ($token) { $headers["Authorization"] = "Bearer $token" }
    $params = @{ Uri = "$base$path"; Method = $method; Headers = $headers; ContentType = "application/json" }
    if ($null -ne $body) { $params["Body"] = ($body | ConvertTo-Json -Depth 10) }
    try {
        $resp = Invoke-RestMethod @params
        return @{ ok = $true; resp = $resp }
    } catch {
        $status = $_.Exception.Response.StatusCode.value__
        return @{ ok = $false; status = $status; err = $_.ErrorDetails.Message }
    }
}

Write-Host "===== 1. Health ====="
$h = Invoke-RestMethod -Uri "$base/api/v1/health" -Method Get
Check "health" ($h.data.status -eq "UP") ($h | ConvertTo-Json -Depth 3)

Write-Host "===== 2. Auth ====="
$e2eUsername = "e2e_$((Get-Date).ToUniversalTime().ToString('yyyyMMddHHmmssfff'))_$((New-Guid).ToString('N').Substring(0, 4))"
$e2ePassword = "E2ETest2026!"
$register = Invoke-Json "Post" "/api/v1/auth/register" @{
    username = $e2eUsername
    password = $e2ePassword
    nickname = "E2E Tester"
}
Check "register ok" ($register.ok -and $register.resp.code -eq 0 -and $null -ne $register.resp.data.token) "code=$($register.resp.code)"
$bad = Invoke-Json "Post" "/api/v1/auth/login" @{ username = $e2eUsername; password = "wrong-password" }
Check "wrong password rejected (code=401)" ($bad.resp.code -eq 401) "code=$($bad.resp.code)"
$login = Invoke-Json "Post" "/api/v1/auth/login" @{ username = $e2eUsername; password = $e2ePassword }
Check "login ok" ($login.ok -and $login.resp.code -eq 0 -and $null -ne $login.resp.data.token) "code=$($login.resp.code)"
$token = $login.resp.data.token
$noAuth = Invoke-Json "Get" "/api/v1/users/me" $null $null
Check "no token -> 401" (-not $noAuth.ok -and $noAuth.status -eq 401) "status=$($noAuth.status)"

Write-Host "===== 3. User profile ====="
$me = Invoke-Json "Get" "/api/v1/users/me" $null $token
Check "get me" ($me.ok -and $me.resp.code -eq 0) "code=$($me.resp.code)"
$up = Invoke-Json "Put" "/api/v1/users/me" @{ nickname = "Tester"; heightCm = 175; targetGoal = "muscle" } $token
Check "update profile" ($up.ok -and $up.resp.data.nickname -eq "Tester") ($up.resp | ConvertTo-Json -Depth 3)

Write-Host "===== 4. Exercises ====="
$exList = Invoke-Json "Get" "/api/v1/exercises" $null $token
Check "exercise list" ($exList.ok -and $exList.resp.data.Count -gt 0) "count=$($exList.resp.data.Count)"
$exId = $exList.resp.data[0].id
$exDetail = Invoke-Json "Get" "/api/v1/exercises/$exId" $null $token
Check "exercise detail" ($exDetail.ok -and $exDetail.resp.data.id -eq $exId) "id=$($exDetail.resp.data.id)"
$newEx = Invoke-Json "Post" "/api/v1/exercises" @{ name = "E2ETestExercise"; category = "strength"; muscleGroup = "leg"; trackingType = "strength" } $token
Check "create custom exercise" ($newEx.ok -and $newEx.resp.data.id -gt 0) ($newEx.resp | ConvertTo-Json -Depth 3)
$newExId = $newEx.resp.data.id
$updEx = Invoke-Json "Put" "/api/v1/exercises/$newExId" @{ name = "E2ETestExercise2"; category = "strength"; muscleGroup = "leg"; trackingType = "strength" } $token
Check "update exercise" ($updEx.ok -and $updEx.resp.data.name -eq "E2ETestExercise2") ($updEx.resp | ConvertTo-Json -Depth 3)

Write-Host "===== 5. Sessions ====="
$sess = Invoke-Json "Post" "/api/v1/sessions" @{ note = "E2E session" } $token
Check "start session" ($sess.ok -and $sess.resp.data.id -gt 0) ($sess.resp | ConvertTo-Json -Depth 3)
$sessId = $sess.resp.data.id
$cur = Invoke-Json "Get" "/api/v1/sessions/current" $null $token
Check "current session" ($cur.ok -and $cur.resp.data.id -eq $sessId) ($cur.resp | ConvertTo-Json -Depth 3)
$set = Invoke-Json "Post" "/api/v1/sessions/$sessId/sets" @{ exerciseId = $exId; weightKg = 60.5; reps = 10; rpe = 8 } $token
Check "add strength set" ($set.ok -and $set.resp.data.id -gt 0) ($set.resp | ConvertTo-Json -Depth 3)
$setId = $set.resp.data.id
$set2 = Invoke-Json "Post" "/api/v1/sessions/$sessId/sets" @{ exerciseId = $exId; clientId = "e2e-client-1"; weightKg = 65; reps = 8 } $token
Check "add set with idempotent clientId" ($set2.ok -and $set2.resp.data.clientId -eq "e2e-client-1") ($set2.resp | ConvertTo-Json -Depth 3)
$delSet = Invoke-Json "Delete" "/api/v1/sessions/$sessId/sets/$setId" $null $token
Check "delete a set" $delSet.ok ($delSet.err)
$fin = Invoke-Json "Post" "/api/v1/sessions/$sessId/finish" $null $token
Check "finish session (status=2)" ($fin.ok -and $fin.resp.data.status -eq 2) ($fin.resp | ConvertTo-Json -Depth 3)
$detail = Invoke-Json "Get" "/api/v1/sessions/$sessId" $null $token
Check "session detail" ($detail.ok -and $detail.resp.data.sets.Count -eq 1) ($detail.resp | ConvertTo-Json -Depth 3)
$hist = Invoke-Json "Get" "/api/v1/sessions?page=1&size=10" $null $token
Check "session history paging" ($hist.ok -and $hist.resp.data.records.Count -gt 0) ($hist.resp | ConvertTo-Json -Depth 3)

Write-Host "===== 6. Stats ====="
$ov = Invoke-Json "Get" "/api/v1/stats/overview" $null $token
Check "stats overview" ($ov.ok -and $ov.resp.code -eq 0) ($ov.resp | ConvertTo-Json -Depth 3)
$db = Invoke-Json "Get" "/api/v1/stats/dashboard" $null $token
Check "stats dashboard" ($db.ok -and $db.resp.code -eq 0) ($db.resp | ConvertTo-Json -Depth 3)
$today = Get-Date -Format "yyyy-MM-dd"
$day = Invoke-Json "Get" "/api/v1/stats/day?date=$today" $null $token
Check "day sessions" ($day.ok -and $day.resp.code -eq 0) ($day.resp | ConvertTo-Json -Depth 3)
$vol = Invoke-Json "Get" "/api/v1/stats/volume?days=30" $null $token
Check "volume trend" ($vol.ok -and $vol.resp.data.Count -eq 30) "count=$($vol.resp.data.Count)"
$yr = (Get-Date).Year
$mo = (Get-Date).Month
$cal = Invoke-Json "Get" "/api/v1/stats/calendar?year=$yr&month=$mo" $null $token
Check "monthly calendar" ($cal.ok -and $cal.resp.code -eq 0) ($cal.resp | ConvertTo-Json -Depth 3)
$rm = Invoke-Json "Get" "/api/v1/stats/one-rm?exerciseId=$exId&days=90" $null $token
Check "one rm trend" ($rm.ok -and $rm.resp.code -eq 0) ($rm.resp | ConvertTo-Json -Depth 3)

Write-Host "===== 7. Plans ====="
$plan = Invoke-Json "Post" "/api/v1/plans" @{ name = "E2EPlan"; frequencyPerWeek = 3; days = @(@{ name = "PushDay"; items = @(@{ exerciseId = $exId; sets = 4; repsTarget = 10 }) }) } $token
Check "create plan" ($plan.ok -and $plan.resp.data.id -gt 0) ($plan.resp | ConvertTo-Json -Depth 3)
$planId = $plan.resp.data.id
$plans = Invoke-Json "Get" "/api/v1/plans" $null $token
Check "plan list" ($plans.ok -and $plans.resp.data.Count -gt 0) "count=$($plans.resp.data.Count)"
$actPlan = Invoke-Json "Post" "/api/v1/plans/$planId/activate" $null $token
Check "activate plan" ($actPlan.ok -and $actPlan.resp.code -eq 0) ($actPlan.resp | ConvertTo-Json -Depth 3)
$active = Invoke-Json "Get" "/api/v1/plans/active" $null $token
Check "active plan" ($active.ok -and $active.resp.data.id -eq $planId) ($active.resp | ConvertTo-Json -Depth 3)
$planDetail = Invoke-Json "Get" "/api/v1/plans/$planId" $null $token
Check "plan detail" ($planDetail.ok -and $planDetail.resp.data.days.Count -eq 1) ($planDetail.resp | ConvertTo-Json -Depth 3)
$planUpd = Invoke-Json "Put" "/api/v1/plans/$planId" @{ name = "E2EPlan2"; frequencyPerWeek = 4; days = @() } $token
Check "update plan" ($planUpd.ok -and $planUpd.resp.data.name -eq "E2EPlan2") ($planUpd.resp | ConvertTo-Json -Depth 3)

Write-Host "===== 8. Weights ====="
$wt = Invoke-Json "Post" "/api/v1/weights" @{ weightKg = 72.5; note = "E2E weight" } $token
Check "add weight" ($wt.ok -and $wt.resp.data.id -gt 0) ($wt.resp | ConvertTo-Json -Depth 3)
$wtId = $wt.resp.data.id
$wts = Invoke-Json "Get" "/api/v1/weights?page=1&size=10" $null $token
Check "weight list" ($wts.ok -and $wts.resp.data.records.Count -gt 0) ($wts.resp | ConvertTo-Json -Depth 3)
$wtDel = Invoke-Json "Delete" "/api/v1/weights/$wtId" $null $token
Check "delete weight" ($wtDel.ok -and $wtDel.resp.code -eq 0) ($wtDel.err)

Write-Host "===== 9. Share ====="
$share = Invoke-Json "Post" "/api/v1/shares/sessions/$sessId" $null $token
Check "create share" ($share.ok -and $null -ne $share.resp.data.token) ($share.resp | ConvertTo-Json -Depth 3)
$shareToken = $share.resp.data.token
$resolve = Invoke-Json "Get" "/api/v1/shares/$shareToken" $null $null
Check "resolve share public" ($resolve.ok -and $resolve.resp.data.id -eq $sessId) ($resolve.resp | ConvertTo-Json -Depth 3)

Write-Host "===== 10. Cleanup ====="
$dEx = Invoke-Json "Delete" "/api/v1/exercises/$newExId" $null $token
Check "delete custom exercise" ($dEx.ok -and $dEx.resp.code -eq 0) ($dEx.err)
$dPlan = Invoke-Json "Delete" "/api/v1/plans/$planId" $null $token
Check "delete plan" ($dPlan.ok -and $dPlan.resp.code -eq 0) ($dPlan.err)
$dSess = Invoke-Json "Delete" "/api/v1/sessions/$sessId" $null $token
Check "delete session" ($dSess.ok -and $dSess.resp.code -eq 0) ($dSess.err)

Write-Host ""
Write-Host "=========== SUMMARY ==========="
Write-Host "Pass: $pass  Fail: $fail"
if ($fail -eq 0) { Write-Host "ALL TESTS PASSED" } else { Write-Host "SOME TESTS FAILED" }
exit $fail
