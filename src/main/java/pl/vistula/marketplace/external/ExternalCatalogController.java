package pl.vistula.marketplace.external;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/external")
public class ExternalCatalogController {

    private final ExternalSupplierService externalSupplierService;

    public ExternalCatalogController(ExternalSupplierService externalSupplierService) {
        this.externalSupplierService = externalSupplierService;
    }

    @GetMapping("/products")
    public ExternalCatalogResponse listPartnerProducts(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String q) {
        return externalSupplierService.fetchPartnerProducts(category, q);
    }
}
