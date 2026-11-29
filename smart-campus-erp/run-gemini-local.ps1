$ErrorActionPreference = 'Stop'

$envFiles = @((Join-Path $PSScriptRoot '.env'), (Join-Path $PSScriptRoot '.env.demo'))
foreach ($envFile in $envFiles) {
    if (-not (Test-Path -LiteralPath $envFile)) { continue }
    foreach ($line in Get-Content -LiteralPath $envFile) {
        if ($line -match '^(JWT_SECRET|MFA_ENCRYPTION_KEY|AI_ENABLED|AI_PROVIDER|GEMINI_API_KEY|GEMINI_MODEL|GEMINI_BASE_URL|GEMINI_TIMEOUT_MS|AI_HEALTH_CACHE_MS|EMBEDDING_PROVIDER|GEMINI_EMBEDDING_MODEL|EMBEDDING_DIMENSION|EMBEDDING_TIMEOUT_MS)=(.*)$') {
            if ([string]::IsNullOrWhiteSpace([Environment]::GetEnvironmentVariable($Matches[1], 'Process'))) {
                [Environment]::SetEnvironmentVariable($Matches[1], $Matches[2], 'Process')
            }
        }
    }
}

if ([string]::IsNullOrWhiteSpace($env:GEMINI_API_KEY)) {
    throw 'Set GEMINI_API_KEY in the ignored .env.demo file before starting CampusOS.'
}
$env:AI_ENABLED = 'true'
$env:AI_PROVIDER = 'gemini'
$env:GEMINI_MODEL = 'gemini-3.5-flash-lite'
$env:EMBEDDING_PROVIDER = 'gemini'
$env:GEMINI_EMBEDDING_MODEL = 'gemini-embedding-2'
$env:EMBEDDING_DIMENSION = '768'
$env:PORT = '18080'
$env:DEMO_SEED_ENABLED = 'true'
$env:ADMIN_MFA_REQUIRED = 'false'
$env:CORS_ALLOWED_ORIGINS = 'http://localhost:15191,http://127.0.0.1:15191,http://localhost:5173,http://127.0.0.1:5173'

try {
    $listeners = Get-NetTCPConnection -State Listen -LocalPort 18080 -ErrorAction SilentlyContinue
    foreach ($processId in ($listeners | Select-Object -ExpandProperty OwningProcess -Unique)) {
        $process = Get-CimInstance Win32_Process -Filter "ProcessId=$processId"
        if ($process.CommandLine -notlike '*com.campus.erp.CampusErpApplication*') {
            throw 'Port 18080 is occupied by another process; stop it before starting CampusOS.'
        }
        Stop-Process -Id $processId
    }

    Set-Location (Join-Path $PSScriptRoot 'backend')
    & mvn '-Dspring-boot.run.profiles=dev' spring-boot:run
    if ($LASTEXITCODE -ne 0) { throw 'CampusOS backend exited with an error.' }
}
finally {
    $env:GEMINI_API_KEY = $null
}
