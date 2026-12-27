package com.ziad.pay.repository;

import com.ziad.pay.DAOs.request.WalletRequestDAO;
import com.ziad.pay.model.Wallet;

public interface WalletRepo {
	void insertWallet(WalletRequestDAO walletDAO);
	void getAllWallets();
	Wallet getWalletById(int id);
	Wallet walletfindBy(int fieldIndex, Object value);
	boolean walletupdateBy(int id, int fieldIndex, Object newValue);
	boolean deletewalletByUserId(int userId);

}
