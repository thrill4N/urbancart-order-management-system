package com.urbancart.api.common.dto;

import java.time.Instant;

public record ResultMeta(int rowCount, boolean truncated, Instant generatedAt) {
}