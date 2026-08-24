$ErrorActionPreference = "Stop"

$baseUrl = "http://localhost:8080"

function Login($username, $password) {
    $body = @{ username = $username; password = $password } | ConvertTo-Json
    $response = Invoke-RestMethod -Method Post -Uri "$baseUrl/api/auth/login" -ContentType "application/json" -Body $body
    return $response.accessToken
}

$aliceToken = Login "alice" "alice123"
$bobToken = Login "bob" "bob123"
$adminToken = Login "admin" "admin123"

$aliceHeaders = @{ Authorization = "Bearer $aliceToken" }
$bobHeaders = @{ Authorization = "Bearer $bobToken" }
$adminHeaders = @{ Authorization = "Bearer $adminToken" }

Invoke-RestMethod -Method Get -Uri "$baseUrl/api/orders/10" -Headers $aliceHeaders | Out-Null
Invoke-RestMethod -Method Get -Uri "$baseUrl/api/orders/11" -Headers $aliceHeaders | Out-Null

try {
    Invoke-RestMethod -Method Get -Uri "$baseUrl/api/orders/secure/11" -Headers $aliceHeaders | Out-Null
    throw "Expected secure BOLA request to fail"
} catch {
    if ($_.Exception.Response.StatusCode.value__ -ne 404) { throw }
}

Invoke-RestMethod -Method Get -Uri "$baseUrl/api/orders/secure/11" -Headers $bobHeaders | Out-Null
Invoke-RestMethod -Method Delete -Uri "$baseUrl/api/admin/secure/users/1002" -Headers $adminHeaders | Out-Null

"Smoke test OK"
