package com.syncstore.dto;

import com.syncstore.model.Operation;
import com.syncstore.model.OperationType;
import java.time.LocalDateTime;

public record OperationDto(
		String id,
		String branchId,
		String productId,
		String productName,
		int delta,
		OperationType type,
		LocalDateTime timestamp) {

	public static OperationDto from(Operation operation) {
		return new OperationDto(
				operation.getId(),
				operation.getBranchId(),
				operation.getProductId(),
				operation.getProductName(),
				operation.getDelta(),
				operation.getType(),
				operation.getTimestamp());
	}

	public Operation toEntity() {
		return new Operation(id, branchId, productId, productName, delta, type, timestamp);
	}
}
