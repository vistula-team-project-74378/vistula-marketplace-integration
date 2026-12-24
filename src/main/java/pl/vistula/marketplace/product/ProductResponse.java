package pl.vistula.marketplace.product;

import java.math.BigDecimal;

public record ProductResponse(
        Long id,
        String sku,
        String name,
        String category,
        String description,
        BigDecimal price,
        Integer stock,
        String supplierId,
        String supplierName,
        String updatedAt
) {
}
