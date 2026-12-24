package pl.vistula.marketplace.product;

import java.time.Instant;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductService.class);

    private final ProductRepository productRepository;
    private final String studentId;
    private final String storefrontName;

    public ProductService(
            ProductRepository productRepository,
            @Value("${app.student-id}") String studentId,
            @Value("${app.storefront-name}") String storefrontName) {
        this.productRepository = productRepository;
        this.studentId = studentId;
        this.storefrontName = storefrontName;
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findAll(String category, String query) {
        String cleanCategory = normalizeBlank(category);
        String cleanQuery = normalizeBlank(query);
        return productRepository.search(cleanCategory, cleanQuery).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        return toResponse(product);
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        String sku = request.sku().trim();
        if (productRepository.existsBySkuIgnoreCase(sku)) {
            throw new DuplicateSkuException(sku);
        }
        Product product = new Product(
                sku,
                request.name().trim(),
                request.category().trim(),
                request.description() == null ? "" : request.description().trim(),
                request.price(),
                request.stock()
        );
        Product saved = productRepository.save(product);
        log.info("Created local product id={}, sku={}", saved.getId(), saved.getSku());
        return toResponse(saved);
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        String sku = request.sku().trim();
        if (productRepository.existsBySkuIgnoreCaseAndIdNot(sku, id)) {
            throw new DuplicateSkuException(sku);
        }
        existing.setSku(sku);
        existing.setName(request.name().trim());
        existing.setCategory(request.category().trim());
        existing.setDescription(request.description() == null ? "" : request.description().trim());
        existing.setPrice(request.price());
        existing.setStock(request.stock());
        existing.setUpdatedAt(Instant.now());
        Product updated = productRepository.save(existing);
        log.info("Updated local product id={}, sku={}", updated.getId(), updated.getSku());
        return toResponse(updated);
    }

    @Transactional
    public void delete(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ProductNotFoundException(id);
        }
        productRepository.deleteById(id);
        log.info("Deleted local product id={}", id);
    }

    private String normalizeBlank(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    private ProductResponse toResponse(Product p) {
        return new ProductResponse(
                p.getId(),
                p.getSku(),
                p.getName(),
                p.getCategory(),
                p.getDescription(),
                p.getPrice(),
                p.getStock(),
                studentId,
                storefrontName,
                p.getUpdatedAt().toString()
        );
    }
}
