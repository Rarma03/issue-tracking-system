# Part 1: GS Campus-Connect (Q1–20)

---

### Architecture & Design

**1. Walk me through the architecture of GS Campus-Connect. How did you structure the frontend and backend?**

It's a full-stack MERN application. The frontend is built with React and Tailwind CSS, deployed on Vercel. The backend is a Node.js + Express REST API connected to MongoDB Atlas. The frontend makes HTTP requests (via Axios/fetch) to Express API endpoints. File uploads go through Multer middleware to AWS S3. The folder structure follows MVC — routes, controllers, models, and middleware are in separate directories.

---

**2. Why did you choose the MERN stack for this project? Did you consider alternatives?**

MERN was ideal because:
- **JavaScript end-to-end** — one language across frontend, backend, and even DB queries (MongoDB uses JSON-like documents).
- **React** gives a component-based, reusable UI with fast rendering via Virtual DOM.
- **MongoDB** is schema-flexible — perfect for a project with varied data types (posts, resources, user profiles, job listings).
- **Express + Node.js** is lightweight and great for REST APIs with real-time potential.

I considered Django + React but chose MERN for consistency and faster development velocity.

---

**3. How did you organize your Express routes and folder structure?**

```
backend/
├── controllers/    # Business logic for each resource
├── models/         # Mongoose schemas (User, Post, Resource, etc.)
├── routes/         # Express Router files (userRoutes, postRoutes, etc.)
├── middleware/     # Auth middleware, Multer config, error handler
├── config/         # DB connection, AWS S3 config
└── server.js       # Entry point — app.listen, middleware setup
```

Each route file is mounted in `server.js` using `app.use('/api/users', userRoutes)`. Controllers handle the actual logic, keeping routes clean.

---

**4. How does data flow from the React frontend to MongoDB? Explain the full request lifecycle.**

1. User interacts with a React component (e.g., submits a form).
2. React calls an API endpoint via `fetch`/`axios` (e.g., `POST /api/posts`).
3. The request hits Express → passes through middleware (CORS, body-parser, auth).
4. The matching route handler calls the controller function.
5. The controller uses the Mongoose model to perform DB operations (e.g., `Post.create(data)`).
6. Mongoose sends the query to MongoDB Atlas over a TLS connection.
7. MongoDB returns the result → controller sends a JSON response → React updates state and re-renders.

---

### AWS S3 & File Handling

**5. How did you integrate Multer with AWS S3? Walk me through the upload flow.**

1. Installed `multer` and `@aws-sdk/client-s3` (or `multer-s3`).
2. Configured Multer storage to use S3 — set the bucket name, region, and access credentials (via environment variables).
3. When a user uploads a file, Multer intercepts the multipart form-data, streams it directly to S3.
4. S3 returns the file URL (or key), which I store in MongoDB alongside the post/resource metadata.
5. The frontend displays the file using the S3 URL.

---

**6. How did you handle file size limits and file type validation for uploads?**

- **File size**: Set `limits: { fileSize: 5 * 1024 * 1024 }` (5MB) in Multer config. Exceeding it returns a 413 error.
- **File type**: Used `fileFilter` to check MIME types — allowed `image/jpeg`, `image/png`, `application/pdf`. Rejected others with a custom error message.

---

**7. What S3 bucket policies did you configure? How did you handle access control?**

- Bucket is **private by default** — no public access.
- Configured IAM user with minimal permissions: `s3:PutObject`, `s3:GetObject`, `s3:DeleteObject` on the specific bucket only.
- Access credentials (Access Key ID + Secret) stored in `.env`, never committed to Git.
- For public-readable files like profile images, set the object ACL to `public-read` during upload.

---

**8. How did you generate and manage S3 pre-signed URLs (if used)?**

Pre-signed URLs give temporary, time-limited access to private S3 objects. I used `getSignedUrl()` from the AWS SDK with a 15-minute expiry for resources that shouldn't be permanently public (like uploaded study materials for authenticated users). The URL is generated on the backend and sent to the frontend on demand.

---

**9. What happens if an S3 upload fails midway? How did you handle errors?**

- Wrapped the S3 upload in a try-catch block.
- If S3 upload fails, the API returns a 500 error with a generic message (no internal details exposed).
- The MongoDB document is NOT created if the upload fails — I upload to S3 first, then save metadata only on success.
- On the frontend, the user sees an error toast and can retry.

---

### MongoDB & Data

**10. Why MongoDB Atlas over a self-hosted MongoDB or a relational database?**

- **MongoDB Atlas**: Zero server management, automatic backups, built-in scaling, free tier for development. I didn't want to manage a MongoDB instance on EC2.
- **MongoDB over SQL**: The data is semi-structured (posts with varying fields, nested comments, tags). MongoDB's flexible schema handles this naturally without migrations.

---

**11. How did you design your MongoDB schemas? Can you describe the collections and relationships?**

Key collections:
- **Users**: `{ name, email, password (hashed), profileImage, role }`
- **Posts**: `{ title, content, author (userId ref), category, tags, createdAt, comments[] }`
- **Resources**: `{ title, fileUrl (S3), uploadedBy (userId ref), type, bookmarks[] }`
- **Jobs**: `{ title, company, description, postedBy (userId ref), createdAt }`

Relationships are maintained via **referencing** (storing userId) rather than embedding, since users can have many posts and resources.

---

**12. How did you handle relationships between users, posts, and resources — embedding or referencing?**

**Referencing** for most relationships. For example, a Post stores `author: ObjectId(userId)` and I use `.populate('author')` in Mongoose to fetch user details when needed. This avoids data duplication — if a user updates their name, it reflects everywhere without updating every post.

**Embedding** only for small, bounded data like comments within a post (since comments are always accessed with the post and won't grow unboundedly in my use case).

---

**13. Did you use MongoDB indexing? On which fields and why?**

- `email` field on Users — indexed with `unique: true` for fast lookups during login and duplicate checking.
- MongoDB automatically indexes `_id` on every collection.
- For a production-scale app, I'd add indexes on `author` in Posts and `category` for filtered queries. In my current scale, these weren't bottlenecks.

---

### Features

**14. How does the virtual library module work? How do users upload and bookmark materials?**

- Users upload files (PDFs, notes) via a form → Multer sends to S3 → metadata (title, type, fileUrl, uploader) saved in MongoDB.
- Other users browse the library, filtered by type (PYQs, notes, etc.).
- Bookmarking: clicking bookmark adds the resource ID to the user's `bookmarks[]` array. The "My Bookmarks" page queries by those IDs.
- Reading: PDFs open in-browser via the S3 URL or an embedded viewer.

---

**15. How did you implement the community discussion feature? Real-time or regular CRUD?**

Regular CRUD — not real-time. Users create posts, others can comment. It's a standard request-response cycle. For real-time, I'd add WebSockets or Socket.io, but it wasn't necessary for the discussion forum use case. Users refresh to see new content.

---

**16. How did you handle authentication and user sessions?**

- Used JWT (JSON Web Tokens) for stateless authentication.
- On login, the server validates credentials, generates a JWT with the userId and role, and sends it to the frontend.
- Frontend stores the token (in localStorage or httpOnly cookie) and sends it in the `Authorization: Bearer <token>` header with every request.
- Backend middleware verifies the token before allowing access to protected routes.
- Passwords are hashed with `bcrypt` before storing in MongoDB.

---

**17. How did you deploy the frontend on Vercel? Any challenges with environment variables or CORS?**

- Connected the GitHub repo to Vercel → automatic builds on push to `main`.
- Environment variables (API base URL) set in Vercel dashboard, not in code.
- **CORS challenge**: Initially got blocked because the backend on a different domain didn't allow Vercel's origin. Fixed by adding `cors({ origin: 'https://gs-campus-connect.vercel.app' })` middleware in Express.

---

### General

**18. What was the most challenging part of building Campus-Connect?**

Integrating Multer with AWS S3 — handling multipart uploads, configuring IAM permissions correctly, and debugging permission errors (403s) when the bucket policy didn't match. Also, managing CORS between Vercel (frontend) and the backend deployed separately.

---

**19. How many users actively use it? How did you test it?**

It's used by students in my college. I tested it manually for all user flows (registration, uploads, bookmarking, etc.) and used Postman extensively for API testing. For production, I'd add automated tests with Jest for the backend and React Testing Library for the frontend.

---

**20. If you had to rebuild this project today, what would you do differently?**

- Use **TypeScript** for type safety on both frontend and backend.
- Add **automated testing** (unit + integration tests).
- Use **Redis** for session caching and rate limiting.
- Replace polling with **WebSockets** for real-time discussions.
- Use **Next.js** instead of plain React for SSR and better SEO.
- Add **rate limiting** and **input sanitization** to prevent abuse.
