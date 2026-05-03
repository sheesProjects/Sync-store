package com.syncstore.controller;

import com.syncstore.dto.InventoryResponse;
import com.syncstore.dto.ProductInventoryResponse;
import com.syncstore.dto.QuantityRequest;
import com.syncstore.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

	private final InventoryService inventoryService;

	public InventoryController(InventoryService inventoryService) {
		this.inventoryService = inventoryService;
	}

	@GetMapping("/{productId}")
	public InventoryResponse inventory(@PathVariable String productId) {
		return inventoryService.getInventory(productId);
	}

	@PostMapping("/restock")
	public ProductInventoryResponse restock(@Valid @RequestBody QuantityRequest request) {
		return inventoryService.restock(request);
	}
}
