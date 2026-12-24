param(
  [string]$Sdk="$env:USERPROFILE\AppData\Local\Android\Sdk",
  [string]$Jdk="C:\Program Files\Android\Android Studio\jbr",
  [string]$Web="$PSScriptRoot\..\extension",
  [string]$Destination="$PSScriptRoot\..\dist\Still.apk"
)
$ErrorActionPreference='Stop'
$bt=Join-Path $Sdk "build-tools\34.0.0"
$platform=Join-Path $Sdk "platforms\android-34\android.jar"
$java=Join-Path $Jdk "bin\java.exe"
$dir=Join-Path $PSScriptRoot "build"
$source=Join-Path $PSScriptRoot "..\android"
function Invoke-BuildTool([string]$tool, [string[]]$parameters){
  & $tool @parameters
  if($LASTEXITCODE -ne 0){throw "Failed $tool ($LASTEXITCODE)"}
}
New-Item -ItemType Directory -Path (Split-Path -Parent $Destination) -Force | Out-Null
foreach($name in @('classes','dex','assets')){
  New-Item -ItemType Directory -Path "$dir\$name" -Force | Out-Null
}
foreach($asset in @('index.html','style.css','128.png','coast.svg','core.js','page.js','panel.js')){
  Copy-Item -LiteralPath "$Web\$asset" -Destination "$dir\assets\$asset" -Force
}
Invoke-BuildTool "$bt\aapt2.exe" @("compile","--dir","$source\res","-o","$dir\res.zip")
Invoke-BuildTool "$bt\aapt2.exe" @("link","-o","$dir\base.apk","--manifest","$source\AndroidManifest.xml","-I",$platform,"-A","$dir\assets","$dir\res.zip")
Invoke-BuildTool "$Jdk\bin\javac.exe" @("-encoding","UTF-8","-source","8","-target","8","-bootclasspath","$bt\core-lambda-stubs.jar;$platform","-d","$dir\classes","$source\MainActivity.java")
Invoke-BuildTool "$Jdk\bin\jar.exe" @("cf","$dir\app.jar","-C","$dir\classes",".")
Invoke-BuildTool $java @("-cp","$bt\lib\d8.jar","com.android.tools.r8.D8","--min-api","26","--lib",$platform,"--output","$dir\dex","$dir\app.jar")
Invoke-BuildTool "$Jdk\bin\jar.exe" @("uf","$dir\base.apk","-C","$dir\dex","classes.dex")
Invoke-BuildTool "$bt\zipalign.exe" @("-f","4","$dir\base.apk","$dir\aligned.apk")
$key=Join-Path $PSScriptRoot "still.p12"
$passFile=Join-Path $PSScriptRoot "still-key.txt"
if(!(Test-Path $key)){
  $password=[Guid]::NewGuid().ToString("N")
  [System.IO.File]::WriteAllText($passFile,$password)
  Invoke-BuildTool "$Jdk\bin\keytool.exe" @("-genkeypair","-alias","still","-keyalg","RSA","-keysize","3072","-validity","10000","-keystore",$key,"-storepass:file",$passFile,"-dname","CN=Still Local Build")
}
Invoke-BuildTool $java @("-jar","$bt\lib\apksigner.jar","sign","--ks",$key,"--ks-pass","file:$passFile","--v4-signing-enabled","false","--out",$Destination,"$dir\aligned.apk")
Invoke-BuildTool $java @("-jar","$bt\lib\apksigner.jar","verify","--verbose",$Destination)
Invoke-BuildTool "$bt\aapt.exe" @("dump","badging",$Destination)
