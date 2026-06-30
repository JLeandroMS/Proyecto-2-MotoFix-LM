@echo off
setlocal

where mvn >nul 2>nul
if %ERRORLEVEL% EQU 0 (
    call mvn %*
    exit /b %ERRORLEVEL%
)

set "MAVEN_VERSION=3.9.9"
set "MAVEN_HOME_LOCAL=%USERPROFILE%\.m2\wrapper\dists\apache-maven-%MAVEN_VERSION%"
set "MAVEN_CMD=%MAVEN_HOME_LOCAL%\apache-maven-%MAVEN_VERSION%\bin\mvn.cmd"
set "MAVEN_ZIP=%MAVEN_HOME_LOCAL%\apache-maven-%MAVEN_VERSION%-bin.zip"
set "MAVEN_URL=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/%MAVEN_VERSION%/apache-maven-%MAVEN_VERSION%-bin.zip"

if not exist "%MAVEN_CMD%" (
    echo Maven no esta instalado. Descargando Maven %MAVEN_VERSION% una sola vez...
    if not exist "%MAVEN_HOME_LOCAL%" mkdir "%MAVEN_HOME_LOCAL%"
    powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; Invoke-WebRequest -Uri '%MAVEN_URL%' -OutFile '%MAVEN_ZIP%'; Expand-Archive -Path '%MAVEN_ZIP%' -DestinationPath '%MAVEN_HOME_LOCAL%' -Force"
    if errorlevel 1 (
        echo No se pudo descargar Maven. Revise la conexion a Internet o instale Maven con Scoop: scoop install maven
        exit /b 1
    )
)

call "%MAVEN_CMD%" %*
exit /b %ERRORLEVEL%
