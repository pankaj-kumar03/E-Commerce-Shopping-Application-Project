package com.ecom.util;

import java.io.UnsupportedEncodingException;
import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import com.ecom.model.ProductOrder;
import com.ecom.model.UserDetail;
import com.ecom.service.UserService;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.servlet.http.HttpServletRequest;

@Component
public class CommonUtil {
	@Autowired
	private JavaMailSender mailSender;

	@Autowired
	private UserService userService;

	@Value("${aws.s3.bucket.category}")
	private String categoryBucket;

	@Value("${aws.s3.bucket.product}")
	private String productBucket;

	@Value("${aws.s3.bucket.profile}")
	private String profileBucket;

	public Boolean sendMail(String url, String reciepentEmail) throws UnsupportedEncodingException, MessagingException {

		MimeMessage message = mailSender.createMimeMessage();
		MimeMessageHelper helper = new MimeMessageHelper(message);

		helper.setFrom("pankajkumarinsure@gmail.com", "Shopping Card Success");
		helper.setTo(reciepentEmail);

		String content = "<p>Hello, </p>" + "<p>You have request to reset your password.</p>"
				+ "<p>Click the link below to change your password:</p>" + "<p><a href=\"" + url
				+ "\">Change my password</a></p>";

		helper.setSubject("Password Reset");
		helper.setText(content, true);
		mailSender.send(message);

		return true;
	}

	public static String generateUrl(HttpServletRequest request) {

		String siteUrl = request.getRequestURL().toString();

		return siteUrl.replace(request.getServletPath(), "");
	}

//	String msg ="<h1>Order Status Update</h1>"
//			+"<p>Your order status has been updated to : <b>[[orderStatus]]</b></p>"
//			+"<p><b>Product Details : </b></p>"
//			+"<p>Name : [[productName]]</p>"
//			+"<p>Category : [[category]]</p>"
//			+"<p>Quantity : [[quantity]]</p>"
//			+"<p>Price : [[price]]</p>"
//			+"<p>Payment Type : [[paymentType]]</p>";

	public Boolean sendMailForProductOrder(ProductOrder order, String status) throws Exception {
		String mailContent = "<h1>Order Status Update</h1>"
				+ "<p>Your order status has been updated to : <b>[[orderStatus]]</b></p>"
				+ "<p><b>Product Details : </b></p>" + "<p>Name : [[productName]]</p>"
				+ "<p>Category : [[category]]</p>" + "<p>Quantity : [[quantity]]</p>" + "<p>Price : [[price]]</p>"
				+ "<p>Payment Type : [[paymentType]]</p>";

		MimeMessage message = mailSender.createMimeMessage();
		MimeMessageHelper helper = new MimeMessageHelper(message);

		helper.setFrom("pankajkumarinsure@gmail.com", "Shopping Card Success");
		helper.setTo(order.getOrderAddress().getEmail());

		mailContent = mailContent.replace("[[name]]", order.getOrderAddress().getFirstName());
		mailContent = mailContent.replace("[[orderStatus]]", status);
		mailContent = mailContent.replace("[[productName]]", order.getProduct().getTitle());
		mailContent = mailContent.replace("[[category]]", order.getProduct().getCategory());
		mailContent = mailContent.replace("[[quantity]]", order.getQuantity().toString());

		mailContent = mailContent.replace("[[price]]", order.getPrice().toString());
		mailContent = mailContent.replace("[[paymentType]]", order.getPaymentType());

		helper.setSubject("Product Order Status");
		helper.setText(mailContent, true);
		mailSender.send(message);

		return true;
	}

	public UserDetail getLoggedInUserDetails(Principal p) {

		String email = p.getName();
		UserDetail userDetail = userService.getUserByEmail(email);

		return userDetail;
	}

	
	public String getImageUrl(MultipartFile file, Integer bucketType) {
	    String bucketName = null;
	    if (bucketType == 1) {
	        bucketName = categoryBucket;
	    } else if (bucketType == 2) {
	        bucketName = productBucket;
	    } else {
	        bucketName = profileBucket;
	    }

	    String imageName = (!file.isEmpty()) ? file.getOriginalFilename() : "default.jpg";
	    
	    // SABSE ZAROORI: "s3." ke baad region aur fir ".amazonaws.com/" aana chahiye
	    // Format: https://bucket-name.s3.region.amazonaws.com/image-name
	    String url = "https://" + bucketName + ".s3.eu-north-1.amazonaws.com/" + imageName;
	    
	    return url;
	}
	
}
