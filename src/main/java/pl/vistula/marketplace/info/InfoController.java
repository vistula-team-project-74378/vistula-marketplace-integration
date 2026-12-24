package pl.vistula.marketplace.info;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/info")
public class InfoController {

    private final String studentId;
    private final String partnerStudentId;
    private final String storefrontName;
    private final String partnerName;
    private final String partnerApiUrl;
    private final String version;

    public InfoController(
            @Value("${app.student-id}") String studentId,
            @Value("${app.partner-student-id}") String partnerStudentId,
            @Value("${app.storefront-name}") String storefrontName,
            @Value("${app.partner-name}") String partnerName,
            @Value("${app.partner-api-url}") String partnerApiUrl,
            @Value("${app.version}") String version) {
        this.studentId = studentId;
        this.partnerStudentId = partnerStudentId;
        this.storefrontName = storefrontName;
        this.partnerName = partnerName;
        this.partnerApiUrl = partnerApiUrl;
        this.version = version;
    }

    @GetMapping
    public Map<String, Object> info() {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("studentId", studentId);
        payload.put("partnerStudentId", partnerStudentId);
        payload.put("storefrontName", storefrontName);
        payload.put("partnerName", partnerName);
        payload.put("partnerApiUrl", partnerApiUrl);
        payload.put("stack", "Java 21 + Spring Boot 3.5");
        payload.put("version", version);
        return payload;
    }
}
