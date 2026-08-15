# Interview Questions Based on Resume — Raj Verma

---

## 1. Project: GS Campus-Connect (MERN + AWS S3)

### Architecture & Design
1. Walk me through the architecture of GS Campus-Connect. How did you structure the frontend and backend?
2. Why did you choose the MERN stack for this project? Did you consider alternatives?
3. How did you organize your Express routes and folder structure?
4. How does data flow from the React frontend to MongoDB? Explain the full request lifecycle.

### AWS S3 & File Handling
5. How did you integrate Multer with AWS S3? Walk me through the upload flow.
6. How did you handle file size limits and file type validation for uploads?
7. What S3 bucket policies did you configure? How did you handle access control?
8. How did you generate and manage S3 pre-signed URLs (if used)?
9. What happens if an S3 upload fails midway? How did you handle errors?

### MongoDB & Data
10. Why MongoDB Atlas over a self-hosted MongoDB or a relational database?
11. How did you design your MongoDB schemas? Can you describe the collections and relationships?
12. How did you handle relationships between users, posts, and resources — embedding or referencing?
13. Did you use MongoDB indexing? On which fields and why?

### Features
14. How does the virtual library module work? How do users upload and bookmark materials?
15. How did you implement the community discussion feature? Real-time or regular CRUD?
16. How did you handle authentication and user sessions?
17. How did you deploy the frontend on Vercel? Any challenges with environment variables or CORS?

### General
18. What was the most challenging part of building Campus-Connect?
19. How many users actively use it? How did you test it?
20. If you had to rebuild this project today, what would you do differently?

---

## 2. Project: ITS — Issue Tracking System (Spring Boot Microservices)

### Microservices Architecture
21. Why did you choose a microservices architecture instead of a monolith for this project?
22. Explain the role of each of your 5 services. How do they communicate?
23. What is Netflix Eureka and why do you need a service registry?
24. How does Eureka service discovery work? What happens when a new service instance starts?
25. What if the Eureka server goes down — do your services still work?

### Spring Cloud
26. What is Spring Cloud and how did you use it in this project?
27. What is Spring Cloud Gateway? How is it different from Zuul or a simple reverse proxy like Nginx?
28. How did you configure routing in Spring Cloud Gateway? Show an example route.
29. What is load balancing in context of your Gateway? How does `lb://user-service` work?
30. What is OpenFeign? Why use it over RestTemplate or WebClient?
31. How does a Feign client resolve the target service URL? What role does Eureka play here?

### API Design & REST
32. How did you design your REST API endpoints? What naming conventions did you follow?
33. What HTTP methods did you use and for what operations?
34. How did you handle input validation in your APIs?
35. What status codes do your APIs return? How do you handle error responses?
36. You mentioned Swagger/OpenAPI — how did you set it up? What annotations did you use?

### Database Design
37. Why 3 separate databases instead of a single shared database?
38. What is the "database per service" pattern? What are its pros and cons?
39. How did you handle data consistency across services without a shared database?
40. Explain `spring.jpa.hibernate.ddl-auto=update` — would you use this in production?
41. How does the custom ID generator work (starting at 100, 1000, 10000)?

### Security & Authorization
42. How does your role-based access control work? What are the roles?
43. How does one service verify a user's role? Walk me through the inter-service authorization flow.
44. Why BCrypt for password encryption? How does BCrypt hashing work internally?
45. You don't have JWT or Spring Security — how do you maintain user sessions?
46. What would you add if you needed to implement JWT-based authentication?

### CORS & Gateway
47. Why did you need CORS configuration? What problem does it solve?
48. Where did you configure CORS — at the Gateway level or individual services?

### Docker & CI/CD
49. How did you containerize your services? Walk me through your Dockerfile.
50. How does your AWS CodeBuild pipeline work? What does the buildspec.yml do?
51. How did you deploy multiple microservices to EC2? Did you use Docker Compose?
52. How do services find each other after deployment on EC2?

### Cascading Operations
53. What happens when you delete a project? How are related issues handled?
54. How did you implement cascade delete across services without foreign keys?

### General
55. What was the hardest bug you faced in this project?
56. How did you test your microservices? Unit tests? Integration tests?
57. How would you add a new service (e.g., notification-service) to this system?
58. What are the drawbacks of your current architecture? What would you improve?

---

## 3. Project: Real-Time Search Suggestion CLI Tool (C++ / Trie)

59. What is a Trie data structure? Why did you choose it over a hash map for suggestions?
60. What is the time complexity of insert and search in your Trie?
61. How do you generate all suggestions for a given prefix? What traversal do you use?
62. What are `_kbhit()` and `_getch()`? Why did you need them instead of `cin`?
63. How did you implement file-based persistence? What format did you store the data in?
64. How would you optimize this for a dictionary with millions of words?
65. Can your Trie handle deletion of words? How?

---

## 4. Technical Skills — Languages

### C++
66. What are the differences between C++ and Java in terms of memory management?
67. Explain pointers vs references in C++.
68. What is RAII? How does C++ manage resource cleanup?
69. What STL containers have you used? When would you use `map` vs `unordered_map`?

### Java
70. What is the difference between JDK, JRE, and JVM?
71. Explain Java Collections Framework — List vs Set vs Map.
72. What are Java Streams? Have you used them?
73. What is the difference between `==` and `.equals()` in Java?
74. What are checked vs unchecked exceptions?
75. What is garbage collection in Java? How does it differ from C++?

### Python
76. What have you used Python for? Scripting, DSA, or projects?
77. What is the difference between a list and a tuple?
78. How does Python handle memory management?

### JavaScript
79. Explain `var` vs `let` vs `const`.
80. What are closures? Give an example.
81. What is the event loop in JavaScript? How does async/await work?
82. What is the difference between `==` and `===`?
83. What are Promises? How do they differ from callbacks?

---

## 5. Technical Skills — Frontend

### React
84. What is the Virtual DOM? How is it different from the real DOM?
85. Explain the component lifecycle in React (or hooks equivalent).
86. What is the difference between `useState` and `useEffect`?
87. How does React Router work? How did you handle routing in Campus-Connect?
88. What is prop drilling? How do you avoid it?
89. What is the difference between controlled and uncontrolled components?
90. How did you manage state in your React apps — Context API, Redux, or something else?

### HTML/CSS/Tailwind
91. What is the CSS box model?
92. How does Flexbox differ from CSS Grid?
93. Why Tailwind CSS over plain CSS or Bootstrap? What are the trade-offs?

---

## 6. Technical Skills — Backend & Databases

### Node.js / Express
94. What is Node.js? Is it single-threaded? How does it handle concurrency?
95. What is middleware in Express? Give examples you used.
96. How do you handle errors in Express — centralized error handling?
97. What is the difference between `app.use()` and `app.get()`?

### Spring Boot
98. What is Spring Boot? How is it different from Spring Framework?
99. What are Spring Boot Starters? Name some you used.
100. What is dependency injection? How does Spring implement it?
101. What annotations have you used? Explain `@RestController`, `@Service`, `@Repository`, `@Autowired`.
102. What is `application.properties` used for? How do you externalize configuration?
103. What is Spring Data JPA? How does it simplify database operations?
104. What is Hibernate? What's the difference between JPA and Hibernate?
105. What is Spring Boot Actuator and what endpoints does it expose?

### MongoDB
106. What is the difference between SQL and NoSQL databases?
107. When would you choose MongoDB over MySQL?
108. What is a MongoDB document? How is it different from a row in MySQL?
109. What are MongoDB aggregation pipelines?

### MySQL
110. What are ACID properties?
111. What is normalization? Explain 1NF, 2NF, 3NF.
112. What are indexes? When would you NOT use an index?
113. What is the difference between `INNER JOIN`, `LEFT JOIN`, `RIGHT JOIN`?
114. What is a primary key vs foreign key vs unique key?

---

## 7. Technical Skills — DevOps & Cloud

### AWS
115. What AWS services have you used? Explain each one briefly.
116. What is EC2? How did you configure and deploy your services on it?
117. What is RDS? Why use it instead of installing MySQL directly on EC2?
118. What is S3? What are buckets and objects?
119. What is AWS CodeBuild? How does it fit into CI/CD?
120. What is the difference between ECR, ECS, and EC2 for container deployment?

### Docker
121. What is Docker? What problem does it solve?
122. What is the difference between a Docker image and a container?
123. Walk me through a Dockerfile — what do FROM, COPY, RUN, EXPOSE, CMD do?
124. What is Docker Compose? Did you use it for your microservices?
125. How do containers on the same host communicate with each other?

### Git
126. What is the difference between `git merge` and `git rebase`?
127. What is a merge conflict? How do you resolve it?
128. What branching strategy do you follow?
129. What is `git stash` and when would you use it?

### CI/CD
130. What is CI/CD? What's the difference between Continuous Integration and Continuous Deployment?
131. Describe your CI/CD pipeline end to end.

---

## 8. Awards & Competitive Programming

132. You've solved 1000+ DSA problems — what topics are you strongest in?
133. What's your approach when you see a new problem? Walk me through your thought process.
134. Explain a hard problem you solved recently. What approach did you use?
135. What is time complexity vs space complexity? Give examples.
136. When would you use Dynamic Programming vs Greedy?
137. Explain any graph algorithm you've implemented — BFS, DFS, Dijkstra.
138. What data structure would you use for [specific scenario]? Why?
139. You're a Knight on Leetcode — what's your contest strategy?
140. What's the difference between competitive programming and real-world software engineering?

---

## 9. Position of Responsibility

141. As Placement Manager, how did you coordinate between companies and students?
142. What was the biggest challenge you faced in placement coordination?
143. How did you handle a situation where a company cancelled or reduced offers?
144. As Head of Design, how did you balance technical and creative responsibilities?
145. How did you measure the 30% increase in club participation?

---

## 10. Behavioral / General

146. Tell me about yourself.
147. Why did you choose Information Technology as your branch?
148. What's a project you're most proud of and why?
149. Describe a time you faced a major technical blocker. How did you solve it?
150. How do you learn new technologies? Give a recent example.
151. Where do you see yourself in 3-5 years?
152. Why should we hire you?
153. Do you have any questions for us?