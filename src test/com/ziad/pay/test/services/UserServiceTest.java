package com.ziad.pay.test.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.ziad.pay.DAOs.request.UserRequestDAO;
import com.ziad.pay.mappers.impl.UserMapperImpl;
import com.ziad.pay.repository.DatabaseRun;
import com.ziad.pay.repository.UserRepo;
import com.ziad.pay.repository.impl.UserRepoImpl;
import com.ziad.pay.services.impl.UserServiceImpl;

public class UserServiceTest {

    private static final String TEST_DB_FILE = "test_userservice.db";
    private static final String TEST_DB_URL = "jdbc:sqlite:" + TEST_DB_FILE;

    private UserRepo userRepo;

    @BeforeEach
    void setUp() {
        new File(TEST_DB_FILE).delete();
        DatabaseRun.setDB_URL(TEST_DB_URL);
        DatabaseRun.createTables();
        userRepo = new UserRepoImpl();
    }

    @AfterEach
    void tearDown() {
        DatabaseRun.setDB_URL("jdbc:sqlite:my_dummy_database.db");
        new File(TEST_DB_FILE).delete();
    }

    private UserServiceImpl createService(UserRequestDAO userRequest) throws Exception {
        UserServiceImpl service = new UserServiceImpl();
        Field userField = UserServiceImpl.class.getDeclaredField("user");
        userField.setAccessible(true);
        userField.set(service, userRequest);

        Field mapperField = UserServiceImpl.class.getDeclaredField("userMapper");
        mapperField.setAccessible(true);
        mapperField.set(service, new UserMapperImpl());
        return service;
    }

    @Test
    @DisplayName("signUp: throws IllegalArgumentException for blank name, blank phone, or short password")
    void signUp_invalidInputs_throwsIllegalArgumentException() throws Exception {
        UserServiceImpl emptyName = createService(new UserRequestDAO("   ", "01012345678", "secret123"));
        assertThrows(IllegalArgumentException.class, emptyName::signUp);

        UserServiceImpl emptyPhone = createService(new UserRequestDAO("Ziad", "", "secret123"));
        assertThrows(IllegalArgumentException.class, emptyPhone::signUp);

        UserServiceImpl shortPass = createService(new UserRequestDAO("Ziad", "01012345678", "12345"));
        assertThrows(IllegalArgumentException.class, shortPass::signUp);
    }

    @Test
    @DisplayName("signUp: throws IllegalStateException when username already exists in SQLite")
    void signUp_duplicateUsername_throwsIllegalStateException() throws Exception {
        userRepo.insertUser(new UserRequestDAO("Ziad", "01012345678", "secret123"));

        UserServiceImpl dupName = createService(new UserRequestDAO("Ziad", "01099999999", "secret123"));
        assertThrows(IllegalStateException.class, dupName::signUp);
    }

    @Test
    @DisplayName("login: returns true for matching DB credentials and false for wrong password or blank fields")
    void login_validAndInvalidCredentials() throws Exception {
        userRepo.insertUser(new UserRequestDAO("Alice", "01022223333", "pass1234"));

        UserServiceImpl validLogin = createService(new UserRequestDAO("Alice", "01022223333", "pass1234"));
        assertTrue(validLogin.login());

        UserServiceImpl wrongPass = createService(new UserRequestDAO("Alice", "01022223333", "wrongpass"));
        assertFalse(wrongPass.login());

        UserServiceImpl blankName = createService(new UserRequestDAO("", "01022223333", "pass1234"));
        assertFalse(blankName.login());
    }

    @Test
    @DisplayName("updateAccount: updates user_name, phone, and passwd in SQLite and returns false for blank inputs")
    void updateAccount_validAndInvalidCases() throws Exception {
        userRepo.insertUser(new UserRequestDAO("Bob", "01033334444", "pass1234"));

        UserServiceImpl service = createService(new UserRequestDAO("Bob", "01033334444", "pass1234"));
        assertFalse(service.updateAccount("", "01055556666", "newpass123"));
        assertFalse(service.updateAccount("BobNew", null, "newpass123"));
        assertTrue(service.updateAccount("BobNew", "01055556666", "newpass123"));

        try (Connection conn = DatabaseRun.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT user_name, phone, passwd FROM users WHERE id = 1");
             ResultSet rs = ps.executeQuery()) {
            assertTrue(rs.next());
            assertEquals("BobNew", rs.getString("user_name"));
            assertEquals("01055556666", rs.getString("phone"));
            assertEquals("newpass123", rs.getString("passwd"));
        }
    }

    @Test
    @DisplayName("deleteAccount: deletes existing user from SQLite")
    void deleteAccount_existingUser_removesFromDatabase() throws Exception {
        userRepo.insertUser(new UserRequestDAO("ToDelete", "01044445555", "pass1234"));

        UserServiceImpl service = createService(new UserRequestDAO("ToDelete", "01044445555", "pass1234"));
        assertTrue(service.deleteAccount());

        try (Connection conn = DatabaseRun.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM users");
             ResultSet rs = ps.executeQuery()) {
            assertTrue(rs.next());
            assertEquals(0, rs.getInt(1));
        }
    }
}
