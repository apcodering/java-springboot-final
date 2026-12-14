package org.example.daos;

import org.example.exceptions.DaoException;
import org.example.models.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Component
public class OrderDao {

    private JdbcTemplate jdbcTemplate;

    public OrderDao(DataSource datasource) {
        jdbcTemplate = new JdbcTemplate(datasource);
    }

    public List<Order> getAllOrders() {
        String sql = "SELECT * FROM orders";
        return jdbcTemplate.query(sql, this::mapToOrder);
    }

    public List<Order> getOrdersByUsername(String username) {
        String sql = "SELECT * FROM orders WHERE username = ?";
        return jdbcTemplate.query(sql, this::mapToOrder, username);
    }

    public Order getOrderById(int id) {
        String sql = "SELECT * FROM orders WHERE id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, this::mapToOrder, id);
        } catch (EmptyResultDataAccessException ex) {
            return null;
        }
    }

    public Order createOrder(String username) {
        String sqlInsert = "INSERT INTO orders (username) VALUES (?)";
        String sqlLastInsertId = "SELECT LAST_INSERT_ID()";
        try {
            jdbcTemplate.update(sqlInsert, username);
            int id = jdbcTemplate.queryForObject(sqlLastInsertId, Integer.class);
            return getOrderById(id);
        } catch (EmptyResultDataAccessException ex) {
            throw new DaoException("Failed to create new order.");
        } catch (DataIntegrityViolationException ex) {
            //e.g. if tried to create a foreign key in a way the DB won't permit
            throw new DaoException("Failed to create new order; issue with constraint violation");
        }
    }

    public Order updateOrder(Order order) {
        String sql = "UPDATE orders SET username = ? WHERE id = ?";
        int affectedRows = 0;
        try {
            affectedRows = jdbcTemplate.update(sql, order.getUsername(), order.getId());
        } catch (DataIntegrityViolationException ex) {
            //e.g. if tried to change a foreign key in a way the DB won't permit
            throw new DaoException("Failed to update order; issue with constraint violation");
        }
        if (affectedRows == 0) {
            throw new DaoException("No order update occurred.");
        } else {
            return getOrderById(order.getId());
        }
    }

    public int deleteOrder(int id) {
        String sql = "DELETE FROM orders WHERE id = ?";
        try {
            return jdbcTemplate.update(sql, id);
        } catch(DataIntegrityViolationException ex) {
            throw new DaoException("Delete failed, likely due to another table referencing order.");
        }
    }

    private Order mapToOrder(ResultSet rs, int rowNumber) throws SQLException {
        return new Order(
                rs.getInt("id"),
                rs.getString("username")
        );
    }
}
