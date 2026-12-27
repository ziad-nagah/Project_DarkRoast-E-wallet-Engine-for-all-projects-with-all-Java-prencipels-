package com.ziad.pay.services;

public interface WalletServices {
    boolean createWallet();

    void connectToUser();

    void deposit(double amount);

    void withdraw(double amount);
}
