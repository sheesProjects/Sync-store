package com.syncstore.service;

import com.syncstore.config.BranchProperties;
import com.syncstore.dto.OrderResponse;
import com.syncstore.dto.QuantityRequest;
import com.syncstore.exception.InsufficientStockException;
import com.syncstore.model.Operation;
import com.syncstore.model.OperationType;
import com.syncstore.model.Order;
import com.syncstore.model.OrderStatus;
import com.syncstore.model.Product;
import com.syncstore.repository.OperationRepository;
import com.syncstore.repository.OrderRepository;
import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

	private final BranchProperties branchProperties;
	private final InventoryService inventoryService;
	private final OperationRepository operationRepository;
	private final OrderRepository orderRepository;

	public OrderService(BranchProperties branchProperties, InventoryService inventoryService,
			OperationRepository operationRepository, OrderRepository orderRepository) {
		this.branchProperties = branchProperties;
		this.inventoryService = inventoryService;
		this.operationRepository = operationRepository;
		this.orderRepository = orderRepository;
	}

	@Transactional
	public OrderResponse createOrder(QuantityRequest request) {
		Product product = inventoryService.requireProduct(request.productId());
		int available = inventoryService.calculateStock(product.getId());
		if (available < request.quantity()) {
			throw new InsufficientStockException(product.getId(), request.quantity(), available);
		}

		String operationId = newOperationId();
		Operation operation = new Operation(
				operationId,
				branchProperties.getId(),
				product.getId(),
				product.getName(),
				-request.quantity(),
				OperationType.SALE,
				LocalDateTime.now());
		operationRepository.save(operation);

		Order order = orderRepository.save(new Order(
				newOrderId(),
				branchProperties.getId(),
				product.getId(),
				request.quantity(),
				OrderStatus.COMPLETED,
				operationId,
				LocalDateTime.now()));
		return new OrderResponse(
				order.getId(),
				order.getBranchId(),
				order.getProductId(),
				order.getQuantity(),
				order.getStatus().name(),
				order.getOperationId());
	}

	private String newOperationId() {
		return branchProperties.getId() + "-op-" + UUID.randomUUID();
	}

	private String newOrderId() {
		return branchProperties.getId() + "-order-" + UUID.randomUUID();
	}
}
