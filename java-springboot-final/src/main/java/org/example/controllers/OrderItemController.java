package org.example.controllers;

import org.example.daos.OrderItemDao;
import org.example.models.OrderItem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Controller for order items.
 */
@RestController
@CrossOrigin
@RequestMapping("/api/order-items")
@PreAuthorize("isAuthenticated()")
public class OrderItemController {
    @Autowired
    private OrderItemDao orderItemDao;

    @GetMapping
    public List<OrderItem> getAll(@RequestParam(required = false) Long orderId) {
        if (orderId != null) {
            return orderItemDao.getOrderItemsByOrderId(orderId);
        }
        return orderItemDao.getAll();
    }

    @GetMapping(path = "/{id}")
    public OrderItem get(@PathVariable int id) {
        OrderItem orderItem = orderItemDao.getById(id);
        if (orderItem == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "OrderItem not found");
        }
        return orderItem;
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public OrderItem create(@RequestBody OrderItem orderItem) {
        return orderItemDao.create(orderItem);
    }

    @PutMapping(path = "/{id}")
    public OrderItem update(@RequestBody OrderItem orderItem, @PathVariable int id) {
        if (orderItemDao.getById(id) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "OrderItem not found");
        }
        orderItem.setId(id);
        return orderItemDao.update(orderItem);
    }

    @DeleteMapping(path = "/{id}")
    public int delete(@PathVariable int id) {
        int rowsAffected = orderItemDao.delete(id);
        if (rowsAffected == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "OrderItem not found");
        }
        return rowsAffected;
    }
}
