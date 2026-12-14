package org.example.controllers;

import org.example.daos.OrderItemDao;
import org.example.models.OrderItem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/order-items")
public class OrderItemController {

    @Autowired
    OrderItemDao orderItemDao;

    //For getting info from request body that doesn't have complete order item
    public static class Info {
        int orderId, productId, quantity;

        public Info(int orderId, int productId, int quantity) {
            this.orderId = orderId;
            this.productId = productId;
            this.quantity = quantity;
        }
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public List<OrderItem> getAll(@RequestParam(required = false) Long orderId) {
        if(orderId != null) {
            return orderItemDao.getOrderItemsByOrderId(orderId);
        } else {
            return orderItemDao.getAllOrderItems();
        }
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public OrderItem getById(@PathVariable int id) {
        OrderItem orderItem = orderItemDao.getOrderItemById(id);
        if(orderItem == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order item with id " + id + " not found.");
        } else {
            return orderItem;
        }
    }

    @PreAuthorize("isAuthenticated()")
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public OrderItem create(@RequestBody Info info) {
        try{
            return orderItemDao.createOrderItem(info.orderId, info.productId, info.quantity);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Create failed, possibly due to bad request body or key constraint issue.");
        }

    }

    @PreAuthorize("isAuthenticated()")
    @PutMapping("/{id}")
    public OrderItem update(@RequestBody Info info, @PathVariable int id) {
        OrderItem orderItem = orderItemDao.getOrderItemById(id);
        if(orderItem == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order item to update not found.");
        } else try {
            orderItem.setOrderId(info.orderId);
            orderItem.setProductId(info.productId);
            orderItem.setQuantity(info.quantity);
            return orderItemDao.updateOrderItem(orderItem);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Order item update failed, possibly due to bad request body or key constraint issue.");
        }
    }

    @PreAuthorize("isAuthenticated()")
    @DeleteMapping("/{id}")
    public int delete(@PathVariable int id) {
        OrderItem orderItem = orderItemDao.getOrderItemById(id);
        if(orderItem == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order item to delete not found.");
        } else {
            int numberOfRowsAffected = orderItemDao.deleteOrderItem(id);
            return numberOfRowsAffected;
        }
    }

}
