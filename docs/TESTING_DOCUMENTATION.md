# SkillBridge System — Testing Documentation

## 1. Automated & Live Verification Strategy
The SkillBridge System is verified at two levels:
1. **DAO & Security Integration Suite (`src/test/java/com/skillbridge/SkillBridgeIntegrationTest.java`)** executed via Maven Surefire (`mvn test`) against the live `skillbridge_db` MariaDB database.
2. **Live HTTP Servlet/JSP & Tomcat 9 End-to-End Verification** executing real HTTP `GET`/`POST` workflows with session cookies against `http://localhost:8080/SkillBridge/`.

---

## 2. Test Scenarios Matrix (All 20 Required Scenarios)

| # | Scenario | Layer / Method Tested | Expected Result | Status |
|---|---|---|---|---|
| 1 | Database connection | `DBConnectionTest`, `DBConnection.getConnection()` | Connects to `skillbridge_db` on port 3307; lists 4 core tables | Verified |
| 2 | Student registration | `RegisterServlet` (`POST`), `StudentDAO.register()` | Creates student with BCrypt hash; redirects to `login.jsp` | Verified |
| 3 | Duplicate email prevention | `StudentDAO.emailExists()`, `RegisterServlet` | Rejects duplicate email with validation message | Verified |
| 4 | Student login | `LoginServlet` (`POST`), `StudentDAO.authenticate()` | Verifies BCrypt hash, creates session, redirects to `/dashboard` | Verified |
| 5 | Incorrect password handling | `LoginServlet` (`POST`), `StudentDAO.authenticate()` | Returns null, shows error alert, does not create session | Verified |
| 6 | Student logout | `LogoutServlet` (`GET`), `AuthFilter` | Invalidates session, sets no-cache headers, blocks `/dashboard` | Verified |
| 7 | Add skill (`TEACH`/`LEARN`) | `AddSkillServlet` (`POST`), `SkillDAO.addSkill()` | Inserts skill for logged-in student and displays in `skills?mine=1` | Verified |
| 8 | Edit skill (and owner check) | `UpdateSkillServlet`, `SkillDAO.updateSkillByOwner()` | Updates owned skill; blocks modification by other students | Verified |
| 9 | Delete skill (and owner check) | `DeleteSkillServlet`, `SkillDAO.deleteSkillByOwner()` | Deletes owned skill; blocks deletion by other students | Verified |
| 10 | Browse skills | `BrowseSkillsServlet` (`GET /skills`) | Displays all student skills with peer profile links | Verified |
| 11 | Search & filter skills | `BrowseSkillsServlet?q=...&type=TEACH` | Filters accurately by keyword and `TEACH`/`LEARN` type | Verified |
| 12 | Send exchange request | `SendRequestServlet`, `ExchangeRequestDAO.createRequest()` | Creates `PENDING` request; blocks self-requests & duplicates | Verified |
| 13 | Accept exchange request | `ManageRequestServlet` (`action=ACCEPTED`) | Receiver accepts `PENDING` request; both see `ACCEPTED` | Verified |
| 14 | Reject exchange request | `ManageRequestServlet` (`action=REJECTED`) | Receiver rejects `PENDING` request; requester cannot accept | Verified |
| 15 | Dashboard statistics | `DashboardServlet` (`GET /dashboard`) | Shows live DB counts for offered, wanted, pending, accepted | Verified |
| 16 | Admin login | `AdminLogin`, `AdminDAO.authenticate()` | Authenticates `admin` from `admins`; rejects student accounts | Verified |
| 17 | Admin student management | `StudentManagement` (`JTable`), `StudentDAO` | Lists, searches, edits, and deletes students with confirmation | Verified |
| 18 | Admin skill management | `SkillManagement` (`JTable`), `SkillDAO` | Lists, filters (`ALL/TEACH/LEARN`), and deletes skills | Verified |
| 19 | Admin request management | `RequestManagement` (`JTable`), `ExchangeRequestDAO` | Monitors `PENDING`/`ACCEPTED`/`REJECTED` requests and deletes | Verified |
| 20 | Unauthorized access prevention | `AuthFilter`, DAO ownership predicates | Unauthenticated users redirected to `/login.jsp`; cross-user edits blocked | Verified |
