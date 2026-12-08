# Environment Setup

You need JDK 17 or 21, Maven 3.9+, and Git. If you use IntelliJ, its built-in Maven is enough.

## Install

Windows (PowerShell):

```powershell
winget install --id EclipseAdoptium.Temurin.21.JDK -e
```

Maven isn't on winget. Download the binary zip from https://maven.apache.org/download.cgi, extract it (e.g. `C:\Users\<you>\tools`), and add its `bin` folder to your PATH.

macOS:

```bash
brew install --cask temurin@21
brew install maven
```

Open a new terminal and check:

```bash
java -version
mvn -v
```

`mvn -v` should report Java 17 or 21.

## Build and run

```bash
git clone <repository-url>
cd CSCI-4801-Fall26-ICU-team5
mvn compile
```

Generate the sample data, then start the app:

```bash
mvn compile exec:java "-Dexec.mainClass=edu.icu.SetupSampleData"
mvn compile exec:java "-Dexec.mainClass=edu.icu.Main"
```

Keep the quotes around `-Dexec.mainClass=...`; PowerShell breaks the argument without them.

To reset the app, delete `icu.db` and `icu_data/` from the project root. See `TESTING_GUIDE.md` for what to test.

## Run the tests

```bash
mvn test
```

Results are written to `target/surefire-reports/`. Tests that find a bug are meant to fail, so a `BUILD FAILURE` is normal. To run everything and keep going past failures:

```bash
mvn test "-Dmaven.test.failure.ignore=true"
```

JUnit and Surefire are listed in `pom.xml`. Maven downloads them on the first run, so there is nothing else to install.

## Common problems

- `java` or `mvn` not found: reopen the terminal, then check your PATH.
- Wrong Java version in `mvn -v`: point `JAVA_HOME` at your JDK folder (not its `bin`).
- `Unknown lifecycle phase ".mainClass=..."`: add the quotes around the `-D` argument.
- IntelliJ errors: set the Project SDK and the Maven runner JRE to 17 or 21, then right-click `pom.xml` and choose Maven > Reload project.
