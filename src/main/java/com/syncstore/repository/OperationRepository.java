package com.syncstore.repository;

import com.syncstore.model.Operation;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OperationRepository extends JpaRepository<Operation, String> {

	List<Operation> findAllByOrderByTimestampAsc();

	@Query("select coalesce(sum(o.delta), 0) from Operation o where o.productId = :productId")
	Long sumDeltaByProductId(@Param("productId") String productId);
}
