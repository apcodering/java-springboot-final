package org.example.controllers;

import org.example.daos.ProductDao;
import org.example.models.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@RestController
//Had to add /api to the path in order to get Postman tests to pass
@RequestMapping("/api/products")
public class ProductController {
    @Autowired
    private ProductDao productDao;

    //to access request body that doesn't have complete Product
    public static class Info {
        String name = null;
        BigDecimal price = null;
        public Info(String name, BigDecimal price) {
            this.name = name;
            this.price = price;
        }
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public List<Product> getAll() {
        return productDao.getAllProducts();
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public Product getById(@PathVariable int id) {
        Product product =  productDao.getProductById(id);
        if(product==null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Item with id " + id + " not found.");
        } else {
            return product;
        }
    }

    @PreAuthorize("isAuthenticated()")
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public Product create(@RequestBody Info info) {
        String name = info.name;
        BigDecimal price = info.price;
        return productDao.createProduct(name, price);
    }

    @PreAuthorize("isAuthenticated()")
    @PutMapping("/{id}")
    public Product update(@RequestBody Info info, @PathVariable int id) {
        String name = info.name;
        BigDecimal price = info.price;
        Product product = productDao.getProductById(id);

        if(product == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product to update not found");
        } else try {

            product.setName(name);
            product.setPrice(price);
            return productDao.updateProduct(product);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product update failed, possibly due to bad request body or key constraint issue.");
        }
    }

    @PreAuthorize("isAuthenticated()")
    @DeleteMapping("/{id}")
    public int delete(@PathVariable int id) {
        Product product = productDao.getProductById(id);
        if(product == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product to delete not found.");
        } else {
            int numberOfRowsAffected = productDao.deleteProduct(id);
            return numberOfRowsAffected;
        }
    }
}
