package com.ziad.pay.services.impl;

import com.ziad.pay.mappers.UserMapper;
import com.ziad.pay.repository.UserRepo;
import com.ziad.pay.repository.impl.UserRepoImpl;
import com.ziad.pay.DAOs.UserPhoneNameDAO;
import com.ziad.pay.DAOs.UserDAO;
import com.ziad.pay.DAOs.UserNamePasswdDAO;
import com.ziad.pay.DAOs.request.UserRequestDAO;
import com.ziad.pay.services.UserService;
public class UserServiceImpl implements UserService {
    private  UserRequestDAO user;
    UserMapper userMapper ;
    private final UserRepo userRepo = new UserRepoImpl();
    public UserServiceImpl() {
    }
    //------------------------------------------
    @Override
    public boolean signUp() { 
        if (user.getName() == null || user.getName().isBlank()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }
        if (user.getPhone() == null || user.getPhone().isBlank()) {
            throw new IllegalArgumentException("Phone cannot be empty.");
        }
        if (user.getPasswd() == null || user.getPasswd().length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters.");
        }

        String cleanUsername = user.getName().trim();
        String cleanPhone = user.getPhone().trim();

        UserPhoneNameDAO exist = userMapper.userToUserPoneNameDAO(userRepo.userfindBy(1, cleanUsername));
        if (exist != null && exist.getName() != null
                && exist.getName().equalsIgnoreCase(cleanUsername)) {
            throw new IllegalStateException("Username is already taken: " + cleanUsername);
        }

         exist = userMapper.userToUserPoneNameDAO(userRepo.userfindBy(2, cleanPhone)); // تأكد من رقم الـ index الخاص بالتليفون في userfindBy
        if (exist != null && exist.getPhone() != null
                && exist.getPhone().equalsIgnoreCase(cleanPhone)) {
            throw new IllegalStateException("Phone is already registered: " + cleanPhone);
        }

        UserRequestDAO userdao = new UserRequestDAO();
        userdao.setName(cleanUsername);
        userdao.setPhone(cleanPhone);
        userdao.setPasswd(user.getPasswd());

        userRepo.insertUser(userdao);
        return true;
    }
    //------------------------------------------
    @Override
    public boolean login() {
        if (user.getName() == null || user.getName().isBlank() || user.getPasswd() == null || user.getPasswd().isBlank()) {
            System.err.println("name and password are required.");
            return false;
        }
			UserNamePasswdDAO dao= userMapper.userToUserNamePasswdDAO(userRepo.userfindBy(1,user.getName())) ;	 
			  if (dao != null && dao.getPasswd().equals(user.getPasswd())) {
		            System.out.println("Logged in successfully: " + user.getName());
		            return true;
		        }
        System.err.println("Invalid phone or password.");
        return false;
    }
//-------------------------------------------
    @Override
    public boolean updateAccount( String newName, String newPhone,String newPasswd) {
    	boolean updated;
        if (newName == null || newName.isBlank() || newPhone == null || newPhone.isBlank()) {
            System.err.println("Name and phone cannot be empty.");
            return false;
        }

        UserDAO exist = userMapper.userToUserRisponseDAO(userRepo.userfindBy(1,user.getName()));
        if (exist == null) {
            System.err.println("User not found with id: " + user.getName());
            return false;
        }

        exist.setName(newName.trim());
        exist.setPhone(newPhone.trim());
        
        if(newPasswd == null) 
        	updated = userRepo.userupdateBy(exist.getId(),0,exist.getName()) &&
	          userRepo.userupdateBy(exist.getId(),1,exist.getPhone());
        	
        exist.setPasswd(newPasswd);
          updated = userRepo.userupdateBy(exist.getId(),0,exist.getName()) &&
    	          userRepo.userupdateBy(exist.getId(),1,exist.getPhone()) &&
    	          userRepo.userupdateBy(exist.getId(),2,exist.getPasswd());
        if (updated) {
            System.out.println("Account updated successfully.");     
        }else {System.err.print("one of youe data is repeated use new one");}
        return updated;
    }
//---------------------------------------------
    @Override
    public boolean deleteAccount() {
        UserDAO exist =userMapper.userToUserRisponseDAO(userRepo.userfindBy(1,user.getName()));
        if (exist == null) {
            System.err.println("User not found with id: " + user.getName());
            return false;
        }

        boolean deleted = userRepo.deleteًUserByUserId(exist.getId());
        if (deleted) {
            System.out.println("Account deleted successfully.");
        }
        return deleted;
    }
 
    }

