# Rebuilds the academic_erp_placement database: drop -> create -> alter -> insert
# Usage (from the backend folder):  powershell -ExecutionPolicy Bypass -File .\reset_db.ps1
$ErrorActionPreference = 'Stop'
$here = Split-Path -Parent $MyInvocation.MyCommand.Path
$envFile = Join-Path $here '.env'
$dbDir = Join-Path $here 'src\main\resources\db'
$dbName = 'academic_erp_placement'
$mysql = 'C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe'
if (-not (Test-Path $mysql)) { $mysql = 'mysql' }

$vars = @{}
if (Test-Path $envFile) {
    Get-Content $envFile | Where-Object { $_ -match '^\s*[A-Za-z_][A-Za-z0-9_]*\s*=' } | ForEach-Object {
        $k, $v = $_ -split '=', 2
        $vars[$k.Trim()] = $v.Trim()
    }
}
$user = if ($vars['DB_USERNAME']) { $vars['DB_USERNAME'] } else { 'root' }
if (-not $vars.ContainsKey('DB_PASSWORD')) { throw "DB_PASSWORD is missing in $envFile" }
$env:MYSQL_PWD = $vars['DB_PASSWORD']

function Invoke-Sql([string]$database, [string]$file) {
    Write-Host "  running $(Split-Path -Leaf $file)"
    Get-Content $file -Raw | & $mysql -u $user --default-character-set=utf8mb4 $database
    if ($LASTEXITCODE -ne 0) { throw "Failed: $file" }
}

try {
    Write-Host "Recreating database $dbName (user: $user)"
    & $mysql -u $user -e "DROP DATABASE IF EXISTS $dbName; CREATE DATABASE $dbName CHARACTER SET utf8mb4;"
    if ($LASTEXITCODE -ne 0) { throw 'Could not create database. Check DB_USERNAME / DB_PASSWORD in .env' }

    Invoke-Sql $dbName (Join-Path $dbDir 'create_tables.sql')
    Invoke-Sql $dbName (Join-Path $dbDir 'alter_tables.sql')
    Invoke-Sql $dbName (Join-Path $dbDir 'insert_data.sql')

    & $mysql -u $user $dbName -e @"
SELECT 'students' t, COUNT(*) n FROM students
UNION ALL SELECT 'placed students', COUNT(*) FROM students WHERE placement_id IS NOT NULL
UNION ALL SELECT 'organisations', COUNT(*) FROM organisations
UNION ALL SELECT 'placement offers', COUNT(*) FROM placement
UNION ALL SELECT 'applications', COUNT(*) FROM placement_student
UNION ALL SELECT 'alumni', COUNT(*) FROM alumni
UNION ALL SELECT 'alumni_organisation', COUNT(*) FROM alumni_organisation;
"@
    Write-Host 'Done.'
}
finally {
    Remove-Item Env:\MYSQL_PWD -ErrorAction SilentlyContinue
}
