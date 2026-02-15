package com.framework.common.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 启动后自动将 OpenAPI JSON 导出到 api/ 目录，仅 dev 环境生效
 */
@Slf4j
@Component
@Profile("dev")
public class OpenApiExporter {

    @Value("${server.port:8080}")
    private int port;

    @Value("${openapi.export-path:api/default_OpenAPI.json}")
    private String exportPath;

    @EventListener(ApplicationReadyEvent.class)
    public void exportOpenApi() {
        try {
            String url = "http://localhost:" + port + "/v3/api-docs";

            RestTemplate restTemplate = new RestTemplate();
            String json = restTemplate.getForObject(url, String.class);

            ObjectMapper mapper = new ObjectMapper();
            Object obj = mapper.readValue(json, Object.class);
            String pretty = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(obj);

            Path output = Paths.get(exportPath).toAbsolutePath().normalize();
            Files.createDirectories(output.getParent());
            Files.writeString(output, pretty);

        } catch (Exception e) {
            log.error("OpenAPI JSON 导出失败", e);
        }
    }
}
