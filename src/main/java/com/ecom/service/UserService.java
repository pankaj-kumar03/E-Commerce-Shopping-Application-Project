package com.ecom.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.ecom.model.UserDetail;

public interface UserService {
	public UserDetail saveUser(UserDetail user);
	public UserDetail getUserByEmail(String email);
	public List<UserDetail> getUsers(String role);
	public Boolean updateAccountStatus(Integer id, Boolean status);
	
	public void increaseFailedAttempt(UserDetail userDetail);
	public void userAccountLock(UserDetail userDetail);
	public boolean unlockAccountTimeExpired(UserDetail userDetail);
	public void resetAttempt(int userId);
	public void updateUserResetToken(String email, String resetToken);
	public UserDetail getUserByToken(String token);
	public UserDetail updateUser(UserDetail userDetail);
	public UserDetail updateUserProfile(UserDetail userDetail, MultipartFile img);
	
	public UserDetail saveAdmin(UserDetail user);
}
