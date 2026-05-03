package com.syncstore.controller;

import com.syncstore.dto.OperationDto;
import com.syncstore.dto.SyncImportResponse;
import com.syncstore.service.OperationService;
import com.syncstore.service.SyncService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sync")
public class SyncController {

	private final OperationService operationService;
	private final SyncService syncService;

	public SyncController(OperationService operationService, SyncService syncService) {
		this.operationService = operationService;
		this.syncService = syncService;
	}

	@GetMapping("/operations")
	public ResponseEntity<List<OperationDto>> operations(
			@RequestHeader(value = "X-Branch-Id", required = false) String sourceBranchId) {
		if (syncService.isBlocked(sourceBranchId)) {
			return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
		}
		return ResponseEntity.ok(operationService.exportOperations());
	}

	@PostMapping("/operations")
	public ResponseEntity<SyncImportResponse> receiveOperations(
			@RequestHeader(value = "X-Branch-Id", required = false) String sourceBranchId,
			@RequestBody List<OperationDto> operations) {
		if (syncService.isBlocked(sourceBranchId)) {
			return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
		}
		return ResponseEntity.ok(operationService.importOperations(operations));
	}
}
