package org.example.daos;

import org.example.exceptions.DaoException;
import org.example.models.OrderItem;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Component
public class OrderItemDao {
    private JdbcTemplate jdbcTemplate;

    public OrderItemDao(DataSource dataSource) {
        jdbcTemplate = new JdbcTemplate(dataSource);
    }

    public List<OrderItem> getAllOrderItems() {
        String sql = "SELECT * FROM order_items";
        return jdbcTemplate.query(sql, this::mapToOrderItem);
    }

    public List<OrderItem> getOrderItemsByOrderId(Long orderId) {
        String sql = "SELECT * FROM order_items WHERE order_id = ?";
        return jdbcTemplate.query(sql, this::mapToOrderItem, orderId);
    }

    public OrderItem getOrderItemById(int id) {
        String sql = "SELECT * FROM order_items WHERE id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, this::mapToOrderItem, id);
        } catch (EmptyResultDataAccessException ex) {
            return null;
        }
    }

    public OrderItem createOrderItem(int order_id, int product_id, int quantity) {
        String sqlInsert = "INSERT INTO order_items (order_id, product_id, quantity) VALUES (?, ?, ?)";
        String sqlLastInsertId = "SELECT LAST_INSERT_ID()";
        try {
            jdbcTemplate.update(sqlInsert, order_id, product_id, quantity);
            int id = jdbcTemplate.queryForObject(sqlLastInsertId, Integer.class);
            return getOrderItemById(id);
        } catch (EmptyResultDataAccessException ex) {
            throw new DaoException("Failed to create new order item.");
        } catch (DataIntegrityViolationException ex) {
            throw new DaoException("Failed to create new order item; issue with constraint violation");
        }

    }

    public OrderItem updateOrderItem(OrderItem oi) {
        String sql = "UPDATE order_items SET order_id = ?, product_id=?, quantity=? WHERE id = ?";
        int numberOfRowsAffected = 0;
        try {
            numberOfRowsAffected = jdbcTemplate.update(sql, oi.getOrderId(), oi.getProductId(), oi.getQuantity(), oi.getId());
        } catch (DataIntegrityViolationException ex) {
            throw new DaoException("Failed to update Order Item; issue with constraint violation");
        }
        if(numberOfRowsAffected == 0) {
            throw new DaoException("No order item update occurred");
        } else {
            return getOrderItemById(oi.getId());
        }
    }

    public int deleteOrderItem(int id) {
        String sql = "DELETE FROM order_items WHERE id = ?";
        try{
            return jdbcTemplate.update(sql, id);
        } catch (DataIntegrityViolationException ex) {
            //I don't see how this exception would be thrown
            throw new DaoException("Delete failed, due to data integrity violation.");
        }
    }

    private OrderItem mapToOrderItem(ResultSet rs, int rowNumber) throws SQLException {
        return new OrderItem(
                rs.getInt("id"),
                rs.getInt("order_id"),
                rs.getInt("product_id"),
                rs.getInt("quantity")
        );
    }
}
