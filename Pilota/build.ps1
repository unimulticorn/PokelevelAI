Set-Location $PSScriptRoot
New-Item -ItemType Directory -Force classes,dex,outputs | Out-Null
$ErrorActionPreference="Stop"
$env:JAVA_HOME=(Resolve-Path "jdk-17*").Path
$env:Path="$env:JAVA_HOME\bin;$env:Path"
$bt="android-15"
$jar="android-35\android.jar"
function Check-Build { if ($LASTEXITCODE -ne 0){throw "Build error"} }
javac -encoding UTF-8 -source 8 -target 8 -classpath $jar -d classes @(Get-ChildItem src\*.java -Name | ForEach-Object {"src\$_"})
Check-Build
javac -cp classes -d . Test.java
Check-Build
java -ea -cp "classes;." it.pokelevel.pilota.Test
Check-Build
& "$bt\aapt.exe" package -f -M src\AndroidManifest.xml -S src\res -I $jar -F base.apk
Check-Build
jar cf code.jar -C classes .
java -cp "$bt\lib\d8.jar" com.android.tools.r8.D8 --min-api 30 --lib $jar --output dex code.jar
Check-Build
jar uf base.apk -C dex classes.dex
Check-Build
& "$bt\zipalign.exe" -f 4 base.apk aligned.apk
Check-Build
if(!(Test-Path pilot.p12)){
$pw=[Guid]::NewGuid().ToString("N")
Set-Content pass.txt $pw -Encoding ascii
keytool -genkeypair -keystore pilot.p12 -alias pilot -keyalg RSA -keysize 3072 -validity 10000 -dname "CN=Pilota Local" -storepass:file pass.txt
Check-Build
}
java -jar "$bt\lib\apksigner.jar" sign --ks pilot.p12 --ks-pass file:pass.txt --v4-signing-enabled false --out .\outputs\Pilota.apk aligned.apk
Check-Build
java -jar "$bt\lib\apksigner.jar" verify --verbose .\outputs\Pilota.apk
Check-Build

