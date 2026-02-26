# ============================================================
# setup-database.ps1
# Sets up the PostgreSQL ecommerce database from scratch.
# Run this once on any new machine before starting the app.
# ============================================================

param(
    [string]$PsqlPath = "",
    [string]$Host     = "localhost",
    [string]$Port     = "5432",
    [string]$User     = "postgres",
    [string]$Password = "postgres"
)

# Auto-detect psql if not supplied
if (-not $PsqlPath) {
    $candidates = @(
        "C:\Users\jayac\pg17\pgsql\bin\psql.exe",   # portable EDB (this machine)
        "C:\Program Files\PostgreSQL\17\bin\psql.exe",
        "C:\Program Files\PostgreSQL\16\bin\psql.exe",
        "C:\Program Files\PostgreSQL\15\bin\psql.exe"
    )
    foreach ($c in $candidates) {
        if (Test-Path $c) { $PsqlPath = $c; break }
    }
    if (-not $PsqlPath) {
        # Try PATH
        $found = Get-Command psql -ErrorAction SilentlyContinue
        if ($found) { $PsqlPath = $found.Source }
    }
}

if (-not $PsqlPath -or -not (Test-Path $PsqlPath -ErrorAction SilentlyContinue)) {
    Write-Error "psql not found. Pass -PsqlPath 'C:\path\to\psql.exe'"
    exit 1
}

$env:PGPASSWORD = $Password
$seedFile = Join-Path $PSScriptRoot "ecommerce-seed.sql"

Write-Host "=== E-Commerce Database Setup ===" -ForegroundColor Cyan
Write-Host "psql    : $PsqlPath"
Write-Host "host    : $Host`:$Port"
Write-Host "user    : $User"
Write-Host "seed    : $seedFile"
Write-Host ""

# 1. Create the database (ignore error if already exists)
Write-Host "[1/2] Creating database 'ecommerce'..." -ForegroundColor Yellow
& $PsqlPath -U $User -h $Host -p $Port -d postgres -c "CREATE DATABASE ecommerce;" 2>&1 | ForEach-Object {
    if ($_ -match "already exists") { Write-Host "       Database already exists — skipping." }
    elseif ($_ -match "ERROR")       { Write-Host "       $_" }
    else                              { Write-Host "       $_" }
}

# 2. Load the seed (schema + all data + images + sequences)
Write-Host ""
Write-Host "[2/2] Loading schema + seed data (this may take a few seconds)..." -ForegroundColor Yellow
$result = & $PsqlPath -U $User -h $Host -p $Port -d ecommerce -f $seedFile 2>&1
$errors = $result | Where-Object { $_ -match "ERROR" }

if ($errors) {
    Write-Host ""
    Write-Host "Errors during import:" -ForegroundColor Red
    $errors | ForEach-Object { Write-Host "  $_" -ForegroundColor Red }
    Write-Host ""
    Write-Host "If you see 'already exists' errors the database was already loaded — that's OK." -ForegroundColor Yellow
} else {
    Write-Host "   Done." -ForegroundColor Green
}

# 3. Verify row counts
Write-Host ""
Write-Host "=== Verification ===" -ForegroundColor Cyan
$verifySQL = @"
SELECT 'account'      AS table_name, COUNT(*) AS rows FROM account
UNION ALL
SELECT 'category',    COUNT(*) FROM category
UNION ALL
SELECT 'product',     COUNT(*) FROM product
UNION ALL
SELECT 'order',       COUNT(*) FROM "order"
UNION ALL
SELECT 'order_detail',COUNT(*) FROM order_detail;
"@
& $PsqlPath -U $User -h $Host -p $Port -d ecommerce -c $verifySQL

Write-Host ""
Write-Host "=== Setup complete ===" -ForegroundColor Green
Write-Host "Start the app:"
Write-Host "  Backend  : powershell -File start-backend.ps1  (or mvn spring-boot:run)"
Write-Host "  Frontend : cd frontend && npm run dev"
Write-Host "  Browser  : http://localhost:5173"
Write-Host ""
Write-Host "Default login: username=truonghoangthuan  password=12345  (seller + admin)"
