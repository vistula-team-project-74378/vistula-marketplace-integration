package pl.vistula.marketplace.external;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;
import pl.vistula.marketplace.product.ProductResponse;

@Service
public class ExternalSupplierService {

    private static final Logger log = LoggerFactory.getLogger(ExternalSupplierService.class);

    private final RestClient partnerRestClient;
    private final String partnerStudentId;
    private final String partnerName;
    private final String partnerBaseUrl;

    public ExternalSupplierService(
            RestClient partnerRestClient,
            @Value("${app.partner-student-id}") String partnerStudentId,
            @Value("${app.partner-name}") String partnerName,
            @Value("${app.partner-api-url}") String partnerApiUrl) {
        this.partnerRestClient = partnerRestClient;
        this.partnerStudentId = partnerStudentId;
        this.partnerName = partnerName;
        this.partnerBaseUrl = (partnerApiUrl == null ? "" : partnerApiUrl.trim()).replaceAll("/+$", "");
    }

    public ExternalCatalogResponse fetchPartnerProducts(String category, String query) {
        if (partnerBaseUrl.isBlank()) {
            return unavailable(0L, "Partner API URL is not configured.");
        }

        String path = UriComponentsBuilder.fromPath("/api/products")
                .queryParamIfPresent("category", optionalNonBlank(category))
                .queryParamIfPresent("q", optionalNonBlank(query))
                .toUriString();

        long started = System.nanoTime();
        Exception lastError = null;

        // One retry absorbs transient cold-start wakes on free-tier hosts.
        for (int attempt = 1; attempt <= 2; attempt++) {
            try {
                ProductResponse[] body = partnerRestClient.get()
                        .uri(path)
                        .retrieve()
                        .body(ProductResponse[].class);
                long latencyMs = (System.nanoTime() - started) / 1_000_000L;
                List<ProductResponse> products = body == null ? List.of() : Arrays.asList(body);
                log.info("Fetched {} external products from {} in {} ms", products.size(), partnerBaseUrl, latencyMs);
                return new ExternalCatalogResponse(
                        true,
                        partnerStudentId,
                        partnerName,
                        partnerBaseUrl,
                        Instant.now(),
                        latencyMs,
                        null,
                        products
                );
            } catch (Exception ex) {
                lastError = ex;
                log.warn("Partner API call attempt {} to {}{} failed: {}", attempt, partnerBaseUrl, path, ex.getMessage());
            }
        }

        long latencyMs = (System.nanoTime() - started) / 1_000_000L;
        String detail = lastError == null ? "Unknown error" : lastError.getMessage();
        return unavailable(latencyMs, "External supplier temporarily unavailable: " + detail);
    }

    private ExternalCatalogResponse unavailable(long latencyMs, String reason) {
        return new ExternalCatalogResponse(
                false,
                partnerStudentId,
                partnerName,
                partnerBaseUrl,
                Instant.now(),
                latencyMs,
                reason,
                List.of()
        );
    }

    private Optional<String> optionalNonBlank(String value) {
        return (value == null || value.isBlank()) ? Optional.empty() : Optional.of(value.trim());
    }
}
