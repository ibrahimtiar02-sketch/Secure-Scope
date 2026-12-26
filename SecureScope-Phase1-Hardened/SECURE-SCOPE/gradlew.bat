@rem Gradle startup script for Windows
@rem NOTE: Run `gradle wrapper --gradle-version 8.9` locally to generate gradle-wrapper.jar
@echo off
set APP_HOME=%~dp0
set CLASSPATH=%APP_HOME%gradle\wrapper\gradle-wrapper.jar
if not exist "%CLASSPATH%" (
    echo ERROR: gradle\wrapper\gradle-wrapper.jar is missing. 1>&2
    echo Run 'gradle wrapper --gradle-version 8.9' once in an environment with internet access. 1>&2
    exit /b 1
)
java -classpath "%CLASSPATH%" org.gradle.wrapper.GradleWrapperMain %*
