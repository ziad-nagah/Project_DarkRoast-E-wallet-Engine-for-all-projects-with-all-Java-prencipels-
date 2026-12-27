package com.ziad.pay.repository.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import com.ziad.pay.DAOs.request.UserRequestDAO;
import com.ziad.pay.model.User;
import com.ziad.pay.repository.DatabaseRun;
import com.ziad.pay.repository.UserRepo;

public class UserRepoImpl implements UserRepo {

	@Override
	public void insertUser(UserRequestDAO userDAO) {
		String sql = "INSERT INTO users(user_name, phone, passwd) VALUES(?, ?, ?)";

        try (Connection conn = DatabaseRun.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, userDAO.getName());
            pstmt.setString(2, userDAO.getPhone());
            pstmt.setString(3, userDAO.getPasswd());
            pstmt.executeUpdate();
            
            System.out.println("User added: ");
            
        } catch (SQLException e) {
            System.err.println("Error inserting user: " + e.getMessage());
        }

	}

	@Override
	public void getAllUsers() {
  	    String sql = "SELECT id, user_name, phone, passwd FROM users";

	    try (Connection conn = DatabaseRun.getConnection();
	         Statement stmt = conn.createStatement();
	         ResultSet rs = stmt.executeQuery(sql)) {


	        while (rs.next()) {
	            User user = new User(
	                rs.getInt("id"),
	                rs.getString("user_name"),
	                rs.getString("phone"),
	                rs.getString("passwd")
	            );
	            System.out.println(user.toString());
	        }

	    } catch (SQLException e) {
	        System.err.println("Error reading users: " + e.getMessage());
	    }
	}

	@Override
	public User getUserById(int id) {
        String sql = "SELECT id, user_name, phone, passwd FROM users WHERE id = ?";

        try (Connection conn = DatabaseRun.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new User(
                        rs.getInt("id"),
                        rs.getString("user_name"),
                        rs.getString("phone"),
                        rs.getString("passwd")
                    );
                }
            }

        } catch (SQLException e) {
            System.err.println("Error finding user by id (" + id + "): " + e.getMessage());
        }

        return null;
	}

	@Override
	public User userfindBy(int fieldIndex, Object value) {
        if (value == null) {
            return null;
        }

        String column;
        switch (fieldIndex) {
            case 0:
                column = "id";
                break;
            case 1:
                column = "user_name";
                break;
            case 2:
                column = "phone";
                break;
            default:
                throw new IllegalArgumentException("Unsupported User search index: " + fieldIndex);
        }

        String sql = "SELECT id, user_name, phone, passwd FROM users WHERE " + column + " = ?";

        try (Connection conn = DatabaseRun.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            if (fieldIndex == 0) {
                pstmt.setInt(1, Integer.parseInt(value.toString().trim()));
            } else {
                pstmt.setString(1, value.toString().trim());
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new User(
                        rs.getInt("id"),
                        rs.getString("user_name"),
                        rs.getString("phone"),
                        rs.getString("passwd")
                    );
                }
            }

        } catch (SQLException | NumberFormatException e) {
            System.err.println("Error in UserDAO.findBy (index=" + fieldIndex + "): " + e.getMessage());
        }

        return null;		
	}

	@Override
	public boolean userupdateBy(int id, int fieldIndex, Object newValue) {
        if (newValue == null) {
            return false;
        }

        String column;
        switch (fieldIndex) {
            case 0:
                column = "user_name";
                break;
            case 1:
                column = "phone";
                break;
            case 2:
                column = "passwd";
                break;
            default:
                throw new IllegalArgumentException("Unsupported User update index: " + fieldIndex);
        }

        String sql = "UPDATE users SET " + column + " = ? WHERE id = ?";

        try (Connection conn = DatabaseRun.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newValue.toString().trim());
            pstmt.setInt(2, id);

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error in UserDAO.updateBy (id=" + id + ", index=" + fieldIndex + "): " + e.getMessage());
            return false;
        }
	}

	@Override
	public boolean deleteًUserByUserId(int userId) {
	     String sql = "DELETE FROM users WHERE id = ?";

         try (Connection conn = DatabaseRun.getConnection();
              PreparedStatement pstmt = conn.prepareStatement(sql)) {

             pstmt.setInt(1, userId);
             return pstmt.executeUpdate() > 0;

         } catch (SQLException e) {
             System.err.println("Error in UserDAO.deleteByUserId (userId=" + userId + "): " + e.getMessage());
             return false;
         }
	}

}
