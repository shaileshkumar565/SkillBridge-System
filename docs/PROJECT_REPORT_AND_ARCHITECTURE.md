# SkillBridge System — Project Report & Architecture Documentation

## 1. Abstract
**SkillBridge** is a peer-to-peer **Student Skill Exchange Platform** built as a B.Tech Computer Science & Engineering mini-project. College students often possess strong knowledge in specific technical or creative domains while seeking help in others. SkillBridge bridges this gap by letting students register with their academic profile, publish skills they can **TEACH** or want to **LEARN**, search peer offerings, and send structured skill exchange requests whose status (`PENDING`, `ACCEPTED`, `REJECTED`) is tracked in real time. The platform comprises a **Java Servlets & JSP web application** deployed on **Apache Tomcat 9** and a **Java Swing Desktop Admin Console**, both connected via **JDBC** to a unified **MySQL/MariaDB (`skillbridge_db`)** database.

---

## 2. Problem Statement & Objectives
- **Problem:** Peer learning in college is informal and scattered across chat groups, making it hard to discover who can teach a subject or track mentoring requests.
- **Objectives:**
  1. Provide a clean, responsive portal for students to list `TEACH` and `LEARN` skills.
  2. Enable keyword and type-based skill discovery and peer profile inspection.
  3. Enforce an end-to-end exchange request workflow with ownership & duplicate-request protection.
  4. Provide an isolated Java Swing Admin Desktop Application using `JTable` for monitoring and moderation.
  5. Maintain high security using BCrypt password hashing, PreparedStatements, and session-based RBAC.

---

## 3. System Architecture (MVC + 3-Tier Design)

```
+-------------------------------------------------------------------+
|                        PRESENTATION TIER                          |
|  Student Web UI (JSP, JSTL, Bootstrap 5, Chart.js, JS)            |
|  Admin Desktop UI (Java Swing: AdminLogin, AdminDashboard,        |
|                    StudentManagement, SkillManagement,            |
|                    RequestManagement)                             |
+---------------------------------+---------------------------------+
                                  |
                                  v
+-------------------------------------------------------------------+
|                    APPLICATION / CONTROLLER TIER                  |
|  AuthFilter (Session & Cache Control)                             |
|  Servlets: HomeServlet, RegisterServlet, LoginServlet,            |
|            LogoutServlet, DashboardServlet, ProfileServlet,       |
|            AddSkillServlet, UpdateSkillServlet,                   |
|            DeleteSkillServlet, BrowseSkillsServlet,               |
|            SendRequestServlet, ManageRequestServlet,              |
|            StudentDetailsServlet                                  |
+---------------------------------+---------------------------------+
                                  |
                                  v
+-------------------------------------------------------------------+
|                       DATA ACCESS & MODEL TIER                    |
|  Models: Student, Skill, ExchangeRequest, AdminUser               |
|  DAOs:   StudentDAO, SkillDAO, ExchangeRequestDAO, AdminDAO       |
|  Utils:  DBConnection, PasswordUtil (BCrypt), ValidationUtil      |
+---------------------------------+---------------------------------+
                                  | JDBC (mysql-connector-j 9.3.0)
                                  v
+-------------------------------------------------------------------+
|                          DATABASE TIER                            |
|  MySQL / MariaDB (skillbridge_db on port 3307)                    |
|  Tables: students, skills, exchange_requests, admins              |
+-------------------------------------------------------------------+
```

---

## 4. Module Breakdown

1. **Authentication & Profile Module (`RegisterServlet`, `LoginServlet`, `LogoutServlet`, `ProfileServlet`, `AuthFilter`)**
   - Registers students with duplicate-email check and BCrypt hashing (`PasswordUtil`).
   - Prevents session fixation by invalidating prior sessions on login.
   - Protects private routes via `AuthFilter` and sets `Cache-Control: no-store`.
   - Allows profile updates and verified password changes.

2. **Dashboard & Analytics Module (`DashboardServlet`, `dashboard.jsp`)**
   - Computes live database counts: skills offered (`TEACH`), skills wanted (`LEARN`), pending requests, accepted exchanges, and recent activity.
   - Renders an interactive **Chart.js** doughnut breakdown.

3. **Skills Management & Discovery Module (`AddSkillServlet`, `UpdateSkillServlet`, `DeleteSkillServlet`, `BrowseSkillsServlet`, `StudentDetailsServlet`)**
   - Full CRUD for a student's own skills with strict `student_id` ownership verification in SQL `WHERE` clauses.
   - Live search across skill names, descriptions, student names, and courses, plus `ALL / TEACH / LEARN` filtering.

4. **Exchange Request Workflow Module (`SendRequestServlet`, `ManageRequestServlet`, `ExchangeRequestDAO`)**
   - Blocks self-requests and duplicate `PENDING`/`ACCEPTED` requests.
   - Allows receivers to `ACCEPT` or `REJECT` pending requests, and requesters to `WITHDRAW` their own pending requests.
   - Reveals peer email contact once a request is `ACCEPTED`.

5. **Java Swing Administrator Console (`com.skillbridge.admin.*`)**
   - `AdminLogin`: authenticates strictly against the `admins` table (`role = 'ADMIN'`).
   - `AdminDashboard`: live summary cards (Total Students, Available Skills, Total Requests, Pending, Accepted, Rejected) + tabbed management.
   - `StudentManagement`, `SkillManagement`, `RequestManagement`: `JTable`-backed search, filtering, student edit, and confirmed deletion.

---

## 5. Security Measures Implemented
- **Password Hashing:** `org.mindrot.jbcrypt.BCrypt` (10 salt rounds) — no plain-text passwords stored.
- **SQL Injection Prevention:** 100% parameterized `PreparedStatement` queries across all DAOs.
- **XSS Prevention:** JSTL `<c:out>` escaping across all JSP views and `<c:url>`/`<c:param>` encoding.
- **Authorization:** SQL-level owner/receiver checks (`WHERE skill_id = ? AND student_id = ?`, `WHERE request_id = ? AND receiver_id = ?`) and separate `admins` table for Swing admin access.

---

## 6. Future Enhancements
- Real-time in-app chat and session scheduling calendar between matched peers.
- Email/SMTP notifications on request acceptance.
- Peer rating and skill completion badges.
