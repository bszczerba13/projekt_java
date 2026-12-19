param(
    [Parameter(ValueFromRemainingArguments = $true)]
    [string[]]$MavenArgs
)

$projectRoot = Split-Path $PSScriptRoot -Parent
$composeFile = Join-Path $projectRoot "docker\docker-compose.yml"

$logsDir = Join-Path $projectRoot "logs"
$mavenLog = Join-Path $logsDir "test-run.log"
$dockerUpLog = Join-Path $logsDir "docker-up.log"
$dockerDownLog = Join-Path $logsDir "docker-down.log"
$containerLog = Join-Path $logsDir "docker-containers.log"

New-Item -ItemType Directory -Path $logsDir -Force | Out-Null

foreach ($file in @($mavenLog, $dockerUpLog, $dockerDownLog, $containerLog)) {
    if (Test-Path $file) {
        Remove-Item $file
    }
}

Set-Location $projectRoot

function Save-FailedRun {
    $runId = (Get-Date -Format "yyyy-MM-dd_HH-mm-ss") + "-$PID"
    $archive = Join-Path $logsDir "failed-runs/$runId"
    New-Item -ItemType Directory -Path $archive -ErrorAction Stop | Out-Null
    foreach ($file in @($dockerUpLog, $containerLog, $mavenLog, $dockerDownLog)) {
        if (Test-Path $file) {
            Copy-Item $file $archive -ErrorAction Stop
        }
    }

    # Maven can fail before clean removes reports from the previous run.
    if ($dockerStarted) {
        foreach ($report in @("allure-results", "target/surefire-reports")) {
            if ((Test-Path $report) -and (Get-Item $report).LastWriteTime -ge $startTime) {
                Copy-Item $report $archive -Recurse -ErrorAction Stop
            }
        }
    }
    Write-Host "Failure logs: $archive"
}

Write-Host "========================================"
Write-Host "Practice Software Testing"
Write-Host "UI Test Runner"
Write-Host "========================================"
Write-Host

$exitCode = 0
$dockerStarted = $false
$composeAttempted = $false

try {

    Write-Host "Checking Docker..."
    Write-Host

    docker info > $null 2> $dockerUpLog

    if ($LASTEXITCODE -ne 0) {
        Write-Host "Docker is not running."
        Write-Host "Please start Docker Desktop before running the tests."
        Write-Host

        $exitCode = 1
        exit $exitCode
    }

    Write-Host "Docker is running."
    Write-Host

    Write-Host "[1/3] Starting Docker environment..."
    Write-Host

    $composeAttempted = $true
    docker compose -f $composeFile up -d --wait *> $dockerUpLog

    if ($LASTEXITCODE -ne 0) {
        Write-Host "Failed to start Docker environment."
        Write-Host
        Write-Host "Detailed Docker output:"
        Write-Host "logs/docker-up.log"

        $exitCode = $LASTEXITCODE
        exit $exitCode
    }

    $dockerStarted = $true

    Write-Host "Docker environment is ready."
    Write-Host

    Write-Host "[2/3] Running UI tests..."
    Write-Host

    $startTime = Get-Date

    mvn clean test --batch-mode --no-transfer-progress -Denvironment=docker @MavenArgs *> $mavenLog

    $exitCode = $LASTEXITCODE

    $duration = (Get-Date) - $startTime

    if ($exitCode -eq 0) {
        Write-Host "UI tests completed successfully."
    }
    else {
        Write-Host "UI tests failed."
        Write-Host
        Write-Host "Detailed Maven output:"
        Write-Host "logs/test-run.log"
    }

    Write-Host ("Execution time: {0:mm\:ss}" -f $duration)
    Write-Host

}
catch {
    $exitCode = 1
    Write-Warning $_.Exception.Message
    if ($dockerStarted) {
        Add-Content $mavenLog $_.Exception.Message
    } else {
        Add-Content $dockerUpLog $_.Exception.Message
    }
}
finally {

    # Capture before down in case stopping the containers is the only failure.
    if ($composeAttempted) {
        docker compose -f $composeFile logs --no-color *> $containerLog
    }

    if ($composeAttempted) {

        Write-Host "[3/3] Stopping Docker environment..."
        Write-Host

        $downOutput = docker compose -f $composeFile down --remove-orphans 2>&1
        $downExitCode = $LASTEXITCODE

        try {
            $downOutput | Out-File -LiteralPath $dockerDownLog -ErrorAction Stop
        }
        catch {
            Write-Warning "Could not save logs/docker-down.log."
            $downOutput | Out-Host
            if ($exitCode -eq 0 -and $downExitCode -eq 0) { $exitCode = 1 }
        }

        if ($downExitCode -ne 0) {
            if ($exitCode -eq 0) { $exitCode = $downExitCode }
            Write-Warning "Failed to stop Docker environment."
        } else {
            Write-Host "Docker environment stopped."
        }
        Write-Host
    }

    Write-Host "========================================"

    if ($exitCode -eq 0) {
        if (Test-Path $containerLog) { Remove-Item -LiteralPath $containerLog }
        Write-Host "Finished successfully."
    }
    else {
        Write-Host "Finished with errors."
        try {
            Save-FailedRun
        } catch {
            Write-Warning "Could not archive failure logs: $($_.Exception.Message)"
        }
    }

    if ($dockerStarted -and (Get-Command allure -ErrorAction SilentlyContinue)) {

        Write-Host
        Write-Host "To view the Allure report run:"
        Write-Host
        Write-Host "allure serve allure-results"
        Write-Host
        Write-Host "or"
        Write-Host
        Write-Host "allure generate allure-results --clean"
        Write-Host "allure open allure-report"
    }
    elseif ($dockerStarted) {

        Write-Host "Allure CLI is not installed."
        Write-Host "Install Allure CLI to view the generated report."
    }
    Write-Host
    Write-Host "========================================"

}

exit $exitCode