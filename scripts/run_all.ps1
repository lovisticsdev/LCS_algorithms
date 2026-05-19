param(
    [string]$InputPath = "input",
    [string]$OutputPath = "output",
    [int]$BruteForceLimit = 35
)

$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent $PSScriptRoot
$Bin = Join-Path $Root "bin"

New-Item -ItemType Directory -Force -Path $Bin | Out-Null
New-Item -ItemType Directory -Force -Path (Join-Path $Root $OutputPath) | Out-Null

Push-Location $Root
try {
    javac -d $Bin src\*.java
    java -cp $Bin LCS --input $InputPath --output $OutputPath --brute-force-limit $BruteForceLimit
}
finally {
    Pop-Location
}
