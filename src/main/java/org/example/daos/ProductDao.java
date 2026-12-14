package org.example.daos;

import org.example.exceptions.DaoException;
import org.example.models.Product;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Component
public class ProductDao {
    private JdbcTemplate jdbcTemplate;

    public ProductDao(DataSource datasource) {
        jdbcTemplate = new JdbcTemplate(datasource);
    }

    public List<Product> getAllProducts() {
        String sql = "SELECT * FROM products";
        return jdbcTemplate.query(sql, this::mapToProduct);
    }

    public Product getProductById(int id) {
        String sql = "SELECT * FROM products WHERE id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, this::mapToProduct, id);
        } catch (EmptyResultDataAccessException ex) {
            return null;
        }
    }

    public Product createProduct(String name, BigDecimal price) {
        String sqlInsert = "INSERT INTO products (name, price) VALUES (?, ?)";
        String sqlLastInsertId = "SELECT LAST_INSERT_ID()";  //since id is only guaranteed unique, need the id
        try {
            jdbcTemplate.update(sqlInsert, name, price);
            int id = jdbcTemplate.queryForObject(sqlLastInsertId, Integer.class);
            return getProductById(id);
        } catch (EmptyResultDataAccessException e) {
            throw new DaoException("Failed to create new product");
        }
    }

    public Product updateProduct(Product product) {
        String sql = "UPDATE products SET name = ?, price = ? WHERE id = ?";
        int affectedRows = jdbcTemplate.update(sql, product.getName(), product.getPrice(), product.getId());
        if (affectedRows == 0) {
            throw new DaoException("No product update occurred");
        } else {
            return getProductById(product.getId());
        }
    }

    //note, in UserDao, they just return what here is affectedRows
    public int deleteProduct(int id) {
        String sql = "DELETE FROM products WHERE id = ?";
        try {
            return jdbcTemplate.update(sql, id);
        } catch(DataIntegrityViolationException ex) {
            throw new DaoException("Delete failed, likely due to another table referencing product");
        }
    }

    private Product mapToProduct(ResultSet rs, int rowNumber) throws SQLException {
        return new Product(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getBigDecimal("price")
        );
    }

}
