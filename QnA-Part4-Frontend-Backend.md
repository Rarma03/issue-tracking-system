# Part 4: Frontend + Backend & Databases (Q84–114)

---

## Frontend

### React

**84. What is the Virtual DOM? How is it different from the real DOM?**

The **Virtual DOM** is an in-memory JavaScript representation of the actual DOM. When state changes:

1. React creates a **new Virtual DOM tree**.
2. It **diffs** the new tree with the previous one (reconciliation).
3. It calculates the **minimal set of changes** needed.
4. Only those changes are applied to the **real DOM** (batch update).

**Real DOM**: Directly manipulating it is slow because every change triggers layout recalculation, repainting, and reflow. The Virtual DOM batches changes and minimizes expensive real DOM operations.

---

**85. Explain the component lifecycle in React (or hooks equivalent).**

With hooks (functional components):

| Phase | Hook | Equivalent Class Method |
|-------|------|------------------------|
| **Mount** | `useEffect(() => { ... }, [])` | `componentDidMount` |
| **Update** | `useEffect(() => { ... }, [dep])` | `componentDidUpdate` |
| **Unmount** | `useEffect(() => { return () => { cleanup } }, [])` | `componentWillUnmount` |

```javascript
useEffect(() => {
    // Runs on mount + when `userId` changes
    fetchUser(userId);
    
    return () => {
        // Cleanup: runs before re-execution or unmount
        cancelRequest();
    };
}, [userId]);
```

---

**86. What is the difference between `useState` and `useEffect`?**

- **`useState`**: Manages **state** (reactive data). When state changes, the component re-renders.
  ```javascript
  const [count, setCount] = useState(0);
  ```

- **`useEffect`**: Handles **side effects** (things outside React's render cycle) — API calls, subscriptions, DOM manipulation, timers.
  ```javascript
  useEffect(() => {
      fetchData();        // side effect
  }, [dependency]);       // runs when dependency changes
  ```

**Analogy**: `useState` = the data. `useEffect` = what to do when data changes.

---

**87. How does React Router work? How did you handle routing in Campus-Connect?**

React Router enables **client-side routing** — URL changes without full page reload.

```javascript
<BrowserRouter>
    <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/library" element={<Library />} />
        <Route path="/post/:id" element={<PostDetail />} />
        <Route path="*" element={<NotFound />} />
    </Routes>
</BrowserRouter>
```

- **`<Link to="/library">`** — navigates without page reload (vs `<a href>`).
- **`useParams()`** — extracts dynamic segments (`:id`).
- **`useNavigate()`** — programmatic navigation (e.g., after login, redirect to dashboard).

In Campus-Connect, I had routes for home, library, discussions, profile, jobs, etc.

---

**88. What is prop drilling? How do you avoid it?**

**Prop drilling**: Passing data through multiple levels of components that don't need it, just to reach a deeply nested child.

```
App → Layout → Sidebar → UserProfile → Avatar (needs userId)
// userId passed through Layout and Sidebar unnecessarily
```

**Solutions**:
1. **Context API**: `createContext()` + `useContext()` — share data globally without passing props.
2. **State management libraries**: Redux, Zustand.
3. **Component composition**: Restructure components so the data consumer is closer to the provider.

In Campus-Connect, I used Context API for user authentication state (logged-in user info available everywhere).

---

**89. What is the difference between controlled and uncontrolled components?**

| Feature | Controlled | Uncontrolled |
|---------|-----------|-------------|
| **Data source** | React state | DOM itself |
| **Update** | `onChange` → `setState` | `ref.current.value` |
| **Validation** | On every keystroke | On submit |
| **Example** | `<input value={name} onChange={e => setName(e.target.value)} />` | `<input ref={inputRef} />` |

**Controlled** is preferred — React is the single source of truth. I used controlled inputs for all forms in Campus-Connect.

---

**90. How did you manage state in your React apps — Context API, Redux, or something else?**

**Context API** for global state (auth user, theme). For local component state, `useState` and `useReducer`. I didn't use Redux because the app wasn't complex enough to justify the boilerplate.

**When I'd use Redux**: Large apps with many interconnected state updates, complex state logic, or when multiple components need to read/write the same data with predictable updates (time-travel debugging, middleware for async actions).

---

### HTML/CSS/Tailwind

**91. What is the CSS box model?**

Every HTML element is a rectangular box with 4 layers (inside out):

1. **Content** — the actual text/image (width × height).
2. **Padding** — space between content and border (transparent).
3. **Border** — surrounds the padding.
4. **Margin** — space outside the border (between this element and others).

**`box-sizing: border-box`** makes width/height include padding + border (not just content). This is the default in Tailwind and most modern CSS frameworks.

---

**92. How does Flexbox differ from CSS Grid?**

| Feature | Flexbox | CSS Grid |
|---------|---------|----------|
| **Dimension** | 1D (row OR column) | 2D (rows AND columns) |
| **Use case** | Navigation bars, card rows, centering | Full page layouts, dashboards, galleries |
| **Alignment** | `justify-content`, `align-items` | `grid-template-rows/columns`, `grid-area` |
| **Content-driven** | Yes (items determine size) | Layout-driven (grid defines the structure) |

**Rule of thumb**: Flexbox for components (navbar, card list). Grid for page layouts (header, sidebar, content, footer).

---

**93. Why Tailwind CSS over plain CSS or Bootstrap? What are the trade-offs?**

**Why I chose Tailwind**:
- **Utility-first**: Style directly in JSX — no switching between files.
- **No naming headaches**: No BEM, no class name conflicts.
- **Customizable**: Easy to extend the design system in `tailwind.config.js`.
- **Smaller bundle**: PurgeCSS removes unused styles. Only ships what you use.

**Trade-offs**:
| Aspect | Tailwind | Bootstrap | Plain CSS |
|--------|----------|-----------|-----------|
| **HTML readability** | Cluttered class names | Cleaner | Cleanest |
| **Learning curve** | Memorize utilities | Learn components | Know CSS |
| **Pre-built components** | None (headless) | Yes (modals, navbars) | None |
| **Customization** | Very flexible | Override-heavy | Full control |

---

## Backend & Databases

### Node.js / Express

**94. What is Node.js? Is it single-threaded? How does it handle concurrency?**

Node.js is a **JavaScript runtime** built on Chrome's V8 engine. It lets you run JavaScript outside the browser — on servers.

**Single-threaded?** The **main event loop** is single-threaded, but Node uses **libuv's thread pool** (default 4 threads) for blocking I/O operations (file system, DNS, crypto). Network I/O uses OS-level async mechanisms (epoll/kqueue).

**Concurrency model**:
1. Incoming request → Event loop picks it up.
2. If it's non-blocking (network I/O) → handled asynchronously via callbacks/promises.
3. If it's blocking (file read, crypto) → delegated to the thread pool.
4. When done, the callback is pushed to the event queue → event loop executes it.

This makes Node very efficient for **I/O-heavy** applications (APIs, streaming) but not ideal for **CPU-heavy** tasks (image processing, ML).

---

**95. What is middleware in Express? Give examples you used.**

Middleware are functions that execute **between** the request arriving and the response being sent. They have access to `req`, `res`, and `next()`.

```javascript
app.use(cors());                    // CORS headers
app.use(express.json());           // Parse JSON body
app.use(authMiddleware);           // Verify JWT token
app.use('/api/users', userRoutes); // Route mounting
app.use(errorHandler);             // Global error handler
```

**Execution order**: Middleware runs in the order it's registered. Each calls `next()` to pass to the next middleware, or sends a response to end the chain.

Middleware I used: `cors`, `express.json`, `multer` (file uploads), custom auth middleware, error handler.

---

**96. How do you handle errors in Express — centralized error handling?**

```javascript
// Custom error class
class AppError extends Error {
    constructor(message, statusCode) {
        super(message);
        this.statusCode = statusCode;
    }
}

// In route: throw error
throw new AppError('User not found', 404);

// Global error handler (4 params = error middleware)
app.use((err, req, res, next) => {
    const statusCode = err.statusCode || 500;
    res.status(statusCode).json({
        message: err.message,
        status: statusCode
    });
});
```

All unhandled errors bubble up to this middleware. No try-catch duplication in every route.

---

**97. What is the difference between `app.use()` and `app.get()`?**

| Feature | `app.use()` | `app.get()` |
|---------|-------------|-------------|
| **HTTP method** | All methods (GET, POST, PUT, etc.) | Only GET |
| **Path matching** | Prefix match (`/api` matches `/api/users`) | Exact match |
| **Purpose** | Middleware (CORS, auth, body parser) | Route handler |

```javascript
app.use('/api', authMiddleware);      // runs for ALL /api/* requests
app.get('/api/users', getUsers);      // runs only for GET /api/users
```

---

### Spring Boot

**98. What is Spring Boot? How is it different from Spring Framework?**

**Spring Framework**: A comprehensive Java framework for enterprise apps — provides DI, AOP, MVC, data access, etc. But requires **lots of manual configuration** (XML/Java config, server setup, dependency versions).

**Spring Boot**: An opinionated layer on top of Spring that **auto-configures** everything:
- Embedded server (Tomcat) — no external server needed.
- **Starter POMs** — pre-packaged dependency sets.
- **Auto-configuration** — scans classpath and configures beans automatically.
- `application.properties` — centralized config.
- Production-ready features (Actuator, health checks).

**Analogy**: Spring = car parts. Spring Boot = a fully assembled car that starts with one key turn.

---

**99. What are Spring Boot Starters? Name some you used.**

Starters are **curated dependency bundles** — adding one starter brings in all necessary libraries with compatible versions.

| Starter | What it includes |
|---------|-----------------|
| `spring-boot-starter-web` | Spring MVC, embedded Tomcat, Jackson (JSON) |
| `spring-boot-starter-data-jpa` | Hibernate, Spring Data JPA, HikariCP (connection pool) |
| `spring-cloud-starter-netflix-eureka-server` | Eureka Server + all dependencies |
| `spring-cloud-starter-netflix-eureka-client` | Eureka Client auto-registration |
| `spring-cloud-starter-openfeign` | Feign client + load balancer integration |
| `spring-cloud-starter-gateway-server-webmvc` | Spring Cloud Gateway |
| `spring-boot-starter-actuator` | Health endpoints, metrics |
| `spring-boot-starter-validation` | Jakarta Bean Validation (Hibernate Validator) |

---

**100. What is dependency injection? How does Spring implement it?**

**DI**: Instead of a class creating its own dependencies, they're **injected from outside**. This makes code testable (inject mocks) and loosely coupled.

```java
// Without DI (tight coupling)
class UserController {
    private UserService service = new UserServiceImpl();  // hard to test
}

// With DI (loose coupling)
class UserController {
    @Autowired
    private IUserService service;  // Spring injects the implementation
}
```

**How Spring does it**:
1. You annotate classes: `@Service`, `@Repository`, `@Component` → Spring creates them as **beans**.
2. You annotate the dependency: `@Autowired` → Spring finds the matching bean and injects it.
3. **IoC Container** (ApplicationContext) manages the lifecycle of all beans.

Types: Constructor injection (preferred), field injection (`@Autowired`), setter injection.

---

**101. What annotations have you used? Explain `@RestController`, `@Service`, `@Repository`, `@Autowired`.**

| Annotation | Purpose | Layer |
|------------|---------|-------|
| `@RestController` | `@Controller` + `@ResponseBody`. Marks a class as a REST API controller — methods return JSON directly. | Controller |
| `@Service` | Marks a class as a business logic component. Spring creates it as a bean. | Service |
| `@Repository` | Marks a data access class. Spring adds exception translation (converts SQL exceptions to Spring's DataAccessException). | Data |
| `@Autowired` | Tells Spring to inject the dependency automatically. | Any |
| `@RequestMapping` | Maps HTTP requests to handler methods/classes. | Controller |
| `@GetMapping`, `@PostMapping` | Shorthand for `@RequestMapping(method = GET/POST)`. | Controller |
| `@PathVariable` | Binds a URL path variable (`/users/{id}`) to a method parameter. | Controller |
| `@RequestBody` | Binds the HTTP request body (JSON) to a Java object. | Controller |
| `@Valid` | Triggers validation on the annotated parameter. | Controller |
| `@Entity` | Marks a class as a JPA entity (maps to a DB table). | Model |
| `@EnableFeignClients` | Enables Feign client interfaces in the application. | Application |

---

**102. What is `application.properties` used for? How do you externalize configuration?**

`application.properties` is Spring Boot's centralized config file for:
- Server port: `server.port=8081`
- Database URL: `spring.datasource.url=jdbc:mysql://...`
- Eureka config: `eureka.client.service-url.defaultZone=http://...`
- Custom properties: `app.jwt.secret=...`

**Externalizing**:
- **Profiles**: `application-dev.properties`, `application-prod.properties` → activated via `spring.profiles.active=prod`.
- **Environment variables**: Override any property: `SERVER_PORT=8081`.
- **Command-line args**: `java -jar app.jar --server.port=8081`.

Priority (highest to lowest): Command-line → env vars → `application-{profile}.properties` → `application.properties`.

---

**103. What is Spring Data JPA? How does it simplify database operations?**

Spring Data JPA eliminates boilerplate DAO code. You define an **interface** extending `JpaRepository`, and Spring auto-generates the implementation.

```java
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);           // auto-generated query
    List<User> findByRoleId(Integer roleId);             // auto-generated
    boolean existsByEmail(String email);                 // auto-generated
}
```

**Spring generates SQL from method names**:
- `findByEmail` → `SELECT * FROM user WHERE email = ?`
- `findByRoleId` → `SELECT * FROM user WHERE role_id = ?`

No SQL written. For complex queries, use `@Query("SELECT u FROM User u WHERE ...")`.

---

**104. What is Hibernate? What's the difference between JPA and Hibernate?**

- **JPA (Jakarta Persistence API)**: A **specification** — defines interfaces and annotations for ORM (Object-Relational Mapping). Like a contract.
- **Hibernate**: An **implementation** of JPA — the actual code that does the mapping, caching, lazy loading, etc.

**Analogy**: JPA = JDBC interface. Hibernate = MySQL JDBC driver. You code to the JPA interface; Hibernate does the work behind the scenes.

Other JPA implementations: EclipseLink, OpenJPA. Hibernate is the most popular and Spring Boot's default.

---

**105. What is Spring Boot Actuator and what endpoints does it expose?**

Actuator provides **production-ready monitoring** endpoints:

| Endpoint | Purpose |
|----------|---------|
| `/actuator/health` | Application health status (UP/DOWN) |
| `/actuator/info` | App metadata |
| `/actuator/metrics` | JVM metrics (memory, threads, GC) |
| `/actuator/env` | Environment properties |
| `/actuator/beans` | All registered Spring beans |
| `/actuator/mappings` | All request mappings |

I added `spring-boot-starter-actuator` to my services. In production, most endpoints are disabled by default — enable selectively in `application.properties`.

---

### MongoDB

**106. What is the difference between SQL and NoSQL databases?**

| Feature | SQL (MySQL) | NoSQL (MongoDB) |
|---------|------------|-----------------|
| **Model** | Tables with rows/columns | Documents (JSON-like), key-value, graph, wide-column |
| **Schema** | Fixed (define columns upfront) | Flexible (fields can vary per document) |
| **Query** | SQL language | Language-specific APIs (MongoDB Query Language) |
| **Relationships** | JOINs | Embedded documents or references |
| **Scaling** | Vertical (bigger server) | Horizontal (add more servers, sharding) |
| **ACID** | Full ACID | Document-level ACID (multi-doc transactions since 4.0) |
| **Best for** | Structured data, complex queries | Semi-structured, rapid iteration, high write throughput |

---

**107. When would you choose MongoDB over MySQL?**

Choose **MongoDB** when:
- Schema changes frequently (startups, prototyping).
- Data is naturally hierarchical/nested (e.g., blog posts with comments).
- Need horizontal scaling (sharding built-in).
- High write throughput needed.
- Working with JSON-heavy data (APIs, logs).

Choose **MySQL** when:
- Data is highly structured with clear relationships.
- Need complex JOINs and aggregations.
- Strong ACID compliance across multiple tables.
- Mature tooling and reporting needed.

In my projects: MongoDB for Campus-Connect (flexible schema for varied content types), MySQL for ITS (structured issues/projects with clear relationships).

---

**108. What is a MongoDB document? How is it different from a row in MySQL?**

A **document** is a JSON-like object (stored as BSON) in MongoDB:
```json
{
    "_id": ObjectId("..."),
    "name": "Raj",
    "email": "raj@example.com",
    "skills": ["Java", "React"],
    "address": { "city": "Indore", "state": "MP" }
}
```

**vs MySQL row**: 
- A row is flat (only scalar values). A document can have **nested objects and arrays**.
- Different documents in the same collection can have **different fields**.
- No need for separate tables for arrays (skills) or nested objects (address).

---

**109. What are MongoDB aggregation pipelines?**

Aggregation pipelines process documents through a series of **stages** — like a conveyor belt. Each stage transforms the data and passes it to the next.

```javascript
db.orders.aggregate([
    { $match: { status: "completed" } },           // filter
    { $group: { _id: "$userId", total: { $sum: "$amount" } } },  // group & sum
    { $sort: { total: -1 } },                      // sort descending
    { $limit: 5 }                                   // top 5
]);
```

Common stages: `$match` (filter), `$group` (aggregate), `$sort`, `$project` (select fields), `$lookup` (join), `$unwind` (flatten arrays).

It's MongoDB's equivalent of SQL's `SELECT ... GROUP BY ... HAVING ... ORDER BY`.

---

### MySQL

**110. What are ACID properties?**

| Property | Meaning | Example |
|----------|---------|---------|
| **Atomicity** | All or nothing — a transaction either completes fully or rolls back entirely | Bank transfer: debit from A AND credit to B. Both succeed or both fail. |
| **Consistency** | Data moves from one valid state to another. Constraints are never violated. | Can't transfer more money than available balance. |
| **Isolation** | Concurrent transactions don't interfere with each other. | Two people booking the last seat — only one succeeds. |
| **Durability** | Once committed, data survives crashes (written to disk). | After successful transfer, even a power outage preserves the data. |

---

**111. What is normalization? Explain 1NF, 2NF, 3NF.**

Normalization removes **data redundancy and anomalies** by organizing data into related tables.

| Form | Rule | Example Violation |
|------|------|-------------------|
| **1NF** | Atomic values only (no arrays/repeating groups in a column) | `skills = "Java, React"` → split into separate rows or a new table |
| **2NF** | 1NF + no partial dependency (every non-key column depends on the FULL primary key) | In a composite key (studentId, courseId) → studentName depends only on studentId → move to Students table |
| **3NF** | 2NF + no transitive dependency (non-key column shouldn't depend on another non-key column) | `zipCode → city` — city depends on zipCode, not on the primary key → move to a separate table |

**In practice**: Most apps aim for 3NF. Sometimes intentional **denormalization** is done for read performance (caching, reporting).

---

**112. What are indexes? When would you NOT use an index?**

An index is a **data structure** (usually B-tree) that speeds up lookups — like a book's table of contents.

```sql
CREATE INDEX idx_email ON users(email);  -- O(log n) lookups instead of O(n) scan
```

**When NOT to use**:
- **Small tables**: Full scan is fast enough; index overhead isn't worth it.
- **Frequently updated columns**: Every INSERT/UPDATE must also update the index — slows down writes.
- **Low-cardinality columns**: Boolean or gender columns have very few distinct values — index doesn't help much.
- **Columns rarely used in WHERE/JOIN**: Indexes only help queried columns.

**Trade-off**: Indexes speed up reads but slow down writes and consume disk space.

---

**113. What is the difference between `INNER JOIN`, `LEFT JOIN`, `RIGHT JOIN`?**

Given tables `Users` and `Orders`:

| Join | Returns |
|------|---------|
| **INNER JOIN** | Only rows that have matches in BOTH tables. User with no orders? Excluded. |
| **LEFT JOIN** | All rows from LEFT table + matched rows from RIGHT. User with no orders? Included (with NULL for order columns). |
| **RIGHT JOIN** | All rows from RIGHT table + matched rows from LEFT. Order with deleted user? Included (with NULL for user columns). |
| **FULL OUTER JOIN** | All rows from BOTH tables. Unmatched rows have NULLs. |

```sql
-- INNER: only users who have orders
SELECT * FROM users INNER JOIN orders ON users.id = orders.user_id;

-- LEFT: all users, whether they have orders or not
SELECT * FROM users LEFT JOIN orders ON users.id = orders.user_id;
```

---

**114. What is a primary key vs foreign key vs unique key?**

| Feature | Primary Key | Foreign Key | Unique Key |
|---------|-------------|-------------|------------|
| **Purpose** | Uniquely identifies each row | References a primary key in another table | Ensures no duplicate values |
| **NULLs** | Not allowed | Allowed | Allowed (one NULL typically) |
| **Per table** | Only one | Can have many | Can have many |
| **Index** | Automatically indexed (clustered) | Not auto-indexed (should be) | Automatically indexed |
| **Example** | `user_id` in Users | `user_id` in Orders → references Users | `email` in Users |

In my ITS project:
- `user_id`, `issue_id`, `project_id` = primary keys.
- `email` = unique key.
- `project_id` in Issue, `projectOwner` in Project = effectively foreign keys (enforced at application level since different databases).
