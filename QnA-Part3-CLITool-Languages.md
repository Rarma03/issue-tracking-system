# Part 3: CLI Tool + Languages (Q59–83)

---

## Real-Time Search Suggestion CLI Tool (C++ / Trie)

**59. What is a Trie data structure? Why did you choose it over a hash map for suggestions?**

A **Trie** (prefix tree) is a tree where each node represents a character, and paths from root to leaf form words.

**Why Trie over HashMap**:
- **Prefix search**: A HashMap can only look up exact keys (`O(1)`). A Trie can find all words starting with a prefix efficiently — essential for "type-ahead" suggestions.
- With a HashMap, to find all words starting with "app", you'd have to iterate ALL keys (`O(n)`). With a Trie, you traverse to the "app" node and collect all children — much faster.
- Trie also gives **sorted suggestions** naturally (if children are ordered).

---

**60. What is the time complexity of insert and search in your Trie?**

| Operation | Time Complexity | Explanation |
|-----------|----------------|-------------|
| **Insert** | `O(L)` | L = length of the word. Traverse/create one node per character. |
| **Search exact** | `O(L)` | Traverse L nodes, check if last node is marked as end-of-word. |
| **Prefix search** | `O(L + K)` | L to reach the prefix node, K = total characters in all matching words below it. |

Space complexity: `O(N × L × A)` where N = number of words, L = avg length, A = alphabet size (26 for lowercase English).

---

**61. How do you generate all suggestions for a given prefix? What traversal do you use?**

1. **Traverse** the Trie following the prefix characters (e.g., "ap" → root → 'a' → 'p').
2. If the prefix node doesn't exist, return empty — no words with that prefix.
3. From the prefix node, do a **DFS (depth-first search)** collecting all complete words:
   - At each node, if `isEndOfWord == true`, add the current path to results.
   - Recurse into all non-null children.
4. Return the collected words.

DFS is preferred over BFS here because it naturally builds the word character by character as you go deeper.

---

**62. What are `_kbhit()` and `_getch()`? Why did you need them instead of `cin`?**

These are Windows-specific functions from `<conio.h>`:

- **`_kbhit()`**: Returns `true` if a key has been pressed (non-blocking check). Unlike `cin`, it doesn't wait for Enter.
- **`_getch()`**: Reads a single character immediately without waiting for Enter and without echoing it to the screen.

**Why needed**: `cin` waits for the user to press Enter — useless for real-time suggestions. I needed to capture each keypress instantly, update the prefix, query the Trie, and display suggestions live. `_kbhit` + `_getch` give that character-by-character input.

---

**63. How did you implement file-based persistence? What format did you store the data in?**

- On program exit, I write all words from the Trie to a text file — one word per line.
- On program start, I read the file line by line and insert each word into the Trie.
- This way, previously searched/added words persist across sessions.

Simple but effective. For a larger dataset, I'd use a binary format or a database (SQLite).

---

**64. How would you optimize this for a dictionary with millions of words?**

- **Compressed Trie (Radix Tree)**: Merge single-child chains into one node (e.g., "tion" as one node instead of 4). Reduces memory significantly.
- **Ternary Search Tree**: Uses less memory than a standard Trie (3 pointers per node vs 26).
- **Limit suggestions**: Only return top-K suggestions (by frequency/popularity), not all matches.
- **Lazy loading**: Don't load the entire dictionary into memory — use memory-mapped files or a database with prefix queries.
- **Frequency-based ranking**: Store word frequency, return most common words first.

---

**65. Can your Trie handle deletion of words? How?**

Yes. To delete a word:
1. Traverse to the last character of the word.
2. Mark `isEndOfWord = false`.
3. If the node has no children, delete it and backtrack upward, deleting parent nodes that also have no other children and aren't end-of-word.

Time complexity: `O(L)` — same as insert.

---

## Technical Skills — Languages

### C++

**66. What are the differences between C++ and Java in terms of memory management?**

| Aspect | C++ | Java |
|--------|-----|------|
| **Management** | Manual (`new`/`delete`) | Automatic (Garbage Collector) |
| **Pointers** | Yes, direct memory access | No raw pointers (references only) |
| **Memory leaks** | Developer's responsibility | GC handles it (mostly) |
| **Stack vs Heap** | Developer controls | JVM decides |
| **Destructors** | Explicit (`~ClassName`) | `finalize()` (deprecated), try-with-resources |
| **Smart pointers** | `unique_ptr`, `shared_ptr` (C++11) | Not needed |

C++ gives more control but more risk. Java trades control for safety.

---

**67. Explain pointers vs references in C++.**

| Feature | Pointer | Reference |
|---------|---------|-----------|
| **Syntax** | `int* p = &x;` | `int& r = x;` |
| **Nullable** | Yes (`nullptr`) | No — must be initialized |
| **Reassignable** | Yes (`p = &y;`) | No — bound once |
| **Arithmetic** | Yes (`p++`, `p+3`) | No |
| **Dereferencing** | Explicit (`*p`) | Implicit (use `r` directly) |
| **Size** | Holds a memory address | An alias, no extra memory |

**Rule of thumb**: Use references when you can, pointers when you must (dynamic allocation, optional values, arrays).

---

**68. What is RAII? How does C++ manage resource cleanup?**

**RAII (Resource Acquisition Is Initialization)**: A C++ idiom where resources (memory, files, sockets) are tied to object lifetimes. When the object goes out of scope, its destructor automatically releases the resource.

```cpp
{
    std::ifstream file("data.txt");  // resource acquired in constructor
    // use file...
}  // file goes out of scope → destructor called → file closed automatically
```

Smart pointers follow RAII:
- `unique_ptr` — sole ownership, deletes on destruction.
- `shared_ptr` — reference counting, deletes when count reaches 0.

This eliminates most manual `delete` calls and prevents leaks.

---

**69. What STL containers have you used? When would you use `map` vs `unordered_map`?**

Used: `vector`, `string`, `map`, `unordered_map`, `set`, `queue`, `stack`, `priority_queue`, `pair`.

| Feature | `map` | `unordered_map` |
|---------|-------|-----------------|
| **Underlying** | Red-Black Tree | Hash Table |
| **Order** | Keys sorted | No order |
| **Lookup** | `O(log n)` | `O(1)` average, `O(n)` worst |
| **Use when** | Need sorted keys, range queries | Need fastest lookup, order doesn't matter |

**Example**: For counting character frequencies → `unordered_map`. For storing data that needs to be iterated in sorted order → `map`.

---

### Java

**70. What is the difference between JDK, JRE, and JVM?**

- **JVM (Java Virtual Machine)**: Executes Java bytecode. Platform-specific (different JVM for Windows/Linux/Mac).
- **JRE (Java Runtime Environment)**: JVM + standard libraries (java.lang, java.util, etc.). Enough to **run** Java programs.
- **JDK (Java Development Kit)**: JRE + development tools (javac compiler, debugger, jar tool). Needed to **develop** Java programs.

`JDK ⊃ JRE ⊃ JVM`

In my Dockerfile, I used `eclipse-temurin:17-jre-alpine` — only JRE since I just need to run the compiled JAR, not compile code.

---

**71. Explain Java Collections Framework — List vs Set vs Map.**

| Interface | Duplicates | Order | Example |
|-----------|-----------|-------|---------|
| **List** | Allowed | Insertion order | `ArrayList`, `LinkedList` |
| **Set** | Not allowed | No guaranteed order (`HashSet`), sorted (`TreeSet`) | `HashSet`, `TreeSet` |
| **Map** | Keys unique, values can duplicate | No guaranteed order (`HashMap`), sorted (`TreeMap`) | `HashMap`, `TreeMap` |

**When to use**:
- `List` — ordered collection with index access (like an array that grows).
- `Set` — unique elements, fast `contains()` check.
- `Map` — key-value pairs, fast lookup by key.

---

**72. What are Java Streams? Have you used them?**

Streams provide a **functional, pipeline-based** way to process collections.

```java
List<String> names = users.stream()
    .filter(u -> u.getRoleId() == 0)       // keep only project owners
    .map(User::getName)                     // extract names
    .sorted()                               // sort alphabetically
    .collect(Collectors.toList());           // collect into a List
```

**Key concepts**: `filter`, `map`, `reduce`, `collect`, `forEach`. Streams are **lazy** (operations execute only when a terminal operation like `collect` is called) and can be **parallelized** (`parallelStream()`).

Yes, I've used them in DSA practice and service layer code for filtering and transforming data.

---

**73. What is the difference between `==` and `.equals()` in Java?**

- **`==`**: Compares **references** (memory addresses). Are these the same object?
- **`.equals()`**: Compares **values** (content). Do these objects have the same content?

```java
String a = new String("hello");
String b = new String("hello");
a == b;      // false — different objects in memory
a.equals(b); // true — same content
```

**Gotcha**: For `Integer`, `==` works for values -128 to 127 (cached) but fails for larger values. Always use `.equals()` for object comparison.

---

**74. What are checked vs unchecked exceptions?**

| Type | Checked | Unchecked |
|------|---------|-----------|
| **Checked at** | Compile time | Runtime |
| **Must handle** | Yes (`try-catch` or `throws`) | No (optional) |
| **Extends** | `Exception` | `RuntimeException` |
| **Examples** | `IOException`, `SQLException` | `NullPointerException`, `ArrayIndexOutOfBoundsException` |

In my ITS project, I used **unchecked exceptions** (extending `RuntimeException`):
- `UserNotFoundException`
- `AccessDeniedException`
- `AuthenticationFailedException`

These are caught by the `@RestControllerAdvice` GlobalExceptionHandler and converted to proper HTTP responses.

---

**75. What is garbage collection in Java? How does it differ from C++?**

**Java GC**: The JVM automatically identifies and reclaims objects that are no longer reachable (no references pointing to them). It runs in the background periodically.

**GC process**: Mark (find reachable objects) → Sweep (delete unreachable) → Compact (defragment heap).

**Generations**: Objects start in **Young Gen** (short-lived, collected frequently via Minor GC). Survivors move to **Old Gen** (collected less frequently via Major GC).

**vs C++**: C++ has no GC — developers manually `delete` objects or use smart pointers (RAII). More control, but memory leaks are possible if you forget to free.

---

### Python

**76. What have you used Python for? Scripting, DSA, or projects?**

Primarily for **DSA problem solving** (some problems on Leetcode/Codeforces) and **scripting** (automation, data processing). Python's concise syntax makes it great for quick prototyping and competitive programming when speed of writing matters. I haven't built a full project in Python but I'm comfortable with the language fundamentals.

---

**77. What is the difference between a list and a tuple?**

| Feature | List | Tuple |
|---------|------|-------|
| **Mutability** | Mutable (can modify) | Immutable (can't modify after creation) |
| **Syntax** | `[1, 2, 3]` | `(1, 2, 3)` |
| **Performance** | Slightly slower | Slightly faster (immutable = optimized) |
| **Use case** | Data that changes (shopping cart) | Fixed data (coordinates, RGB, DB rows) |
| **Hashable** | No (can't be dict key) | Yes (can be dict key or set element) |

---

**78. How does Python handle memory management?**

- **Reference counting**: Each object tracks how many references point to it. When the count drops to 0, the memory is freed immediately.
- **Garbage collector**: Handles **circular references** (A → B → A). The `gc` module periodically checks for cycles and breaks them.
- **Memory pool**: Python uses a private heap. Small objects (<512 bytes) are managed by Python's **PyMalloc** allocator for efficiency.
- **Everything is an object** — even integers and strings have reference counts and metadata overhead.

---

### JavaScript

**79. Explain `var` vs `let` vs `const`.**

| Feature | `var` | `let` | `const` |
|---------|-------|-------|---------|
| **Scope** | Function-scoped | Block-scoped | Block-scoped |
| **Hoisting** | Hoisted (initialized as `undefined`) | Hoisted (but in Temporal Dead Zone) | Hoisted (TDZ) |
| **Re-declaration** | Allowed | Not allowed | Not allowed |
| **Re-assignment** | Yes | Yes | No |

```javascript
if (true) {
    var x = 1;    // accessible outside this block
    let y = 2;    // only inside this block
    const z = 3;  // only inside this block, can't reassign
}
console.log(x); // 1
console.log(y); // ReferenceError
```

**Best practice**: Use `const` by default, `let` when you need to reassign, never use `var`.

---

**80. What are closures? Give an example.**

A **closure** is a function that remembers the variables from its outer scope even after that outer function has finished executing.

```javascript
function counter() {
    let count = 0;            // outer variable
    return function() {        // inner function (closure)
        count++;
        return count;
    };
}

const increment = counter();
increment(); // 1
increment(); // 2
increment(); // 3
// count is "closed over" — private, only accessible via increment()
```

**Use cases**: Data privacy (module pattern), callbacks, event handlers, partial application, memoization.

---

**81. What is the event loop in JavaScript? How does async/await work?**

JavaScript is **single-threaded** but handles async operations via the **event loop**:

1. **Call Stack**: Executes synchronous code, one function at a time.
2. **Web APIs**: Browser handles async tasks (setTimeout, fetch, DOM events) separately.
3. **Callback Queue**: When an async task completes, its callback is pushed here.
4. **Event Loop**: Continuously checks — if the call stack is empty, it picks the next callback from the queue and pushes it onto the stack.

**Microtask Queue** (Promises, async/await) has higher priority than the Callback Queue (setTimeout).

**async/await**: Syntactic sugar over Promises.
```javascript
async function fetchData() {
    const response = await fetch('/api/data');  // pauses here until resolved
    const data = await response.json();
    return data;
}
```
`await` pauses the function execution (not the thread) and resumes when the Promise resolves. Under the hood, it's still using the event loop + microtask queue.

---

**82. What is the difference between `==` and `===`?**

- **`==` (loose equality)**: Converts types before comparing. `"5" == 5` → `true`.
- **`===` (strict equality)**: No type conversion. `"5" === 5` → `false`.

```javascript
0 == false;    // true  (false → 0)
0 === false;   // false (number vs boolean)
null == undefined;   // true
null === undefined;  // false
```

**Always use `===`** to avoid unexpected type coercion bugs.

---

**83. What are Promises? How do they differ from callbacks?**

A **Promise** represents a future value — something that will resolve or reject eventually.

```javascript
// Callback style (callback hell)
getUser(id, (user) => {
    getOrders(user.id, (orders) => {
        getDetails(orders[0].id, (details) => { ... });
    });
});

// Promise style (chainable)
getUser(id)
    .then(user => getOrders(user.id))
    .then(orders => getDetails(orders[0].id))
    .catch(err => console.error(err));
```

| Feature | Callbacks | Promises |
|---------|-----------|---------|
| **Readability** | Nested (callback hell) | Flat chain |
| **Error handling** | Manual in each callback | Single `.catch()` |
| **Composability** | Hard | `Promise.all()`, `Promise.race()` |
| **Return value** | Nothing | Returns a Promise (chainable) |

Promises are the foundation of `async/await`.
