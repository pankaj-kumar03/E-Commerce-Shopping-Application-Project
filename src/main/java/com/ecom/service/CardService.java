package com.ecom.service;

import java.util.List;


import com.ecom.model.Card;


public interface CardService {

	public Card saveCard(Integer productId, Integer userDetailId);
	
	public List<Card> getCardByUser(Integer userDetailId);
	
	public Integer getCountCard(Integer userDetailId);

	public void updateQuantity(String sy, Integer cid);
}
