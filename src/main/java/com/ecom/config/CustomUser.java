package com.ecom.config;

import java.util.Arrays;
import java.util.Collection;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.ecom.model.UserDetail;

public class CustomUser implements UserDetails{
	
	private static final long serialVersionUID = 1L;
	private UserDetail userDetail;
		
	public CustomUser(UserDetail userDetail) {
		super();
		this.userDetail = userDetail;
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		SimpleGrantedAuthority authority = new SimpleGrantedAuthority(userDetail.getRole());
		return Arrays.asList(authority);
	}

	@Override
	public String getPassword() {
		// TODO Auto-generated method stub
		return userDetail.getPassword();
	}

	@Override
	public String getUsername() {
		// TODO Auto-generated method stub
		return userDetail.getEmail();
	}
	
	@Override
	public boolean isAccountNonExpired() {
		return true;
	}
	
	@Override
	public boolean isAccountNonLocked() {
		return userDetail.getAccountNonLocked();
	}
	
	@Override
	public boolean isCredentialsNonExpired() {
		return true;
	}
	
	@Override
	public boolean isEnabled() {
		return userDetail.getIsEnable();
	}
	
}
