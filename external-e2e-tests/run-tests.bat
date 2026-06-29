@echo off
setlocal

echo =============================================
echo  SmartCollect External E2E Tests
echo =============================================
echo.

cd /d "%~dp0"

if not defined BASE_URL set BASE_URL=http://localhost:8084

echo Target: %BASE_URL%
echo.

call gradlew.bat test -Dbase.url=%BASE_URL%

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [FAILED] Tests failed with exit code %ERRORLEVEL%
    echo See: build\reports\tests\test\index.html
    exit /b %ERRORLEVEL%
)

echo.
echo [PASSED] All tests passed.
echo See: build\reports\tests\test\index.html
endlocal
