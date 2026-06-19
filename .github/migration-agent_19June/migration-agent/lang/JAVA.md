# Language Adapter — Java

## Detection
```
Indicator files:  pom.xml | build.gradle | build.gradle.kts | .mvn/
File extensions:  .java
Test patterns:    src/test/java/**/*Test.java | **/*Tests.java | **/*Spec.java
```

## Version Extraction Rules
```
Maven (pom.xml):
  <java.version>8</java.version>
  <maven.compiler.source>1.8</maven.compiler.source>
  <maven.compiler.release>8</maven.compiler.release>

Gradle (build.gradle):
  sourceCompatibility = JavaVersion.VERSION_1_8
  java.sourceCompatibility = JavaVersion.VERSION_11
  jvmTarget = '17'

Gradle Kotlin (build.gradle.kts):
  jvmTarget = "21"
  JavaVersion.VERSION_21
```

## Supported Migration Corridors

| From    | To     | Complexity | Notes                                     |
|---------|--------|------------|-------------------------------------------|
| Java 8  | Java 11 | Low        | Module system awareness; removed APIs     |
| Java 8  | Java 17 | Medium     | Sealed classes, record patterns (opt-in)  |
| Java 8  | Java 21 | Medium     | Virtual threads, pattern matching (opt-in)|
| Java 11 | Java 17 | Low        | Minor removals; text blocks available     |
| Java 11 | Java 21 | Low-Medium | Records, sealed classes, virtual threads  |
| Java 17 | Java 21 | Low        | Minimal breaking changes                  |

---

## Breaking Changes by Corridor

### Java 8 → Java 11+

**Removed APIs (will not compile)**
```
sun.misc.Base64Encoder / sun.misc.Base64Decoder
  → java.util.Base64

javax.xml.bind.* (JAXB)
  → Add dependency: jakarta.xml.bind:jakarta.xml.bind-api
  → Or: org.glassfish.jaxb:jaxb-runtime

javax.annotation.* (JSR-250)
  → Add dependency: jakarta.annotation:jakarta.annotation-api

com.sun.net.httpserver (internal use only)
  → java.net.http.HttpClient (Java 11+)

javax.activation.*
  → jakarta.activation:jakarta.activation-api
```

**Compiler flags removed**
```
-XX:+UseConcMarkSweepGC  → -XX:+UseG1GC or -XX:+UseZGC
-XX:+UseParNewGC         → removed (ParNew fused with CMS)
-XX:MaxPermSize          → removed (PermGen replaced by Metaspace)
-XX:PermSize             → removed
```

**JVM tool flags removed**
```
-Xbootclasspath          → removed
```

### Java 8 → Java 17+ (Spring Boot 3.x)

**javax.* → jakarta.* namespace (Spring Boot 3 / Jakarta EE 9)**
```
javax.persistence.*        → jakarta.persistence.*
javax.servlet.*            → jakarta.servlet.*
javax.validation.*         → jakarta.validation.*
javax.ws.rs.*              → jakarta.ws.rs.*
javax.transaction.*        → jakarta.transaction.*
javax.annotation.*         → jakarta.annotation.*
javax.inject.*             → jakarta.inject.*
javax.xml.bind.*           → jakarta.xml.bind.*
javax.activation.*         → jakarta.activation.*
```

**Spring Boot 2.x → 3.x specific**
```
@SpringBootTest(webEnvironment = ...)  → mostly unchanged
SecurityConfiguration extends WebSecurityConfigurerAdapter
  → BREAKING: WebSecurityConfigurerAdapter removed
  → Replace with @Bean SecurityFilterChain and @Bean WebSecurityCustomizer
  → This is an ARCHITECTURAL change — always MANUAL or ASSISTED

spring.factories (META-INF/spring.factories)
  → Replace with META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports
  → Pattern: extract values, write new file format

spring.data.jpa.repositories.bootstrap-mode=deferred
  → spring.data.jpa.repositories.bootstrap-mode=deferred  (unchanged)
  → But spring.datasource.* properties — verify against Spring Boot 3 property changelog

RestTemplate   → still supported but HttpClient / WebClient preferred
MockMvc        → mostly unchanged; verify import paths
```

**Hibernate 5 → 6 (with Spring Boot 3)**
```
org.hibernate.Session.createQuery(String)
  → org.hibernate.Session.createQuery(String, Class<T>)
  → Always specify entity type — ambiguous queries now require explicit typing

org.hibernate.Criteria  → REMOVED
  → Use JPA CriteriaBuilder instead
  → javax.persistence.criteria.CriteriaBuilder (now jakarta.persistence.criteria.*)

@org.hibernate.annotations.Type(type="...")
  → @org.hibernate.annotations.Type(value=...)
  → And many custom types changed; verify type handlers

hibernate.dialect explicit class names
  → Many dialects renamed; consult Hibernate 6 migration guide
```

**JUnit 4 → JUnit 5**
```
import org.junit.Test              → import org.junit.jupiter.api.Test
import org.junit.Assert.*          → import org.junit.jupiter.api.Assertions.*
import org.junit.Before            → import org.junit.jupiter.api.BeforeEach
import org.junit.After             → import org.junit.jupiter.api.AfterEach
import org.junit.BeforeClass       → import org.junit.jupiter.api.BeforeAll
import org.junit.AfterClass        → import org.junit.jupiter.api.AfterAll
import org.junit.Ignore            → import org.junit.jupiter.api.Disabled
import org.junit.runner.RunWith    → import org.junit.jupiter.api.extension.ExtendWith
@RunWith(SpringRunner.class)       → @ExtendWith(SpringExtension.class)
@RunWith(MockitoJUnitRunner.class) → @ExtendWith(MockitoExtension.class)

@Test(expected = SomeException.class)
  → assertThrows(SomeException.class, () -> { ... })

@Test(timeout = 1000)
  → @Timeout(1) or assertTimeout(Duration.ofSeconds(1), () -> { ... })

Assert.assertEquals(expected, actual)  → Assertions.assertEquals(expected, actual)
Assert.assertThat(...)                  → MatcherAssert.assertThat(...) (Hamcrest)
```

**Common Java 8 → 11 API migrations**
```
new Date()                        → LocalDateTime.now() or Instant.now()
new SimpleDateFormat("yyyy-MM-dd") → DateTimeFormatter.ofPattern("yyyy-MM-dd")
Calendar.getInstance()             → LocalDate.now() or ZonedDateTime.now()
date.getTime()                     → instant.toEpochMilli()

String.valueOf(charArray)          → new String(charArray) (unchanged — informational)

Collections.unmodifiableList(list) → List.copyOf(list) (Java 10+, immutable copy)
Arrays.asList(...)                 → List.of(...) (Java 9+, truly immutable)
new HashMap<>()                    → Map.of(...) for small immutable maps (Java 9+)
```

---

## Build Tool Migration

### Maven — update `pom.xml`
```xml
<!-- Source / target version -->
<properties>
  <!-- FROM: -->
  <maven.compiler.source>8</maven.compiler.source>
  <maven.compiler.target>8</maven.compiler.target>
  <!-- TO: -->
  <maven.compiler.release>21</maven.compiler.release>
</properties>

<!-- Spring Boot parent version -->
<parent>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter-parent</artifactId>
  <!-- FROM: 2.7.x  TO: 3.2.x -->
  <version>3.2.4</version>
</parent>
```

### Gradle — update `build.gradle`
```groovy
// FROM:
sourceCompatibility = JavaVersion.VERSION_1_8
targetCompatibility = JavaVersion.VERSION_1_8
// TO:
java { toolchain { languageVersion = JavaLanguageVersion.of(21) } }
```

---

## Build Commands
```yaml
verification:
  build:
    command: "mvn clean compile -q -pl {affected_modules}"         # Maven
    # command: "./gradlew :module:compileJava --quiet"             # Gradle
  test:
    command: "mvn test -pl {affected_modules}"                     # Maven
    # command: "./gradlew :module:test"                            # Gradle
```

## Sandbox Docker Image
```yaml
verification:
  sandbox:
    image: "eclipse-temurin:21-jdk"    # Java 21 LTS
    # image: "eclipse-temurin:17-jdk"  # Java 17 LTS
    # image: "eclipse-temurin:11-jdk"  # Java 11 LTS
```

---

## Comment Syntax
```java
// MIGRATION: [explanation]
/* MIGRATION: multi-line explanation */
// TODO [MIGRATION]: [what needs manual attention]
```

## Commit Conventions
```
chore(migration): migrate {module} from Java {from} to Java {to}
```

---

## Known Pitfalls

1. **Reflection-based class loading.** `Class.forName("javax.servlet.X")` won't be
   caught by import scanning. Always escalate files containing `Class.forName` with
   javax/jakarta strings to Assisted.

2. **Spring Security migration is always MANUAL.** `WebSecurityConfigurerAdapter` was
   removed. The replacement pattern (SecurityFilterChain bean) requires understanding
   the application's security requirements.

3. **Hibernate 5 → 6 Criteria API.** The old Criteria API was removed entirely.
   Converting to CriteriaBuilder requires understanding query intent. Always P3 or P4.

4. **Module-path conflicts.** Applications using the module system (`module-info.java`)
   may conflict with transitive dependencies that are not modular. Escalate any file
   in a modular project that imports a non-modular dependency.

5. **Kotlin interop.** If the project mixes Java and Kotlin, ensure Kotlin compiler
   target is updated to match (`jvmTarget = "21"`).

6. **Lombok.** Check Lombok version compatibility with the target JDK before running.
   Lombok generates code at compile-time and is sensitive to JDK version.
