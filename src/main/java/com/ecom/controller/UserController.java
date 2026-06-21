package com.ecom.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ecom.model.Card;
import com.ecom.model.Category;
import com.ecom.model.OrderRequest;
import com.ecom.model.ProductOrder;
import com.ecom.model.UserDetail;
import com.ecom.service.CardService;
import com.ecom.service.CategoryService;
import com.ecom.service.OrderService;
import com.ecom.service.UserService;
import com.ecom.util.CommonUtil;
import com.ecom.util.OrderStatus;

@Controller
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private CardService cardService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private CommonUtil commonUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/")
    public String home() {
        return "user/home";
    }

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

    @GetMapping("/addCard")
    public String addToCard(@RequestParam Integer pid, @RequestParam Integer uid,
            RedirectAttributes redirectAttributes) {

        Card saveCard = cardService.saveCard(pid, uid);

        if (ObjectUtils.isEmpty(saveCard)) {
            redirectAttributes.addFlashAttribute("errorMsg", "Product add to card failed");
        } else {
            redirectAttributes.addFlashAttribute("successMsg", "Product Added to Card");
        }

        return "redirect:/view_product/" + pid;
    }

    @GetMapping("/card")
    public String loadCardPage(Principal p, Model model) {

        UserDetail userDetail = getLoggedInUserDetails(p);
        List<Card> cards = cardService.getCardByUser(userDetail.getId());

        model.addAttribute("cards", cards);

        if (cards.size() > 0) {
            Double totalOrderPrice = cards.get(cards.size() - 1).getTotalOrderPrice();
            model.addAttribute("totalOrderPrice", totalOrderPrice);
        }

        return "user/card";
    }

    @GetMapping("/cardQuantityUpdate")
    public String updateCardQuantity(@RequestParam String sy, @RequestParam Integer cid) {
        cardService.updateQuantity(sy, cid);
        return "redirect:/user/card";
    }

    private UserDetail getLoggedInUserDetails(Principal p) {
        String email = p.getName();
        return userService.getUserByEmail(email);
    }

    @GetMapping("/orders")
    public String orderPage(Principal p, Model model) {

        UserDetail userDetail = getLoggedInUserDetails(p);
        List<Card> cards = cardService.getCardByUser(userDetail.getId());

        model.addAttribute("cards", cards);

        if (cards.size() > 0) {
            Double orderPrice = cards.get(cards.size() - 1).getTotalOrderPrice();
            Double totalOrderPrice = orderPrice + 40 + 70;

            model.addAttribute("orderPrice", orderPrice);
            model.addAttribute("totalOrderPrice", totalOrderPrice);
        }

        return "user/order";
    }

    @PostMapping("/save-order")
    public String saveOrder(@ModelAttribute OrderRequest request, Principal p) throws Exception {

        UserDetail userDetails = getLoggedInUserDetails(p);
        orderService.saveOrder(userDetails.getId(), request);

        return "redirect:/user/success";
    }

    @GetMapping("/success")
    public String loadSuccess() {
        return "user/success";
    }

    @GetMapping("/user-orders")
    public String loadOrder(Model model, Principal p) {

        UserDetail loggedInUser = getLoggedInUserDetails(p);
        List<ProductOrder> orders = orderService.getOrderByUser(loggedInUser.getId());

        model.addAttribute("orders", orders);

        return "user/my_orders";
    }

    @GetMapping("/update-status")
    public String updateOrderStatus(@RequestParam Integer id,
                                   @RequestParam Integer st,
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
            redirectAttributes.addFlashAttribute("successMsg", "Status Updated");
        } else {
            redirectAttributes.addFlashAttribute("errorMsg", "Status Not Updated");
        }

        return "redirect:/user/user-orders";
    }

    @GetMapping("/profile")
    public String profile() {
        return "user/profile";
    }

    @PostMapping("/update-profile")
    public String updateProfile(@ModelAttribute UserDetail userDetail,
                               @RequestParam MultipartFile img,
                               RedirectAttributes redirectAttributes) {

        UserDetail updateUserProfile = userService.updateUserProfile(userDetail, img);

        if (ObjectUtils.isEmpty(updateUserProfile)) {
            redirectAttributes.addFlashAttribute("errorMsg", "Profile not Updated");
        } else {
            redirectAttributes.addFlashAttribute("successMsg", "Profile is Updated");
        }

        return "redirect:/user/profile";
    }

    @PostMapping("change-password")
    public String changePassword(@RequestParam String newPassword,
                                @RequestParam String currentPassword,
                                Principal p,
                                RedirectAttributes redirectAttributes) {

        UserDetail loggedInUserDetails = getLoggedInUserDetails(p);

        boolean matches = passwordEncoder.matches(currentPassword,
                                                  loggedInUserDetails.getPassword());

        if (matches) {
            String encodePassword = passwordEncoder.encode(newPassword);
            loggedInUserDetails.setPassword(encodePassword);

            UserDetail updateUser = userService.updateUser(loggedInUserDetails);

            if (ObjectUtils.isEmpty(updateUser)) {
                redirectAttributes.addFlashAttribute("errorMsg",
                        "Something went Wrong !! Password not updated..");
            } else {
                redirectAttributes.addFlashAttribute("successMsg",
                        "Password Updated Successfully");
            }
        } else {
            redirectAttributes.addFlashAttribute("errorMsg",
                    "Incorrect Password Enter Correct Password");
        }

        return "redirect:/user/profile";
    }
}