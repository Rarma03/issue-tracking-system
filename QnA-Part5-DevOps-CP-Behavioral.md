# Part 5: DevOps & Cloud + Competitive Programming + Behavioral (Q115–153)

---

## DevOps & Cloud

### AWS

**115. What AWS services have you used? Explain each one briefly.**

| Service | What I Used It For |
|---------|-------------------|
| **EC2** | Virtual servers — deployed my microservices as Docker containers on EC2 instances |
| **RDS** | Managed MySQL — hosts 3 databases (users, issues, projects) with automatic backups and patching |
| **S3** | Object storage — stores uploaded images/files in Campus-Connect |
| **CodeBuild** | CI/CD — builds JAR, creates Docker image, pushes to ECR on code push |
| **ECR** | Docker image registry — stores my built Docker images |

---

**116. What is EC2? How did you configure and deploy your services on it?**

**EC2 (Elastic Compute Cloud)**: Virtual machines in the cloud. You choose the OS, CPU, RAM, storage.

**My setup**:
1. Launched an EC2 instance (Amazon Linux 2, t2.micro for free tier).
2. SSH'd in, installed Docker and Java 17.
3. Pulled Docker images from ECR.
4. Ran each service: `docker run -d -p 8081:8081 <image>`.
5. Configured **Security Groups** — opened ports 8081-8086 and 8761 for the services.
6. Eureka runs on the same (or another) EC2 instance. All services point to its public IP.

---

**117. What is RDS? Why use it instead of installing MySQL directly on EC2?**

**RDS (Relational Database Service)**: AWS-managed database. You get a MySQL (or Postgres, etc.) instance without managing the server.

| Aspect | RDS | MySQL on EC2 |
|--------|-----|--------------|
| **Backups** | Automatic daily snapshots | Manual setup |
| **Patching** | AWS handles OS + DB patches | You do it |
| **High Availability** | Multi-AZ with one toggle | Manual replication setup |
| **Scaling** | Resize with a click | Migrate to bigger instance manually |
| **Monitoring** | CloudWatch built-in | Install monitoring tools yourself |
| **Cost** | Slightly higher | Cheaper but more effort |

**Why I chose RDS**: I didn't want to manage database backups, patching, or worry about data loss. My connection string points to `aws-db-rds-its-instance.czm1pbvxqeq4.us-east-1.rds.amazonaws.com`.

---

**118. What is S3? What are buckets and objects?**

**S3 (Simple Storage Service)**: Scalable object storage with 99.999999999% (11 nines) durability.

- **Bucket**: A container for objects (like a top-level folder). Globally unique name. Example: `gs-campus-connect-uploads`.
- **Object**: A file + metadata. Identified by a key (path): `uploads/profile/user123.jpg`.
- **URL**: `https://bucket-name.s3.amazonaws.com/key`.

Features I used: Upload via AWS SDK (`PutObject`), serve images via S3 URLs, IAM permissions for secure access.

---

**119. What is AWS CodeBuild? How does it fit into CI/CD?**

**CodeBuild**: Fully managed build service. No servers to maintain — it spins up a build environment, runs your commands, and shuts down.

**My CI/CD flow**:
1. Push code to GitHub.
2. CodeBuild triggers (via webhook or CodePipeline).
3. `buildspec.yml` runs:
   - `mvn clean install` → builds the JAR.
   - `docker build` → creates Docker image.
   - `docker push` → pushes to ECR.
4. ECR now has the latest image, ready for deployment.

For full CI/CD, I'd add **CodeDeploy** or **ECS** to automatically pull the new image and restart the service.

---

**120. What is the difference between ECR, ECS, and EC2 for container deployment?**

| Service | Role | Analogy |
|---------|------|---------|
| **ECR** (Elastic Container Registry) | Docker image storage | Like Docker Hub but private and AWS-native |
| **ECS** (Elastic Container Service) | Container orchestration | Runs and manages your containers (like a simplified Kubernetes) |
| **EC2** | Virtual machines | The raw server where containers actually run |

**Flow**: Build image → Push to **ECR** → **ECS** pulls from ECR and runs it on **EC2** (or Fargate for serverless).

In my project, I push to ECR via CodeBuild. For deployment, I manually pull and run on EC2. With ECS, this would be automated.

---

### Docker

**121. What is Docker? What problem does it solve?**

Docker packages an application with **all its dependencies** into a **container** — a lightweight, isolated environment that runs consistently everywhere.

**Problem it solves**: "It works on my machine!" A Java 17 app built on Ubuntu might fail on Amazon Linux due to missing libraries. Docker bundles the JRE, the JAR, and all dependencies into one image. Run the same image on any machine → same behavior.

---

**122. What is the difference between a Docker image and a container?**

| Concept | Image | Container |
|---------|-------|-----------|
| **What** | Blueprint/template | Running instance of an image |
| **State** | Immutable (read-only) | Mutable (has a writable layer) |
| **Analogy** | Class in OOP | Object (instance of a class) |
| **Created by** | `docker build` + Dockerfile | `docker run <image>` |
| **Stored** | Local registry or ECR/Docker Hub | In memory (running) or stopped |

You can create **many containers** from one image (like creating many objects from one class).

---

**123. Walk me through a Dockerfile — what do FROM, COPY, RUN, EXPOSE, CMD do?**

```dockerfile
FROM eclipse-temurin:17-jre-alpine      # Base image: Java 17 JRE on Alpine Linux
COPY target/user-service-v1.0.0.jar user-service-v1.0.0.jar   # Copy JAR into image
EXPOSE 8081                              # Document that this container listens on 8081
ENTRYPOINT ["java","-jar","user-service-v1.0.0.jar"]    # Run command when container starts
```

| Instruction | Purpose |
|-------------|---------|
| **FROM** | Base image to build on. Every Dockerfile starts here. |
| **COPY** | Copy files from host to image filesystem. |
| **RUN** | Execute a command during image build (install packages, etc.). |
| **EXPOSE** | Documentation — tells readers which port the app uses. Doesn't actually publish it. |
| **CMD** | Default command when container starts. Can be overridden. |
| **ENTRYPOINT** | Like CMD but cannot be easily overridden. Used for the main executable. |

---

**124. What is Docker Compose? Did you use it for your microservices?**

Docker Compose lets you define and run **multi-container applications** in a single YAML file.

```yaml
version: '3'
services:
  eureka:
    image: its-eureka:latest
    ports: ["8761:8761"]
  user-service:
    image: its-user:latest
    ports: ["8081:8081"]
    depends_on: [eureka]
  api-gateway:
    image: its-gateway:latest
    ports: ["8086:8086"]
    depends_on: [eureka]
```

Run all services with one command: `docker-compose up`.

I didn't use Compose in production — I ran containers individually on EC2. But for local development, Compose would simplify starting all 5 services at once.

---

**125. How do containers on the same host communicate with each other?**

Docker creates a default **bridge network**. Containers on the same bridge can communicate using:
- **Container name** as hostname (with user-defined networks): `http://user-service:8081`.
- **Host ports**: If ports are published (`-p 8081:8081`), other containers can use `host.docker.internal:8081`.

In my setup, since I use Eureka, containers register with their IP and other services discover them through Eureka — they don't need to know each other's container names directly.

---

### Git

**126. What is the difference between `git merge` and `git rebase`?**

Both integrate changes from one branch into another.

| Aspect | `git merge` | `git rebase` |
|--------|-------------|--------------|
| **What it does** | Creates a merge commit combining both branches | Replays your commits on top of the target branch |
| **History** | Preserves full history (non-linear, shows merge points) | Clean, linear history |
| **Merge commit** | Yes | No |
| **Safe for shared branches** | Yes | No — rewrites commit hashes |

```
merge:  A--B--C--M      (M = merge commit)
             \  /
              D--E

rebase: A--B--C--D'--E'  (linear, D and E replayed)
```

**My practice**: `merge` for shared branches (main, develop). `rebase` for local feature branches before opening a PR — gives clean linear history.

---

**127. What is a merge conflict? How do you resolve it?**

A merge conflict occurs when **two branches modify the same line(s)** in the same file, and Git can't auto-merge.

```
<<<<<<< HEAD
int port = 8081;
=======
int port = 8082;
>>>>>>> feature-branch
```

**Resolution**:
1. Open the conflicted file.
2. Decide which change to keep (or combine both).
3. Remove the conflict markers (`<<<<<<<`, `=======`, `>>>>>>>`).
4. Stage the resolved file: `git add file.java`.
5. Complete the merge: `git commit`.

**Prevention**: Communicate with team, pull frequently, keep branches short-lived.

---

**128. What branching strategy do you follow?**

For personal projects I use a simple strategy:
- **main**: Production-ready code.
- **develop**: Integration branch.
- **feature/xxx**: One branch per feature, branched from develop.
- Merge feature → develop → main (via PRs).

For team projects, I'd use **Git Flow** or **GitHub Flow** depending on the release cadence.

---

**129. What is `git stash` and when would you use it?**

`git stash` **temporarily saves uncommitted changes** and cleans your working directory.

```bash
git stash           # save changes
git checkout main   # switch branches (clean working directory)
# do work on main...
git checkout feature
git stash pop       # restore saved changes
```

**Use cases**: 
- Need to switch branches but have uncommitted work.
- Want to pull latest changes on a clean working tree.
- Testing something quickly without committing WIP code.

---

### CI/CD

**130. What is CI/CD? What's the difference between Continuous Integration and Continuous Deployment?**

| Concept | What it means |
|---------|---------------|
| **CI (Continuous Integration)** | Developers merge code frequently → automated build + tests run on every push. Catches bugs early. |
| **CD (Continuous Delivery)** | Code is always in a deployable state. Deployment to production requires manual approval. |
| **CD (Continuous Deployment)** | Every passing build is automatically deployed to production. No manual step. |

**Pipeline**: Code push → Build → Test → (Approve) → Deploy.

---

**131. Describe your CI/CD pipeline end to end.**

1. **Push** code to GitHub.
2. **AWS CodeBuild** triggers via webhook.
3. **Pre-build**: `mvn clean install -DskipTests` → builds the JAR. Logs into ECR.
4. **Build**: `docker build` → creates Docker image from the JAR. Tags with build ID + `latest`.
5. **Post-build**: `docker push` → pushes image to ECR. Generates `imagedefinitions.json`.
6. **Deploy (manual)**: SSH into EC2, pull the new image from ECR, stop the old container, start the new one.

For full automation, I'd add **ECS** to automatically pick up the new image from ECR and rolling-restart the service.

---

## Awards & Competitive Programming

**132. You've solved 1000+ DSA problems — what topics are you strongest in?**

Strongest topics:
- **Arrays/Strings**: Two pointers, sliding window, prefix sums.
- **Dynamic Programming**: 1D/2D DP, knapsack variants, LIS, interval DP.
- **Graphs**: BFS, DFS, Dijkstra, topological sort, union-find.
- **Trees**: BST operations, LCA, tree DP.
- **Binary Search**: On answers, on monotonic functions.

I practice across Leetcode (Knight rating 1954), Codeforces (Specialist 1435), and Codechef (3-star 1700).

---

**133. What's your approach when you see a new problem? Walk me through your thought process.**

1. **Read carefully** — understand input/output, constraints (n ≤ 10^5 means O(n log n) or better).
2. **Identify pattern** — does it look like sliding window? DP? Graph traversal? Greedy?
3. **Think of brute force** first — understand the correct answer, even if it's slow.
4. **Optimize** — can I sort? Use a hash map? Binary search? DP?
5. **Dry run** — trace through 2-3 examples (including edge cases: empty, single element, max values).
6. **Code** — write clean, concise code.
7. **Test** — run on examples, then edge cases.
8. **Debug** — if WA, add print statements or trace the logic manually.

---

**134. Explain a hard problem you solved recently. What approach did you use?**

*(Tailor this to a problem you actually solved. Template answer:)*

"I solved a problem that required finding the minimum cost to connect all cities with roads (Minimum Spanning Tree variant). The constraints were n ≤ 10^5, so I couldn't use brute force.

Approach: Used **Kruskal's algorithm** — sorted all edges by cost, then used **Union-Find (Disjoint Set Union)** with path compression and rank optimization to greedily add edges without forming cycles. Time complexity: O(E log E) for sorting + O(E × α(V)) for union-find operations.

The tricky part was handling duplicate edge weights and ensuring I didn't create cycles. The DSU made cycle detection O(1) amortized."

---

**135. What is time complexity vs space complexity? Give examples.**

- **Time complexity**: How the runtime grows with input size.
- **Space complexity**: How the memory usage grows with input size.

| Algorithm | Time | Space |
|-----------|------|-------|
| Linear search | O(n) | O(1) |
| Binary search | O(log n) | O(1) |
| Merge sort | O(n log n) | O(n) |
| HashMap lookup | O(1) avg | O(n) |
| BFS on graph | O(V + E) | O(V) |
| DP with 2D table | O(n × m) | O(n × m) |

**Trade-off**: Often you can reduce time by using more space (hash maps, memoization) or reduce space at the cost of time.

---

**136. When would you use Dynamic Programming vs Greedy?**

| Aspect | DP | Greedy |
|--------|-----|--------|
| **Makes** | All possible choices, picks optimal | Locally optimal choice at each step |
| **Guarantees** | Global optimum (always) | Global optimum (only if greedy property holds) |
| **Overlapping subproblems** | Yes (memoizes results) | No need |
| **Example** | 0/1 Knapsack (can't split items) | Fractional Knapsack (can split) |
| **Time** | Usually higher (polynomial) | Usually faster |

**Rule**: If taking the locally best choice at each step gives the globally best answer → Greedy. Otherwise → DP.

**Greedy**: Activity selection, Huffman coding, Kruskal's MST.
**DP**: Longest Common Subsequence, Edit Distance, 0/1 Knapsack.

---

**137. Explain any graph algorithm you've implemented — BFS, DFS, Dijkstra.**

**Dijkstra** (shortest path from source to all vertices in a weighted graph):

1. Initialize distances: `dist[source] = 0`, all others = ∞.
2. Use a **min-heap** (priority queue) — always process the node with smallest distance.
3. For the current node, check all neighbors: if `dist[current] + edge_weight < dist[neighbor]`, update and push to heap.
4. Repeat until heap is empty.

```
Time: O((V + E) log V) with min-heap
Space: O(V + E) for adjacency list + O(V) for distances
```

**Limitation**: Doesn't work with negative edge weights → use Bellman-Ford instead.

---

**138. What data structure would you use for [specific scenario]? Why?**

Common scenarios:
| Scenario | Data Structure | Why |
|----------|---------------|-----|
| Fast lookup by key | HashMap | O(1) average |
| Maintain sorted order | TreeMap / TreeSet | O(log n) operations, sorted iteration |
| FIFO processing | Queue | BFS, task scheduling |
| LIFO / undo | Stack | DFS, expression evaluation |
| Priority processing | Priority Queue (Heap) | Dijkstra, top-K problems |
| Prefix search | Trie | Autocomplete, dictionary |
| Disjoint sets | Union-Find | Connected components, Kruskal's |
| Range queries | Segment Tree / BIT | Sum/min/max in a range with updates |

---

**139. You're a Knight on Leetcode — what's your contest strategy?**

1. **Read all 4 problems** briefly first (30 seconds each) — identify easy wins.
2. **Solve Q1 and Q2 fast** (< 10 min combined) — these are usually easy/medium.
3. **Q3**: Spend 15-20 min. Usually medium-hard. If stuck, move to Q4.
4. **Q4**: Hard problem. Read and think for 5 min — if I see the approach, code it. If not, go back to Q3.
5. **Avoid debugging rabbit holes** — if stuck > 5 min on a bug, re-read the problem statement (often misunderstood).
6. **Edge cases first**: empty arrays, single elements, max constraints.

---

**140. What's the difference between competitive programming and real-world software engineering?**

| Aspect | Competitive Programming | Real-World Engineering |
|--------|------------------------|----------------------|
| **Goal** | Correct output as fast as possible | Maintainable, scalable, secure software |
| **Time** | Minutes per problem | Weeks/months per feature |
| **Code quality** | Short variable names, no docs | Clean code, documentation, tests |
| **Testing** | Hidden test cases judge correctness | You write your own tests |
| **Collaboration** | Solo (usually) | Team-based, code reviews, PRs |
| **Scope** | Algorithm + data structure | Architecture, infra, deployment, monitoring |

**CP gives you**: Strong algorithmic thinking, fast problem-solving, ability to optimize under constraints.
**Real-world needs more**: System design, communication, testing, debugging, maintainability.

Both are valuable — CP builds the foundation, engineering builds on top of it.

---

## Position of Responsibility

**141. As Placement Manager, how did you coordinate between companies and students?**

- Acted as the liaison between HRs and the student body.
- Collected company requirements (job descriptions, eligibility criteria, dates).
- Communicated opportunities to students via WhatsApp groups and email.
- Organized logistics: booked rooms, set up lab systems for online tests, ensured smooth check-in.
- Collected resumes, maintained a database of eligible students, and shared shortlists with companies.
- Followed up with HRs post-drive for results and offer letters.

---

**142. What was the biggest challenge you faced in placement coordination?**

Managing **scheduling conflicts** — when multiple companies wanted to visit on the same day, or students had exams during a drive. I resolved it by:
1. Maintaining a shared calendar with all stakeholders.
2. Negotiating alternate dates with HRs proactively.
3. Creating priority lists so students could plan which drives to focus on.

---

**143. How did you handle a situation where a company cancelled or reduced offers?**

It happened once where a company reduced their intake after the drive. I:
1. Immediately informed affected students transparently.
2. Reached out to the HR to understand the reason and negotiate.
3. Connected those students with upcoming drives and other companies.
4. Used it as feedback to diversify the company pool and not over-rely on one employer.

---

**144. As Head of Design, how did you balance technical and creative responsibilities?**

I allocated specific time blocks — weekdays for technical work (coding, events), weekends for design work (posters, branding). Used tools like Figma and Illustrator for quick turnarounds. Delegated simpler design tasks to junior members after training them, which also helped them grow. For events, I'd complete designs a week early to avoid last-minute clashes with technical prep.

---

**145. How did you measure the 30% increase in club participation?**

Compared **attendance records** and **registration counts**:
- Average attendance per event before my tenure: ~40 students.
- After organizing targeted workshops and tech events: ~52+ students.
- Also tracked **new member sign-ups** each semester — saw a 30% increase in club registrations year-over-year.

The metrics came from attendance sheets we maintained at each event and our registration Google Forms.

---

## Behavioral / General

**146. Tell me about yourself.**

"I'm Raj Verma, a B.Tech graduate in IT from SGSITS Indore with an 8.01 CGPA. I'm a full-stack developer with experience in MERN stack and Spring Boot microservices. I've built projects like GS Campus-Connect — a MERN app used by college students, and ITS — a microservices-based issue tracker using Spring Boot, Spring Cloud, AWS, and Docker.

I'm also deeply into competitive programming — Knight on Leetcode (1954 rating), 1000+ problems solved, and I share DSA content on my YouTube channel with 1K+ subscribers. In college, I served as Placement Manager and Head of Design for our coding club.

I'm passionate about building scalable backend systems and I'm looking for opportunities where I can contribute to engineering teams solving real-world problems."

---

**147. Why did you choose Information Technology as your branch?**

"I was drawn to IT because it combines software engineering fundamentals with practical applications. Unlike pure CS which can be more theoretical, IT gave me exposure to both — data structures and algorithms alongside web development, databases, and system design. It aligned with my goal of building real-world software products."

---

**148. What's a project you're most proud of and why?**

"The ITS — Issue Tracking System. It pushed me to learn microservices architecture from scratch — setting up Eureka, API Gateway, inter-service communication with Feign, Docker containerization, and AWS deployment. It wasn't just a CRUD app — I had to solve real distributed systems challenges like service discovery, cross-service authorization, cascade deletes across databases, and CI/CD pipelines. The architecture decisions I made (database per service, Gateway-level CORS, Feign routing through Gateway) taught me more than any course."

---

**149. Describe a time you faced a major technical blocker. How did you solve it?**

"When deploying ITS on AWS, my Feign clients stopped working. Locally, services called each other directly (`@FeignClient(name = "issue-service")`), but on EC2, services were on different machines and couldn't resolve names.

I debugged by checking Eureka's dashboard — services were registered. The issue was that Feign was trying to call `issue-service` directly instead of going through the Gateway. I changed all Feign clients to `@FeignClient(name = "api-gateway", path = "/api/issues")` — routing through the Gateway which already had correct routing and load balancing. This was a key lesson in how microservices communication changes when you move from local to distributed deployment."

---

**150. How do you learn new technologies? Give a recent example.**

"I follow a project-based approach. For Spring Cloud, I didn't just read documentation — I built the ITS project incrementally:
1. Started with a monolith.
2. Split into microservices.
3. Added Eureka for discovery.
4. Added API Gateway for routing.
5. Added Feign for inter-service calls.
6. Containerized with Docker.
7. Deployed to AWS.

Each step introduced a new concept that I learned by implementing and debugging. I also watch tech talks, read Spring's official guides, and use ChatGPT/Copilot for understanding complex topics."

---

**151. Where do you see yourself in 3-5 years?**

"In 3 years, I want to be a strong backend/full-stack engineer who can independently design and build scalable systems. I want to deepen my expertise in distributed systems, cloud architecture, and system design.

In 5 years, I'd like to be in a senior engineering or tech lead role — guiding architecture decisions, mentoring junior developers, and contributing to open-source projects. I also want to continue sharing knowledge through my YouTube channel and tech community."

---

**152. Why should we hire you?**

"Three reasons:
1. **Strong fundamentals**: 1000+ DSA problems, Knight on Leetcode — I can write efficient, optimized code.
2. **End-to-end project experience**: From frontend (React) to backend (Spring Boot microservices) to deployment (AWS, Docker, CI/CD) — I can contribute across the stack.
3. **Fast learner + builder**: I learned Spring Cloud and microservices by building a production-grade project from scratch. I don't just consume tutorials — I build and ship.

Plus, my competitive programming background means I can debug and optimize under pressure."

---

**153. Do you have any questions for us?**

Good questions to ask:
- "What does the tech stack look like for the team I'd be joining?"
- "What does a typical day look like for a developer on this team?"
- "How does your team handle code reviews and knowledge sharing?"
- "What are the biggest technical challenges the team is facing right now?"
- "What does the onboarding process look like for new engineers?"
- "How do you measure the success and growth of engineers on your team?"

*Never say "No, I don't have any questions." Always have 2-3 prepared.*
