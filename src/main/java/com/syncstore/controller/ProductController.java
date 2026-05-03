package com.syncstore.controller;

import com.syncstore.dto.ProductInventoryResponse;
import com.syncstore.dto.ProductRequest;
import com.syncstore.service.InventoryService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
public class ProductController {

	private final InventoryService inventoryService;

	public ProductController(InventoryService inventoryService) {
		this.inventoryService = inventoryService;
	}

	@GetMapping
	public List<ProductInventoryResponse> products() {
		return inventoryService.listProducts();
	}

	@PostMapping
	public ProductInventoryResponse create(@Valid @RequestBody ProductRequest request) {
		return inventoryService.createProduct(request);
	}
}
