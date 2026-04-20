@ECHO OFF
SETLOCAL

SET DIRNAME=%~dp0
IF "%DIRNAME%"=="" SET DIRNAME=.
SET APP_HOME=%DIRNAME%
SET WRAPPER_JAR=%APP_HOME%gradle\wrapper\gradle-wrapper.jar
SET WRAPPER_URL=https://raw.githubusercontent.com/gradle/gradle/v8.9.0/gradle/wrapper/gradle-wrapper.jar

IF NOT EXIST "%WRAPPER_JAR%" (
    ECHO gradle-wrapper.jar is missing. Attempting to download it...
    IF NOT EXIST "%APP_HOME%gradle\wrapper" MD "%APP_HOME%gradle\wrapper"
    powershell -NoProfile -ExecutionPolicy Bypass -Command ^
        "[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; " ^
        "$ProgressPreference='SilentlyContinue'; " ^
        "Invoke-WebRequest -Uri '%WRAPPER_URL%' -OutFile '%WRAPPER_JAR%'"
)

IF NOT EXIST "%WRAPPER_JAR%" (
    ECHO ERROR: gradle-wrapper.jar could not be downloaded automatically.
    ECHO Please run "gradle wrapper" once on a machine with Gradle installed,
    ECHO or download the wrapper jar and place it in gradle\wrapper\.
    EXIT /B 1
)

IF DEFINED JAVA_HOME (
    SET JAVA_EXE=%JAVA_HOME%\bin\java.exe
) ELSE (
    SET JAVA_EXE=java.exe
)

"%JAVA_EXE%" -Dorg.gradle.appname=gradlew -classpath "%WRAPPER_JAR%" org.gradle.wrapper.GradleWrapperMain %*
ENDLOCAL
