$ErrorActionPreference = 'Stop'
$projectRoot = $PSScriptRoot
$pomPath = Join-Path $projectRoot 'pom.xml'
if (-not (Test-Path -LiteralPath $pomPath -PathType Leaf)) {
    throw "pom.xml tidak ditemukan di '$projectRoot'. Jalankan run-local.ps1 dari folder proyek yang benar."
}

$mavenWrapper = Join-Path $projectRoot 'mvnw.cmd'
if (Test-Path -LiteralPath $mavenWrapper -PathType Leaf) {
    $mavenCommand = $mavenWrapper
} else {
    $maven = Get-Command 'mvn.cmd' -ErrorAction SilentlyContinue
    if ($null -eq $maven) {
        throw 'Maven tidak ditemukan. Pasang Maven atau sediakan mvnw.cmd di folder proyek.'
    }
    $mavenCommand = $maven.Source
}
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
    $PSNativeCommandUseErrorActionPreference = $false
    & $mavenCommand -f $pomPath clean spring-boot:run
    $mavenExitCode = $LASTEXITCODE
}
finally {
    Pop-Location
}
exit $mavenExitCode
