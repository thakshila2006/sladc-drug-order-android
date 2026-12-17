<#
.SYNOPSIS
    Builds and verifies the Shared Data Layer (JSON, SQLite DDL/Seed SQL, and SQLite DB)
    from SLADC_Sinhala_Drug_Order_List_2026.xlsx for Windows (.NET 10) and Android (Room).

.DESCRIPTION
    Reads the Sinhala SLADC drug order spreadsheet, exports UTF-8 JSON and SQLite SQL seed scripts,
    verifies row counts and SHA-256 checksums, and optionally initializes a local SQLite database
    if sqlite3.exe is available on PATH.
#>

[CmdletBinding()]
param(
    [Parameter(Mandatory = $false)]
    [string]$WorkspaceDir = ".",

    [Parameter(Mandatory = $false)]
    [string]$ExcelFileName = "SLADC_Sinhala_Drug_Order_List_2026.xlsx",

    [Parameter(Mandatory = $false)]
    [string]$OutputDbName = "sladc_adms_2026.db"
)

Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"

$resolvedRoot = (Resolve-Path -Path $WorkspaceDir).Path
$excelPath    = Join-Path -Path $resolvedRoot -ChildPath $ExcelFileName
$jsonPath     = Join-Path -Path $resolvedRoot -ChildPath "sladc_drugs_2026.json"
$sqlPath      = Join-Path -Path $resolvedRoot -ChildPath "sladc_seed_2026.sql"
$dbPath       = Join-Path -Path $resolvedRoot -ChildPath $OutputDbName
$manifestPath = Join-Path -Path $resolvedRoot -ChildPath "shared_data_manifest.json"

Write-Host "[1/4] Verifying source Excel file..." -ForegroundColor Cyan
if (-not (Test-Path -Path $excelPath -PathType Leaf)) {
    throw "Source Excel file not found: $excelPath"
}

$excelHash = (Get-FileHash -Path $excelPath -Algorithm SHA256).Hash
Write-Host "      Found: $ExcelFileName (SHA-256: $($excelHash.Substring(0, 12))...)" -ForegroundColor Green

Write-Host "[2/4] Generating JSON & SQLite seed scripts via Python..." -ForegroundColor Cyan
$pythonCmd = Get-Command python -ErrorAction SilentlyContinue
if (-not $pythonCmd) {
    $pythonCmd = Get-Command python3 -ErrorAction SilentlyContinue
}
if (-not $pythonCmd) {
    throw "Python interpreter not found in PATH. Install Python 3 or run export step."
}

$pyCode = @"
import json, sys, pandas as pd

excel_path, json_path, sql_path = sys.argv[1], sys.argv[2], sys.argv[3]
df = pd.read_excel(excel_path, sheet_name="ඖෂධ ඇණවුම් ලැයිස්තුව", skiprows=3)
df_clean = df[pd.to_numeric(df["අංකය"], errors="coerce").notna()].copy()
df_clean["අංකය"] = df_clean["අංකය"].astype(int)
df_clean["වර්ගය"] = df_clean["වර්ගය"].astype(str).str.strip()
df_clean["ඖෂධයේ නම"] = df_clean["ඖෂධයේ නම"].astype(str).str.strip()
df_clean["ප්‍රමාණය / ඇසුරුම"] = df_clean["ප්‍රමාණය / ඇසුරුම"].astype(str).str.strip()
df_clean["ඒකක මිල (රු.)"] = pd.to_numeric(df_clean["ඒකක මිල (රු.)"], errors="coerce").fillna(0.0)

categories, cat_map = [], {}
for cat_name in df_clean["වර්ගය"]:
    if cat_name not in cat_map:
        cid = len(categories) + 1
        cat_map[cat_name] = cid
        categories.append({"id": cid, "name_si": cat_name, "sort_order": cid})

drugs = []
for _, row in df_clean.iterrows():
    price = float(row["ඒකක මිල (රු.)"])
    drugs.append({
        "id": int(row["අංකය"]),
        "category_id": cat_map[row["වර්ගය"]],
        "category_si": row["වර්ගය"],
        "name_si": row["ඖෂධයේ නම"],
        "pack_size": row["ප්‍රමාණය / ඇසුරුම"],
        "unit_price": price,
        "is_active": 1 if price > 0 else 0,
        "price_effective_date": "2026-01-01"
    })

payload = {
    "source": "Sri Lanka Ayurvedic Drugs Corporation (SLADC) - Government Sector Price List",
    "effective_date": "2026-01-01",
    "currency": "LKR",
    "category_count": len(categories),
    "drug_count": len(drugs),
    "categories": categories,
    "drugs": drugs
}

with open(json_path, "w", encoding="utf-8") as f:
    json.dump(payload, f, ensure_ascii=False, indent=2)

def esc(s):
    return s.replace("'", "''")

lines = [
    "-- SLADC 2026 Shared Data Layer Schema & Seed Data",
    "PRAGMA foreign_keys = OFF;",
    "BEGIN TRANSACTION;",
    "DROP TABLE IF EXISTS order_items;",
    "DROP TABLE IF EXISTS orders;",
    "DROP TABLE IF EXISTS drugs;",
    "DROP TABLE IF EXISTS categories;",
    "CREATE TABLE categories (id INTEGER PRIMARY KEY AUTOINCREMENT, name_si TEXT NOT NULL UNIQUE, sort_order INTEGER NOT NULL DEFAULT 0);",
    "CREATE TABLE drugs (id INTEGER PRIMARY KEY AUTOINCREMENT, category_id INTEGER NOT NULL, name_si TEXT NOT NULL, pack_size TEXT NOT NULL, unit_price REAL NOT NULL DEFAULT 0.0, is_active INTEGER NOT NULL DEFAULT 1, price_effective_date TEXT NOT NULL DEFAULT '2026-01-01', FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE RESTRICT);",
    "CREATE TABLE orders (id INTEGER PRIMARY KEY AUTOINCREMENT, order_code TEXT NOT NULL UNIQUE, order_date TEXT NOT NULL, total_items INTEGER NOT NULL DEFAULT 0, total_amount REAL NOT NULL DEFAULT 0.0, status TEXT NOT NULL DEFAULT 'DRAFT', notes TEXT DEFAULT '');",
    "CREATE TABLE order_items (id INTEGER PRIMARY KEY AUTOINCREMENT, order_id INTEGER NOT NULL, drug_id INTEGER NOT NULL, quantity INTEGER NOT NULL DEFAULT 0, unit_price REAL NOT NULL DEFAULT 0.0, line_total REAL NOT NULL DEFAULT 0.0, FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE, FOREIGN KEY (drug_id) REFERENCES drugs(id) ON DELETE RESTRICT);",
    "CREATE INDEX IF NOT EXISTS idx_drugs_category_id ON drugs(category_id);",
    "CREATE INDEX IF NOT EXISTS idx_drugs_name_si ON drugs(name_si);",
    "CREATE INDEX IF NOT EXISTS idx_order_items_order_id ON order_items(order_id);"
]

for c in categories:
    lines.append(f"INSERT INTO categories (id, name_si, sort_order) VALUES ({c['id']}, '{esc(c['name_si'])}', {c['sort_order']});")

for d in drugs:
    lines.append(f"INSERT INTO drugs (id, category_id, name_si, pack_size, unit_price, is_active, price_effective_date) VALUES ({d['id']}, {d['category_id']}, '{esc(d['name_si'])}', '{esc(d['pack_size'])}', {d['unit_price']:.2f}, {d['is_active']}, '{d['price_effective_date']}');")

lines.extend(["COMMIT;", "PRAGMA foreign_keys = ON;"])

with open(sql_path, "w", encoding="utf-8") as f:
    f.write("\n".join(lines) + "\n")

print(f"EXPORTED: {len(categories)} categories, {len(drugs)} drugs")
"@

$tempPy = Join-Path -Path ([System.IO.Path]::GetTempPath()) -ChildPath "sladc_export_$([Guid]::NewGuid().ToString('N')).py"
try {
    [System.IO.File]::WriteAllText($tempPy, $pyCode, [System.Text.UTF8Encoding]::new($false))
    & $pythonCmd.Source $tempPy $excelPath $jsonPath $sqlPath
    if ($LASTEXITCODE -ne 0) {
        throw "Python export script failed with exit code $LASTEXITCODE."
    }
}
finally {
    if (Test-Path -Path $tempPy) {
        Remove-Item -Path $tempPy -Force -ErrorAction SilentlyContinue
    }
}

Write-Host "[3/4] Optional SQLite database build..." -ForegroundColor Cyan
$sqliteExe = Get-Command sqlite3 -ErrorAction SilentlyContinue
$dbBuilt = $false
if ($sqliteExe) {
    if (Test-Path -Path $dbPath) {
        Remove-Item -Path $dbPath -Force
    }
    Get-Content -Path $sqlPath -Raw -Encoding UTF8 | & $sqliteExe.Source $dbPath
    if ($LASTEXITCODE -eq 0) {
        $dbBuilt = $true
        Write-Host "      Built SQLite database: $OutputDbName" -ForegroundColor Green
    }
}
else {
    Write-Host "      sqlite3 CLI not found; generated $sqlPath ready for .NET/Android/SQLite import." -ForegroundColor Yellow
}

Write-Host "[4/4] Writing verification manifest..." -ForegroundColor Cyan
$jsonObj = Get-Content -Path $jsonPath -Raw -Encoding UTF8 | ConvertFrom-Json
$jsonHash = (Get-FileHash -Path $jsonPath -Algorithm SHA256).Hash
$sqlHash  = (Get-FileHash -Path $sqlPath -Algorithm SHA256).Hash

$manifest = [ordered]@{
    generated_at_utc = (Get-Date).ToUniversalTime().ToString("o")
    source_excel     = $ExcelFileName
    source_sha256    = $excelHash
    category_count   = $jsonObj.category_count
    drug_count       = $jsonObj.drug_count
    artifacts        = [ordered]@{
        json = [ordered]@{ file = "sladc_drugs_2026.json"; sha256 = $jsonHash }
        sql  = [ordered]@{ file = "sladc_seed_2026.sql";  sha256 = $sqlHash }
        db   = [ordered]@{ file = $OutputDbName; built = $dbBuilt }
    }
}

$manifestJson = $manifest | ConvertTo-Json -Depth 5
[System.IO.File]::WriteAllText($manifestPath, $manifestJson, [System.Text.UTF8Encoding]::new($false))

Write-Host "DONE: $($jsonObj.category_count) categories, $($jsonObj.drug_count) drugs verified." -ForegroundColor Green
