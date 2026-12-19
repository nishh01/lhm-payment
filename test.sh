#!/bin/sh
# Run all unit tests with the JUnit 5 console launcher.
JUNIT=${JUNIT:-/usr/share/java/junit-platform-console-standalone.jar}
java -jar $JUNIT execute --class-path out --scan-class-path --disable-ansi-colors --details=summary
