# Annotations Used in ITS Project

## Spring Boot Core

| Annotation | Description |
|------------|-------------|
| `@SpringBootApplication` | Entry point. Combines `@Configuration` + `@EnableAutoConfiguration` + `@ComponentScan` |
| `@Bean` | Registers method return value as Spring-managed bean |
| `@Autowired` | Auto-injects dependencies by type |
| `@Service` | Marks class as service layer component (specialization of `@Component`) |
| `@Repository` | Marks class as data access layer (specialization of `@Component`) |

## Spring Web / REST

| Annotation | Description |
|------------|-------------|
| `@RestController` | REST controller. Combines `@Controller` + `@ResponseBody` |
| `@RequestMapping` | Maps HTTP requests to handler class/method. Sets base path |
| `@GetMapping` | Shortcut for `@RequestMapping(method = GET)` |
| `@PostMapping` | Shortcut for `@RequestMapping(method = POST)` |
| `@PutMapping` | Shortcut for `@RequestMapping(method = PUT)` |
| `@DeleteMapping` | Shortcut for `@RequestMapping(method = DELETE)` |
| `@PathVariable` | Binds URI template variable to method parameter |
| `@RequestBody` | Binds HTTP request body to method parameter (JSON → Object) |
| `@RequestParam` | Binds query parameter to method parameter |

## Exception Handling

| Annotation | Description |
|------------|-------------|
| `@RestControllerAdvice` | Global exception handler. Combines `@ControllerAdvice` + `@ResponseBody` |
| `@ExceptionHandler` | Handles specific exception type in controller/advice |

## JPA / Hibernate

| Annotation | Description |
|------------|-------------|
| `@Entity` | Marks class as JPA entity (maps to database table) |
| `@Table` | Specifies table name for entity |
| `@Id` | Marks field as primary key |
| `@GeneratedValue` | Configures auto-generation strategy for PK |
| `@TableGenerator` | Uses separate table for ID generation with custom start value |
| `@Column` | Maps field to DB column (name, nullable, unique, etc.) |
| `@Query` | Custom JPQL/SQL query on repository method |

## Spring Cloud

| Annotation | Description |
|------------|-------------|
| `@EnableEurekaServer` | Enables Eureka service registry server |
| `@EnableFeignClients` | Enables Feign declarative REST clients |
| `@FeignClient` | Declares interface as Feign client. Props: `name`, `path`, `contextId` |

## Lombok

| Annotation | Description |
|------------|-------------|
| `@Data` | Generates getters, setters, toString, equals, hashCode |
| `@NoArgsConstructor` | Generates no-args constructor |
| `@AllArgsConstructor` | Generates all-args constructor |

## Swagger / OpenAPI

| Annotation | Description |
|------------|-------------|
| `@Tag` | Groups endpoints under a name in Swagger UI |
| `@Operation` | Describes endpoint (summary, description) |

## Testing

| Annotation | Description |
|------------|-------------|
| `@SpringBootTest` | Loads full application context for integration tests |
| `@Test` | Marks method as test case |
