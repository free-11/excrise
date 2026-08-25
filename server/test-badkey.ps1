$body = '{"key":"wrong-key"}'
try {
    $r = Invoke-WebRequest -Uri "http://localhost:8080/api/v1/auth/personal-login" -Method Post -Body $body -ContentType "application/json" -UseBasicParsing
    Write-Host "Status: $($r.StatusCode)"
    Write-Host $r.Content
} catch {
    $resp = $_.Exception.Response
    if ($resp) {
        Write-Host "Status: $([int]$resp.StatusCode)"
        $reader = New-Object System.IO.StreamReader($resp.GetResponseStream())
        Write-Host $reader.ReadToEnd()
    } else {
        Write-Host "No response object. Exception: $($_.Exception.Message)"
    }
}
