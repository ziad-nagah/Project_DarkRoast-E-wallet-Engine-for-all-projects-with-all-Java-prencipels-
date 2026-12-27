package com.ziad.pay.repository.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import com.ziad.pay.DAOs.request.WalletRequestDAO;
import com.ziad.pay.model.Wallet;
import com.ziad.pay.repository.DatabaseRun;
import com.ziad.pay.repository.WalletRepo;

public class WalletRepoImpl implements WalletRepo {

	@Override
	public void insertWallet(WalletRequestDAO walletDAO) {
		 String sql = "INSERT INTO wallets(wallet_name, user, balance) VALUES(?, ?, ?)";
  	   try(Connection conn = DatabaseRun.getConnection();
	             PreparedStatement pstmt = conn.prepareStatement(sql)){
  		    pstmt.setString(1, walletDAO.getWalletName());
	            pstmt.setInt(2, walletDAO.getUser());
	            pstmt.setDouble(3, walletDAO.getBalance());
	            pstmt.executeUpdate();
	            
	            System.out.println("wallet added: ");
  		   
  	   }catch(SQLException e) {
	            System.err.println("Error inserting wallet: " + e.getMessage());

	             }

	}

	@Override
	public void getAllWallets() {
  	    String sql = "SELECT id, wallet_name, user, balance FROM wallets";

	    try (Connection conn = DatabaseRun.getConnection();
	         Statement stmt = conn.createStatement();
	         ResultSet rs = stmt.executeQuery(sql)) {


	        while (rs.next()) {
	            Wallet wallet = new Wallet(
	                rs.getInt("id"),
	                rs.getString("wallet_name"),
	                rs.getInt("user"),
	                rs.getDouble("balance")
	            );
	            System.out.println(wallet.toString());
	        }

	    } catch (SQLException e) {
	        System.err.println("Error reading wallets: " + e.getMessage());
	    }
	}

	@Override
	public Wallet getWalletById(int id) {
        String sql = "SELECT id, wallet_name, user, balance FROM wallets WHERE id = ?";

        try (Connection conn = DatabaseRun.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Wallet(
                        rs.getInt("id"),
                        rs.getString("wallet_name"),
                        rs.getInt("user"),
                        rs.getDouble("balance")
                    );
                }
            }

        } catch (SQLException e) {
            System.err.println("Error finding wallet by id (" + id + "): " + e.getMessage());
        }

        return null;
	}

	@Override
	public Wallet walletfindBy(int fieldIndex, Object value) {
        if (value == null) {
            return null;
        }

        String column;
        switch (fieldIndex) {
            case 0:
                column = "id";
                break;
            case 1:
                column = "user";
                break;
            case 2:
                column = "wallet_name";
                break;
            case 3:
                column = "balance";
                break;
            default:
                throw new IllegalArgumentException("Unsupported Wallet search index: " + fieldIndex);
        }

        String sql = "SELECT id, wallet_name, user, balance FROM wallets WHERE " + column + " = ?";

        try (Connection conn = DatabaseRun.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            if (fieldIndex == 0 || fieldIndex == 1) {
                pstmt.setInt(1, Integer.parseInt(value.toString().trim()));
            } else {
                pstmt.setString(1, value.toString().trim());
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Wallet(
                        rs.getInt("id"),
                        rs.getString("wallet_name"),
                        rs.getInt("user"),
                        rs.getDouble("balance")
                    );
                }
            }

        } catch (SQLException | NumberFormatException e) {
            System.err.println("Error in WalletDAO.findBy (index=" + fieldIndex + "): " + e.getMessage());
        }

        return null;
	}

	@Override
	public boolean walletupdateBy(int id, int fieldIndex, Object newValue) {
        if (newValue == null) {
            return false;
        }

        String column;
        switch (fieldIndex) {
            case 0:
                column = "wallet_name";
                break;
            case 1:
                column = "user";
                break;
            case 2:
                column = "balance";
                break;
            default:
                throw new IllegalArgumentException("Unsupported Wallet update index: " + fieldIndex);
        }

        String sql = "UPDATE wallets SET " + column + " = ? WHERE id = ?";

        try (Connection conn = DatabaseRun.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            if (fieldIndex == 1) {
                pstmt.setInt(1, Integer.parseInt(newValue.toString().trim()));
            } else if (fieldIndex == 2) {
                double balance = (newValue instanceof Number)
                        ? ((Number) newValue).doubleValue()
                        : Double.parseDouble(newValue.toString().trim());
                pstmt.setDouble(1, balance);
            } else {
                pstmt.setString(1, newValue.toString().trim());
            }

            pstmt.setInt(2, id);
            return pstmt.executeUpdate() > 0;

        } catch (SQLException | NumberFormatException e) {
            System.err.println("Error in WalletDAO.updateBy (id=" + id + ", index=" + fieldIndex + "): " + e.getMessage());
            return false;
        }
	}

	@Override
	public boolean deletewalletByUserId(int userId) {
        String sql = "DELETE FROM wallets WHERE user = ?";

        try (Connection conn = DatabaseRun.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error in WalletDAO.deleteByUserId (userId=" + userId + "): " + e.getMessage());
            return false;
        }
	}

}
