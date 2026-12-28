package com.ziad.pay.DAOs.request;

import com.ziad.pay.enums.TransactionStatus;
import com.ziad.pay.enums.TransactionType;

public class TransactionRequestDAO {
    private double amount;
    private TransactionType type;
    private int sender;
    private int reciver;
    private TransactionStatus status;

    public TransactionRequestDAO() {
    }

    public TransactionRequestDAO(double amount, TransactionType type, int sender, int reciver, TransactionStatus status) {
        this.amount = amount;
        this.type = type;
        this.sender = sender;
        this.reciver = reciver;
        this.status = status;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public TransactionType getType() {
        return type;
    }

    public void setType(TransactionType type) {
        this.type = type;
    }

    public int getSender() {
        return sender;
    }

    public void setSender(int sender) {
        this.sender = sender;
    }

    public int getReciver() {
        return reciver;
    }

    public void setReciver(int reciver) {
        this.reciver = reciver;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public void setStatus(TransactionStatus status) {
        this.status = status;
    }
}
