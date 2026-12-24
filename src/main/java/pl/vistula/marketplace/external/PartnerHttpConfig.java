package pl.vistula.marketplace.external;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class PartnerHttpConfig {

    @Bean
    public RestClient partnerRestClient(
            RestClient.Builder builder,
            @Value("${app.partner-api-url}") String partnerApiUrl) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(8));
        requestFactory.setReadTimeout(Duration.ofSeconds(20));

        String cleanBase = (partnerApiUrl == null ? "" : partnerApiUrl.trim()).replaceAll("/+$", "");
        if (!cleanBase.isEmpty()) {
            builder = builder.baseUrl(cleanBase);
        }
        return builder.requestFactory(requestFactory).build();
    }
}
