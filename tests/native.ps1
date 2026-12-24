param([string]$Jdk="C:\Program Files\Android\Android Studio\jbr")
$ErrorActionPreference="Stop"
$classes=Join-Path $PSScriptRoot "..\artifacts\java"
New-Item -ItemType Directory -Path $classes -Force | Out-Null
& "$Jdk\bin\javac.exe" -encoding UTF-8 -d $classes "$PSScriptRoot\..\android\StillLimits.java" "$PSScriptRoot\..\android\ReelScreen.java" "$PSScriptRoot\NativeTest.java"
if($LASTEXITCODE -ne 0){throw "Test compilation failed"}
& "$Jdk\bin\java.exe" -cp $classes local.still.focus.NativeTest
if($LASTEXITCODE -ne 0){throw "Native tests failed"}
