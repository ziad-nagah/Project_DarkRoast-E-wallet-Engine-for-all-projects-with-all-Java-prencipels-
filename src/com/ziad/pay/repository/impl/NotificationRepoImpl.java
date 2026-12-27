package com.ziad.pay.repository.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.ziad.pay.DAOs.NotificationDAO;
import com.ziad.pay.DAOs.request.NotificationRequestDAO;
import com.ziad.pay.model.Notification;
import com.ziad.pay.repository.DatabaseRun;
import com.ziad.pay.repository.NotificationRepo;

public class NotificationRepoImpl implements NotificationRepo {

	@Override
	public void insertNotification(NotificationRequestDAO notifacationDAO) {
 	   String sql = "INSERT INTO notifications(type, user_id, msg, seen, title) VALUES(?, ?, ?, ?, ?)";
	   try(Connection conn = DatabaseRun.getConnection();
	             PreparedStatement pstmt = conn.prepareStatement(sql)){
		        pstmt.setString(1, notifacationDAO.getType());
	            pstmt.setInt(2, notifacationDAO.getUser());
	            pstmt.setString(3, notifacationDAO.getMsg());
	            pstmt.setBoolean(4, notifacationDAO.isSeen());
	            pstmt.setString(5, notifacationDAO.getTitle());
	            pstmt.executeUpdate();
	            
	            System.out.println("transaction added: ");
		   
	   }catch(SQLException e) {
	            System.err.println("Error inserting notificaton: " + e.getMessage());

	             }
	}

	@Override
	public void getAllNotifications() {
        String sql = "SELECT id, type, user_id, msg, seen FROM notifications";
        
        try (Connection conn = DatabaseRun.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {	            
            while (rs.next()) {
            	Notification notifi = new Notification(
            			rs.getInt("id"),
            			rs.getString("type"),
            			rs.getInt("user_id"),
            			rs.getString("msg"),
            			rs.getBoolean("seen"));
                System.out.println(notifi.toString());         
            }

        } catch (SQLException e) {
            System.err.println("Error reading notifications: " + e.getMessage());
        }
	}

	@Override
	public Notification getNotificationById(int id) {
        String sql = "SELECT id, type, user_id, msg, seen FROM notifications WHERE id = ?";

        try (Connection conn = DatabaseRun.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Notification(
                        rs.getInt("id"),
                        rs.getString("type"),
                        rs.getInt("user_id"),
                        rs.getString("msg"),
                        rs.getBoolean("seen")
                    );
                }
            }

        } catch (SQLException e) {
            System.err.println("Error finding notification by id (" + id + "): " + e.getMessage());
        }

        return null;
	}

	@Override
	public List<NotificationDAO> notificatonfindBy(int fieldIndex, Object value) {
        List<NotificationDAO> results = new ArrayList<>();
        if (value == null) {
            return results;
        }

        String column;
        switch (fieldIndex) {
            case 0:
                column = "id";
                break;
            case 1:
                column = "user_id";
                break;
            case 2:
                column = "type";
                break;
            case 3:
                column = "seen";
                break;
            case 4:    
                column = "title";
                break;
            default:
                throw new IllegalArgumentException("Unsupported Notification search index: " + fieldIndex);
        }

        String sql = "SELECT id, type, user_id, message, seen FROM notifications WHERE " + column + " = ?";

        try (Connection conn = DatabaseRun.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            if (fieldIndex == 0 || fieldIndex == 1) {
                pstmt.setInt(1, Integer.parseInt(value.toString().trim()));
            } else if (fieldIndex == 3) {
                boolean seenFlag = (value instanceof Boolean)
                        ? (Boolean) value
                        : Boolean.parseBoolean(value.toString().trim());
                pstmt.setBoolean(1, seenFlag);
            } else {
                pstmt.setString(1, value.toString().trim());
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    results.add(new NotificationDAO(
                        rs.getInt("id"),
                        rs.getString("type"),
                        rs.getInt("user_id"),
                        rs.getString("message"),
                        rs.getString("title"),
                        rs.getBoolean("seen")
                    ));
                }
            }

        } catch (SQLException | NumberFormatException e) {
            System.err.println("Error in NotificationDAO.findBy (index=" + fieldIndex + "): " + e.getMessage());
        }

        return results;
	}

	@Override
	public boolean notificationUpdateBy(int id, int fieldIndex, Object newValue) {
        if (newValue == null) {
            return false;
        }

        String column;
        switch (fieldIndex) {
            case 0:
                column = "title";
                break;
            case 1:
                column = "message";
                break;
            case 2:
                column = "seen";
                break;
            case 3:
                column = "user_id";
                break;
            case 4:
            	column = "type";
            	break;
            default:
                throw new IllegalArgumentException("Unsupported Notification update index: " + fieldIndex);
        }

        String sql = "UPDATE notifications SET " + column + " = ? WHERE id = ?";

        try (Connection conn = DatabaseRun.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            if (fieldIndex == 2) {
                boolean seen;
                if (newValue instanceof Boolean) {
                    seen = (Boolean) newValue;
                } else if (newValue instanceof Number) {
                    seen = ((Number) newValue).intValue() != 0;
                } else {
                    String val = newValue.toString().trim().toLowerCase();
                    if ("true".equals(val) || "1".equals(val)) {
                        seen = true;
                    } else if ("false".equals(val) || "0".equals(val)) {
                        seen = false;
                    } else {
                        throw new IllegalArgumentException("Invalid boolean value for seen: " + newValue);
                    }
                }
                pstmt.setBoolean(1, seen);
            } else if (fieldIndex == 3) {
                pstmt.setInt(1, Integer.parseInt(newValue.toString().trim()));
            } else {
                pstmt.setString(1, newValue.toString().trim());
            }

            pstmt.setInt(2, id);
            return pstmt.executeUpdate() > 0;

        } catch (SQLException | IllegalArgumentException e) {
            System.err.println("Error in NotificationDAO.updateBy (id=" + id + ", index=" + fieldIndex + "): " + e.getMessage());
            return false;
        }
    }
    //------------------------------------------------
    public static boolean deleteًUserByUserId(int userId) {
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

	@Override
	public boolean deletenotificationByUserId(int userId) {
	      String sql = "DELETE FROM notifications WHERE user_id = ?";

          try (Connection conn = DatabaseRun.getConnection();
               PreparedStatement pstmt = conn.prepareStatement(sql)) {

              pstmt.setInt(1, userId);
              return pstmt.executeUpdate() > 0;

          } catch (SQLException e) {
              System.err.println("Error in NotificationDAO.deleteByUserId (userId=" + userId + "): " + e.getMessage());
              return false;}
	}

}
