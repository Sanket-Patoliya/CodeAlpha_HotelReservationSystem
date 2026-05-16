@REM StayNest Maven Wrapper (paths with spaces supported)
@echo off
if "%JAVA_HOME%"=="" (
  if exist "C:\Program Files\Java\jdk-23" set "JAVA_HOME=C:\Program Files\Java\jdk-23"
  if exist "C:\Program Files\Java\jdk-21" set "JAVA_HOME=C:\Program Files\Java\jdk-21"
)
if "%JAVA_HOME%"=="" (
  echo ERROR: Set JAVA_HOME to JDK 21 or 23
  exit /b 1
)
pushd "%~dp0"
"%JAVA_HOME%\bin\java.exe" -classpath ".mvn\wrapper\maven-wrapper.jar" "-Dmaven.multiModuleProjectDirectory=%CD%" org.apache.maven.wrapper.MavenWrapperMain %*
set ERR=%ERRORLEVEL%
popd
exit /b %ERR%
