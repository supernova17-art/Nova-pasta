param(
  [Parameter(Mandatory=$true)]
  [ValidateSet("build","run","clean")]
  [string]$Task
)

$ErrorActionPreference = "Stop"

$src = Join-Path $PSScriptRoot "src"
$out = Join-Path $PSScriptRoot "out"

function Compile {
  if (!(Test-Path $out)) { New-Item -ItemType Directory -Path $out | Out-Null }
  $files = Get-ChildItem -Path $src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
  if ($files.Count -eq 0) { throw "Nenhum .java encontrado em $src" }
  & javac -encoding UTF-8 -d $out $files
}

function JavaExe {
  $javaw = (Get-Command javaw -ErrorAction SilentlyContinue)
  if ($javaw) { return $javaw.Source }
  return (Get-Command java).Source
}

switch ($Task) {
  "build" {
    Compile
    Write-Host "Build OK"
  }
  "run" {
    Compile
    $j = JavaExe
    & $j -cp $out com.novapasta.school.App
  }
  "clean" {
    if (Test-Path $out) { Remove-Item -Recurse -Force $out }
    Write-Host "Clean OK"
  }
}

