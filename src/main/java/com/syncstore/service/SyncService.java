package com.syncstore.service;

import com.syncstore.config.BranchProperties;
import com.syncstore.dto.AdminStatusResponse;
import com.syncstore.dto.OperationDto;
import com.syncstore.dto.PeerStatusResponse;
import com.syncstore.dto.SyncImportResponse;
import com.syncstore.dto.SyncPeerResult;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class SyncService {

	private static final Logger log = LoggerFactory.getLogger(SyncService.class);

	private final BranchProperties branchProperties;
	private final OperationService operationService;
	private final RestClient restClient;
	private final String databaseUrl;
	private final boolean syncEnabled;
	private final Set<String> blockedPeers = ConcurrentHashMap.newKeySet();

	public SyncService(BranchProperties branchProperties, OperationService operationService,
			RestClient.Builder restClientBuilder,
			@Value("${spring.datasource.url:unknown}") String databaseUrl,
			@Value("${sync.enabled:true}") boolean syncEnabled) {
		this.branchProperties = branchProperties;
		this.operationService = operationService;
		this.restClient = restClientBuilder.build();
		this.databaseUrl = databaseUrl;
		this.syncEnabled = syncEnabled;
	}

	@Scheduled(fixedDelayString = "${sync.interval-ms:5000}", initialDelayString = "${sync.initial-delay-ms:2000}")
	public void scheduledSync() {
		if (!syncEnabled) {
			return;
		}
		branchProperties.getPeers().forEach(this::syncWithPeer);
	}

	public SyncPeerResult syncWithPeer(BranchProperties.Peer peer) {
		String peerId = BranchProperties.normalizeBranchId(peer.getId());
		if (isBlocked(peerId)) {
			return new SyncPeerResult(peerId, true, 0, "Partitioned locally");
		}

		try {
			List<OperationDto> remoteOperations = restClient.get()
					.uri(peer.getUrl() + "/api/sync/operations")
					.header("X-Branch-Id", branchProperties.getId())
					.retrieve()
					.body(new ParameterizedTypeReference<>() {
					});
			SyncImportResponse importResponse = operationService.importOperations(remoteOperations == null ? List.of() : remoteOperations);

			List<OperationDto> localOperations = operationService.exportOperations();
			restClient.post()
					.uri(peer.getUrl() + "/api/sync/operations")
					.header("X-Branch-Id", branchProperties.getId())
					.body(localOperations)
					.retrieve()
					.toBodilessEntity();

			return new SyncPeerResult(peerId, false, importResponse.imported(), "Synced");
		}
		catch (RestClientException ex) {
			log.warn("Sync with branch {} at {} failed: {}", peerId, peer.getUrl(), ex.getMessage());
			return new SyncPeerResult(peerId, false, 0, "Failed: " + ex.getMessage());
		}
	}

	public void blockPeer(String peerId) {
		blockedPeers.add(BranchProperties.normalizeBranchId(peerId));
	}

	public void healPeer(String peerId) {
		blockedPeers.remove(BranchProperties.normalizeBranchId(peerId));
	}

	public void healAll() {
		blockedPeers.clear();
	}

	public boolean isBlocked(String peerId) {
		return peerId != null && blockedPeers.contains(BranchProperties.normalizeBranchId(peerId));
	}

	public Set<String> getBlockedPeers() {
		return blockedPeers.stream()
				.sorted()
				.collect(java.util.stream.Collectors.toCollection(java.util.LinkedHashSet::new));
	}

	public AdminStatusResponse status() {
		List<PeerStatusResponse> peers = branchProperties.getPeers().stream()
				.sorted(Comparator.comparing(BranchProperties.Peer::getId))
				.map(peer -> new PeerStatusResponse(peer.getId(), peer.getUrl(), isBlocked(peer.getId())))
				.toList();
		return new AdminStatusResponse(
				branchProperties.getId(),
				peers,
				getBlockedPeers(),
				operationService.countOperations(),
				databaseUrl,
				syncEnabled);
	}
}
