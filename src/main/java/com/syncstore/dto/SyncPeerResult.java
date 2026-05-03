package com.syncstore.dto;

public record SyncPeerResult(String peerId, boolean skipped, int imported, String message) {
}
