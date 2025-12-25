# Project Structure

## WHY This Concept Exists

When Spring Initializr generates your project, it creates a **specific folder structure**. This isn't arbitrary - it's based on:

1. **Maven/Gradle conventions** - Build tools expect certain directories
2. **Java package standards** - Code organization best practices
3. **Spring Boot requirements** - Component scanning needs proper package hierarchy
4. **Separation of concerns** - Code, tests, resources, and configuration live in different places

**Without understanding the structure:**

- You won't know where to create new classes
- Component scanning might fail
- Resources won't load properly
- Tests won't run
- Build tools will fail

**The project structure is your blueprint** - it shows you where everything belongs.

---

## WHAT Problem It Solves

### The Chaos Without Structure:

```
project/
  SomeClass.java
  AnotherClass.java
  application.properties
  test1.java
  test2.java
  library.jar
```

❌ No organization
❌ Can't distinguish code from tests
❌ Build tools can't find source files
❌ No separation of concerns

### With Spring Boot Structure:

```
project/
  src/
    main/
      java/          ← All application code here
      resources/     ← Configuration files here
    test/
      java/          ← All test code here
      resources/     ← Test configurations here
  pom.xml            ← Build configuration
```

✅ Clear organization
✅ Build tools know where to look
✅ Code separated from tests
✅ Resources separated from code

**Problems Solved:**

1. **Predictable organization** - Everyone knows where to find things
2. **Build tool compatibility** - Maven/Gradle work out of the box
3. **IDE support** - VS Code, IntelliJ recognize the structure
4. **Team collaboration** - Standard structure across all Spring Boot projects

---

## WHEN to Use It

✅ **Always** - This structure is **mandatory** for Spring Boot projects

**You interact with it when:**

- Creating new controllers, services, repositories
- Adding configuration files (application.properties, logback.xml)
- Writing tests
- Adding static resources (HTML, CSS, JS)
- Managing dependencies (pom.xml or build.gradle)

**Structure is created:**

- Automatically by Spring Initializr
- Once at project start
- Extended as you add packages

---

## WHEN NOT to Use It

❌ **Never deviate from this structure**

**Don't:**

- Put Java files directly in the root
- Mix test code with application code
- Place resources in the `java` folder
- Create custom top-level directories (like `lib/`, `bin/`)

**Why?**

- Maven/Gradle won't compile your code
- Spring Boot won't find your classes
- Tests won't run
- IDE support breaks

---

## HOW It Works (High-Level)

### The Standard Structure:

```
taskmanager/                              ← Project root
│
├── src/                                  ← Source code root
│   ├── main/                            ← Application code
│   │   ├── java/                        ← Java source files
│   │   │   └── com/example/taskmanager/ ← Root package
│   │   │       ├── TaskManagerApplication.java  ← Entry point
│   │   │       ├── controller/          ← REST controllers
│   │   │       ├── service/             ← Business logic
│   │   │       ├── repository/          ← Data access
│   │   │       └── model/               ← Domain entities
│   │   │
│   │   └── resources/                   ← Non-Java files
│   │       ├── application.properties   ← Configuration
│   │       ├── static/                  ← Static web resources (CSS, JS)
│   │       └── templates/               ← HTML templates (Thymeleaf)
│   │
│   └── test/                            ← Test code
│       ├── java/                        ← Test source files
│       │   └── com/example/taskmanager/ ← Mirror of main package
│       │       └── TaskManagerApplicationTests.java
│       │
│       └── resources/                   ← Test-specific resources
│           └── application-test.properties
│
├── target/                              ← Build output (Maven)
│   └── taskmanager-0.0.1-SNAPSHOT.jar  ← Compiled JAR
│
├── pom.xml                              ← Maven build file
├── mvnw / mvnw.cmd                      ← Maven wrapper scripts
└── .mvn/                                ← Maven wrapper config
```

---

## Directory Breakdown

### 1. `src/main/java/`

**Purpose:** All application source code

**Contents:**

- Your main application class (`TaskManagerApplication.java`)
- All business logic organized by package
- Controllers, services, repositories, models

**Rules:**

- Package structure must start from root package
- Use meaningful sub-packages
- Follow naming conventions

### 2. `src/main/resources/`

**Purpose:** Configuration files and static resources

**Common files:**

- `application.properties` or `application.yml` - Application configuration
- `static/` - CSS, JavaScript, images
- `templates/` - HTML templates for Thymeleaf/Freemarker
- `logback-spring.xml` - Logging configuration
- `schema.sql` - Database schema
- `data.sql` - Sample data

**Rules:**

- Spring Boot auto-loads files from this directory
- Use subdirectories for organization

### 3. `src/test/java/`

**Purpose:** Test code (JUnit tests)

**Contents:**

- Unit tests
- Integration tests
- Test classes mirror the main package structure

**Rules:**

- Test classes should end with `Test` or `Tests`
- Package structure should match `src/main/java`

### 4. `src/test/resources/`

**Purpose:** Test-specific configurations

**Common files:**

- `application-test.properties` - Test configuration overrides
- Test data files

### 5. `pom.xml` (Maven) or `build.gradle` (Gradle)

**Purpose:** Build configuration

**Contains:**

- Project metadata (groupId, artifactId, version)
- Dependencies (Spring Boot Starter Web, etc.)
- Build plugins
- Java version

### 6. `target/` (Maven) or `build/` (Gradle)

**Purpose:** Build output directory

**Contents:**

- Compiled `.class` files
- Final JAR/WAR file
- Generated resources

**Rules:**

- **Never commit this directory to Git** (it's in `.gitignore`)
- Regenerated on every build

### 7. `mvnw` / `mvnw.cmd` (Maven Wrapper)

**Purpose:** Platform-specific Maven executables

**Why it exists:**

- Ensures everyone uses the same Maven version
- No need to install Maven globally
- Project is self-contained

**Usage:**

- `./mvnw clean install` (Linux/Mac)
- `mvnw.cmd clean install` (Windows)

---

## WHERE It Fits in Spring Boot

### Component Scanning Flow:

```
TaskManagerApplication.java (in com.example.taskmanager)
        |
        | @SpringBootApplication triggers @ComponentScan
        |
        ├─→ Scans com.example.taskmanager
        ├─→ Scans com.example.taskmanager.controller
        ├─→ Scans com.example.taskmanager.service
        └─→ Scans com.example.taskmanager.repository
```

**Critical Rule:**
The main application class **MUST** be in the root package. If you place it too deep, Spring won't find components in parallel packages.

**Example:**

✅ **CORRECT:**

```
com.example.taskmanager/
  ├── TaskManagerApplication.java  ← Root package
  ├── controller/
  └── service/
```

All sub-packages are scanned.

❌ **WRONG:**

```
com.example.taskmanager/
  ├── controller/
  ├── service/
  └── config/
      └── TaskManagerApplication.java  ← Too deep!
```

Controller and service packages won't be scanned.

---

## HOW It Connects to Previous Concepts

### From "Spring Initializr":

When you used Spring Initializr, it created this **entire structure** for you:

- Generated `pom.xml` with dependencies
- Created the `src/main/java` and `src/test/java` directories
- Placed the application entry point in the correct package
- Set up Maven wrapper scripts

### From "Application Entry Point":

Your `TaskManagerApplication.java` is in the **root package** (`com.example.taskmanager`). This isn't random - it's required for `@ComponentScan` to work correctly.

**Connection:**

```
Spring Initializr → Creates Structure → Places Entry Point → Enables Component Scanning
```

### Looking Forward:

When you create your first REST controller, you'll place it in `src/main/java/com/example/taskmanager/controller/`. Spring will find it automatically because:

1. The entry point is in the root package
2. `controller` is a sub-package
3. `@ComponentScan` discovers it

---

## Package Naming Best Practices

### Standard Sub-Package Organization:

```
com.example.taskmanager/           ← Root (entry point here)
  ├── controller/                  ← REST endpoints (@RestController)
  ├── service/                     ← Business logic (@Service)
  ├── repository/                  ← Data access (@Repository)
  ├── model/                       ← Domain entities (@Entity)
  ├── dto/                         ← Data Transfer Objects
  ├── config/                      ← Configuration classes (@Configuration)
  ├── exception/                   ← Custom exceptions
  └── util/                        ← Utility classes
```

**Naming conventions:**

- Use lowercase for package names
- Use plural for packages containing multiple similar classes (controllers, services)
- Be consistent across the team

---

## Build Tool: Maven vs Gradle

Spring Boot supports both. Your project uses **Maven**.

### Maven Key Files:

| File                | Purpose                                             |
| ------------------- | --------------------------------------------------- |
| `pom.xml`           | Project configuration, dependencies, build settings |
| `mvnw` / `mvnw.cmd` | Maven wrapper executables                           |
| `.mvn/`             | Maven wrapper configuration                         |
| `target/`           | Build output directory                              |

### Common Maven Commands:

```bash
./mvnw clean              # Delete target/ directory
./mvnw compile            # Compile source code
./mvnw test               # Run tests
./mvnw package            # Create JAR file
./mvnw spring-boot:run    # Run the application
```

---

## Official Documentation Reference

- **Structuring Code:** [Spring Boot Code Structure](https://docs.spring.io/spring-boot/docs/current/reference/html/using.html#using.structuring-your-code)
- **Maven Setup:** [Build Systems - Maven](https://docs.spring.io/spring-boot/docs/current/reference/html/using.html#using.build-systems.maven)
- **Application Properties:** [Externalized Configuration](https://docs.spring.io/spring-boot/docs/current/reference/html/features.html#features.external-config)

---

## Key Takeaways

1. **src/main/java/** - All application code goes here
2. **src/main/resources/** - Configuration files and static resources
3. **src/test/java/** - All test code mirrors main structure
4. **Entry point in root package** - Critical for component scanning
5. **pom.xml** - Manages dependencies and build configuration
6. **target/** - Build output, never commit to Git
7. **Use sub-packages** - controller, service, repository, model
8. **Never modify the structure** - It's standardized for a reason

---

**Next Concept:** Dependency Injection (Understanding Spring's core feature)
