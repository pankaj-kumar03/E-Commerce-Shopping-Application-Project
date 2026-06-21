package com.ecom.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecom.model.UserDetail;
import java.util.List;


public interface UserRepository extends JpaRepository<UserDetail, Integer>{
	
	public UserDetail findByEmail(String email);

	public List<UserDetail> findByRole(String role);
	
	public UserDetail findByResetToken(String token);
	
}
