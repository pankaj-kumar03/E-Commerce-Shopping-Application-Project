package com.ecom.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecom.model.Card;

public interface CardRepository extends JpaRepository<Card, Integer>{
	
	public Card findByProductIdAndUserDetailId(Integer productId, Integer userDetailId);

	public Integer countByUserDetailId(Integer userDetailId);

	public List<Card> findByUserDetailId(Integer userDetailId);
}
 