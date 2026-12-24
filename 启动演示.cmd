@echo off
cd /d "%~dp0"
docker compose up -d --build
if errorlevel 1 goto failed
powershell -NoProfile -Command "for($i=0;$i -lt 90;$i++){try{Invoke-WebRequest -UseBasicParsing http://127.0.0.1:8088/api/me -TimeoutSec 3|Out-Null;exit 0}catch{if([int]$_.Exception.Response.StatusCode -eq 401){exit 0}};Start-Sleep 2};exit 1"
if errorlevel 1 goto failed
start "" http://127.0.0.1:8088
exit /b 0
:failed
echo Please check Docker Desktop and port 8088.
docker compose ps
pause
