package org.example.controllers;

import org.example.daos.OrderDao;
import org.example.models.Order;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    @Autowired
    private OrderDao orderDao;

    public static class Info {
        String username = null;

        //For whatever reason, this and setter is needed to avoid Bad Request error
        public Info() {}

        //to allow me to access request body that doesn't have complete Order
        public Info(String username) {
            this.username = username;
        }

        public void setUsername(String username) {
            this.username = username;
        }
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public List<Order> getAll(@RequestParam(required = false) String username) {
        if(username != null) {
            return orderDao.getOrdersByUsername(username);
        } else {
            return orderDao.getAllOrders();
        }
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public Order getById(@PathVariable int id) {
        Order order = orderDao.getOrderById(id);
        if(order == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order with id " + id + " not found.");
        } else {
            return order;
        }
    }



    @PreAuthorize("isAuthenticated()")
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public Order create(@RequestBody Info info, Principal principal) {
        info.setUsername(principal.getName());
        try {
            return orderDao.createOrder(info.username);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Order creation failed, possibly due to bad request body or key constraint issue.");
        }
    }

    //Test fails when username is set to current user, for Bonus; so commenting out
//    @PreAuthorize("isAuthenticated()")
//    @PutMapping("/{id}")
//    public Order update(@RequestBody Info info, @PathVariable int id, Principal principal) {
//        Order order = orderDao.getOrderById(id);
//        if(order == null) {
//            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order to update not found.");
//        } else try {
//            info.setUsername(principal.getName());  //could have cut out info here, seeing as the only property is username
//            order.setUsername(info.username);
//            return orderDao.updateOrder(order);
//        } catch (Exception ex) {
//            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Order update failed, possibly due to bad request body or key constraint issue.");
//        }
//    }

    @PreAuthorize("isAuthenticated()")
    @PutMapping("/{id}")
    public Order update(@RequestBody Info info, @PathVariable int id, Principal principal) {
        Order order = orderDao.getOrderById(id);
        if(order == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order to update not found.");
        } else try {
            order.setUsername(info.username);
            return orderDao.updateOrder(order);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Order update failed, possibly due to bad request body or key constraint issue.");
        }
    }

    @PreAuthorize("isAuthenticated()")
    @DeleteMapping("/{id}")
    public int delete(@PathVariable int id) {
        Order order = orderDao.getOrderById(id);
        if(order == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order to delete not found.");
        } else {
            int numberOfRowsAffected = orderDao.deleteOrder(id);
            return numberOfRowsAffected;
        }
    }

}
