package com.ecom.serviceImpl;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.web.multipart.MultipartFile;

import com.ecom.model.UserDetail;
import com.ecom.repository.UserRepository;
import com.ecom.service.FileService;
import com.ecom.service.UserService;
import com.ecom.util.AppConstant;
import com.ecom.util.BucketType;
import com.ecom.util.CommonUtil;

@Service
public class userServiceImpl implements UserService {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	@Lazy
	private PasswordEncoder passwordEncoder;
	
	@Autowired
	@Lazy
	private CommonUtil commonUtil;
	
	@Autowired
	private FileService fileService;

	@Override
	public UserDetail saveUser(UserDetail user) {
		
		UserDetail existingUser = userRepository.findByEmail(user.getEmail());
		if (existingUser!=null) {
			return null;
		}

		user.setRole("ROLE_USER");
		user.setIsEnable(true);
		user.setAccountNonLocked(true);
		user.setFailedAttempt(0);

		String encodePassword = passwordEncoder.encode(user.getPassword());
		user.setPassword(encodePassword);
		UserDetail saveUser = userRepository.save(user);
		return saveUser;
	}

	@Override
	public UserDetail getUserByEmail(String email) {

		return userRepository.findByEmail(email);
	}

	@Override
	public List<UserDetail> getUsers(String role) {

		return userRepository.findByRole(role);
	}

	@Override
	public Boolean updateAccountStatus(Integer id, Boolean status) {
		Optional<UserDetail> findbyId = userRepository.findById(id);
		if (findbyId.isPresent()) {
			UserDetail userDetail = findbyId.get();
			userDetail.setIsEnable(status);
			userRepository.save(userDetail);
		}
		return true;
	}

	@Override
	public void increaseFailedAttempt(UserDetail userDetail) {
		int attempt = userDetail.getFailedAttempt() + 1;
		userDetail.setFailedAttempt(attempt);
		userRepository.save(userDetail);
	}

	@Override
	public void userAccountLock(UserDetail userDetail) {
		userDetail.setAccountNonLocked(false);
		userDetail.setLockTime(new Date());
		userRepository.save(userDetail);

	}

	@Override
	public boolean unlockAccountTimeExpired(UserDetail userDetail) {
		long lockTime = userDetail.getLockTime().getTime();
		long unlockTime = lockTime + AppConstant.UNLOCK_DURATION_TIME;
		long currentTime = System.currentTimeMillis();

		if (unlockTime < currentTime) {
			userDetail.setAccountNonLocked(true);
			userDetail.setFailedAttempt(0);
			userDetail.setLockTime(null);
			userRepository.save(userDetail);
			return true;
		}
		return false;
	}

	@Override
	public void resetAttempt(int userId) {

	}

	@Override
	public void updateUserResetToken(String email, String resetToken) {

		UserDetail findByEmail = userRepository.findByEmail(email);
		findByEmail.setResetToken(resetToken);
		userRepository.save(findByEmail);

	}

	@Override
	public UserDetail getUserByToken(String token) {
		return userRepository.findByResetToken(token);

	}

	@Override
	public UserDetail updateUser(UserDetail userDetail) {

		return userRepository.save(userDetail);
	}

	@Override
	public UserDetail updateUserProfile(UserDetail userDetail, MultipartFile img) {
		UserDetail dbuser = userRepository.findById(userDetail.getId()).get();
		if (!img.isEmpty()) {
			String imageUrl = commonUtil.getImageUrl(img, BucketType.PROFILE.getId());
			dbuser.setProfileImage(imageUrl);
		}

		if (!ObjectUtils.isEmpty(dbuser)) {
			dbuser.setName(userDetail.getName());
			dbuser.setMobileNumber(userDetail.getMobileNumber());
			dbuser.setAddress(userDetail.getAddress());
			dbuser.setCity(userDetail.getCity());
			dbuser.setState(userDetail.getState());
			dbuser.setPincode(userDetail.getPincode());

			dbuser = userRepository.save(dbuser);
		}

		try {
			if (!img.isEmpty()) {
				fileService.uploadFileS3(img, BucketType.PROFILE.getId());
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return dbuser;
	}

	@Override
	public UserDetail saveAdmin(UserDetail user) {
		user.setRole("ROLE_ADMIN");
		user.setIsEnable(true);
		user.setAccountNonLocked(true);
		user.setFailedAttempt(0);

		String encodePassword = passwordEncoder.encode(user.getPassword());
		user.setPassword(encodePassword);
		UserDetail saveAdmin = userRepository.save(user);
		return saveAdmin;
	}

}
