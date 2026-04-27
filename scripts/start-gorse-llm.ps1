param(
    [string]$ContainerName = "gorse-llm",
    [int]$HostRpcPort = 8096,
    [int]$HostHttpPort = 8089,
    [string]$RerankerUrl = "https://api.jina.ai/v1/rerank",
    [string]$RerankerModel = "jina-reranker-v3",
    [Parameter(Mandatory = $true)]
    [string]$RerankerAuthToken
)

$configPath = (Resolve-Path (Join-Path $PSScriptRoot "..\\config-llm.toml")).Path -replace "\\", "/"

docker rm -f $ContainerName 2>$null | Out-Null

docker run -d --name $ContainerName `
  -p "${HostRpcPort}:8086" `
  -p "${HostHttpPort}:8088" `
  -e "GORSE_RERANKER_URL=$RerankerUrl" `
  -e "GORSE_RERANKER_AUTH_TOKEN=$RerankerAuthToken" `
  -e "GORSE_RERANKER_MODEL=$RerankerModel" `
  -v "${configPath}:/etc/gorse/config.toml" `
  zhenghaoz/gorse-in-one `
  -c /etc/gorse/config.toml
