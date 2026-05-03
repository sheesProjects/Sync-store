package com.syncstore.dto;

public record OrderResponse(
		String id,
		String branchId,
		String productId,
		int quantity,
		String status,
		String operationId) {
}
