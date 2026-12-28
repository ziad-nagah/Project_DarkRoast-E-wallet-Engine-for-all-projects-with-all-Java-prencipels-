package com.ziad.pay.repository.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import com.ziad.pay.DAOs.request.TransactionRequestDAO;
import com.ziad.pay.enums.TransactionStatus;
import com.ziad.pay.enums.TransactionType;
import com.ziad.pay.model.Transaction;
import com.ziad.pay.repository.DatabaseRun;
import com.ziad.pay.repository.TransactonRepo;

public class TransactionRepoImpl implements TransactonRepo {

	@Override
	public void insertTransaction(TransactionRequestDAO transactionDAO) {
		String sql = "INSERT INTO transactions(amount, type, sender, reciver, status) VALUES(?, ?, ?, ?, ?)";
		   try(Connection conn = DatabaseRun.getConnection();
		             PreparedStatement pstmt = conn.prepareStatement(sql)){
	  		        pstmt.setDouble(1, transactionDAO.getAmount());
		            pstmt.setString(2, transactionDAO.getType().name());
		            pstmt.setInt(3, transactionDAO.getSender());
		            pstmt.setInt(4, transactionDAO.getReciver());
		            pstmt.setString(5, transactionDAO.getStatus().name());
		            pstmt.executeUpdate();
		            
		            System.out.println("transaction added: ");
	  		   
	  	   }catch(SQLException e) {
		            System.err.println("Error inserting transaction: " + e.getMessage());

		             }
	}

	@Override
	public void getAllTransactions() {
  	    String sql = "SELECT id, amount, type, sender, reciver,status FROM transactions";

	    try (Connection conn = DatabaseRun.getConnection();
	         Statement stmt = conn.createStatement();
	         ResultSet rs = stmt.executeQuery(sql)) {


	        while (rs.next()) {
	            String statusStr = rs.getString("status");
	            Transaction tx = new Transaction(
	                rs.getInt("id"),
	                rs.getDouble("amount"),
	                TransactionType.valueOf(rs.getString("type").toUpperCase()),
	                rs.getInt("sender"),
	                rs.getInt("reciver"),
	                statusStr != null ? TransactionStatus.valueOf(statusStr.toUpperCase()) : null
	            );
	            System.out.println(tx.toString());
	        }

	    } catch (SQLException e) {
	        System.err.println("Error reading transactions: " + e.getMessage());
	    }
	}

	@Override
	public Transaction getTransactionById(int id) {
        String sql = "SELECT id, amount, type, sender, reciver, status FROM transactions WHERE id = ?";

        try (Connection conn = DatabaseRun.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String statusStr = rs.getString("status");
                    return new Transaction(
                        rs.getInt("id"),
                        rs.getDouble("amount"),
                        TransactionType.valueOf(rs.getString("type").toUpperCase()),
                        rs.getInt("sender"),
                        rs.getInt("reciver"),
                        statusStr != null ? TransactionStatus.valueOf(statusStr.toUpperCase()) : null
                    );
                }
            }

        } catch (SQLException e) {
            System.err.println("Error finding transaction by id (" + id + "): " + e.getMessage());
        }

        return null;
	}

	@Override
	public Transaction transactionfindBy(int fieldIndex, Object value) {
        if (value == null) {
            return null;
        }

        String column;
        switch (fieldIndex) {
            case 0:
                column = "id";
                break;
            case 1:
                column = "sender";
                break;
            case 2:
                column = "reciver";
                break;
            case 3:
                column = "type";
                break;
            default:
                throw new IllegalArgumentException("Unsupported Transaction search index: " + fieldIndex);
        }

        String sql = "SELECT id, amount, type, sender, reciver, status FROM transactions WHERE " + column + " = ?";

        try (Connection conn = DatabaseRun.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            if (fieldIndex >= 0 && fieldIndex <= 2) {
                pstmt.setInt(1, Integer.parseInt(value.toString().trim()));
            } else if (value instanceof TransactionType) {
                pstmt.setString(1, ((TransactionType) value).name());
            } else {
                pstmt.setString(1, value.toString().trim().toUpperCase());
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String statusStr = rs.getString("status");
                    return new Transaction(
                        rs.getInt("id"),
                        rs.getDouble("amount"),
                        TransactionType.valueOf(rs.getString("type").toUpperCase()),
                        rs.getInt("sender"),
                        rs.getInt("reciver"),
                        statusStr != null ? TransactionStatus.valueOf(statusStr.toUpperCase()) : null
                    );
                }
            }

        } catch (SQLException | NumberFormatException e) {
            System.err.println("Error in TransactionDAO.findBy (index=" + fieldIndex + "): " + e.getMessage());
        }

        return null;
	}

	@Override
	public boolean transactionUpdateBy(int id, int fieldIndex, Object newValue) {
        if (newValue == null) {
            return false;
        }

        String column;
        switch (fieldIndex) {
            case 0:
                column = "amount";
                break;
            case 1:
                column = "type";
                break;
            case 2:
                column = "sender";
                break;
            case 3:
                column = "reciver";
                break;
            case 4:
                column = "status";
                break;
            default:
                throw new IllegalArgumentException("Unsupported Transaction update index: " + fieldIndex);
        }

        String sql = "UPDATE transactions SET " + column + " = ? WHERE id = ?";

        try (Connection conn = DatabaseRun.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            if (fieldIndex == 0) {
                double amount = (newValue instanceof Number)
                        ? ((Number) newValue).doubleValue()
                        : Double.parseDouble(newValue.toString().trim());
                pstmt.setDouble(1, amount);
            } else if (fieldIndex == 2 || fieldIndex == 3) {
                pstmt.setInt(1, Integer.parseInt(newValue.toString().trim()));
            } else if (newValue instanceof Enum<?>) {
                pstmt.setString(1, ((Enum<?>) newValue).name());
            } else {
                pstmt.setString(1, newValue.toString().trim().toUpperCase());
            }

            pstmt.setInt(2, id);
            return pstmt.executeUpdate() > 0;

        } catch (SQLException | NumberFormatException e) {
            System.err.println("Error in TransactionDAO.updateBy (id=" + id + ", index=" + fieldIndex + "): " + e.getMessage());
            return false;
        }
	}

	@Override
	public boolean deletetransactionByUserId(int userId) {
	      String sql = "DELETE FROM transactions WHERE user_id = ?";

          try (Connection conn = DatabaseRun.getConnection();
               PreparedStatement pstmt = conn.prepareStatement(sql)) {

              pstmt.setInt(1, userId);
              return pstmt.executeUpdate() > 0;

          } catch (SQLException e) {
              System.err.println("Error in TransactionDAO.deleteByUserId (userId=" + userId + "): " + e.getMessage());
              return false;
          }
	}

}
