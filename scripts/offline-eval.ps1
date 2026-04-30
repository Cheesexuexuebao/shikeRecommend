param(
    [string]$Strategy = "all",
    [int]$TopK = 10,
    [string]$Mode = "all_positive"
)

$targetDir = Join-Path $PSScriptRoot "..\\target"
$classpathFile = Join-Path $targetDir "offline-eval-classpath.txt"
$outputPath = Join-Path $targetDir ("offline-eval-{0}-k{1}-{2}.json" -f $Strategy, $TopK, $Mode)

mvn -q -DskipTests compile
mvn -q dependency:build-classpath "-Dmdep.outputFile=$classpathFile"

$dependencyClasspath = Get-Content $classpathFile -Raw
$fullClasspath = "$((Resolve-Path (Join-Path $PSScriptRoot '..\\target\\classes')).Path);$dependencyClasspath"

java -cp $fullClasspath com.meituan.recommend.tools.OfflineEvaluationMain `
  "--spring.profiles.active=dev" `
  "--strategy=$Strategy" `
  "--topK=$TopK" `
  "--mode=$Mode" `
  "--output=$outputPath"
