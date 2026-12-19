#!/bin/sh
# Compile the application and the tests. Needs JDK 17 or newer and the JUnit 5 console launcher jar.
JUNIT=${JUNIT:-/usr/share/java/junit-platform-console-standalone.jar}
rm -rf out && mkdir out
javac -d out $(find src/main -name "*.java") || exit 1
javac -cp out:$JUNIT -d out $(find src/test -name "*.java") || exit 1
echo "Build OK"
