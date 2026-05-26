@echo off
echo ========================================================
echo   SnapLink URL Shortener Launcher (H2 Dev Profile)
echo ========================================================
echo.
echo Database: In-memory H2 (Zero-configuration mode)
echo Console URL: http://localhost:8080/h2-console
echo.
.\maven-bin\apache-maven-3.9.6\bin\mvn.cmd spring-boot:run -Dspring-boot.run.profiles=h2
