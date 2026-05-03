package com.syncstore.controller;

import com.syncstore.dto.ProductRequest;
import com.syncstore.dto.QuantityRequest;
import com.syncstore.service.InventoryService;
import com.syncstore.service.OrderService;
import com.syncstore.service.SyncService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class DashboardController {

	private final InventoryService inventoryService;
	private final OrderService orderService;
	private final SyncService syncService;

	public DashboardController(InventoryService inventoryService, OrderService orderService, SyncService syncService) {
		this.inventoryService = inventoryService;
		this.orderService = orderService;
		this.syncService = syncService;
	}

	@GetMapping("/")
	public String dashboard(Model model) {
		model.addAttribute("status", syncService.status());
		model.addAttribute("products", inventoryService.listProducts());
		return "dashboard";
	}

	@PostMapping("/ui/products")
	public String addProduct(@RequestParam String id, @RequestParam String name, @RequestParam int initialStock,
			RedirectAttributes redirectAttributes) {
		return runAndRedirect(
				() -> inventoryService.createProduct(new ProductRequest(id, name, initialStock)),
				"Product " + id + " created",
				redirectAttributes);
	}

	@PostMapping("/ui/orders")
	public String createOrder(@RequestParam String productId, @RequestParam int quantity,
			RedirectAttributes redirectAttributes) {
		return runAndRedirect(
				() -> orderService.createOrder(new QuantityRequest(productId, quantity)),
				"Sale recorded for " + productId,
				redirectAttributes);
	}

	@PostMapping("/ui/restock")
	public String restock(@RequestParam String productId, @RequestParam int quantity,
			RedirectAttributes redirectAttributes) {
		return runAndRedirect(
				() -> inventoryService.restock(new QuantityRequest(productId, quantity)),
				"Restock recorded for " + productId,
				redirectAttributes);
	}

	@PostMapping("/ui/partition/{peerBranchId}")
	public String partition(@PathVariable String peerBranchId, RedirectAttributes redirectAttributes) {
		syncService.blockPeer(peerBranchId);
		redirectAttributes.addFlashAttribute("message", "Partitioned from branch " + peerBranchId);
		return "redirect:/";
	}

	@PostMapping("/ui/heal/{peerBranchId}")
	public String heal(@PathVariable String peerBranchId, RedirectAttributes redirectAttributes) {
		syncService.healPeer(peerBranchId);
		redirectAttributes.addFlashAttribute("message", "Healed branch " + peerBranchId);
		return "redirect:/";
	}

	@PostMapping("/ui/heal-all")
	public String healAll(RedirectAttributes redirectAttributes) {
		syncService.healAll();
		redirectAttributes.addFlashAttribute("message", "All partitions healed");
		return "redirect:/";
	}

	private String runAndRedirect(Runnable action, String successMessage, RedirectAttributes redirectAttributes) {
		try {
			action.run();
			redirectAttributes.addFlashAttribute("message", successMessage);
		}
		catch (RuntimeException ex) {
			redirectAttributes.addFlashAttribute("error", ex.getMessage());
		}
		return "redirect:/";
	}
}
