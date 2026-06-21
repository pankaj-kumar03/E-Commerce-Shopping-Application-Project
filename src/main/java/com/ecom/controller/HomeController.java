package com.ecom.controller;

import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.Principal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.ecom.model.Category;
import com.ecom.model.Product;
import com.ecom.model.UserDetail;
import com.ecom.service.CardService;
import com.ecom.service.CategoryService;
import com.ecom.service.FileService;
import com.ecom.service.ProductService;
import com.ecom.service.UserService;
import com.ecom.util.BucketType;
import com.ecom.util.CommonUtil;

import io.micrometer.common.util.StringUtils;
import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletRequest;

@Controller
public class HomeController {

	@Autowired
	private CategoryService categoryService;
	@Autowired
	private ProductService productService;
	@Autowired
	private UserService userService;
	
	@Autowired
	private CommonUtil commonUtil;
	@Autowired
	private PasswordEncoder passwordEncoder;
	@Autowired
	private CardService cardService;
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
		} else {
			model.addAttribute("user", null);
		}

		List<Category> allActiveCategory = categoryService.getAllActiveCategory();
		model.addAttribute("categorys", allActiveCategory);
	}

	@GetMapping("/")
	public String index(Model model) {
		
		List<Category> allActiveCategory = categoryService.getAllActiveCategory().stream()
				.sorted((c1,c2)->Integer.compare(c2.getId(), c1.getId()))
				.limit(6).toList();
		List<Product> allActiveProduct = productService.getAllActiveProducts("").stream()
				.sorted((p1,p2)->Integer.compare(p2.getId(), p1.getId()))
				.limit(8).toList();
		model.addAttribute("category", allActiveCategory);
		model.addAttribute("products", allActiveProduct);
		
		return "index";
	}

	@GetMapping("/signin")
	public String login() {
		return "login";
	}

	@GetMapping("/register")
	public String register() {
		return "register";
	}

	@GetMapping("/product")
	public String product(Model model, @RequestParam(value = "category", defaultValue = "") String categories,
			@RequestParam(name = "pageNo", defaultValue = "0") Integer pageNum,
			@RequestParam(name = "pageSize", defaultValue = "9") Integer pageSized, @RequestParam(defaultValue = "") String ch) {
//		System.out.println("categ.. = " + categories);
		List<Category> Cate = categoryService.getAllActiveCategory();
		// List<Product> Products = productService.getAllActiveProducts(categories);
		
		Page<Product> page = null;
		
		if (StringUtils.isEmpty(ch)) {
			page = productService.getAllActiveProductPagination(pageNum, pageSized, categories);
		}else {
			page = productService.searchActiveProductPagination(pageNum, pageSized, categories, ch);
		}
		
		
		List<Product> products = page.getContent();

		model.addAttribute("products", products);
		model.addAttribute("productsSize", products.size());

		model.addAttribute("pageNo", page.getNumber());
		model.addAttribute("pageSize", pageSized);
		model.addAttribute("totalElements", page.getTotalElements());
		model.addAttribute("totalPages", page.getTotalPages());
		model.addAttribute("isFirst", page.isFirst());
		model.addAttribute("isLast", page.isLast());

		model.addAttribute("categories", Cate);
		// model.addAttribute("products", Products);
		model.addAttribute("paramValue", categories);
		return "product";
	}

	@GetMapping("/view_product/{id}")
	public String view_product(@PathVariable int id, Model model) {
		Product productById = productService.getProductById(id);
		model.addAttribute("product", productById);
		return "view_product";
	}

	@PostMapping("/saveUser")
	public String saveUser(@ModelAttribute UserDetail userDetails, @RequestParam("img") MultipartFile multipartFile,
			RedirectAttributes redirectAttributes) throws IOException {

		//String imageName = multipartFile.isEmpty() ? "default.jpg" : multipartFile.getOriginalFilename();
		String imageUrl = commonUtil.getImageUrl(multipartFile, BucketType.PROFILE.getId());
		
		userDetails.setProfileImage(imageUrl);
		UserDetail saveUser = userService.saveUser(userDetails);
		
		if (saveUser == null) {
			redirectAttributes.addFlashAttribute("errorMsg", "Email ID Already exixts!");
			return "redirect:/register";
		}

		if (!ObjectUtils.isEmpty(saveUser)) {
			if (!multipartFile.isEmpty()) {
				
				fileService.uploadFileS3(multipartFile, BucketType.PROFILE.getId());
			}
			redirectAttributes.addFlashAttribute("successMsg", "Saved register successfully");
		} else {
			redirectAttributes.addFlashAttribute("errorMsg", "Something went Wrong");
		}
		return "redirect:/register";
	}

	// forgot password------
	@GetMapping("/forgot-password")
	public String ShowForgotPassword() {

		return "forgot_password.html";
	}

	@PostMapping("/forgot-password")
	public String proccessForgotPassword(@RequestParam String email, Model model, RedirectAttributes redirectAttributes,
			HttpServletRequest request) throws UnsupportedEncodingException, MessagingException {
		UserDetail userByEmail = userService.getUserByEmail(email);
		if (ObjectUtils.isEmpty(userByEmail)) {
			redirectAttributes.addFlashAttribute("errorMsg", "Invalid email");
		} else {

			String resetToken = UUID.randomUUID().toString();
			userService.updateUserResetToken(email, resetToken);

			// Generate URL :

			String url = CommonUtil.generateUrl(request) + "/reset-password?token=" + resetToken;

			Boolean sendMail = commonUtil.sendMail(url, email);

			if (sendMail) {
				redirectAttributes.addFlashAttribute("successMsg",
						"please check your email... Password reset link send");
			} else {
				redirectAttributes.addFlashAttribute("errorMsg", "Something wrong on Server ? Email not send");
			}
		}
		return "redirect:/forgot-password";
	}

	@GetMapping("/reset-password")
	public String ShowResetPassword(@RequestParam String token, Model model, RedirectAttributes redirectAttributes) {

		UserDetail userByToken = userService.getUserByToken(token);
		if (ObjectUtils.isEmpty(userByToken)) {
			model.addAttribute("msg", "Your link is invalid or expired");
			return "message";
		}
		model.addAttribute("token", token);

		return "reset_password";
	}

	@PostMapping("/reset-password")
	public String resetPassword(@RequestParam String token, @RequestParam String password, Model model,
			RedirectAttributes redirectAttributes) {

		UserDetail userByToken = userService.getUserByToken(token);
		if (ObjectUtils.isEmpty(userByToken)) {
			model.addAttribute("errorMsg", "Your link is invalid or expired");
			return "message";
		} else {
			userByToken.setPassword(passwordEncoder.encode(password));
			userByToken.setResetToken(null);
			userService.updateUser(userByToken);
			redirectAttributes.addAttribute("successMsg", "Password change successfully");
			model.addAttribute("msg", "Password change successfully");
			return "message";
		}
	}

	@GetMapping("/search")
	public String searchProduct(@RequestParam String ch, Model model) {
		List<Product> searchProducts = productService.searchProduct(ch);
		model.addAttribute("products", searchProducts);

		List<Category> Categories = categoryService.getAllActiveCategory();

		model.addAttribute("categories", Categories);

		return "product";
	}

}
