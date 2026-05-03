package com.syncstore.dto;

import java.util.List;
import java.util.Set;

public record AdminStatusResponse(
		String branchId,
		List<PeerStatusResponse> peers,
		Set<String> blockedPeers,
		long operationCount,
		String databaseUrl,
		boolean syncEnabled) {
}
