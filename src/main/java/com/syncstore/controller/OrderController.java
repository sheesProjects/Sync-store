package com.syncstore.controller;

import com.syncstore.dto.OrderResponse;
import com.syncstore.dto.QuantityRequest;
import com.syncstore.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

	private final OrderService orderService;

	public OrderController(OrderService orderService) {
		this.orderService = orderService;
	}

	@PostMapping
	public OrderResponse createOrder(@Valid @RequestBody QuantityRequest request) {
		return orderService.createOrder(request);
	}
}
