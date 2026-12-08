@echo off
chcp 65001 >nul
setlocal
cd /d "%~dp0"

echo =============================================
echo   PLAZAVEA - Sistema de gestion de pedidos
echo =============================================

if "%DB_USER%"=="" set "DB_USER=root"
if "%DB_PASSWORD%"=="" set /p "DB_PASSWORD=Contrasena de MySQL para %DB_USER%: "
if "%DB_PASSWORD%"=="" (
    echo ERROR: Debes indicar la contrasena de MySQL.
    pause
    exit /b 1
)

REM Detectar Maven desde PATH, MAVEN_HOME o ubicaciones habituales.
set "MVN="
for /f "delims=" %%M in ('where mvn.cmd 2^>nul') do if not defined MVN set "MVN=%%M"
if not defined MVN if defined MAVEN_HOME if exist "%MAVEN_HOME%\bin\mvn.cmd" set "MVN=%MAVEN_HOME%\bin\mvn.cmd"
if not defined MVN if exist "%USERPROFILE%\Downloads\apache-maven-3.10.2-bin\apache-maven-3.10.2\bin\mvn.cmd" set "MVN=%USERPROFILE%\Downloads\apache-maven-3.10.2-bin\apache-maven-3.10.2\bin\mvn.cmd"

if not defined MVN (
    echo ERROR: No se encontro Maven.
    echo Agrega la carpeta bin de Maven al PATH o configura MAVEN_HOME.
    pause
    exit /b 1
)

echo.
echo Compilando e iniciando PlazaVea con Maven...
echo.
call "%MVN%" -f "%~dp0pom.xml" clean compile exec:java
if errorlevel 1 (
    echo.
    echo ERROR: Maven no pudo compilar o iniciar el proyecto.
    pause
    exit /b 1
)
pause
