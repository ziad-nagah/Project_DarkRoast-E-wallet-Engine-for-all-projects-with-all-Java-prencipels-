package com.ziad.pay.services;

public interface UserService {
    boolean signUp();

    boolean login();

    boolean updateAccount(String newName, String newPhone, String newPasswd);

    boolean deleteAccount();
}
