#Requires -Version 5.0
<#
  Menjalankan proyek seperti ant run (compile + classpath dev).
  Di terminal Cursor, dari akar proyek:
    powershell -NoProfile -ExecutionPolicy Bypass -File scripts\Run-Dev.ps1
  Atau jika Apache Ant ada di PATH:
    ant run
#>
$ErrorActionPreference = 'Stop'
$Root = Resolve-Path (Join-Path $PSScriptRoot '..')
Push-Location $Root
try {
    $ant = Get-Command ant -ErrorAction SilentlyContinue
    if ($ant) {
        & ant run @args
    } else {
        Write-Error "Ant tidak ada di PATH. Pasang Ant, atau jalankan aplikasi dari NetBeans (Run), atau setelah build pakai: scripts\Run-FromDist.ps1"
    }
} finally {
    Pop-Location
}
