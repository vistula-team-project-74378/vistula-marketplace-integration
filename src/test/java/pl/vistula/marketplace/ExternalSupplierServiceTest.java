package pl.vistula.marketplace;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.ExpectedCount.times;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import pl.vistula.marketplace.external.ExternalCatalogResponse;
import pl.vistula.marketplace.external.ExternalSupplierService;

class ExternalSupplierServiceTest {

    @Test
    void returnsExternalProductsWhenPartnerResponds() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://partner.local");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        ExternalSupplierService service = new ExternalSupplierService(
                builder.build(), "72564", "NordCampus Supply (72564)", "http://partner.local");

        String json = """
                [
                  {
                    "id": 1,
                    "sku": "OFF-101",
                    "name": "Ergonomic Desk Lamp",
                    "category": "Lighting",
                    "description": "Stepless dimming LED lamp",
                    "price": 149.00,
                    "stock": 9,
                    "supplierId": "72564",
                    "supplierName": "NordCampus Supply (72564)",
                    "updatedAt": "2026-12-24T20:00:00Z"
                  }
                ]
                """;
        server.expect(requestTo("http://partner.local/api/products?q=Lamp"))
                .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));

        ExternalCatalogResponse response = service.fetchPartnerProducts(null, "Lamp");
        server.verify();
        assertThat(response.available()).isTrue();
        assertThat(response.products()).hasSize(1);
        assertThat(response.products().get(0).supplierId()).isEqualTo("72564");
    }

    @Test
    void returnsUnavailableFallbackWhenPartnerFails() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://partner.local");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        ExternalSupplierService service = new ExternalSupplierService(
                builder.build(), "72564", "NordCampus Supply (72564)", "http://partner.local");

        server.expect(times(2), requestTo("http://partner.local/api/products"))
                .andRespond(withServerError());

        ExternalCatalogResponse response = service.fetchPartnerProducts(null, null);
        server.verify();
        assertThat(response.available()).isFalse();
        assertThat(response.products()).isEmpty();
        assertThat(response.error()).contains("External supplier temporarily unavailable");
    }
}
