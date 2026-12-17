$ErrorActionPreference = 'Stop'
$projectRoot = $PSScriptRoot
$pomPath = Join-Path $projectRoot 'pom.xml'
if (-not (Test-Path -LiteralPath $pomPath -PathType Leaf)) {
    throw "pom.xml tidak ditemukan di '$projectRoot'. Jalankan run-local.ps1 dari folder proyek yang benar."
}

$maven = Get-Command 'mvn.cmd' -ErrorAction SilentlyContinue
if ($null -ne $maven) {
    $mavenCommand = $maven.Source
} else {
    $mavenWrapper = Join-Path $projectRoot 'mvnw.cmd'
    if (-not (Test-Path -LiteralPath $mavenWrapper -PathType Leaf)) {
        throw 'Maven tidak ditemukan. Pasang Maven atau sediakan mvnw.cmd di folder proyek.'
    }
    $mavenCommand = $mavenWrapper
}
$defaults = @{
    DB_URL = 'jdbc:mariadb://localhost:3306/inventory_db?serverTimezone=UTC'
    DB_USERNAME = 'root'
    DB_PASSWORD = ''
    APP_DESKTOP_ENABLED = 'true'
    DEMO_USERNAME = 'demo'
    DEMO_PASSWORD = 'Demo12345!'
    RESEND_API_KEY = ''
    RESEND_FROM = 'onboarding@resend.dev'
    RESEND_TO = ''
    ALERT_EMAIL_TO = ''
    INVENTORY_ALERT_REFRESH_MS = '30000'
    SMTP_HOST = 'localhost'
    SMTP_PORT = '1025'
    SMTP_USERNAME = ''
    SMTP_PASSWORD = ''
    SMTP_AUTH = 'false'
    SMTP_STARTTLS = 'false'
}
$envFile = Join-Path $projectRoot '.env'
if (Test-Path $envFile) {
    foreach ($line in Get-Content $envFile) {
        if ($line -match '^\s*([A-Za-z_][A-Za-z0-9_]*)\s*=\s*(.*?)\s*$' -and -not $line.TrimStart().StartsWith('#')) {
            $name = $Matches[1]
            $value = $Matches[2].Trim().Trim('"').Trim("'")
            if ($defaults.ContainsKey($name)) { [Environment]::SetEnvironmentVariable($name, $value, 'Process') }
        }
    }
}
foreach ($key in $defaults.Keys) {
    $currentValue = [Environment]::GetEnvironmentVariable($key, 'Process')
    $replaceLegacyValue = ($key -eq 'DB_URL' -and ([string]::IsNullOrWhiteSpace($currentValue) -or $currentValue -like 'jdbc:postgresql:*' -or $currentValue -like 'jdbc:mysql:*' -or $currentValue -like '*:3306/fnb_inventory*'))
    if ([string]::IsNullOrWhiteSpace($currentValue) -or $replaceLegacyValue) {
        [Environment]::SetEnvironmentVariable($key, $defaults[$key], 'Process')
    }
}
Push-Location $projectRoot
try {
    $PSNativeCommandUseErrorActionPreference = $false
    & $mavenCommand -f $pomPath spring-boot:run
    $mavenExitCode = $LASTEXITCODE
}
finally {
    Pop-Location
}
exit $mavenExitCode
