package com.shop.shopapp.controller;

import com.shop.shopapp.model.Order;
import com.shop.shopapp.model.Product;
import com.shop.shopapp.service.ShopService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Controller
public class ShopController {

    private final ShopService shopService;

    public ShopController(ShopService shopService) {
        this.shopService = shopService;
    }

    // Список товаров
    @GetMapping("/")
    public String products(Model model) {
        List<Product> products = shopService.getAllProducts();
        model.addAttribute("products", products);
        return "products";
    }

    // Создать заказ
    @PostMapping("/order")
    public String createOrder(@RequestParam Long productId) {
        Order order = shopService.createOrder(productId);
        return "redirect:/order/" + order.getId();
    }

    // Страница заказа со ссылкой на оплату
    @GetMapping("/order/{id}")
    public String orderPage(@PathVariable Long id, Model model) {
        Order order = shopService.getOrder(id);
        model.addAttribute("order", order);
        return "order";
    }

    // Страница оплаты (имитация)
    @GetMapping("/pay/{paymentId}")
    public String payPage(@PathVariable String paymentId, Model model) {
        model.addAttribute("paymentId", paymentId);
        return "pay";
    }

    // Webhook от платёжки
    @PostMapping("/webhook")
    @ResponseBody
    public String webhook(@RequestBody Map<String, Object> body) {
        String paymentId = body.get("PaymentId").toString();
        String status    = body.get("Status").toString();
        shopService.handleWebhook(paymentId, status);
        return "OK";
    }

    @PostMapping("/confirm-pay")
    public String confirmPay(@RequestParam String paymentId) {
        shopService.confirmPayment(paymentId);
        Order order = shopService.getByPaymentId(paymentId);
        return "redirect:/order/" + order.getId();
    }

    @GetMapping("/pay-success")
    public String paySuccess() {
        return "pay-success";
    }

    @GetMapping("/orders")
    public String orders(Model model) {
        model.addAttribute("orders", shopService.getAllOrders());
        return "orders";
    }
}