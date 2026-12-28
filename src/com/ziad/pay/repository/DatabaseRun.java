package com.ziad.pay.repository;
	import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;


	public class DatabaseRun {

	    private static  String DB_URL = "jdbc:sqlite:my_dummy_database.db";
	    

	    public static void setDB_URL(String dB_URL) {
			DB_URL = dB_URL;
		}

	    public static Connection getConnection() throws SQLException {
	        return DriverManager.getConnection(DB_URL);
	    }

	    public static void createTables() {
	        String usersTable = """
	                CREATE TABLE IF NOT EXISTS users (
	                id INTEGER PRIMARY KEY AUTOINCREMENT,
	                user_name TEXT NOT NULL,
	                phone TEXT UNIQUE NOT NULL,
	                passwd TEXT NOT NULL
	            );
	        """;;

	        String walletsTable = """
	            CREATE TABLE IF NOT EXISTS wallets (
	                id INTEGER PRIMARY KEY AUTOINCREMENT,
	                wallet_name TEXT NOT NULL,
	                user INTEGER,
	                balance REAL DEFAULT 0.0,
	                FOREIGN KEY (user) REFERENCES users(id)
	            );
	        """;
	        String transactionsTable = """
		            CREATE TABLE IF NOT EXISTS transactions (
		                id INTEGER PRIMARY KEY AUTOINCREMENT,
		                amount DOUBLE,
		                type TEXT NOT NULL CHECK (type IN ('DEPOSIT', 'WITHDRAW', 'TRANSFER', 'RECIEVE', 'SEND', 'REFUND_REQUEST', 'REFUNDED')),
		                sender INTEGER NOT NULL,
		                reciver INTEGER NOT NULL,
		                status TEXT CHECK (status IN ('PENDING', 'COMPLETED', 'FAILED', 'REVERSED', 'REFUSED')),
		                FOREIGN KEY (sender) REFERENCES users(id),
		                FOREIGN KEY (reciver) REFERENCES users(id)
		            );
		        """;
	        String notificationsTable = """
		            CREATE TABLE IF NOT EXISTS notifications (
		                id INTEGER PRIMARY KEY AUTOINCREMENT,
		                type TEXT NOT NULL,
		                user_id INTEGER,
		                msg TEXT  NOT NULL,
		                title TEXT,
		                seen INTEGER NOT NULL DEFAULT 0 CHECK (seen IN (0, 1)),
		                FOREIGN KEY (user_id) REFERENCES users(id)
		            );
		        """;


	        try (Connection conn = getConnection();
	             Statement stmt = conn.createStatement()) {
	            
	            stmt.execute("PRAGMA foreign_keys = ON;");
	            
	            stmt.execute(usersTable);
	            stmt.execute(walletsTable);
	            stmt.execute(transactionsTable);
	            stmt.execute(notificationsTable);
	            
	            System.out.println("Tables created successfully!");
	            
	        } catch (SQLException e) {
	            System.err.println("Error creating tables: " + e.getMessage());
	        }
	    }

	  
}
