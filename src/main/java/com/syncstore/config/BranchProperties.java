package com.syncstore.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "branch")
public class BranchProperties {

	private String id = "A";

	@Valid
	private List<Peer> peers = new ArrayList<>();

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = normalizeBranchId(id);
	}

	public List<Peer> getPeers() {
		return peers;
	}

	public void setPeers(List<Peer> peers) {
		this.peers = peers;
	}

	public static String normalizeBranchId(String value) {
		return value == null ? "" : value.trim().toUpperCase();
	}

	public static class Peer {

		@NotBlank
		private String id;

		@NotBlank
		private String url;

		public Peer() {
		}

		public Peer(String id, String url) {
			this.id = normalizeBranchId(id);
			this.url = url;
		}

		public String getId() {
			return id;
		}

		public void setId(String id) {
			this.id = normalizeBranchId(id);
		}

		public String getUrl() {
			return url;
		}

		public void setUrl(String url) {
			this.url = url;
		}
	}
}
