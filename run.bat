@echo off
title SmartCollect Launcher
echo ===================================================
echo SmartCollect - Starting Database and Backend Server
echo ===================================================
echo.

echo [1/3] Starting MongoDB container via Docker Compose...
docker compose up -d
if %ERRORLEVEL% neq 0 (
    echo.
    echo ERROR: Docker Compose failed to start. Is Docker Desktop running?
    echo.
    pause
    exit /b %ERRORLEVEL%
)
echo Database is up and running.
echo.

echo [2/3] Scheduling browser auto-open in the background...
start /b cmd /c "ping 127.0.0.1 -n 8 >nul && start http://localhost:8084/index.html"

echo [3/3] Booting Spring Boot backend...
echo Server will be available at http://localhost:8084/index.html
echo.
echo Press Ctrl+C in this terminal to stop the server.
echo.
call .\gradlew.bat bootRun

pause
