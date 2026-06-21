package com.ecom.controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.domain.Page;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ecom.model.Category;
import com.ecom.model.Product;
import com.ecom.model.ProductOrder;
import com.ecom.model.UserDetail;
import com.ecom.service.CardService;
import com.ecom.service.CategoryService;
import com.ecom.service.FileService;
import com.ecom.service.OrderService;
import com.ecom.service.ProductService;
import com.ecom.service.UserService;
import com.ecom.util.BucketType;
import com.ecom.util.CommonUtil;
import com.ecom.util.OrderStatus;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin")
public class AdminController {

	@Autowired
	private CategoryService categoryService;
	@Autowired
	private ProductService productService;
	@Autowired
	private UserService userService;
	@Autowired
	private CardService cardService;

	@Autowired
	private OrderService orderService;

	@Autowired
	private CommonUtil commonUtil;

	@Autowired
	private PasswordEncoder passwordEncoder;
	
	@Autowired
	private FileService fileService;
	
	
	@ModelAttribute
	public void getUserDetails(Principal principal, Model model) {
		if (principal != null) {
			String email = principal.getName();
			UserDetail userDetail = userService.getUserByEmail(email);
			model.addAttribute("user", userDetail);
			Integer countCard = cardService.getCountCard(userDetail.getId());
			model.addAttribute("countCard", countCard);

			List<Category> allActiveCategory = categoryService.getAllActiveCategory();
			model.addAttribute("categorys", allActiveCategory);
		}
	}

	@GetMapping("/")
	public String index() {
		return "admin/admin_index";
	}

	@GetMapping("/loadAddProduct")
	public String loadAddProduct(Model model) {
		List<Category> category = categoryService.getAllCategory();
		model.addAttribute("categories", category);
		return "admin/add_product";
	}

	@GetMapping("/category")
	public String category(Model model, @RequestParam(name = "pageNo", defaultValue = "0") Integer pageNum,
			@RequestParam(name = "pageSize", defaultValue = "3") Integer pageSized) {
		model.addAttribute("categorys", categoryService.getAllCategory());
		System.out.println("AdminController.category()");

		Page<Category> page = categoryService.getAllActivepagination(pageSized, pageNum);

		List<Category> categories = page.getContent();

		model.addAttribute("categorys", categories);
		model.addAttribute("productsSize", categories.size());

		model.addAttribute("pageNo", page.getNumber());
		model.addAttribute("pageSize", pageSized);
		model.addAttribute("totalElements", page.getTotalElements());
		model.addAttribute("totalPages", page.getTotalPages());
		model.addAttribute("isFirst", page.isFirst());
		model.addAttribute("isLast", page.isLast());

		return "admin/category";
	}

	@PostMapping("/saveCategory")
	public String saveCategory(@ModelAttribute Category category, @RequestParam("file") MultipartFile multipartFile,
			RedirectAttributes redirectAttributes) throws IOException {
		//String imageName = (!multipartFile.isEmpty()) ? multipartFile.getOriginalFilename() : "default.jpg";
		
		fileService.uploadFileS3(multipartFile, 1);
		String imageUrl = commonUtil.getImageUrl(multipartFile, BucketType.CATEGORY.getId());
		
		category.setImageName(imageUrl);
		Boolean existCategory = categoryService.existCategory(category.getName());
		
		if (existCategory) {
			redirectAttributes.addFlashAttribute("errorMsg", "Category Name already exists");
		} else {
			Category saveCategory = categoryService.saveCategory(category);

			if (ObjectUtils.isEmpty(saveCategory)) {
				redirectAttributes.addFlashAttribute("errorMsg", "Not saved ! internal server error");
			} else {
//				File saveFile = new ClassPathResource("static/img").getFile();
//				Path path = Paths.get(saveFile.getAbsolutePath() + File.separator + "category_img" + File.separator
//						+ multipartFile.getOriginalFilename());
//				System.out.println(path);
//
//				Files.copy(multipartFile.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
				
				
				
				redirectAttributes.addFlashAttribute("successMsg", "Saved successfully");
			}
		}

		return "redirect:/admin/category";
	}

	@GetMapping("/deleteCategory/{id}")
	public String deleteCategory(@PathVariable int id, RedirectAttributes redirectAttributes) {

		Boolean deleteCategory = categoryService.deleteCategory(id);
		if (deleteCategory) {
			redirectAttributes.addFlashAttribute("successMsg", "Category deleted Successfully");
		} else {
			redirectAttributes.addFlashAttribute("errorMsg", "Something went Wrong");
		}
		System.out.println("deleted......../  " + id);
		return "redirect:/admin/category";
	}

	@GetMapping("/editCategory/{id}")
	public String editCategory(@PathVariable int id, Model model) {

		model.addAttribute("category", categoryService.getCategoryById(id));
		return "admin/edit_Category";
	}

	@PostMapping("/updateCategory")
	public String updateCategory(@ModelAttribute Category category, @RequestParam("file") MultipartFile multipartFile,
			HttpSession httpSession, RedirectAttributes redirectAttributes) throws IOException {

		Category oldcategory = categoryService.getCategoryById(category.getId());
		//String imageName = multipartFile.isEmpty() ? oldcategory.getImageName() : multipartFile.getOriginalFilename();

		String imageUrl = commonUtil.getImageUrl(multipartFile, BucketType.CATEGORY.getId());
		
		if (!ObjectUtils.isEmpty(category)) {
			oldcategory.setName(category.getName());
			oldcategory.setIsActive(category.getIsActive());
			oldcategory.setImageName(imageUrl);
		}

		Category updateCategory = categoryService.saveCategory(oldcategory);
		if (!ObjectUtils.isEmpty(updateCategory)) {
			if (!multipartFile.isEmpty()) {
//				File saveFile = new ClassPathResource("static/img/category_img").getFile();
//				Path path = Paths
//						.get(saveFile.getAbsolutePath() + File.separator + multipartFile.getOriginalFilename());
//				Files.copy(multipartFile.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
				fileService.uploadFileS3(multipartFile, 1);
			}
			redirectAttributes.addFlashAttribute("successMsg", "Update Category Successfully");
		} else {
			redirectAttributes.addFlashAttribute("errorMsg", "Something went Wrong");
		}

		return "redirect:/admin/editCategory/" + category.getId();
	}
	

	@PostMapping("/saveProduct")
	public String saveProduct(@ModelAttribute Product product, @RequestParam("file") MultipartFile multipartFile,
			RedirectAttributes redirectAttributes) throws IOException {

		//String imageName = multipartFile.isEmpty() ? "default.jpg" : multipartFile.getOriginalFilename();
		String imageUrl = commonUtil.getImageUrl(multipartFile, BucketType.PRODUCT.getId());
		
		product.setImage(imageUrl);
		product.setDiscount(0);
		product.setDiscountPrice(product.getPrice());

		Product saveProduct = productService.saveProduct(product);

		if (!ObjectUtils.isEmpty(saveProduct)) {

//			File saveFile = new ClassPathResource("static/img/category_img").getFile();
//			Path path = Paths.get(saveFile.getAbsolutePath() + File.separator + multipartFile.getOriginalFilename());
//			System.out.println(path);
//			Files.copy(multipartFile.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
			
			fileService.uploadFileS3(multipartFile, BucketType.PRODUCT.getId());
			
			redirectAttributes.addFlashAttribute("successMsg", "Product saved Successfuly");
		} else {
			redirectAttributes.addFlashAttribute("errorMsg", "Something went Wrong");

		}

		return "redirect:/admin/loadAddProduct";
	}

	@GetMapping("/products")
	public String LoadViewProduct(Model model, @RequestParam(defaultValue = "") String ch,
			@RequestParam(name = "pageNo", defaultValue = "0") Integer pageNum,
			@RequestParam(name = "pageSize", defaultValue = "3") Integer pageSized) {

//		List<Product> products = null;
//		if (ch != null && ch.length() > 0) {
//			products = productService.searchProduct(ch);
//		} else {
//			products = productService.getAllProducts();
//		}
//
//		model.addAttribute("products", products);

		Page<Product> page = null;
		if (ch != null && ch.length() > 0) {
			page = productService.searchProductPagination(pageNum, pageSized, ch);
		} else {
			page = productService.getAllProductsPagination(pageNum, pageSized);
		}
		model.addAttribute("products", page.getContent());

		model.addAttribute("pageNo", page.getNumber());
		model.addAttribute("pageSize", pageSized);
		model.addAttribute("totalElements", page.getTotalElements());
		model.addAttribute("totalPages", page.getTotalPages());
		model.addAttribute("isFirst", page.isFirst());
		model.addAttribute("isLast", page.isLast());

		return "admin/products";
	}

	@GetMapping("/deleteProduct/{id}")
	public String deleteProduct(@PathVariable int id, RedirectAttributes redirectAttributes) {
		Boolean deleteProduct = productService.deleteProduct(id);

		if (deleteProduct) {
			redirectAttributes.addFlashAttribute("successMsg", "Product deleted Successfuly");
		} else {
			redirectAttributes.addFlashAttribute("errorMsg", "Product not delete..");
		}
		return "redirect:/admin/products";
	}

	@GetMapping("/editProduct/{id}")
	public String editProduct(@PathVariable int id, Model model) {
		model.addAttribute("products", productService.getProductById(id));
		model.addAttribute("categories", categoryService.getAllCategory());
		return "admin/edit_product";
	}

	@PostMapping("/updateProduct")
	public String updateProduct(@ModelAttribute Product product, @RequestParam("file") MultipartFile multipartFile,
			Model model, RedirectAttributes redirectAttributes) {

		if (product.getDiscount() < 0 || product.getDiscount() > 100) {
			redirectAttributes.addFlashAttribute("errorMsg", "Invalid Discount");
		} else {
			Product updateProduct = productService.updateProduct(product, multipartFile);

			if (!ObjectUtils.isEmpty(updateProduct)) {
				redirectAttributes.addFlashAttribute("successMsg", "Product updated Successfully");
			} else {
				redirectAttributes.addFlashAttribute("errorMsg", "Something went Wrong");
			}
		}
		return "redirect:/admin/editProduct/" + product.getId();
	}

	@GetMapping("/users")
	public String getAllUsers(Model model, @RequestParam Integer type) {
		List<UserDetail> users = null;
		if (type == 1) {
			users = userService.getUsers("ROLE_USER");
		} else {
			users = userService.getUsers("ROLE_ADMIN");
		}

		model.addAttribute("userType", type);
		model.addAttribute("users", users);
		return "admin/users";
	}

	@GetMapping("/updateStatus")
	public String updateAccountStatus(@RequestParam Boolean status, @RequestParam Integer id,
			@RequestParam Integer type, RedirectAttributes redirectAttributes) {

		Boolean f = userService.updateAccountStatus(id, status);
		if (f) {
			redirectAttributes.addFlashAttribute("successMsg", "Account status updated");
		} else {
			redirectAttributes.addFlashAttribute("errorMsg", "Something went wrong...");
		}
		return "redirect:/admin/users?type=" + type;
	}

	@GetMapping("/orders")
	public String getAllOrders(Model model, @RequestParam(defaultValue = "") String ch,
			@RequestParam(name = "pageNo", defaultValue = "0") Integer pageNum,
			@RequestParam(name = "pageSize", defaultValue = "3") Integer pageSized) {

		Page<ProductOrder> page = orderService.getAllOrderPagination(pageNum, pageSized);
		model.addAttribute("orders", page.getContent());
		model.addAttribute("srch", false);

		model.addAttribute("pageNo", page.getNumber());
		model.addAttribute("pageSize", pageSized);
		model.addAttribute("totalElements", page.getTotalElements());
		model.addAttribute("totalPages", page.getTotalPages());
		model.addAttribute("isFirst", page.isFirst());
		model.addAttribute("isLast", page.isLast());

		return "admin/orders";
	}

	@PostMapping("/update-order-status")
	public String updateOrderStatus(@RequestParam Integer id, @RequestParam Integer st,
			RedirectAttributes redirectAttributes) throws Exception {

		OrderStatus[] values = OrderStatus.values();
		String status = null;
		for (OrderStatus orderSt : values) {
			if (orderSt.getId().equals(st)) {
				status = orderSt.getName();
			}
		}

		ProductOrder updateOrder = orderService.updateStatus(id, status);

		commonUtil.sendMailForProductOrder(updateOrder, status);

		if (!ObjectUtils.isEmpty(updateOrder)) {
			System.out.println("UserController.updateOrderStatus()");
			redirectAttributes.addFlashAttribute("successMsg", "Status Updated");
		} else {
			redirectAttributes.addFlashAttribute("errorMsg", "Status Not Updated");
		}

		return "redirect:/admin/orders";
	}

	@GetMapping("/search-order")
	public String searchProduct(@RequestParam String orderId, Model model, RedirectAttributes redirectAttributes,
			@RequestParam(defaultValue = "") String ch,
			@RequestParam(name = "pageNo", defaultValue = "0") Integer pageNum,
			@RequestParam(name = "pageSize", defaultValue = "3") Integer pageSized) {

		if (orderId != null && orderId.length() > 0) {

			ProductOrder order = orderService.getOrderByOrderId(orderId.trim());
			if (ObjectUtils.isEmpty(order)) {
				model.addAttribute("errorMsg", "Incorrect orderId");
				model.addAttribute("orderDetails", null);
			} else {
				model.addAttribute("orderDetails", order);
			}

			model.addAttribute("srch", true);
		} else {
			List<ProductOrder> allOrder = orderService.getAllOrder();
			model.addAttribute("orders", allOrder);
			model.addAttribute("srch", false);

			Page<ProductOrder> page = orderService.getAllOrderPagination(pageNum, pageSized);
			model.addAttribute("orders", page);
			model.addAttribute("srch", false);

			model.addAttribute("pageNo", page.getNumber());
			model.addAttribute("pageSize", pageSized);
			model.addAttribute("totalElements", page.getTotalElements());
			model.addAttribute("totalPages", page.getTotalPages());
			model.addAttribute("isFirst", page.isFirst());
			model.addAttribute("isLast", page.isLast());
		}
		return "/admin/orders";
	}

	@GetMapping("/search")
	public String searchProduct(@RequestParam String ch, Model model) {
		List<Product> searchProducts = productService.searchProduct(ch);
		model.addAttribute("products", searchProducts);

		return "products";
	}

	@GetMapping("/add-admin")
	public String loadAddAdmin() {
		return "/admin/add_admin";
	}

	@PostMapping("/save-admin")
	public String saveAdmin(@ModelAttribute UserDetail userDetails, @RequestParam("img") MultipartFile multipartFile,
			RedirectAttributes redirectAttributes) throws IOException {

//		String imageName = multipartFile.isEmpty() ? "default.jpg" : multipartFile.getOriginalFilename();
		String imageUrl = commonUtil.getImageUrl(multipartFile, BucketType.PRODUCT.getId());
		
		userDetails.setProfileImage(imageUrl);
		UserDetail saveUser = userService.saveAdmin(userDetails);

		if (!ObjectUtils.isEmpty(saveUser)) {
			if (!multipartFile.isEmpty()) {
//				File saveFile = new ClassPathResource("static/img").getFile();
//				Path path = Paths.get(saveFile.getAbsolutePath() + File.separator + "profile_img" + File.separator
//						+ multipartFile.getOriginalFilename());
//				System.out.println("HomeController.saveUser()");
//				System.out.println(path);
//
//				Files.copy(multipartFile.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
				
				fileService.uploadFileS3(multipartFile, BucketType.PROFILE.getId());
				
			}
			redirectAttributes.addFlashAttribute("successMsg", "Saved register successfully");
		} else {
			redirectAttributes.addFlashAttribute("errorMsg", "Something went Wrong");
		}
		return "redirect:/admin/add-admin";
	}

	@GetMapping("/profile")
	public String profile() {
		return "/admin/profile";
	}

	@PostMapping("/update-profile")
	public String updateProfile(@ModelAttribute UserDetail userDetail, @RequestParam MultipartFile img,
			RedirectAttributes redirectAttributes) {
		UserDetail updateUserProfile = userService.updateUserProfile(userDetail, img);

		if (ObjectUtils.isEmpty(updateUserProfile)) {
			redirectAttributes.addFlashAttribute("errorMsg", "Profile not Updated");
		} else {
			redirectAttributes.addFlashAttribute("successMsg", "Profile is Updated");
		}
		return "redirect:/admin/profile";
	}

	@PostMapping("change-password")
	public String changePassword(@RequestParam String newPassword, @RequestParam String currentPassword, Principal p,
			RedirectAttributes redirectAttributes) {

		UserDetail loggedInUserDetails = commonUtil.getLoggedInUserDetails(p);
		boolean matches = passwordEncoder.matches(currentPassword, loggedInUserDetails.getPassword());

		if (matches) {
			String encodePassword = passwordEncoder.encode(newPassword);
			loggedInUserDetails.setPassword(encodePassword);
			UserDetail updateUser = userService.updateUser(loggedInUserDetails);
			if (ObjectUtils.isEmpty(updateUser)) {
				redirectAttributes.addFlashAttribute("errorMsg", "Something went Wrong !! Password not updated..");
			} else {
				redirectAttributes.addFlashAttribute("successMsg", "Password Updated Successfully");
			}
		} else {
			redirectAttributes.addFlashAttribute("errorMsg", "Incorrect Password Enter Currect Password");
		}

		return "redirect:/admin/profile";
	}

}
