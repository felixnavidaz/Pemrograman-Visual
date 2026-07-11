#Requires -Version 5.0
<#
  Menjalankan aplikasi dari folder dist/ (sama seperti target Ant run-dist).
  Bisa dijalankan dari terminal Cursor di folder proyek:
    powershell -NoProfile -ExecutionPolicy Bypass -File scripts\Run-FromDist.ps1
#>
$ErrorActionPreference = 'Stop'
$Root = Resolve-Path (Join-Path $PSScriptRoot '..')
$Jar = Join-Path $Root 'dist\Hospital_Management.jar'
if (-not (Test-Path -LiteralPath $Jar)) {
    Write-Error "Tidak ada: $Jar — lakukan NetBeans Clean and Build dulu."
}
$Lib = Join-Path $Root 'dist\lib'
$cp = New-Object System.Collections.Generic.List[string]
$cp.Add($Jar)
if (Test-Path -LiteralPath $Lib) {
    Get-ChildItem -LiteralPath $Lib -Recurse -Filter *.jar -File | ForEach-Object { $cp.Add($_.FullName) }
}
$classPath = ($cp -join ';')
$java = Get-Command java -ErrorAction SilentlyContinue
if (-not $java) {
    Write-Error "Perintah java tidak ada di PATH. Instal JDK/JRE 8+ atau tambahkan ke PATH."
}
Push-Location $Root
try {
    & java -cp $classPath desain.MainApp @args
} finally {
    Pop-Location
}
