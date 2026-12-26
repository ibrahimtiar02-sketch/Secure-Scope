#!/bin/sh
# Gradle start up script for POSIX
# NOTE: Run `gradle wrapper --gradle-version 8.9` locally to generate gradle-wrapper.jar
# (cannot be downloaded inside an offline sandbox environment).
APP_HOME=$( cd "${0%/*}" && pwd -P )
CLASSPATH=$APP_HOME/gradle/wrapper/gradle-wrapper.jar
if [ ! -f "$CLASSPATH" ]; then
    echo "ERROR: gradle/wrapper/gradle-wrapper.jar is missing." >&2
    echo "Run 'gradle wrapper --gradle-version 8.9' once in an environment with internet access." >&2
    exit 1
fi
exec "${JAVA_HOME:-java}" ${JAVA_HOME:+/bin/java} -classpath "$CLASSPATH" org.gradle.wrapper.GradleWrapperMain "$@"
