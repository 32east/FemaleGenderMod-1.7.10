#!/bin/sh
# Build helper: GTNH's gradle plugin requires a Java 25 JVM.
export JAVA_HOME="${FGM_JDK25:-/c/jdk/jdk-25.0.4.1+1}"
# Set the local JDK path when building in Git Bash.
if [ -z "${FGM_ZULU21_HOME:-}" ] && [ -d /c/jdk/zulu21.52.203-ca-jdk21.0.12.1-win_x64 ]; then
    export FGM_ZULU21_HOME="C:/jdk/zulu21.52.203-ca-jdk21.0.12.1-win_x64"
fi
exec ./gradlew "$@"
