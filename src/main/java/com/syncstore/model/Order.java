package com.syncstore.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "orders")
public class Order {

	@Id
	private String id;

	@Column(nullable = false)
	private String branchId;

	@Column(nullable = false)
	private String productId;

	@Column(nullable = false)
	private int quantity;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private OrderStatus status;

	@Column(nullable = false)
	private String operationId;

	@Column(nullable = false)
	private LocalDateTime timestamp;

	protected Order() {
	}

	public Order(String id, String branchId, String productId, int quantity, OrderStatus status,
			String operationId, LocalDateTime timestamp) {
		this.id = id;
		this.branchId = branchId;
		this.productId = productId;
		this.quantity = quantity;
		this.status = status;
		this.operationId = operationId;
		this.timestamp = timestamp;
	}

	public String getId() {
		return id;
	}

	public String getBranchId() {
		return branchId;
	}

	public String getProductId() {
		return productId;
	}

	public int getQuantity() {
		return quantity;
	}

	public OrderStatus getStatus() {
		return status;
	}

	public String getOperationId() {
		return operationId;
	}

	public LocalDateTime getTimestamp() {
		return timestamp;
	}
}
