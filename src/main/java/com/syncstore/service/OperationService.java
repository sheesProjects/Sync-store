package com.syncstore.service;

import com.syncstore.dto.OperationDto;
import com.syncstore.dto.SyncImportResponse;
import com.syncstore.model.Product;
import com.syncstore.repository.OperationRepository;
import com.syncstore.repository.ProductRepository;
import java.util.Collection;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class OperationService {

	private final OperationRepository operationRepository;
	private final ProductRepository productRepository;

	public OperationService(OperationRepository operationRepository, ProductRepository productRepository) {
		this.operationRepository = operationRepository;
		this.productRepository = productRepository;
	}

	@Transactional(readOnly = true)
	public List<OperationDto> exportOperations() {
		return operationRepository.findAllByOrderByTimestampAsc().stream()
				.map(OperationDto::from)
				.toList();
	}

	@Transactional
	public SyncImportResponse importOperations(Collection<OperationDto> operations) {
		int imported = 0;
		for (OperationDto operation : operations) {
			if (importOperation(operation)) {
				imported++;
			}
		}
		return new SyncImportResponse(operations.size(), imported, operations.size() - imported);
	}

	@Transactional
	public boolean importOperation(OperationDto operation) {
		if (operationRepository.existsById(operation.id())) {
			return false;
		}

		ensureProductKnown(operation.productId(), operation.productName());
		operationRepository.save(operation.toEntity());
		return true;
	}

	@Transactional(readOnly = true)
	public long countOperations() {
		return operationRepository.count();
	}

	private void ensureProductKnown(String productId, String productName) {
		String normalizedProductId = InventoryService.normalizeProductId(productId);
		String safeName = StringUtils.hasText(productName) ? productName.trim() : "Product " + normalizedProductId;

		productRepository.findById(normalizedProductId)
				.ifPresentOrElse(
						existing -> {
							if (StringUtils.hasText(productName) && existing.getName().startsWith("Product ")) {
								existing.setName(productName.trim());
							}
						},
						() -> productRepository.save(new Product(normalizedProductId, safeName)));
	}
}
