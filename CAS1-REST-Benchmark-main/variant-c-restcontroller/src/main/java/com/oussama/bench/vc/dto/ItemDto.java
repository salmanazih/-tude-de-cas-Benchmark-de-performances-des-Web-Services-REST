package com.oussama.bench.vc.dto;

import java.math.BigDecimal;

/** Flat projection: avoids the lazy proxy serialization problem and the N+1. */
public record ItemDto(Long id, String sku, String name, BigDecimal price, int stock,
                      Long categoryId, String description) {
}