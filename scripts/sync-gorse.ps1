param(
    [string]$BaseUrl = "http://localhost:8080",
    [string]$Strategy = "all"
)

$endpoint = "$BaseUrl/recommend/sync/gorse?strategy=$Strategy"
Write-Host "Syncing MySQL data to Gorse via $endpoint ..."

$response = Invoke-RestMethod -Method Post -Uri $endpoint
$response | ConvertTo-Json -Depth 10
