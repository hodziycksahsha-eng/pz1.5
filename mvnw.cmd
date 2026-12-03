@echo off
setlocal
cd /d "%~dp0"
where mvn >nul 2>&1
if errorlevel 1 goto download
call mvn %*
exit /b %errorlevel%
:download
set "MVN_HOME=%CD%\.mvn\local\apache-maven-3.9.9"
if not exist "%MVN_HOME%\bin\mvn.cmd" (
    powershell -NoProfile -Command "$ErrorActionPreference='Stop'; $dir=Join-Path (Get-Location) '.mvn/local'; New-Item -ItemType Directory -Force $dir | Out-Null; $zip=Join-Path $dir 'maven.zip'; $url=(Get-Content '.mvn/wrapper/maven-wrapper.properties' | Where-Object {$_ -like 'distributionUrl=*'}).Substring(16); Invoke-WebRequest -UseBasicParsing -Uri $url -OutFile $zip; Expand-Archive -Force $zip $dir; Remove-Item $zip"
    if errorlevel 1 exit /b 1
)
call "%MVN_HOME%\bin\mvn.cmd" %*
exit /b %errorlevel%
