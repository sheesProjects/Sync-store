package com.syncstore.controller;

import com.syncstore.dto.AdminStatusResponse;
import com.syncstore.service.SyncService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

	private final SyncService syncService;

	public AdminController(SyncService syncService) {
		this.syncService = syncService;
	}

	@GetMapping("/status")
	public AdminStatusResponse status() {
		return syncService.status();
	}

	@PostMapping("/partition/{peerBranchId}")
	public AdminStatusResponse partition(@PathVariable String peerBranchId) {
		syncService.blockPeer(peerBranchId);
		return syncService.status();
	}

	@PostMapping("/heal/{peerBranchId}")
	public AdminStatusResponse heal(@PathVariable String peerBranchId) {
		syncService.healPeer(peerBranchId);
		return syncService.status();
	}

	@PostMapping("/heal-all")
	public AdminStatusResponse healAll() {
		syncService.healAll();
		return syncService.status();
	}
}
