@echo off
echo ========================================================
echo   SnapLink URL Shortener Launcher (PostgreSQL mode)
echo ========================================================
echo.
echo Attempting to start PostgreSQL via Docker Compose...
docker compose up -d
if %errorlevel% neq 0 (
    echo.
    echo [ERROR] Failed to start Docker. Please verify Docker Desktop is running.
    echo fallback: Run 'run-app.bat' to launch the app using H2 database instead.
    echo.
    pause
    exit /b %errorlevel%
)
echo.
echo Database: PostgreSQL (Docker)
echo.
.\maven-bin\apache-maven-3.9.6\bin\mvn.cmd spring-boot:run
