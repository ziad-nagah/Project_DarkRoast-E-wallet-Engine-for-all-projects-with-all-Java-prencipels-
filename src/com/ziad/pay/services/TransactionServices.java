package com.ziad.pay.services;

import com.ziad.pay.DAOs.TransactionDAO;

public interface TransactionServices {
    boolean send(double amount);

    boolean requestRefund(TransactionDAO original);

    boolean acceptRefund(boolean choice, TransactionDAO transaction);
}
