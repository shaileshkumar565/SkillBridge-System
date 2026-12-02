# SkillBridge System — Database Configuration Guide

## 1. Port Architecture (MySQL80 vs XAMPP MariaDB)

On this machine, **two** database installations exist:
1. **MySQL 8.0 (`MySQL80` Windows Service)** — runs on default port **`3306`**.
2. **XAMPP MariaDB (`C:\xampp\mysql`)** — configured in `C:\xampp\mysql\bin\my.ini` to listen on port **`3307`** specifically to avoid a port conflict with `MySQL80`.

> **Important:** SkillBridge connects to **XAMPP MariaDB on port `3307`**, leaving `MySQL80` on port `3306` untouched.

---

## 2. JDBC Configuration (`src/main/resources/db.properties`)

`com.skillbridge.util.DBConnection` reads connection settings from `db.properties` (with optional system property `-Dskillbridge.db.url=...` or environment variable `SKILLBRIDGE_DB_URL` overrides):

```properties
db.url=jdbc:mysql://localhost:3307/skillbridge_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&useUnicode=true&characterEncoding=UTF-8
db.user=root
db.password=
```

- **Driver:** `com.mysql.cj.jdbc.Driver` (`com.mysql:mysql-connector-j:9.3.0` in `pom.xml`).
- **Resource Cleanup:** `DBConnection.close(conn, stmt, rs)` and try-with-resources ensure zero leaked JDBC connections.

---

## 3. Importing `database/skillbridge_db.sql` via phpMyAdmin

1. In **XAMPP Control Panel**, start **Apache** and **MySQL** (port `3307`).
2. Navigate to `http://localhost/phpmyadmin`.
3. Click **Import** in the top navigation bar.
4. Click **Choose File** and select `C:\Project ajt\SkillBridge\database\skillbridge_db.sql`.
5. Click **Import** at the bottom of the page.
6. Verify the new `skillbridge_db` database appears in the left sidebar with:
   - `students` (5 demo students)
   - `skills` (10 demo TEACH/LEARN skills)
   - `exchange_requests` (5 sample requests across `PENDING`, `ACCEPTED`, `REJECTED`)
   - `admins` (1 administrator account `admin`)

---

## 4. Database Schema Summary

### Table 1: `students`
| Column | Type | Constraints |
|---|---|---|
| `student_id` | `INT` | `PRIMARY KEY AUTO_INCREMENT` |
| `full_name` | `VARCHAR(100)` | `NOT NULL` |
| `email` | `VARCHAR(150)` | `NOT NULL`, `UNIQUE` |
| `password_hash` | `VARCHAR(255)` | `NOT NULL` (BCrypt) |
| `course` | `VARCHAR(100)` | `NULL` |
| `semester` | `INT` | `NULL` |
| `created_at` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP` |

### Table 2: `skills`
| Column | Type | Constraints |
|---|---|---|
| `skill_id` | `INT` | `PRIMARY KEY AUTO_INCREMENT` |
| `student_id` | `INT` | `FOREIGN KEY -> students(student_id) ON DELETE CASCADE` |
| `skill_name` | `VARCHAR(100)` | `NOT NULL`, indexed |
| `skill_type` | `ENUM('TEACH','LEARN')` | `NOT NULL`, indexed |
| `description` | `TEXT` | `NULL` |
| `created_at` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP` |

### Table 3: `exchange_requests`
| Column | Type | Constraints |
|---|---|---|
| `request_id` | `INT` | `PRIMARY KEY AUTO_INCREMENT` |
| `requester_id` | `INT` | `FOREIGN KEY -> students(student_id) ON DELETE CASCADE` |
| `receiver_id` | `INT` | `FOREIGN KEY -> students(student_id) ON DELETE CASCADE` |
| `skill_id` | `INT` | `FOREIGN KEY -> skills(skill_id) ON DELETE CASCADE` |
| `message` | `TEXT` | `NULL` |
| `status` | `ENUM('PENDING','ACCEPTED','REJECTED')` | `NOT NULL DEFAULT 'PENDING'`, indexed |
| `created_at` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP` |

### Table 4: `admins`
| Column | Type | Constraints |
|---|---|---|
| `admin_id` | `INT` | `PRIMARY KEY AUTO_INCREMENT` |
| `username` | `VARCHAR(50)` | `NOT NULL`, `UNIQUE` |
| `full_name` | `VARCHAR(100)` | `NOT NULL` |
| `email` | `VARCHAR(150)` | `NOT NULL`, `UNIQUE` |
| `password_hash` | `VARCHAR(255)` | `NOT NULL` (BCrypt) |
| `role` | `VARCHAR(30)` | `NOT NULL DEFAULT 'ADMIN'` |
| `created_at` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP` |

---

## 5. Verifying JDBC Connectivity

Run `com.skillbridge.DBConnectionTest` from NetBeans (**Custom → Test JDBC Connection** or `Shift+F6` on `DBConnectionTest.java`) or Maven:

```powershell
mvn exec:java -Dexec.mainClass=com.skillbridge.DBConnectionTest
```

If you see `Communications link failure` on port `3307`, verify that **MySQL** is started in the XAMPP Control Panel.
