package com.ecom.serviceImpl;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.web.multipart.MultipartFile;

import com.ecom.model.Product;
import com.ecom.repository.ProductRepository;
import com.ecom.service.FileService;
import com.ecom.service.ProductService;
import com.ecom.util.BucketType;
import com.ecom.util.CommonUtil;

@Service
public class ProductServiceImpl implements ProductService {
	@Autowired
	private ProductRepository productRepository;
	@Autowired
	private CommonUtil commonUtil;
	@Autowired
	private FileService fileService;

	@Override
	public Product saveProduct(Product product) {

		return productRepository.save(product);
	}

	@Override
	public List<Product> getAllProducts() {

		return productRepository.findAll();
	}

	@Override
	public Boolean deleteProduct(Integer id) {
		Product product = productRepository.findById(id).orElse(null);
		if (!ObjectUtils.isEmpty(product)) {
			productRepository.delete(product);
			return true;
		}
		return false;
	}

	@Override
	public Product getProductById(Integer id) {
		Product product = productRepository.findById(id).orElse(null);
		return product;
	}

	@Override
	public Product updateProduct(Product product, MultipartFile multipartFile) {
		Product productById = getProductById(product.getId());
		
		String imageUrl = commonUtil.getImageUrl(multipartFile, BucketType.PRODUCT.getId());
		
		
		productById.setTitle(product.getTitle());
		productById.setDescription(product.getDescription());
		productById.setCategory(product.getCategory());
		productById.setPrice(product.getPrice());
		productById.setStock(product.getStock());
		productById.setIsActive(product.getIsActive());

		productById.setDiscount(product.getDiscount());
		Double discount = product.getPrice() * (product.getDiscount() / 100.0);
		Double discountPrice = product.getPrice() - discount;

		productById.setDiscountPrice(discountPrice);

//		if (!multipartFile.isEmpty()) {
//			productById.setImage(multipartFile.getOriginalFilename());
//		}
		productById.setImage(imageUrl);

		Product updateProduct = productRepository.save(productById);
		if (!ObjectUtils.isEmpty(updateProduct)) {
			if (!multipartFile.isEmpty()) {
				try {
//					File saveFile = new ClassPathResource("static/img/category_img").getFile();
//
//					Path path = Paths
//							.get(saveFile.getAbsolutePath() + File.separator + multipartFile.getOriginalFilename());
//					Files.copy(multipartFile.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
					
					fileService.uploadFileS3(multipartFile, BucketType.PRODUCT.getId());
					
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
			return product;
		}
		return null;
	}

	@Override
	public List<Product> getAllActiveProducts(String category) {
		List<Product> products = null;

		if (ObjectUtils.isEmpty(category)) {
			products = productRepository.findByIsActiveTrue();
		}else {
			products = productRepository.findByCategory(category);
		}
		return products;
	}

	@Override
	public List<Product> searchProduct(String ch) {
		return productRepository.findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(ch, ch);
	}

	@Override
	public Page<Product> getAllActiveProductPagination(Integer pageNo, Integer pageSize, String category) {
		Pageable pageable = PageRequest.of(pageNo, pageSize);
		Page<Product> pageProduct = null;
		if (ObjectUtils.isEmpty(category)) {
			pageProduct = productRepository.findByIsActiveTrue(pageable);
		}else {
			pageProduct = productRepository.findByCategory(pageable, category);
		}
		return pageProduct;
	}
	@Override
	public Page<Product> searchProductPagination(Integer pageNo, Integer pageSize, String ch) {
		Pageable pageable = PageRequest.of(pageNo, pageSize);
		return productRepository.findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(ch, ch, pageable);	
	}
	@Override
	public Page<Product> getAllProductsPagination(Integer pageNo, Integer pageSize) {
		Pageable pageable = PageRequest.of(pageNo, pageSize);
		return productRepository.findAll(pageable);
	}

	@Override
	public Page<Product> searchActiveProductPagination(Integer pageNum, Integer pageSized, String categories, String ch) {
		
		Page<Product> pageProduct = null;
		
		Pageable pageable = PageRequest.of(pageNum, pageSized);
		pageProduct = productRepository.findByisActiveTrueAndTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(ch, ch, pageable);	
		
//		if (ObjectUtils.isEmpty(categories)) {
//			pageProduct = productRepository.findByIsActiveTrue(pageable);
//		}else {
//			pageProduct = productRepository.findByCategory(pageable, categories);
//		}
		return pageProduct;
	}
}
