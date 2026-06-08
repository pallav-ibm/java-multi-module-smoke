# Java Multi-Module Smoke Fixture

A comprehensive multi-module Maven project designed to test the full modernization pipeline. This fixture exercises all phases of the java-parser modernization engine with realistic legacy Java 8 patterns commonly found in enterprise applications.

## Project Structure

```
java-multi-module-smoke/
├── pom.xml                     # Parent POM (Java 8, javax dependencies)
├── module-core/                # Core business logic module
│   ├── pom.xml                 # javax.persistence, commons-lang, JUnit 4
│   └── src/main/java/com/example/smoke/
│       ├── entity/
│       │   └── LegacyEntity.java    # JPA entity with legacy patterns
│       └── service/
│           └── LegacyService.java   # Service with Date/Calendar, try-finally
└── module-web/                 # Web layer module
    ├── pom.xml                 # javax.servlet, depends on module-core
    └── src/main/java/com/example/smoke/
        ├── servlet/
        │   └── LegacyServlet.java   # Servlet with javax.servlet
        └── util/
            └── TaskRunner.java      # Runnable/Callable implementations
```

## Modernization Scenarios Covered

### Phase 1: Diamond Operator and Type Inference
- **Diamond operator**: `new ArrayList<String>()` → `new ArrayList<>()`
- **Explicit generics on fields**: Throughout all classes
- **StringBuffer → StringBuilder**: Multiple instances across all files
- **Local var inference**: In method bodies (NOT on fields - testing the var bug guard)

### Phase 2: Legacy Collections Modernization
- **Hashtable → ConcurrentHashMap**: `LegacyEntity.metadata`, `LegacyServlet.requestCounts`
- **Vector → ArrayList**: `LegacyService.entityCache`
- **Stack → ArrayDeque**: `LegacyService.operationHistory`
- **LinkedList patterns**: `TaskRunner.taskNames`

### Phase 3: Date/Time API Modernization
- **java.util.Date → java.time.Instant**: `LegacyService.fromEpochMillis()`
- **Calendar → LocalDateTime**: `LegacyService.getDatePlusDays()`
- **SimpleDateFormat → DateTimeFormatter**: Throughout `LegacyService`
- **Date.getTime() → Instant.toEpochMilli()**: `LegacyService.getEpochMillis()`

### Phase 4: Try-With-Resources
- **Simple try-finally**: `LegacyService.readFirstLine()`
- **Nested try-finally**: `LegacyService.copyFile()`
- **Multi-resource patterns**: File copy operations

### Phase 5: @Override Annotations
- **Interface implementations**: `TaskRunner` (Runnable, Callable, Closeable)
- **Comparable implementations**: `TaskRunner.TaskPriority`
- **Object method overrides**: `equals()`, `hashCode()`, `toString()` across all classes
- **HttpServlet overrides**: `LegacyServlet.doGet()`, `doPost()`, `init()`, `destroy()`

### Additional Modernization Targets

#### POM Upgrades
- **Java version**: `1.8` → `11`/`17`/`21`
- **javax.persistence → jakarta.persistence**
- **javax.servlet → jakarta.servlet**
- **commons-lang → commons-lang3**
- **JUnit 4 → JUnit 5**

#### Package Migrations
- **javax.persistence.\*** → **jakarta.persistence.\*** (LegacyEntity)
- **javax.servlet.\*** → **jakarta.servlet.\*** (LegacyServlet)

## File Summary

| File | Lines | Key Patterns |
|------|-------|--------------|
| LegacyEntity.java | ~150 | javax.persistence, Hashtable, StringBuffer, diamond operator |
| LegacyService.java | ~180 | Date/Calendar, SimpleDateFormat, try-finally, Vector, Stack |
| LegacyServlet.java | ~160 | javax.servlet, Hashtable, StringBuffer, missing @Override |
| TaskRunner.java | ~130 | Runnable/Callable/Closeable, Comparable, missing @Override |
| **Total** | ~620 | All 5 phases + javax→jakarta + POM upgrades |

## Running the Modernizer

```bash
# From project root
poetry run code-modernizer tests/fixtures/java-multi-module-smoke \
  --language java \
  --mode version-upgrade \
  --from-version 8 \
  --to-version 21 \
  --validate

# Or using docker-compose (from project root)
make smoke-multi-module-java
```

## Expected Outcomes

After successful modernization:
1. All `javax.*` imports converted to `jakarta.*`
2. All explicit generic types use diamond operator
3. All `StringBuffer` converted to `StringBuilder`
4. All legacy collections replaced with modern equivalents
5. All Date/Calendar usage converted to java.time API
6. All try-finally blocks converted to try-with-resources
7. All missing `@Override` annotations added
8. POMs upgraded to Java 11+ with Jakarta EE dependencies

## Verification

```bash
# Build should succeed before modernization (Java 8)
cd tests/fixtures/java-multi-module-smoke
mvn clean compile

# After modernization, update maven.compiler properties to 11+ and rebuild
# Project should still compile with modernized code
```

## Design Notes

- **Intentionally small**: 4 Java files (~620 LOC total) to run in < 10 minutes
- **Realistic patterns**: Based on GSA-ADT-MT analysis findings
- **Comprehensive coverage**: Exercises all 5 java-parser phases
- **Module dependencies**: `module-web` depends on `module-core` for inter-module testing
- **WAR packaging**: Tests servlet container deployment patterns

## Related Fixtures

- `tests/fixtures/java-legacy-smoke/` - Single-module legacy project
- `tests/fixtures/java_parser/golden/` - Golden test pairs for java-parser phases
