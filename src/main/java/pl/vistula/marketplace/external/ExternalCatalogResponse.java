package pl.vistula.marketplace.external;

import java.time.Instant;
import java.util.List;
import pl.vistula.marketplace.product.ProductResponse;

public record ExternalCatalogResponse(
        boolean available,
        String partnerId,
        String partnerName,
        String partnerBaseUrl,
        Instant fetchedAt,
        long latencyMs,
        String error,
        List<ProductResponse> products
) {
}
