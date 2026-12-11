$ErrorActionPreference = 'Stop'
$projectRoot = $PSScriptRoot
$defaults = @{
    DB_URL = 'jdbc:mariadb://localhost:3306/fnb_inventory?serverTimezone=UTC'
    DB_USERNAME = 'root'
    DB_PASSWORD = ''
    APP_PASSWORD_SUPERADMIN = 'Halo123'
    APP_PASSWORD_WAREHOUSE = 'Halo123'
    APP_PASSWORD_PURCHASING = 'Halo123'
    APP_PASSWORD_CASHIER = 'Halo123'
    APP_PASSWORD_MANAGER = 'Halo123'
    SESSION_COOKIE_SECURE = 'false'
    RESEND_API_KEY = ''
    RESEND_FROM = 'onboarding@resend.dev'
    RESEND_TO = 'askardahlan08@gmail.com'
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
    $replaceLegacyValue = ($key -eq 'DB_URL' -and ([string]::IsNullOrWhiteSpace($currentValue) -or $currentValue -like 'jdbc:postgresql:*' -or $currentValue -like 'jdbc:mysql:*'))
    if ([string]::IsNullOrWhiteSpace($currentValue) -or $replaceLegacyValue) {
        [Environment]::SetEnvironmentVariable($key, $defaults[$key], 'Process')
    }
}
Push-Location $projectRoot
try {
    & mvn clean spring-boot:run
    exit $LASTEXITCODE
}
finally {
    Pop-Location
}
