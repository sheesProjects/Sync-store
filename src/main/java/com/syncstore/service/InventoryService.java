package com.syncstore.service;

import com.syncstore.config.BranchProperties;
import com.syncstore.dto.InventoryResponse;
import com.syncstore.dto.ProductInventoryResponse;
import com.syncstore.dto.ProductRequest;
import com.syncstore.dto.QuantityRequest;
import com.syncstore.exception.DuplicateProductException;
import com.syncstore.exception.ProductNotFoundException;
import com.syncstore.model.Operation;
import com.syncstore.model.OperationType;
import com.syncstore.model.Product;
import com.syncstore.repository.OperationRepository;
import com.syncstore.repository.ProductRepository;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryService {

	private final BranchProperties branchProperties;
	private final ProductRepository productRepository;
	private final OperationRepository operationRepository;

	public InventoryService(BranchProperties branchProperties, ProductRepository productRepository,
			OperationRepository operationRepository) {
		this.branchProperties = branchProperties;
		this.productRepository = productRepository;
		this.operationRepository = operationRepository;
	}

	@Transactional
	public ProductInventoryResponse createProduct(ProductRequest request) {
		String productId = normalizeProductId(request.id());
		String name = request.name().trim();
		if (productRepository.existsById(productId)) {
			throw new DuplicateProductException(productId);
		}

		Product product = productRepository.save(new Product(productId, name));
		Operation initialStock = new Operation(
				newOperationId(),
				branchProperties.getId(),
				productId,
				name,
				request.initialStock(),
				OperationType.INITIAL_STOCK,
				LocalDateTime.now());
		operationRepository.save(initialStock);
		return toInventoryResponse(product);
	}

	@Transactional(readOnly = true)
	public List<ProductInventoryResponse> listProducts() {
		return productRepository.findAll().stream()
				.sorted(Comparator.comparing(Product::getId))
				.map(this::toInventoryResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public InventoryResponse getInventory(String productId) {
		Product product = requireProduct(productId);
		return new InventoryResponse(product.getId(), product.getName(), calculateStock(product.getId()));
	}

	@Transactional
	public ProductInventoryResponse restock(QuantityRequest request) {
		Product product = requireProduct(request.productId());
		Operation operation = new Operation(
				newOperationId(),
				branchProperties.getId(),
				product.getId(),
				product.getName(),
				request.quantity(),
				OperationType.RESTOCK,
				LocalDateTime.now());
		operationRepository.save(operation);
		return toInventoryResponse(product);
	}

	@Transactional(readOnly = true)
	public int calculateStock(String productId) {
		Long total = operationRepository.sumDeltaByProductId(normalizeProductId(productId));
		return total == null ? 0 : total.intValue();
	}

	@Transactional(readOnly = true)
	public Product requireProduct(String productId) {
		String normalized = normalizeProductId(productId);
		return productRepository.findById(normalized).orElseThrow(() -> new ProductNotFoundException(normalized));
	}

	public static String normalizeProductId(String value) {
		return value == null ? "" : value.trim();
	}

	private ProductInventoryResponse toInventoryResponse(Product product) {
		return new ProductInventoryResponse(product.getId(), product.getName(), calculateStock(product.getId()));
	}

	private String newOperationId() {
		return branchProperties.getId() + "-op-" + UUID.randomUUID();
	}
}
