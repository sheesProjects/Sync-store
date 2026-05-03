package com.syncstore.dto;

public record SyncImportResponse(int received, int imported, int skipped) {
}
