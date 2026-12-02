package com.skillbridge;

import com.skillbridge.dao.AdminDAO;
import com.skillbridge.dao.ExchangeRequestDAO;
import com.skillbridge.dao.SkillDAO;
import com.skillbridge.dao.StudentDAO;
import com.skillbridge.model.AdminUser;
import com.skillbridge.model.ExchangeRequest;
import com.skillbridge.model.Skill;
import com.skillbridge.model.Student;
import com.skillbridge.util.DBConnection;
import com.skillbridge.util.PasswordUtil;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * End-to-end integration tests verifying JDBC, DAOs, security, and authorization rules
 * against live skillbridge_db. Cleans up test records after execution.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class SkillBridgeIntegrationTest {

    private static final StudentDAO studentDAO = new StudentDAO();
    private static final SkillDAO skillDAO = new SkillDAO();
    private static final ExchangeRequestDAO requestDAO = new ExchangeRequestDAO();
    private static final AdminDAO adminDAO = new AdminDAO();

    private static final String TEST_EMAIL_A = "junit_alice_" + System.currentTimeMillis() + "@college.edu";
    private static final String TEST_EMAIL_B = "junit_bob_" + System.currentTimeMillis() + "@college.edu";

    private static int studentAId;
    private static int studentBId;
    private static int skillAId;
    private static int skillA2Id;
    private static int req1Id;
    private static int req2Id;

    @BeforeAll
    static void verifyConnection() throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            assertNotNull(conn);
            assertFalse(conn.isClosed());
        }
    }

    @AfterAll
    static void cleanupTestRecords() throws SQLException {
        if (studentAId > 0) {
            studentDAO.deleteById(studentAId);
        }
        if (studentBId > 0) {
            studentDAO.deleteById(studentBId);
        }
    }

    @Test
    @Order(1)
    void testStudentRegistrationAndDuplicateEmailPrevention() throws SQLException {
        Student alice = new Student();
        alice.setFullName("JUnit Alice");
        alice.setEmail(TEST_EMAIL_A);
        alice.setPasswordHash(PasswordUtil.hashPassword("Secret@123"));
        alice.setCourse("B.Tech CSE");
        alice.setSemester(5);

        studentAId = studentDAO.register(alice);
        assertTrue(studentAId > 0);
        assertTrue(studentDAO.emailExists(TEST_EMAIL_A));

        Student bob = new Student();
        bob.setFullName("JUnit Bob");
        bob.setEmail(TEST_EMAIL_B);
        bob.setPasswordHash(PasswordUtil.hashPassword("Secret@456"));
        bob.setCourse("B.Tech IT");
        bob.setSemester(4);
        studentBId = studentDAO.register(bob);
        assertTrue(studentBId > 0);
    }

    @Test
    @Order(2)
    void testStudentLoginAndIncorrectPasswordHandling() throws SQLException {
        Student valid = studentDAO.authenticate(TEST_EMAIL_A, "Secret@123");
        assertNotNull(valid);
        assertEquals("JUnit Alice", valid.getFullName());
        assertNull(valid.getPasswordHash(), "Session student should not expose password hash");

        Student invalid = studentDAO.authenticate(TEST_EMAIL_A, "WrongPassword");
        assertNull(invalid);
    }

    @Test
    @Order(3)
    void testAddEditSearchAndUnauthorizedSkillProtection() throws SQLException {
        Skill sk = new Skill();
        sk.setStudentId(studentAId);
        sk.setSkillName("JUnit Spring Security");
        sk.setSkillType("TEACH");
        sk.setDescription("JWT and BCrypt deep dive");
        skillAId = skillDAO.addSkill(sk);
        assertTrue(skillAId > 0);

        Skill sk2 = new Skill();
        sk2.setStudentId(studentAId);
        sk2.setSkillName("JUnit Kubernetes");
        sk2.setSkillType("LEARN");
        sk2.setDescription("Pods and deployments");
        skillA2Id = skillDAO.addSkill(sk2);
        assertTrue(skillA2Id > 0);

        // Unauthorized update by Student B must fail
        sk.setSkillName("Hacked Skill Name");
        assertFalse(skillDAO.updateSkillByOwner(sk, studentBId));

        // Authorized update by Student A must succeed
        sk.setSkillName("JUnit Spring Boot & Security");
        assertTrue(skillDAO.updateSkillByOwner(sk, studentAId));

        // Search and filter
        List<Skill> found = skillDAO.searchSkills("Spring Boot", "TEACH");
        assertTrue(found.stream().anyMatch(s -> s.getSkillId() == skillAId));

        // Unauthorized delete by Student B must fail
        assertFalse(skillDAO.deleteSkillByOwner(skillA2Id, studentBId));
        // Authorized delete by Student A must succeed
        assertTrue(skillDAO.deleteSkillByOwner(skillA2Id, studentAId));
    }

    @Test
    @Order(4)
    void testExchangeRequestWorkflowAndAuthorization() throws SQLException {
        // Self-request must be blocked
        assertThrows(IllegalArgumentException.class,
                () -> requestDAO.createRequest(studentAId, skillAId, "Requesting my own skill"));

        // Student B sends request to Student A
        req1Id = requestDAO.createRequest(studentBId, skillAId, "Please teach me Spring Security!");
        assertTrue(req1Id > 0);

        // Duplicate PENDING request must be blocked
        assertThrows(IllegalStateException.class,
                () -> requestDAO.createRequest(studentBId, skillAId, "Duplicate request"));

        // Unauthorized accept by requester (Bob) must fail
        assertFalse(requestDAO.updateStatusByReceiver(req1Id, studentBId, "ACCEPTED"));

        // Receiver (Alice) accepts request
        assertTrue(requestDAO.updateStatusByReceiver(req1Id, studentAId, "ACCEPTED"));

        // Create second skill and reject flow
        Skill skReject = new Skill();
        skReject.setStudentId(studentAId);
        skReject.setSkillName("JUnit Docker");
        skReject.setSkillType("TEACH");
        skReject.setDescription("Containers basics");
        int rejectSkillId = skillDAO.addSkill(skReject);

        req2Id = requestDAO.createRequest(studentBId, rejectSkillId, "Teach me Docker");
        assertTrue(requestDAO.updateStatusByReceiver(req2Id, studentAId, "REJECTED"));

        // Verify dashboard counts for Alice
        assertEquals(2, skillDAO.countByStudentAndType(studentAId, "TEACH"));
        assertEquals(1, requestDAO.countByStudentAndStatus(studentAId, "ACCEPTED"));
        assertEquals(1, requestDAO.countByStudentAndStatus(studentAId, "REJECTED"));

        // Verify Bob sees updated status in sent requests
        List<ExchangeRequest> bobSent = requestDAO.findSentByStudent(studentBId);
        assertTrue(bobSent.stream().anyMatch(r -> r.getRequestId() == req1Id && "ACCEPTED".equals(r.getStatus())));
        assertTrue(bobSent.stream().anyMatch(r -> r.getRequestId() == req2Id && "REJECTED".equals(r.getStatus())));

        // Pending request withdrawal by requester (and blocked for non-requester)
        int req3Id = requestDAO.createRequest(studentBId, rejectSkillId, "Second request to withdraw");
        assertTrue(req3Id > 0);
        assertFalse(requestDAO.withdrawPendingByRequester(req3Id, studentAId));
        assertTrue(requestDAO.withdrawPendingByRequester(req3Id, studentBId));
    }

    @Test
    @Order(5)
    void testAdminAuthenticationAndStudentPrivilegesSeparation() throws SQLException {
        AdminUser admin = adminDAO.authenticate("admin", "Admin@123");
        assertNotNull(admin);
        assertEquals("ADMIN", admin.getRole());

        // Ordinary student credentials must NOT authenticate as Admin
        AdminUser studentAsAdmin = adminDAO.authenticate(TEST_EMAIL_A, "Secret@123");
        assertNull(studentAsAdmin);

        // Admin search & counts
        assertTrue(studentDAO.countAll() >= 2);
        assertTrue(skillDAO.countAll() >= 1);
        assertTrue(requestDAO.countAll() >= 2);
        assertFalse(studentDAO.searchStudents("JUnit Alice").isEmpty());
        assertFalse(requestDAO.findAllForAdmin("ACCEPTED", "JUnit").isEmpty());

        // Admin moderation: update student, delete request, delete skill
        Student alice = studentDAO.findById(studentAId);
        assertNotNull(alice);
        alice.setSemester(6);
        assertTrue(studentDAO.updateProfile(alice));
        assertEquals(6, studentDAO.findById(studentAId).getSemester());

        assertTrue(requestDAO.deleteByIdAdmin(req2Id));
        assertTrue(skillDAO.deleteByIdAdmin(skillAId));
    }
}
