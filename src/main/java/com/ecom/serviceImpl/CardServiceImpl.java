package com.ecom.serviceImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import com.ecom.model.Card;
import com.ecom.model.Product;
import com.ecom.model.UserDetail;
import com.ecom.repository.CardRepository;
import com.ecom.repository.ProductRepository;
import com.ecom.repository.UserRepository;
import com.ecom.service.CardService;

@Service
public class CardServiceImpl implements CardService {

	@Autowired
	private CardRepository cardRepository;
	@Autowired
	private UserRepository userRepository;
	@Autowired
	private ProductRepository productRepository;

//	@Override
//	public Card saveCard(Integer productId, Integer userDetailId) {
//		
//		 UserDetail userDetail = userRepository.findById(userDetailId).get();
//		 Product product = productRepository.findById(productId).get();
//		
//		 Card cardStatus = cardRepository.findByProductIdAndUserDetailId(productId, userDetailId);
//		 
//		 Card card = null;
//		 
//		 if (ObjectUtils.isEmpty(cardStatus)) {
//			card = new Card();
//			card.setProduct(product);
//			card.setUserDetail(userDetail);
//			card.setQuantity(1);
//			card.setTotalPrice(1 * product.getDiscountPrice());
//		}else {
//			card=cardStatus;
//			card.setQuantity(card.getQuantity() + 1);
//			card.setTotalPrice(card.getQuantity() * card.getProduct().getDiscountPrice());
//		}
//		 
//		 Card saveCard = cardRepository.save(card);
//		 
//		 return saveCard;
//	}

	@Override
	public Card saveCard(Integer productId, Integer userDetailId) {

		UserDetail userDetail = userRepository.findById(userDetailId).get();
		Product product = productRepository.findById(productId).get();

		// Check if the product is already in the cart for this user
		Card cardStatus = cardRepository.findByProductIdAndUserDetailId(productId, userDetailId);

		Card card = null;

		if (ObjectUtils.isEmpty(cardStatus)) {
			// Case 1: Product cart mein nahi hai, toh naya entry banayein
			card = new Card();
			card.setProduct(product);
			card.setUserDetail(userDetail);
			card.setQuantity(1);
			card.setTotalPrice(1 * product.getDiscountPrice());
		} else {
			// Case 2: Product pehle se cart mein hai, toh quantity update karein
			card = cardStatus;

			// Null check handling for quantity
			Integer currentQty = (card.getQuantity() != null) ? card.getQuantity() : 0;
			int nextQty = currentQty + 1;

			card.setQuantity(nextQty);
			card.setTotalPrice(nextQty * product.getDiscountPrice());
		}

		return cardRepository.save(card);
	}

	@Override
	public List<Card> getCardByUser(Integer userDetailId) {
		List<Card> cards = cardRepository.findByUserDetailId(userDetailId);
		Double totalOrderPrice = 0.0;
		List<Card> updateCards = new ArrayList<>();

		for (Card c : cards) {
			Double totalPrice = (c.getProduct().getDiscountPrice() * c.getQuantity());
			c.setTotalPrice(totalPrice);

			totalOrderPrice = totalOrderPrice + totalPrice;
			c.setTotalOrderPrice(totalOrderPrice);
			updateCards.add(c);
		}

		return updateCards;
	}

	@Override
	public Integer getCountCard(Integer userDetailId) {
		Integer countByUserId = cardRepository.countByUserDetailId(userDetailId);
		return countByUserId;
	}

	@Override
	public void updateQuantity(String sy, Integer cid) {
		Optional<Card> optionalCard = cardRepository.findById(cid);

		if (optionalCard.isPresent()) {
			Card card = optionalCard.get();
			Integer updateQuantity;
			
			if (sy.equalsIgnoreCase("de")) {				
				updateQuantity = card.getQuantity() - 1;
				if (updateQuantity <= 0) {
					cardRepository.delete(card);
					return;
				}

			} else {
				updateQuantity = card.getQuantity() + 1;
			}

			card.setQuantity(updateQuantity);
			cardRepository.save(card);
		}
	}

}
