# LHM Process Treatment Payment (Java)

Implementation of the Process Treatment Payment use case of the LH Medical Company case study.

Requirements: JDK 17 or newer (built with JDK 21) and the JUnit 5 console launcher jar
(junit-platform-console-standalone). No other libraries are used.

    ./build.sh   compile main and test code into out/
    ./run.sh     run the console demonstration (four seeded scenarios)
    ./test.sh    run the 77 unit tests

Set JUNIT=/path/to/junit-platform-console-standalone.jar if the jar is somewhere else.
In an IDE (IntelliJ IDEA, Eclipse, VS Code) mark src/main/java and src/test/java as source roots
and add JUnit Jupiter 5 as a dependency, then run lhm.demo.Main or the tests.

Packages: lhm.ocl (OCL rules and checks), lhm.model (entities), lhm.payment (Bridge pattern and invoice),
lhm.system (PaymentSystem), lhm.validation (OclChecker), lhm.demo (SeedData and Main).
