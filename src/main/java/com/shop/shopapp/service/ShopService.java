package com.shop.shopapp.service;

import com.shop.shopapp.model.Order;
import com.shop.shopapp.model.Product;
import com.shop.shopapp.repository.OrderRepository;
import com.shop.shopapp.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
public class ShopService {

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final RestTemplate restTemplate;

    private static final String PAYMENT_API = "http://localhost:8080/v2";
    private static final String TERMINAL_KEY = "TinkoffBankTest";

    public ShopService(ProductRepository productRepository, OrderRepository orderRepository) {
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.restTemplate = new RestTemplate();
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Order createOrder(Long productId) {
        Product product = productRepository.findById(productId);

        // Создаём заказ в нашей БД
        Order order = new Order(null, productId, "PENDING", null, null);
        order = orderRepository.save(order);

        // Обращаемся к платёжке
        Map<String, Object> paymentRequest = Map.of(
                "TerminalKey", TERMINAL_KEY,
                "Amount", product.getPrice(),
                "OrderId", order.getId().toString(),
                "NotificationURL", "http://localhost:8081/webhook"
        );

        Map response = restTemplate.postForObject(
                PAYMENT_API + "/Init",
                paymentRequest,
                Map.class
        );

        // Сохраняем PaymentId и ссылку на оплату
        String paymentId = response.get("PaymentId").toString();
        String paymentUrl = "http://localhost:8081/pay/" + paymentId;

        order.setPaymentId(paymentId);
        order.setPaymentUrl(paymentUrl);
        orderRepository.update(order);

        return order;
    }

    public Order getOrder(Long id) {
        return orderRepository.findById(id);
    }

    public void handleWebhook(String paymentId, String status) {
        orderRepository.updateStatus(paymentId, status);
    }

    public void confirmPayment(String paymentId) {
        Map<String, Object> req = Map.of("PaymentId", paymentId);
        restTemplate.postForObject(PAYMENT_API + "/FinishAuthorize", req, Map.class);
        restTemplate.postForObject(PAYMENT_API + "/Confirm", req, Map.class);
    }

    public Order getByPaymentId(String paymentId) {
        return orderRepository.findByPaymentId(paymentId);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }
}
