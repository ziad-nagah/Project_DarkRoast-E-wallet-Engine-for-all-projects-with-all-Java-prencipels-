package com.ziad.pay.test.executer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.ziad.pay.DAOs.NotificationDAO;
import com.ziad.pay.DAOs.request.NotificationRequestDAO;
import com.ziad.pay.DAOs.request.TransactionRequestDAO;
import com.ziad.pay.DAOs.request.UserRequestDAO;
import com.ziad.pay.DAOs.request.WalletRequestDAO;
import com.ziad.pay.enums.TransactionStatus;
import com.ziad.pay.enums.TransactionType;
import com.ziad.pay.model.Notification;
import com.ziad.pay.model.Transaction;
import com.ziad.pay.model.User;
import com.ziad.pay.model.Wallet;
import com.ziad.pay.repository.DatabaseRun;
import com.ziad.pay.repository.NotificationRepo;
import com.ziad.pay.repository.TransactonRepo;
import com.ziad.pay.repository.UserRepo;
import com.ziad.pay.repository.WalletRepo;
import com.ziad.pay.repository.impl.NotificationRepoImpl;
import com.ziad.pay.repository.impl.TransactionRepoImpl;
import com.ziad.pay.repository.impl.UserRepoImpl;
import com.ziad.pay.repository.impl.WalletRepoImpl;

public class DatabaseRunTest {

    private static final String TEST_DB_FILE = "test_databaserun.db";
    private static final String TEST_DB_URL = "jdbc:sqlite:" + TEST_DB_FILE;

    private UserRepo userRepo;
    private WalletRepo walletRepo;
    private TransactonRepo transactionRepo;
    private NotificationRepo notificationRepo;

    @BeforeEach
    void setUp() {
        new File(TEST_DB_FILE).delete();
        DatabaseRun.setDB_URL(TEST_DB_URL);
        DatabaseRun.createTables();
        userRepo = new UserRepoImpl();
        walletRepo = new WalletRepoImpl();
        transactionRepo = new TransactionRepoImpl();
        notificationRepo = new NotificationRepoImpl();
    }

    @AfterEach
    void tearDown() {
        DatabaseRun.setDB_URL("jdbc:sqlite:my_dummy_database.db");
        new File(TEST_DB_FILE).delete();
    }

    //----------user ops--------
    @Test
    @DisplayName("insertUser: inserts UserRequestDAO row and enforces unique phone constraint")
    void insertUser_insertsRowAndEnforcesUniquePhone() throws SQLException {
        userRepo.insertUser(new UserRequestDAO("Ziad", "01000000001", "secret123"));
        userRepo.insertUser(new UserRequestDAO("Duplicate", "01000000001", "other"));

        try (Connection conn = DatabaseRun.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM users");
             ResultSet rs = ps.executeQuery()) {
            assertTrue(rs.next());
            assertEquals(1, rs.getInt(1));
        }
    }

    @Test
    @DisplayName("getUserById: returns User for existing ID and null for missing ID")
    void getUserById_returnsUserOrNull() {
        userRepo.insertUser(new UserRequestDAO("Alice", "01000000002", "pw"));

        User found = userRepo.getUserById(1);
        assertNotNull(found);
        assertEquals("Alice", found.getName());
        assertEquals("01000000002", found.getPhone());
        assertNull(userRepo.getUserById(999));
    }

    @Test
    @DisplayName("userfindBy: finds by id, user_name, phone and throws on invalid index")
    void userfindBy_supportsIdNamePhoneAndThrowsOnInvalidIndex() {
        userRepo.insertUser(new UserRequestDAO("Bob", "01000000003", "pw"));

        assertNotNull(userRepo.userfindBy(0, 1));
        assertNotNull(userRepo.userfindBy(1, "Bob"));
        assertNotNull(userRepo.userfindBy(2, "01000000003"));
        assertNull(userRepo.userfindBy(1, null));
        assertThrows(IllegalArgumentException.class, () -> userRepo.userfindBy(99, "Bob"));
    }

    @Test
    @DisplayName("userupdateBy: updates user fields and handles missing ID or invalid index")
    void userupdateBy_updatesFieldsAndHandlesEdgeCases() {
        userRepo.insertUser(new UserRequestDAO("Charlie", "01000000004", "oldpw"));

        assertTrue(userRepo.userupdateBy(1, 0, "CharlieUpdated"));
        assertTrue(userRepo.userupdateBy(1, 1, "01000000099"));
        assertTrue(userRepo.userupdateBy(1, 2, "newpw"));
        assertEquals("CharlieUpdated", userRepo.getUserById(1).getName());

        assertFalse(userRepo.userupdateBy(999, 0, "NoOne"));
        assertFalse(userRepo.userupdateBy(1, 0, null));
        assertThrows(IllegalArgumentException.class, () -> userRepo.userupdateBy(1, 99, "x"));
    }

    @Test
    @DisplayName("deleteUserByUserId: removes user row and returns false for missing ID")
    void deleteUserByUserId_deletesRow() {
        userRepo.insertUser(new UserRequestDAO("ToDelete", "01000000005", "pw"));

        assertTrue(userRepo.deleteًUserByUserId(1));
        assertNull(userRepo.getUserById(1));
        assertFalse(userRepo.deleteًUserByUserId(1));
    }

    //----------wallet ops--------
    @Test
    @DisplayName("insertWallet: inserts WalletRequestDAO row into SQLite")
    void insertWallet_insertsRowIntoDatabase() throws SQLException {
        userRepo.insertUser(new UserRequestDAO("Owner", "01000000010", "pw"));
        walletRepo.insertWallet(new WalletRequestDAO("MainWallet", 1, 250.50));

        try (Connection conn = DatabaseRun.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT wallet_name, balance FROM wallets WHERE id = 1");
             ResultSet rs = ps.executeQuery()) {
            assertTrue(rs.next());
            assertEquals("MainWallet", rs.getString("wallet_name"));
            assertEquals(250.50, rs.getDouble("balance"), 0.001);
        }
    }

    @Test
    @DisplayName("getWalletById: returns Wallet for existing ID and null for missing ID")
    void getWalletById_returnsWalletOrNull() {
        userRepo.insertUser(new UserRequestDAO("Owner", "01000000010", "pw"));
        walletRepo.insertWallet(new WalletRequestDAO("Savings", 1, 100.0));

        Wallet found = walletRepo.getWalletById(1);
        assertNotNull(found);
        assertEquals("Savings", found.getWalletName());
        assertNull(walletRepo.getWalletById(999));
    }

    @Test
    @DisplayName("walletfindBy: finds by id, user, wallet_name and throws on invalid index")
    void walletfindBy_supportsIndicesAndThrowsOnInvalidIndex() {
        userRepo.insertUser(new UserRequestDAO("Owner", "01000000010", "pw"));
        walletRepo.insertWallet(new WalletRequestDAO("Travel", 1, 500.0));

        assertNotNull(walletRepo.walletfindBy(0, 1));
        assertNotNull(walletRepo.walletfindBy(1, 1));
        assertNotNull(walletRepo.walletfindBy(2, "Travel"));
        assertNull(walletRepo.walletfindBy(1, null));
        assertThrows(IllegalArgumentException.class, () -> walletRepo.walletfindBy(99, "Travel"));
    }

    @Test
    @DisplayName("walletupdateBy: updates wallet fields and handles invalid numeric/index cases")
    void walletupdateBy_updatesFieldsAndHandlesEdgeCases() {
        userRepo.insertUser(new UserRequestDAO("Owner", "01000000010", "pw"));
        walletRepo.insertWallet(new WalletRequestDAO("OldName", 1, 50.0));

        assertTrue(walletRepo.walletupdateBy(1, 0, "NewName"));
        assertTrue(walletRepo.walletupdateBy(1, 2, 775.25));
        assertEquals("NewName", walletRepo.getWalletById(1).getWalletName());
        assertEquals(775.25, walletRepo.getWalletById(1).getBalance(), 0.001);

        assertFalse(walletRepo.walletupdateBy(999, 0, "Ghost"));
        assertFalse(walletRepo.walletupdateBy(1, 2, "not-a-number"));
        assertThrows(IllegalArgumentException.class, () -> walletRepo.walletupdateBy(1, 99, "x"));
    }

    @Test
    @DisplayName("deletewalletByUserId: deletes wallet rows for user")
    void deletewalletByUserId_deletesRows() {
        userRepo.insertUser(new UserRequestDAO("Owner", "01000000010", "pw"));
        walletRepo.insertWallet(new WalletRequestDAO("Temp", 1, 20.0));

        assertTrue(walletRepo.deletewalletByUserId(1));
        assertFalse(walletRepo.deletewalletByUserId(1));
    }

    //----------transaction ops--------
    @Test
    @DisplayName("insertTransaction: inserts TransactionRequestDAO with COMPLETED status")
    void insertTransaction_insertsRowWithStatus() throws SQLException {
        userRepo.insertUser(new UserRequestDAO("Sender", "01000000021", "pw1"));
        userRepo.insertUser(new UserRequestDAO("Receiver", "01000000022", "pw2"));

        transactionRepo.insertTransaction(new TransactionRequestDAO(150.0, TransactionType.SEND, 1, 2, TransactionStatus.COMPLETED));

        try (Connection conn = DatabaseRun.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT amount, type, sender, reciver, status FROM transactions WHERE id = 1");
             ResultSet rs = ps.executeQuery()) {
            assertTrue(rs.next());
            assertEquals(150.0, rs.getDouble("amount"), 0.001);
            assertEquals(TransactionType.SEND, TransactionType.valueOf(rs.getString("type")));
            assertEquals(1, rs.getInt("sender"));
            assertEquals(2, rs.getInt("reciver"));
            assertEquals(TransactionStatus.COMPLETED, TransactionStatus.valueOf(rs.getString("status")));
        }
    }

    @Test
    @DisplayName("getTransactionById: returns Transaction for existing ID and null for missing ID")
    void getTransactionById_returnsTransactionOrNull() {
        userRepo.insertUser(new UserRequestDAO("Sender", "01000000021", "pw1"));
        userRepo.insertUser(new UserRequestDAO("Receiver", "01000000022", "pw2"));
        transactionRepo.insertTransaction(new TransactionRequestDAO(75.0, TransactionType.SEND, 1, 2, TransactionStatus.COMPLETED));

        Transaction found = transactionRepo.getTransactionById(1);
        assertNotNull(found);
        assertEquals(75.0, found.getAmount(), 0.001);
        assertNull(transactionRepo.getTransactionById(999));
    }

    @Test
    @DisplayName("transactionfindBy: finds by id, sender, reciver, type and throws on invalid index")
    void transactionfindBy_supportsIndicesAndThrowsOnInvalidIndex() {
        userRepo.insertUser(new UserRequestDAO("Sender", "01000000021", "pw1"));
        userRepo.insertUser(new UserRequestDAO("Receiver", "01000000022", "pw2"));
        transactionRepo.insertTransaction(new TransactionRequestDAO(200.0, TransactionType.SEND, 1, 2, TransactionStatus.COMPLETED));

        assertNotNull(transactionRepo.transactionfindBy(0, 1));
        assertNotNull(transactionRepo.transactionfindBy(1, 1));
        assertNotNull(transactionRepo.transactionfindBy(2, 2));
        assertNotNull(transactionRepo.transactionfindBy(3, TransactionType.SEND));
        assertNull(transactionRepo.transactionfindBy(3, null));
        assertThrows(IllegalArgumentException.class, () -> transactionRepo.transactionfindBy(99, 1));
    }

    @Test
    @DisplayName("transactionUpdateBy: updates transaction fields and handles invalid cases")
    void transactionUpdateBy_updatesFieldsAndHandlesEdgeCases() {
        userRepo.insertUser(new UserRequestDAO("Sender", "01000000021", "pw1"));
        userRepo.insertUser(new UserRequestDAO("Receiver", "01000000022", "pw2"));
        transactionRepo.insertTransaction(new TransactionRequestDAO(100.0, TransactionType.SEND, 1, 2, TransactionStatus.COMPLETED));

        assertTrue(transactionRepo.transactionUpdateBy(1, 0, 300.0));
        assertTrue(transactionRepo.transactionUpdateBy(1, 1, TransactionType.REFUNDED));
        assertEquals(300.0, transactionRepo.getTransactionById(1).getAmount(), 0.001);
        assertEquals(TransactionType.REFUNDED, transactionRepo.getTransactionById(1).getType());

        assertFalse(transactionRepo.transactionUpdateBy(999, 0, 10.0));
        assertFalse(transactionRepo.transactionUpdateBy(1, 0, "invalid"));
        assertThrows(IllegalArgumentException.class, () -> transactionRepo.transactionUpdateBy(1, 99, "x"));
    }

    @Test
    @DisplayName("transactions CHECK constraints reject invalid type or status in SQLite")
    void transactions_checkConstraints_rejectInvalidEnumValues() throws SQLException {
        userRepo.insertUser(new UserRequestDAO("Sender", "01000000021", "pw1"));
        userRepo.insertUser(new UserRequestDAO("Receiver", "01000000022", "pw2"));

        try (Connection conn = DatabaseRun.getConnection();
             PreparedStatement badType = conn.prepareStatement(
                     "INSERT INTO transactions(amount, type, sender, reciver, status) VALUES(10.0, 'INVALID_TYPE', 1, 2, 'COMPLETED')");
             PreparedStatement badStatus = conn.prepareStatement(
                     "INSERT INTO transactions(amount, type, sender, reciver, status) VALUES(10.0, 'SEND', 1, 2, 'INVALID_STATUS')")) {
            assertThrows(SQLException.class, badType::executeUpdate);
            assertThrows(SQLException.class, badStatus::executeUpdate);
        }
    }

    //----------notification ops--------
    @Test
    @DisplayName("insertNotification: inserts NotificationRequestDAO with title into SQLite")
    void insertNotification_insertsRowWithTitle() throws SQLException {
        userRepo.insertUser(new UserRequestDAO("Notified", "01000000030", "pw"));
        notificationRepo.insertNotification(new NotificationRequestDAO("ALERT", 1, "Payment received", "Payment", false));

        try (Connection conn = DatabaseRun.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT type, user_id, msg, title, seen FROM notifications WHERE id = 1");
             ResultSet rs = ps.executeQuery()) {
            assertTrue(rs.next());
            assertEquals("ALERT", rs.getString("type"));
            assertEquals(1, rs.getInt("user_id"));
            assertEquals("Payment received", rs.getString("msg"));
            assertEquals("Payment", rs.getString("title"));
            assertFalse(rs.getBoolean("seen"));
        }
    }

    @Test
    @DisplayName("getNotificationById: returns Notification for existing ID and null for missing ID")
    void getNotificationById_returnsNotificationOrNull() {
        userRepo.insertUser(new UserRequestDAO("Notified", "01000000030", "pw"));
        notificationRepo.insertNotification(new NotificationRequestDAO("INFO", 1, "Welcome", "Hello", false));

        Notification found = notificationRepo.getNotificationById(1);
        assertNotNull(found);
        assertEquals("INFO", found.getType());
        assertEquals("Welcome", found.getMsg());
        assertNull(notificationRepo.getNotificationById(999));
    }

    @Test
    @DisplayName("notificatonfindBy: returns empty list for null value and throws on invalid index")
    void notificatonfindBy_nullReturnsEmptyListAndInvalidIndexThrows() {
        List<NotificationDAO> empty = notificationRepo.notificatonfindBy(1, null);
        assertTrue(empty.isEmpty());
        assertThrows(IllegalArgumentException.class, () -> notificationRepo.notificatonfindBy(99, "ALERT"));
    }

    @Test
    @DisplayName("notificationUpdateBy: updates title, type, seen and handles invalid boolean/index")
    void notificationUpdateBy_updatesFieldsAndHandlesEdgeCases() throws SQLException {
        userRepo.insertUser(new UserRequestDAO("Notified", "01000000030", "pw"));
        notificationRepo.insertNotification(new NotificationRequestDAO("INFO", 1, "Welcome", "Hello", false));

        assertTrue(notificationRepo.notificationUpdateBy(1, 0, "UpdatedTitle"));
        assertTrue(notificationRepo.notificationUpdateBy(1, 2, true));
        assertTrue(notificationRepo.notificationUpdateBy(1, 4, "SYSTEM"));

        try (Connection conn = DatabaseRun.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT title, type, seen FROM notifications WHERE id = 1");
             ResultSet rs = ps.executeQuery()) {
            assertTrue(rs.next());
            assertEquals("UpdatedTitle", rs.getString("title"));
            assertEquals("SYSTEM", rs.getString("type"));
            assertTrue(rs.getBoolean("seen"));
        }

        assertFalse(notificationRepo.notificationUpdateBy(999, 0, "Missing"));
        assertFalse(notificationRepo.notificationUpdateBy(1, 2, "invalid-bool"));
        assertThrows(IllegalArgumentException.class, () -> notificationRepo.notificationUpdateBy(1, 99, "x"));
    }

    @Test
    @DisplayName("deletenotificationByUserId: deletes notification rows for user")
    void deletenotificationByUserId_deletesRowsForUser() {
        userRepo.insertUser(new UserRequestDAO("Notified", "01000000030", "pw"));
        notificationRepo.insertNotification(new NotificationRequestDAO("INFO", 1, "Msg", "Title", false));

        assertTrue(notificationRepo.deletenotificationByUserId(1));
        assertFalse(notificationRepo.deletenotificationByUserId(1));
    }
}
