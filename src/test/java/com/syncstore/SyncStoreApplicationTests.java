package com.syncstore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.syncstore.config.BranchProperties;
import com.syncstore.dto.OperationDto;
import com.syncstore.dto.QuantityRequest;
import com.syncstore.dto.ProductRequest;
import com.syncstore.dto.SyncImportResponse;
import com.syncstore.dto.SyncPeerResult;
import com.syncstore.exception.InsufficientStockException;
import com.syncstore.model.OperationType;
import com.syncstore.repository.OperationRepository;
import com.syncstore.repository.OrderRepository;
import com.syncstore.repository.ProductRepository;
import com.syncstore.service.InventoryService;
import com.syncstore.service.OperationService;
import com.syncstore.service.OrderService;
import com.syncstore.service.SyncService;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class SyncStoreApplicationTests {

	private final InventoryService inventoryService;
	private final OperationService operationService;
	private final OrderService orderService;
	private final SyncService syncService;
	private final ProductRepository productRepository;
	private final OperationRepository operationRepository;
	private final OrderRepository orderRepository;

	@Autowired
	SyncStoreApplicationTests(InventoryService inventoryService, OperationService operationService,
			OrderService orderService, SyncService syncService, ProductRepository productRepository,
			OperationRepository operationRepository, OrderRepository orderRepository) {
		this.inventoryService = inventoryService;
		this.operationService = operationService;
		this.orderService = orderService;
		this.syncService = syncService;
		this.productRepository = productRepository;
		this.operationRepository = operationRepository;
		this.orderRepository = orderRepository;
	}

	@BeforeEach
	void cleanDatabase() {
		orderRepository.deleteAll();
		operationRepository.deleteAll();
		productRepository.deleteAll();
		syncService.healAll();
	}

	@Test
	void stockCalculationUsesInitialSalesAndRestocks() {
		inventoryService.createProduct(new ProductRequest("P1", "Laptop", 10));
		orderService.createOrder(new QuantityRequest("P1", 3));
		inventoryService.restock(new QuantityRequest("P1", 5));

		assertEquals(12, inventoryService.getInventory("P1").stock());
	}

	@Test
	void duplicateOperationImportDoesNotDoubleApplyStock() {
		OperationDto operation = new OperationDto(
				"B-op-1",
				"B",
				"P2",
				"Wireless Mouse",
				20,
				OperationType.INITIAL_STOCK,
				LocalDateTime.now());

		SyncImportResponse firstImport = operationService.importOperations(List.of(operation));
		SyncImportResponse duplicateImport = operationService.importOperations(List.of(operation));

		assertEquals(1, firstImport.imported());
		assertEquals(0, duplicateImport.imported());
		assertEquals(20, inventoryService.getInventory("P2").stock());
	}

	@Test
	void saleFailsWhenLocalStockIsInsufficient() {
		inventoryService.createProduct(new ProductRequest("P3", "Keyboard", 2));

		assertThrows(InsufficientStockException.class,
				() -> orderService.createOrder(new QuantityRequest("P3", 5)));
		assertEquals(2, inventoryService.getInventory("P3").stock());
	}

	@Test
	void importedRemoteOperationsConvergeLocalStock() {
		inventoryService.createProduct(new ProductRequest("P4", "Monitor", 10));
		OperationDto remoteSale = new OperationDto(
				"B-op-2",
				"B",
				"P4",
				"Monitor",
				-4,
				OperationType.SALE,
				LocalDateTime.now());

		operationService.importOperations(List.of(remoteSale));

		assertEquals(6, inventoryService.getInventory("P4").stock());
	}

	@Test
	void partitionedPeerIsSkippedBySyncService() {
		syncService.blockPeer("B");

		SyncPeerResult result = syncService.syncWithPeer(new BranchProperties.Peer("B", "http://127.0.0.1:1"));

		assertTrue(result.skipped());
		assertEquals("B", result.peerId());
	}

}
