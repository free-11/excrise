$ErrorActionPreference = "Stop"
$base = "http://localhost:8080/api/v1"
$logPath = "d:\excise\server\demo-features.log"
$enc = New-Object System.Text.UTF8Encoding($true)
$sb = New-Object System.Text.StringBuilder

function S($t) { [void]$sb.AppendLine(""); [void]$sb.AppendLine("=" * 64); [void]$sb.AppendLine($t); [void]$sb.AppendLine("=" * 64) }
function J($o) { return $o | ConvertTo-Json -Depth 6 -Compress }
function Check($r) {
    if ($r.code -ne 0) { throw ("api error: code=" + $r.code + " msg=" + $r.message) }
    return $r.data
}
# PS 5.1 的 Invoke-RestMethod 对无 charset 的响应按 Latin-1 解码导致中文乱码，
# 统一改为取原始字节并显式 UTF-8 解码后再 ConvertFrom-Json
function Call($method, $uri, $hdr, $body) {
    $p = @{ Method = $method; Uri = $uri; UseBasicParsing = $true }
    if ($hdr) { $p.Headers = $hdr }
    if ($body) { $p.ContentType = "application/json; charset=utf-8"; $p.Body = $body }
    $resp = Invoke-WebRequest @p
    $text = [System.Text.Encoding]::UTF8.GetString($resp.RawContentStream.ToArray())
    return ($text | ConvertFrom-Json)
}

# ===== 1. Login =====
S "1. POST /auth/login  (login)"
$login = Call "POST" "$base/auth/login" $null '{"code":"mock-code"}'
$data = Check $login
$token = $data.token
[void]$sb.AppendLine("OK token=" + $token.Substring(0,20) + "... user id=" + $data.user.id)
$h = @{ Authorization = "Bearer $token" }

# ===== 2. Exercise library =====
S "2. GET /exercises  (exercise library, 45 built-in)"
$r = Call "GET" "$base/exercises" $h $null
$ex = Check $r
[void]$sb.AppendLine("total " + $ex.Count + " exercises, first 8:")
$ex | Select-Object -First 8 | ForEach-Object { [void]$sb.AppendLine("  - id=" + $_.id + "  " + $_.name + "  [" + $_.category + "/" + $_.muscleGroup + "]") }

# ===== 3. Start session =====
S "3. POST /sessions  (start workout)"
$r = Call "POST" "$base/sessions" $h '{}'
$sess = Check $r
[void]$sb.AppendLine("OK session id=" + $sess.id + " status=" + $sess.status + " started=" + $sess.startedAt)
$sid = $sess.id

# ===== 4. Add sets =====
S "4. POST /sessions/$sid/sets  (add 3 sets bench press 60kg x10)"
foreach ($i in 1..3) {
    $body = '{"exerciseId":1,"weightKg":60,"reps":10,"rpe":8}'
    $r = Call "POST" "$base/sessions/$sid/sets" $h $body
    $set = Check $r
    [void]$sb.AppendLine("  set#" + $set.setNo + "  ex=" + $set.exerciseId + "  " + $set.weightKg + "kg x " + $set.reps)
}
[void]$sb.AppendLine("(add 2 sets squat 80kg x8)")
foreach ($i in 1..2) {
    $body = '{"exerciseId":12,"weightKg":80,"reps":8,"rpe":9}'
    $r = Call "POST" "$base/sessions/$sid/sets" $h $body
    $set = Check $r
    [void]$sb.AppendLine("  set#" + $set.setNo + "  ex=" + $set.exerciseId + "  " + $set.weightKg + "kg x " + $set.reps)
}

# ===== 5. Session detail =====
S "5. GET /sessions/$sid  (detail: total volume)"
$r = Call "GET" "$base/sessions/$sid" $h $null
$det = Check $r
[void]$sb.AppendLine("sets=" + $det.sets.Count + "  totalVolume=" + $det.totalVolume + "  status=" + $det.status)

# ===== 6. Finish =====
S "6. POST /sessions/$sid/finish  (finish workout)"
$r = Call "POST" "$base/sessions/$sid/finish" $h '{}'
$fin = Check $r
[void]$sb.AppendLine("OK status=" + $fin.status + " volume=" + $fin.volume + " durationMin=" + $fin.durationMin)

# ===== 7. History =====
S "7. GET /sessions?page=1&size=5  (history after finish)"
$r = Call "GET" "$base/sessions?page=1&size=5" $h $null
$pg = Check $r
[void]$sb.AppendLine("total=" + $pg.total)
$pg.records | ForEach-Object { [void]$sb.AppendLine("  - id=" + $_.id + " status=" + $_.status + " volume=" + $_.volume + " started=" + $_.startedAt) }

# ===== 8. Stats overview =====
S "8. GET /stats/overview  (stats after workout)"
$r = Call "GET" "$base/stats/overview" $h $null
$ov = Check $r
[void]$sb.AppendLine(($ov | ConvertTo-Json -Depth 3))

# ===== 9. One RM =====
S "9. GET /stats/one-rm?exerciseId=1&days=30  (bench press 1RM trend)"
$r = Call "GET" "$base/stats/one-rm?exerciseId=1&days=30" $h $null
$rm = Check $r
$rm | ForEach-Object { [void]$sb.AppendLine("  date=" + $_.date + "  oneRm=" + $_.oneRm + " kg") }

# ===== 10. Create plan =====
S "10. POST /plans  (create plan: Push Pull Legs)"
$planBody = '{"name":"Push Pull Legs","frequencyPerWeek":3,"days":[{"name":"Push Day","items":[{"exerciseId":1,"sets":4,"repsTarget":12},{"exerciseId":18,"sets":3,"repsTarget":10}]},{"name":"Pull Day","items":[{"exerciseId":7,"sets":4,"repsTarget":10}]},{"name":"Leg Day","items":[{"exerciseId":12,"sets":5,"repsTarget":8}]}]}'
$r = Call "POST" "$base/plans" $h $planBody
$plan = Check $r
[void]$sb.AppendLine("OK plan id=" + $plan.id + "  " + $plan.name + "  active=" + $plan.isActive)
$pid2 = $plan.id

# ===== 11. Plan detail =====
S "11. GET /plans/$pid2  (plan detail)"
$r = Call "GET" "$base/plans/$pid2" $h $null
$pd = Check $r
[void]$sb.AppendLine("name=" + $pd.name + "  days=" + $pd.days.Count)
$pd.days | ForEach-Object {
    [void]$sb.AppendLine("  day" + $_.dayNo + " " + $_.name)
    $_.items | ForEach-Object { [void]$sb.AppendLine("    - " + $_.exerciseName + "  " + $_.sets + " sets x " + $_.repsTarget + " reps") }
}

# ===== 12. Activate plan =====
S "12. POST /plans/$pid2/activate  -> GET /plans/active"
$r = Call "POST" "$base/plans/$pid2/activate" $h '{}'
[void](Check $r)
$r = Call "GET" "$base/plans/active" $h $null
$act = Check $r
[void]$sb.AppendLine("active plan = " + $act.name + "  days=" + $act.days.Count)

# ===== 13. Weight record =====
S "13. POST /weights  (body weight 72.5kg) -> GET /weights"
$r = Call "POST" "$base/weights" $h '{"weightKg":72.5}'
$w = Check $r
[void]$sb.AppendLine("OK weight id=" + $w.id + "  " + $w.weightKg + "kg  " + $w.recordDate)
$r = Call "GET" "$base/weights?page=1&size=5" $h $null
$wp = Check $r
$wp.records | ForEach-Object { [void]$sb.AppendLine("  - id=" + $_.id + "  " + $_.recordDate + "  " + $_.weightKg + " kg") }

# ===== 14. Update profile =====
S "14. PUT /users/me  (update profile)"
$r = Call "PUT" "$base/users/me" $h '{"nickname":"FitnessFan","gender":1,"heightCm":175,"targetGoal":"muscle"}'
$u = Check $r
[void]$sb.AppendLine("OK nickname=" + $u.nickname + "  height=" + $u.heightCm + "  goal=" + $u.targetGoal)

# ===== 15. NotFound fallback =====
S "15. GET /not-exist-path  (404 fallback)"
try {
    $r404 = Call "GET" "$base/not-exist-path" $h $null
    [void]$sb.AppendLine(($r404 | ConvertTo-Json -Depth 2))
} catch {
    $resp = $_.Exception.Response
    $sr = New-Object System.IO.StreamReader($resp.GetResponseStream(), [System.Text.Encoding]::UTF8)
    $body = $sr.ReadToEnd()
    [void]$sb.AppendLine("HTTP status = " + [int]$resp.StatusCode + "  body=" + $body)
}

[void]$sb.AppendLine("")
[void]$sb.AppendLine("ALL FEATURES DEMO DONE")
[System.IO.File]::WriteAllText($logPath, $sb.ToString(), $enc)
Write-Host "log written to $logPath"
