# Dependency Injection (DI) — Core Spring Concept

==================================================

## OFFICIAL DOCUMENTATION

==================================================

**Source:** Spring Framework Reference Documentation  
**Section:** Core Technologies → The IoC Container → Dependency Injection  
**URL:** https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-collaborators.html

**Official Definition:**  
Dependency Injection (DI) is a process whereby objects define their dependencies (the other objects they work with) only through constructor arguments, arguments to a factory method, or properties set on the object instance. The container then _injects_ those dependencies when it creates the bean.

**Spring Boot 3.x Annotations:**

- `@Component` — Generic Spring-managed component
- `@Service` — Business logic layer component
- `@Repository` — Data access layer component
- `@Controller` / `@RestController` — Web layer component
- `@Autowired` — (Optional in constructors) Injection point

==================================================

## WHY Does Dependency Injection Exist?

==================================================

### The Problem: Tight Coupling

Without DI, classes create their own dependencies:

```java
public class TaskController {
    private TaskService service = new TaskService(); // TIGHTLY COUPLED!

    public List<Task> getTasks() {
        return service.getAllTasks();
    }
}
```

**Problems:**

1. **Hard to test** — Cannot replace `TaskService` with a mock
2. **Hard to change** — If constructor changes, every usage breaks
3. **Hard to reuse** — Controller is bound to one specific implementation
4. **No flexibility** — Cannot swap implementations at runtime

### The Solution: Dependency Injection

```java
@RestController
public class TaskController {
    private final TaskService service;

    // Spring injects TaskService automatically
    public TaskController(TaskService service) {
        this.service = service;
    }

    public List<Task> getTasks() {
        return service.getAllTasks();
    }
}
```

**Benefits:**

- ✅ **Testable** — Inject mock services in tests
- ✅ **Flexible** — Swap implementations without changing code
- ✅ **Maintainable** — Single point of configuration
- ✅ **Decoupled** — Classes don't create dependencies

==================================================

## WHAT Is Dependency Injection?

==================================================

Dependency Injection is a design pattern where:

1. A class **declares** what it needs (dependencies)
2. An external system **provides** those dependencies
3. The class **never creates** its own dependencies

**In Spring Boot:**

- The **IoC (Inversion of Control) Container** manages object lifecycle
- The **Application Context** holds all managed objects (beans)
- Spring **automatically wires** dependencies based on type

==================================================

## WHEN To Use Dependency Injection

==================================================

✅ **Use DI When:**

- Your class needs another class to function
- You want to write testable code
- You need to swap implementations (e.g., dev vs prod)
- Building layered applications (Controller → Service → Repository)

❌ **Don't Use DI When:**

- Creating simple utility classes with static methods
- Working with value objects (DTOs, Models)
- The object is short-lived and created frequently

==================================================

## WHEN NOT To Use It

==================================================

**Not Everything Should Be a Bean:**

```java
// ❌ DON'T make this a Spring bean
public class Task {
    private String title;
    private boolean completed;
    // Simple data class — no DI needed
}

// ✅ DO make this a Spring bean
@Service
public class TaskService {
    // Contains business logic — needs DI
}
```

**Rule of Thumb:**

- Data classes (models/DTOs) → NO DI
- Logic classes (services/controllers) → YES DI

==================================================

## HOW Does It Work? (High-Level)

==================================================

### 1. Component Scanning

Spring Boot scans your project for classes annotated with:

- `@Component`
- `@Service`
- `@Repository`
- `@Controller` / `@RestController`

### 2. Bean Creation

Spring creates ONE instance of each class (singleton by default) and stores it in the Application Context.

### 3. Dependency Resolution

When creating a bean, Spring:

1. Looks at the constructor parameters
2. Finds matching beans in the Application Context
3. Injects them automatically

### 4. Injection

Spring calls the constructor with the required dependencies.

**Visualization:**

```
Application Startup
    ↓
Component Scanning (@Service, @RestController, etc.)
    ↓
Bean Registration (Store in Application Context)
    ↓
Dependency Resolution (Match constructor parameters)
    ↓
Injection (Call constructor with dependencies)
    ↓
Application Ready
```

==================================================

## WHERE Does It Fit in Spring Boot?

==================================================

Dependency Injection is the **foundation** of Spring Boot:

```
┌─────────────────────────────────────────┐
│   @RestController (Web Layer)           │
│   - Handles HTTP requests                │
└──────────────┬──────────────────────────┘
               │ DI
               ↓
┌─────────────────────────────────────────┐
│   @Service (Business Logic Layer)       │
│   - Processes business rules             │
└──────────────┬──────────────────────────┘
               │ DI
               ↓
┌─────────────────────────────────────────┐
│   @Repository (Data Access Layer)       │
│   - Talks to database                    │
└─────────────────────────────────────────┘
```

**Every layer uses DI to:**

- Stay decoupled
- Remain testable
- Follow Single Responsibility Principle

==================================================

## HOW It Connects to Previous Concepts

==================================================

| Previous Concept            | Connection                                                  |
| --------------------------- | ----------------------------------------------------------- |
| **Application Entry Point** | `@SpringBootApplication` enables component scanning         |
| **Project Structure**       | Packages (controller, service, model) are scanned for beans |
| **Auto-Configuration**      | Auto-configuration creates beans; DI wires them             |

Without DI, Spring Boot's layered architecture would collapse into tightly-coupled code.

==================================================

## REAL PROJECT: Task Manager API

==================================================

### Feature We're Building

**Endpoint:** `GET /api/tasks`  
**Functionality:** Return a list of tasks

### Why DI Is Required

The `TaskController` needs `TaskService` to fetch tasks. Instead of creating `TaskService` manually, we'll let Spring inject it.

==================================================

## CODE IMPLEMENTATION

==================================================

### Folder Structure

```
taskmanager/
└── src/main/java/com/example/taskmanager/
    ├── TaskManagerApplication.java
    ├── controller/
    │   └── TaskController.java
    ├── service/
    │   └── TaskService.java
    └── model/
        └── Task.java
```

---

### File 1: `Task.java` (Model — No DI)

**Location:** `src/main/java/com/example/taskmanager/model/Task.java`

```java
package com.example.taskmanager.model;

public class Task {
    private Long id;
    private String title;
    private boolean completed;

    // Constructor
    public Task(Long id, String title, boolean completed) {
        this.id = id;
        this.title = title;
        this.completed = completed;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
}
```

**Key Points:**

- ❌ No `@Component` annotation
- Simple data class (POJO)
- Not managed by Spring

---

### File 2: `TaskService.java` (Service Layer — Uses DI)

**Location:** `src/main/java/com/example/taskmanager/service/TaskService.java`

```java
package com.example.taskmanager.service;

import com.example.taskmanager.model.Task;
import org.springframework.stereotype.Service;

import java.util.List;

@Service  // ← Marks this class as a Spring-managed bean
public class TaskService {

    // Business logic: Return a list of tasks
    public List<Task> getAllTasks() {
        // For now, return hardcoded data
        return List.of(
            new Task(1L, "Learn Spring Boot", false),
            new Task(2L, "Understand Dependency Injection", true),
            new Task(3L, "Build REST API", false)
        );
    }
}
```

**Key Points:**

- ✅ `@Service` makes this a Spring bean
- Contains business logic
- Will be injected into `TaskController`

---

### File 3: `TaskController.java` (Controller — Receives DI)

**Location:** `src/main/java/com/example/taskmanager/controller/TaskController.java`

```java
package com.example.taskmanager.controller;

import com.example.taskmanager.model.Task;
import com.example.taskmanager.service.TaskService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController  // ← Marks this as a Spring-managed REST controller
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    // Constructor-based Dependency Injection
    // Spring automatically provides TaskService
    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public List<Task> getAllTasks() {
        return taskService.getAllTasks();
    }
}
```

**Key Points:**

- ✅ `@RestController` makes this a Spring bean
- ✅ Constructor declares dependency on `TaskService`
- ✅ Spring injects `TaskService` automatically
- ❌ No `new TaskService()` — Spring manages it!

---

### File 4: `TaskManagerApplication.java` (Entry Point)

**Location:** `src/main/java/com/example/taskmanager/TaskManagerApplication.java`

```java
package com.example.taskmanager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication  // ← Enables component scanning
public class TaskManagerApplication {
    public static void main(String[] args) {
        SpringApplication.run(TaskManagerApplication.class, args);
    }
}
```

**Key Points:**

- `@SpringBootApplication` includes `@ComponentScan`
- Scans `com.example.taskmanager` package and sub-packages
- Finds `TaskService` and `TaskController`
- Creates beans and wires dependencies

==================================================

## KEY ANNOTATIONS EXPLAINED

==================================================

### `@Service`

- **Purpose:** Marks a class as a business logic component
- **Behavior:** Spring creates ONE instance and stores it
- **Why Use It:** Semantic clarity + automatic bean creation

### `@RestController`

- **Purpose:** Marks a class as a web controller with JSON responses
- **Behavior:** Combines `@Controller` + `@ResponseBody`
- **Why Use It:** Handles HTTP requests

### Constructor Injection (Recommended)

```java
// ✅ BEST PRACTICE: Constructor injection
public TaskController(TaskService taskService) {
    this.taskService = taskService;
}
```

**Why Constructor > Field Injection?**

- Immutable (use `final`)
- Testable (can pass mocks manually)
- Compiler-enforced (cannot create object without dependencies)

**Alternatives (Not Recommended):**

```java
// ❌ Field injection (harder to test)
@Autowired
private TaskService taskService;

// ❌ Setter injection (mutable)
@Autowired
public void setTaskService(TaskService taskService) {
    this.taskService = taskService;
}
```

==================================================

## DESIGN DECISIONS

==================================================

1. **Why `@Service` instead of `@Component`?**

   - Semantic clarity: `@Service` explicitly means "business logic"
   - Future tooling (e.g., transaction management) may treat `@Service` specially

2. **Why `final` for injected dependencies?**

   - Enforces immutability
   - Prevents accidental reassignment
   - Signals "this dependency is required"

3. **Why constructor injection?**
   - Best practice in Spring Boot 3.x
   - Testability: Can create objects manually in tests
   - `@Autowired` optional on single constructor

==================================================

## HANDS-ON EXERCISE

==================================================

### Your Task

Implement the **Dependency Injection pattern** in your Task Manager project.

### Requirements

1. **Create `Task.java`**

   - Package: `model`
   - Fields: `id` (Long), `title` (String), `completed` (boolean)
   - Constructor and getters/setters
   - **No Spring annotations**

2. **Create `TaskService.java`**

   - Package: `service`
   - Annotate with `@Service`
   - Method: `getAllTasks()` returns `List<Task>`
   - Return 3 hardcoded tasks

3. **Create `TaskController.java`**

   - Package: `controller`
   - Annotate with `@RestController`
   - Map to `/api/tasks`
   - Inject `TaskService` via constructor
   - GET endpoint: `getAllTasks()` delegates to service

4. **Run the Application**
   - Start Spring Boot
   - Test the endpoint

### Expected Behavior

#### Startup Logs (Key Lines)

You should see:

```
Mapped "{[/api/tasks],methods=[GET]}" onto public java.util.List...
Started TaskManagerApplication in X.XXX seconds
```

#### HTTP Request

```bash
GET http://localhost:8080/api/tasks
```

#### Expected Response

```json
[
  {
    "id": 1,
    "title": "Learn Spring Boot",
    "completed": false
  },
  {
    "id": 2,
    "title": "Understand Dependency Injection",
    "completed": true
  },
  {
    "id": 3,
    "title": "Build REST API",
    "completed": false
  }
]
```

#### Console Verification

After starting, Spring should:

1. Scan and find `TaskService` (bean created)
2. Scan and find `TaskController` (bean created)
3. Inject `TaskService` into `TaskController`
4. Map `/api/tasks` endpoint

### Success Criteria

✅ Application starts without errors  
✅ `/api/tasks` endpoint returns 3 tasks  
✅ No `new TaskService()` in code  
✅ Constructor injection used  
✅ Correct package structure

### How to Test

1. **Build the project:**

   ```bash
   mvn clean install
   ```

2. **Run the application:**

   ```bash
   mvn spring-boot:run
   ```

3. **Test the endpoint:**

   - Browser: `http://localhost:8080/api/tasks`
   - Or curl: `curl http://localhost:8080/api/tasks`

4. **Verify response:** Should see JSON array with 3 tasks

### Common Mistakes to Avoid

❌ Forgetting `@Service` on `TaskService`  
❌ Forgetting `@RestController` on `TaskController`  
❌ Manually creating `new TaskService()`  
❌ Putting `@Component` on `Task` model  
❌ Using field injection instead of constructor

==================================================

## TROUBLESHOOTING

==================================================

### Error: "Parameter 0 of constructor required a bean of type 'TaskService'"

**Cause:** `TaskService` is not annotated with `@Service`

**Fix:** Add `@Service` to `TaskService.java`

---

### Error: "No mapping for GET /api/tasks"

**Cause:** Missing `@GetMapping` or `@RequestMapping`

**Fix:** Ensure `TaskController` has:

```java
@RestController
@RequestMapping("/api/tasks")
public class TaskController { ... }
```

---

### Application starts but returns 404

**Cause:** Controller not in scanned package

**Fix:** Ensure `TaskController` is in `com.example.taskmanager.controller` or a sub-package of `com.example.taskmanager`

==================================================

## WHAT YOU'VE LEARNED

==================================================

✅ **Dependency Injection is the core of Spring**  
✅ **DI eliminates tight coupling**  
✅ **`@Service`, `@RestController` create Spring beans**  
✅ **Constructor injection is best practice**  
✅ **Models/DTOs are NOT beans**  
✅ **Spring's IoC container manages object lifecycle**

==================================================

## NEXT STEPS

==================================================

After completing this exercise and getting it approved:

- ✅ You understand Dependency Injection
- ✅ You can build layered applications
- ➡️ **Next:** REST APIs (detailed endpoint design)

**Review Checkpoint:** Submit your implementation for code review before proceeding.

==================================================

## REFERENCES

==================================================

- [Spring Framework DI Documentation](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-collaborators.html)
- [Spring Boot Reference - Using Spring Boot](https://docs.spring.io/spring-boot/reference/using/spring-beans-and-dependency-injection.html)
- [Constructor vs Field Injection](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-collaborators.html#beans-constructor-injection)

==================================================
**END OF README — START CODING!**
==================================================
