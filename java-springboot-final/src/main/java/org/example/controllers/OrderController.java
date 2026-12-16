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

/**
 * Controller for orders.
 */
@RestController
@CrossOrigin
@RequestMapping("/api/orders")
@PreAuthorize("isAuthenticated()")
public class OrderController {
    @Autowired
    private OrderDao orderDao;

    @GetMapping
    public List<Order> getAll(@RequestParam(required = false) String username) {
        if (username != null) {
            return orderDao.getOrdersByUsername(username);
        }
        return orderDao.getAll();
    }

    @GetMapping(path = "/{id}")
    public Order get(@PathVariable int id) {
        Order order = orderDao.getById(id);
        if (order == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found");
        }
        return order;
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public Order create(@RequestBody Order order, Principal principal) {
        order.setUsername(principal.getName());
        return orderDao.create(order);
    }

    @PutMapping(path = "/{id}")
    public Order update(@RequestBody Order order, @PathVariable int id, Principal principal) {
        if (orderDao.getById(id) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found");
        }
        // An explicitly provided username is kept (so an admin can reassign an
        // order); if none is provided, the order belongs to the signed-in user.
        if (order.getUsername() == null || order.getUsername().isBlank()) {
            order.setUsername(principal.getName());
        }
        order.setId(id);
        return orderDao.update(order);
    }

    @DeleteMapping(path = "/{id}")
    public int delete(@PathVariable int id) {
        int rowsAffected = orderDao.delete(id);
        if (rowsAffected == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found");
        }
        return rowsAffected;
    }
}
