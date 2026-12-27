package com.ziad.pay.repository;

import com.ziad.pay.DAOs.request.TransactionRequestDAO;
import com.ziad.pay.model.Transaction;

public interface TransactonRepo {
	void insertTransaction(TransactionRequestDAO transactionDAO);
	void getAllTransactions();
	Transaction getTransactionById(int id);
	Transaction transactionfindBy(int fieldIndex, Object value);
	boolean transactionUpdateBy(int id, int fieldIndex, Object newValue);
	boolean deletetransactionByUserId(int userId);
}
