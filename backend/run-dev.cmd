@echo off
cd /d "%~dp0"
if "%JAVA_HOME%"=="" (
  if exist "C:\Program Files\Java\jdk-23" set "JAVA_HOME=C:\Program Files\Java\jdk-23"
  if exist "C:\Program Files\Java\jdk-21" set "JAVA_HOME=C:\Program Files\Java\jdk-21"
)
echo Starting StayNest API on http://localhost:8080 (H2 database, profile: dev)
echo Demo login: user@staynest.com / password123  |  admin@staynest.com / password123
call mvnw.cmd spring-boot:run
