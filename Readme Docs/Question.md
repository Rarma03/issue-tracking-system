# Questions

## How using <dependencyManagement> differs from using <dependencies>?

The `<dependencyManagement>` section is used to specify the versions of dependencies that will be used throughout the project. 

It allows you to define a set of dependencies and their versions in one place, and then you can reference those dependencies in your `<dependencies>` section without having to specify the version each time.

Bill of Material BOM :- 
In Maven, a BOM is a special POM file whose main job is to define a consistent set of dependency versions (for a whole “family” of libraries), so you don’t have to put <version> on each dependency and risk mismatches

## What is the difference between a parent POM and a BOM?
A parent POM is a POM file that serves as a base for other POM files. It can contain common configurations, properties, and dependencies that are inherited by child POMs. A parent POM can also define modules, which are sub-projects that are built together.

A BOM (Bill of Materials) is a special type of POM that is used to manage the versions of dependencies. It is typically used to define a set of dependencies that are commonly used together, and it allows you to specify the versions of those dependencies in one place. A BOM does not contain any build configuration or modules, and it is not meant to be inherited by other POMs. Instead, it is meant to be imported into other POMs using the `<dependencyManagement>` section.

## Why we use below code in eureka server, eventhough we dont download eureka client dependency in eureka server?

``` properties
# Don't register with itself
eureka.client.register-with-eureka=false  

# Don't try to fetch from itself
eureka.client.fetch-registry=false        
```

When you add the server starter, it pulls in:
```
spring-cloud-starter-netflix-eureka-server
    └── spring-cloud-starter-netflix-eureka-client  ← included automatically
```

This is intentional because in a Eureka cluster (multiple Eureka servers for high availability), each server needs to register with other servers and replicate the registry. The client functionality enables this peer-to-peer communication.

Without those properties, your Eureka server would:

Try to register itself as a client with http://localhost:8761/eureka/ (itself)
Try to fetch the registry from itself
Fail repeatedly and log errors because it's not yet fully started

## Hierarchy of Exception in Java

Throwable - have getMessage() method to get the message of the exception
Exception extends Throwable
RuntimeException extends Exception

``` Java
public class IssueNotFoundException extends RuntimeException {
    public IssueNotFoundException(String message) {
        super(message);  // This calls RuntimeException constructor, which stores the message
    }
}
```

When you call super(message) in your exception constructor, it passes the message to the parent Throwable class, which stores it and provides the getMessage() method.

## How data auto convert when we send from swagger in json

This is Jackson's automatic type coercion feature.

When Spring Boot receives JSON and deserializes it to your User object, Jackson (the JSON library) automatically converts compatible types:
```
"roleId": "1"  (String in JSON)
       ↓
Jackson sees the target field is Integer
       ↓
Parses "1" as Integer → 1
       ↓
User.roleId = 1  (Integer in Java)
```

## Even though we can't create an object of interface, but in controller we do create object of service - how and why?

You're right that we **cannot** create an object of an interface directly:

```java
IUserService service = new IUserService();  // ❌ Compilation error
```

But in your controller, you're doing this:

```java
@Autowired
IUserService userService;  // ✅ Works - WHY?
```

### Spring's Dependency Injection

You're **not** creating the object yourself. **Spring creates it for you**.

```
1. Spring scans your code and finds:
   
   @Service
   public class UserService implements IUserService { ... }
   
2. Spring sees: "UserService implements IUserService"
   Spring creates: new UserService()  ← actual concrete class
   
3. In controller, Spring sees:
   @Autowired
   IUserService userService;
   
4. Spring thinks: "Who implements IUserService? → UserService!"
   Spring injects: userService = new UserService();
```

### Visual Flow

```
                    @Service
IUserService ←───── UserService (concrete class)
    ↑
    │ @Autowired
    │
UserController asks for IUserService
    │
    ↓
Spring gives UserService object
```

### Why use Interface instead of concrete class?

```java
// Option 1: Interface (recommended) ✅
@Autowired
IUserService userService;

// Option 2: Concrete class (works but not recommended)
@Autowired
UserService userService;
```

**Benefits of using interface:**

1. **Loose coupling** - Controller doesn't know/care which implementation is used
2. **Easy testing** - Can inject a mock implementation for unit tests
3. **Swappable** - Can switch implementations without changing controller

```java
// Tomorrow you could have:
@Service
@Primary
public class UserServiceV2 implements IUserService { ... }

// Controller code stays the same - Spring auto-injects V2!
```

**Bottom line:** `@Autowired` tells Spring "find a bean that matches this type and inject it". Spring finds the concrete class that implements the interface and creates that object for you.

## Why feign client is an interface and not a class?

- Behind the scene feign client uses dynamic proxy to create an implementation of the interface at runtime.
- Works same as RestTemplate behind the scenes but we have to write less boilerplate code.

## How Load Balancing works in Spring Cloud with Api Gateway ?

- There are 2 ways to do load balancing in Spring Cloud:
  1. Client-side load balancing with Ribbon (deprecated) or Spring Cloud LoadBalancer
  2. Server-side load balancing with API Gateway (like Spring Cloud Gateway)

- For Server side we have two ways,
    1. create jar file of your service and set different port for each instance while creating
    `java -jar target/user-service-0.0.1-SNAPSHOT.jar --server.port=8091`
    2. Use spring-boot run command with different port for each instance
    `.\mvnw spring-boot:run "-Dspring-boot.run.arguments=--server.port=8091"`

- Now, go to application.properties of API Gateway and set the URI of the service to use load balancer instead of direct URL
    `# spring.cloud.gateway.server.webmvc.routes[0].uri = http://localhost:8081/ ❌`
    `spring.cloud.gateway.server.webmvc.routes[0].uri = lb://user-service ✅`

- You also need load balancer dependency in your API Gateway pom.xml
    ```xml
    <dependency>
        <groupId>org.springframework.cloud</groupId>
        <artifactId>spring-cloud-starter-loadbalancer</artifactId>
    </dependency>
    ```

- Round Robin Algorithm used by default for load balancing in spring cloud

## How to achieve field validation in spring boot ?
1. Add validation dependency in pom.xml
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>
```
2. Add validation annotations to your DTO fields
```java
public class UserDto {
    @NotBlank(message = "Name is required")
    private String name;
}
```
3. In your controller, add @Valid annotation to the request body parameter
```java
@PostMapping("/users")
public ResponseEntity<String> createUser(@Valid @RequestBody UserDto userDto) {
    // If validation fails, Spring will automatically return 400 Bad Request with error details
    return ResponseEntity.ok("User created successfully");
}
```
4. Optionally, you can create a global exception handler to customize the error response format for validation errors
```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<String> handleValidationExceptions(MethodArgumentNotValidException ex) {
        String errors = ex.getBindingResult()
                          .getFieldErrors()
                          .stream()
                          .map(error -> error.getField() + ": " + error.getDefaultMessage())    
                          .collect(Collectors.joining(", "));

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);
    }
}
```

## whats the usecase of `eureka.server.enable-self-preservation=false` in eureka server?

- It handle network partions,
    1. Eureka clients send heartbeats every 30 seconds
    2. If Eureka Server doesn't receive heartbeats, it assumes the service is down and removes it from the registry
    3. BUT if too many services stop sending heartbeats at once (e.g., >15% in 15 minutes), Eureka suspects a network problem, not actual service failures
    4. In self-preservation mode, Eureka stops evicting services to prevent cascading failures