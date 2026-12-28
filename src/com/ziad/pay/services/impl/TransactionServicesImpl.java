	package com.ziad.pay.services.impl;

import com.ziad.pay.DAOs.TransactionDAO;
import com.ziad.pay.DAOs.WalletDAO;
import com.ziad.pay.DAOs.request.TransactionRequestDAO;
import com.ziad.pay.enums.TransactionStatus;
import com.ziad.pay.enums.TransactionType;
import com.ziad.pay.mappers.TransactionMapper;
import com.ziad.pay.repository.TransactonRepo;
import com.ziad.pay.repository.WalletRepo;
import com.ziad.pay.repository.impl.TransactionRepoImpl;
import com.ziad.pay.repository.impl.WalletRepoImpl;
import com.ziad.pay.services.TransactionServices;


	public class TransactionServicesImpl implements TransactionServices {
		private TransactionMapper transactionMapper;
		private final TransactonRepo transactionRepo = new TransactionRepoImpl();
		private final WalletRepo walletRepo = new WalletRepoImpl();

		private WalletDAO fromWallet;
		private WalletDAO toWallet;

	    public TransactionServicesImpl( WalletDAO fromWallet,WalletDAO toWallet) {
			this.fromWallet =fromWallet;
			this.toWallet =toWallet;
		}

		// 1. إرسال مبلغ من محفظة لأخرى
	    @Override
	    public boolean send(double amount) {
	        if (fromWallet == null || toWallet == null) {
	            throw new IllegalArgumentException("Source and destination wallets cannot be null.");
	        }
	        if (fromWallet == toWallet || fromWallet.getId() == toWallet.getId()) {
	            throw new IllegalArgumentException("Cannot send money to the same wallet.");
	        }
	        if (amount <= 0) {
	            throw new IllegalArgumentException("Amount must be greater than zero.");
	        }
	        if (fromWallet.getBalance() < amount) {
	            throw new IllegalStateException("Insufficient balance in sender wallet.");
	        }

	        fromWallet.setBalance(fromWallet.getBalance() - amount);
	        toWallet.setBalance(toWallet.getBalance() + amount);

	        TransactionRequestDAO tx = new TransactionRequestDAO();
	        tx.setAmount(amount);
	        tx.setSender(fromWallet.getId());
	        tx.setReciver(toWallet.getId());
	        tx.setType(TransactionType.SEND);
	        tx.setStatus(TransactionStatus.COMPLETED);

	        
	        if(tx.getStatus().equals(TransactionStatus.COMPLETED)) {
	        	walletRepo.walletupdateBy(tx.getSender(), 2, fromWallet.getBalance());
	        	walletRepo.walletupdateBy(tx.getSender(), 2, toWallet.getBalance());
	        	transactionRepo.insertTransaction(tx);
	        }
	        return true;
	    }

	    // 2. طلب ريفاند على معاملة موجودة
	    @Override
	    public boolean requestRefund(TransactionDAO original) {
	        TransactionRequestDAO originalTransaction = transactionMapper.transactionToTransactionRequestDAO(transactionRepo.transactionfindBy(0, original.getId()));
	        if (originalTransaction == null) {
	            throw new IllegalArgumentException("Original transaction not found " );
	        }
	        if (!TransactionStatus.COMPLETED.equals(originalTransaction.getStatus())) {
	            throw new IllegalStateException("Refund can only be requested for a COMPLETED transaction.");
	        }

	        originalTransaction.setType(TransactionType.REFUND_REQUEST);
	        originalTransaction.setStatus(TransactionStatus.PENDING);
	        transactionRepo.insertTransaction(originalTransaction);
	        return true;
	    }

	    // 3. قبول الريفاند وإرجاع المبلغ للمُرسِل
	    @Override
	    public boolean acceptRefund(boolean choice , TransactionDAO transaction) {
	    	
	        if (fromWallet == null || toWallet == null ||fromWallet == null) {
	            throw new IllegalArgumentException("Wallets cannot be null.");
	        }

	        TransactionRequestDAO tx =transactionMapper.transactionToTransactionRequestDAO(transactionRepo.transactionfindBy(0, transaction.getId()));
	        if (tx == null) {
	            throw new IllegalArgumentException("Transaction not found");
	        }
	        if(!choice) {
	        	tx.setStatus(TransactionStatus.REFUSED);
	    		transactionRepo.insertTransaction(tx);
	    		return false;
	    		}
	       
	        if (!TransactionType.REFUND_REQUEST.equals(tx.getType())) {
	            throw new IllegalStateException("Transaction is not in REFUND_REQUESTED state.");
	        }
            
	        double refundAmount = tx.getAmount();
	      

	        fromWallet.setBalance(toWallet.getBalance() - refundAmount);
	        toWallet.setBalance(fromWallet.getBalance() + refundAmount);
	        tx.setStatus(TransactionStatus.COMPLETED);
	        walletRepo.walletupdateBy(tx.getSender(), 2, fromWallet.getBalance());
        	walletRepo.walletupdateBy(tx.getSender(), 2, toWallet.getBalance());
        	transactionRepo.insertTransaction(tx);
            
	        return true;
	    }

	   
	}

