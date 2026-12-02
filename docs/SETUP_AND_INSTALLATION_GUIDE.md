# SkillBridge System — Project Setup & Installation Guide (Apache NetBeans)

## 1. Prerequisites & Installed Tools

| Component | Verified Version / Location | Purpose |
|---|---|---|
| **JDK** | OpenJDK 21 (`release=17` target) | Compiles & runs Web App and Swing Admin App |
| **IDE** | Apache NetBeans (`C:\Program Files\Apache NetBeans`) | Opens Maven project, builds WAR, runs Tomcat & Swing |
| **Web Server** | Apache Tomcat 9 (`C:\apache-tomcat-9.0.122`) | Hosts `SkillBridge.war` on port `8080` |
| **Database** | XAMPP MariaDB (`C:\xampp\mysql`, port `3307`) | Stores `skillbridge_db` (avoids conflict with MySQL80 on `3306`) |
| **Build Tool** | Apache Maven (bundled with NetBeans) | Dependency management (`mysql-connector-j`, `jbcrypt`, `jstl`, `junit-jupiter`) |

---

## 2. Step-by-Step Setup in Apache NetBeans

### Step 1: Start the Database Server
1. Open **XAMPP Control Panel**.
2. Click **Start** next to **MySQL** (configured on port `3307` in `C:\xampp\mysql\bin\my.ini`).
3. Verify it turns green and shows port `3307`. *(Do **not** stop the system `MySQL80` service on port `3306`.)*

### Step 2: Import Database Schema & Seed Data
1. Open `http://localhost/phpmyadmin` in your browser (with XAMPP Apache running) **or** use the MySQL CLI.
2. Import `database/skillbridge_db.sql`.
3. Confirm `skillbridge_db` contains 4 tables: `students`, `skills`, `exchange_requests`, and `admins`.

### Step 3: Open the Project in Apache NetBeans
1. Launch **Apache NetBeans**.
2. Go to **File → Open Project...**
3. Select `C:\Project ajt\SkillBridge` and click **Open Project**.
4. Wait for Maven to index dependencies.

### Step 4: Configure Apache Tomcat 9 in NetBeans (First Time Only)
1. Open **Services** tab (`Ctrl+5`) → right-click **Servers** → **Add Server...**
2. Choose **Apache Tomcat or TomEE** → click **Next**.
3. Set **Server Location** to `C:\apache-tomcat-9.0.122`.
4. Provide Tomcat Manager username/password (or leave for IDE deploy) and click **Finish**.
5. Right-click **SkillBridge** project → **Properties → Run** → set **Server** to **Apache Tomcat**, Context Path `/SkillBridge`.

### Step 5: Run the Student Web Application
1. Right-click **SkillBridge** → **Clean and Build** (runs `SkillBridgeIntegrationTest` and generates `target/SkillBridge.war`).
2. Click **Run** (`F6`) in NetBeans.
3. Open your browser to:
   `http://localhost:8080/SkillBridge/`

### Step 6: Run the Java Swing Admin Console
You have two easy ways inside Apache NetBeans:
- **Method A (Run File):** Expand `Source Packages → com.skillbridge.admin`, right-click `AdminLogin.java` → **Run File** (`Shift+F6`).
- **Method B (Custom Maven Action):** Right-click **SkillBridge** project → **Custom → Run Admin Console (Swing)** (configured via `nbactions.xml` + `exec-maven-plugin`).

---

## 3. Default Demo Credentials

| Role | Interface | Credentials |
|---|---|---|
| **Administrator** | Java Swing Admin Console (`AdminLogin`) | Username: `admin` / Password: `Admin@123` |
| **Student 1** | Web Application (`login.jsp`) | Email: `aarav.sharma@college.edu` / Password: `Student@123` |
| **Student 2** | Web Application (`login.jsp`) | Email: `priya.nair@college.edu` / Password: `Student@123` |
| **Student 3** | Web Application (`login.jsp`) | Email: `rohan.patel@college.edu` / Password: `Student@123` |

*(Students cannot log into the Swing Admin Console; admin authentication strictly checks the `admins` table with `role = 'ADMIN'`.)*
