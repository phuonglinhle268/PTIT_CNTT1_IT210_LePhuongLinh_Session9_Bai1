package org.example.java_web_session9_bai1;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;

@Controller
public class CartController {

    // API 1: Thêm vào giỏ
    @PostMapping("/add-to-cart")
    public String addToCart(@RequestParam("productId") String productId,
                            HttpSession session) {

        // Lấy giỏ hàng từ session
        List<String> cart = (List<String>) session.getAttribute("myCart");

        if (cart == null) {
            cart = new ArrayList<>();
        }

        cart.add(productId);

        // Lưu lại vào session
        session.setAttribute("myCart", cart);

        return "redirect:/checkout";
    }

    // API 2: Trang checkout
    @GetMapping("/checkout")
    public String viewCheckout(HttpSession session, Model model) {

        List<String> cart = (List<String>) session.getAttribute("myCart");

        if (cart == null || cart.isEmpty()) {
            model.addAttribute("message", "Giỏ hàng của bạn đang trống!");
        } else {
            model.addAttribute("message", "Bạn có " + cart.size() + " sản phẩm.");
        }

        return "checkout-page";
    }
}


//PHÂN TÍCH
//Lỗi này không phải do code Java sai cú pháp, mà do hiểu sai vòng đời của HttpServletRequest + cơ chế redirect.

//Lưu giỏ hàng bằng: request.setAttribute("myCart", cart);
//Nhưng: HttpServletRequest chỉ tồn tại trong 1 request duy nhất.

//Luồng chạy thực tế:
//User gọi /add-to-cart -> tạo request A -> lưu myCart vào request A

//Sau đó: return "redirect:/checkout";
//-> trình duyệt tạo request B hoàn toàn mới

//Sang /checkout: request.getAttribute("myCart")
//-> đọc từ request B - không có dữ liệu cũ -> giỏ hàng rỗng

//=> Kết luận
//- Lỗi dùng HttpServletRequest để lưu state
//- Redirect làm tạo request mới -> mất dữ liệu
//- Bản chất: HTTP là stateless, request không nhớ gì cả
