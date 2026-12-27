package com.ziad.pay.services.impl;

import com.ziad.pay.DAOs.UserDAO;
import com.ziad.pay.DAOs.WalletDAO;
import com.ziad.pay.DAOs.request.UserRequestDAO;
import com.ziad.pay.DAOs.request.WalletRequestDAO;
import com.ziad.pay.mappers.UserMapper;
import com.ziad.pay.mappers.WalletMapper;
import com.ziad.pay.repository.UserRepo;
import com.ziad.pay.repository.WalletRepo;
import com.ziad.pay.repository.impl.UserRepoImpl;
import com.ziad.pay.repository.impl.WalletRepoImpl;
import com.ziad.pay.services.WalletServices;

public class WalletServicesRename implements WalletServices {
    private final UserRequestDAO user;
    private final WalletRequestDAO wallet;
    private WalletMapper walletMapper;
    private UserMapper userMapper;
    private final WalletRepo walletRepo = new WalletRepoImpl();
    private final UserRepo userRepo = new UserRepoImpl();
    // IoC via Constructor Injection
    public WalletServicesRename(UserRequestDAO user, WalletRequestDAO wallet) {
        this.user = user;
        this.wallet = wallet;
    }

    // إنشاء محفظة جديدة وربطها بالمستخدم الحالي
    @Override
    public boolean createWallet() {
        if (this.user == null) {
            throw new IllegalStateException("Connect a user first before creating a wallet.");
        }
        if (wallet.getWalletName() == null || wallet.getWalletName().isBlank()) {
            throw new IllegalArgumentException("Wallet name cannot be empty.");
        }
       
       
        walletRepo.insertWallet(wallet);
        return true;
    }
    // دالة خفيفة لربط حساب المستخدم بالمحفظة
    @Override
    public void connectToUser() {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null.");
        }
        if (wallet == null) {
            throw new IllegalArgumentException("Wallet cannot be null.");
        }
        UserDAO userdao = userMapper.userToUserRisponseDAO(userRepo.userfindBy(1, user.getName())) ;
        WalletDAO walletdao = walletMapper.WalletToWalletRisponseDAO(walletRepo.walletfindBy(1, userdao.getId())) ;
        walletdao.setId(walletRepo.walletfindBy(1, userdao.getId()).getId()); 
        walletdao.setUser(userdao.getId());
        walletRepo.walletupdateBy(walletdao.getId(), 1, wallet.getUser());
    }

    // إيداع مبلغ
    @Override
    public void deposit(double amount) {
        if (this.wallet == null) {
            throw new IllegalStateException("No wallet connected.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be greater than zero.");
        }

        this.wallet.setBalance(this.wallet.getBalance() + amount);
        int walletId = walletRepo.walletfindBy(1, wallet.getWalletName()).getId();
        walletRepo.walletupdateBy(walletId, 2,wallet.getBalance());
    }

    // سحب مبلغ
    @Override
    public void withdraw(double amount) {
        if (this.wallet == null) {
            throw new IllegalStateException("No wallet connected.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be greater than zero.");
        }
        if (this.wallet.getBalance() < amount) {
            throw new IllegalStateException("Insufficient balance.");
        }

        this.wallet.setBalance(this.wallet.getBalance() - amount);
        int walletId = walletRepo.walletfindBy(1, wallet.getWalletName()).getId();
        walletRepo.walletupdateBy(walletId, 2,wallet.getBalance());
    }

   
}
