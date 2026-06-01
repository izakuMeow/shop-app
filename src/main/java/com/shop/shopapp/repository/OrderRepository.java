package com.shop.shopapp.repository;

import com.shop.shopapp.model.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.List;

@Repository
public class OrderRepository {

    private final JdbcTemplate jdbcTemplate;

    public OrderRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Order save(Order order) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        final Order finalOrder = order; // ← создаём final копию для лямбды
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO orders (product_id, status, payment_id, payment_url) VALUES (?, ?, ?, ?)",
                    new String[]{"id"}
            );
            ps.setLong(1, finalOrder.getProductId());
            ps.setString(2, finalOrder.getStatus());
            ps.setString(3, finalOrder.getPaymentId());
            ps.setString(4, finalOrder.getPaymentUrl());
            return ps;
        }, keyHolder);

        return new Order(
                keyHolder.getKey().longValue(),
                order.getProductId(),
                order.getStatus(),
                order.getPaymentId(),
                order.getPaymentUrl()
        );
    }

    public Order findById(Long id) {
        return jdbcTemplate.queryForObject(
                "SELECT * FROM orders WHERE id = ?",
                (rs, rowNum) -> new Order(
                        rs.getLong("id"),
                        rs.getLong("product_id"),
                        rs.getString("status"),
                        rs.getString("payment_id"),
                        rs.getString("payment_url")
                ),
                id
        );
    }

    public void updateStatus(String paymentId, String status) {
        jdbcTemplate.update(
                "UPDATE orders SET status = ? WHERE payment_id = ?",
                status, paymentId
        );
    }

    public void update(Order order) {
        jdbcTemplate.update(
                "UPDATE orders SET payment_id = ?, payment_url = ?, status = ? WHERE id = ?",
                order.getPaymentId(),
                order.getPaymentUrl(),
                order.getStatus(),
                order.getId()
        );
    }

    public Order findByPaymentId(String paymentId) {
        return jdbcTemplate.queryForObject(
                "SELECT * FROM orders WHERE payment_id = ?",
                (rs, rowNum) -> new Order(
                        rs.getLong("id"),
                        rs.getLong("product_id"),
                        rs.getString("status"),
                        rs.getString("payment_id"),
                        rs.getString("payment_url")
                ),
                paymentId
        );
    }

    public List<Order> findAll() {
        return jdbcTemplate.query(
                "SELECT * FROM orders ORDER BY id DESC",
                (rs, rowNum) -> new Order(
                        rs.getLong("id"),
                        rs.getLong("product_id"),
                        rs.getString("status"),
                        rs.getString("payment_id"),
                        rs.getString("payment_url")
                )
        );
    }
}
