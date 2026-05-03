package com.syncstore.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "operations")
public class Operation {

	@Id
	private String id;

	@Column(nullable = false)
	private String branchId;

	@Column(nullable = false)
	private String productId;

	private String productName;

	@Column(nullable = false)
	private int delta;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private OperationType type;

	@Column(nullable = false)
	private LocalDateTime timestamp;

	protected Operation() {
	}

	public Operation(String id, String branchId, String productId, String productName, int delta,
			OperationType type, LocalDateTime timestamp) {
		this.id = id;
		this.branchId = branchId;
		this.productId = productId;
		this.productName = productName;
		this.delta = delta;
		this.type = type;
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

	public String getProductName() {
		return productName;
	}

	public int getDelta() {
		return delta;
	}

	public OperationType getType() {
		return type;
	}

	public LocalDateTime getTimestamp() {
		return timestamp;
	}
}
