package com.ziad.pay.repository;

import com.ziad.pay.DAOs.request.UserRequestDAO;
import com.ziad.pay.model.User;

public interface UserRepo {
	 void insertUser(UserRequestDAO userDAO);
	 void getAllUsers();
	 User getUserById(int id);
	 User userfindBy(int fieldIndex, Object value);
	 boolean  userupdateBy(int id, int fieldIndex, Object newValue);
	 boolean deleteًUserByUserId(int userId);
}
