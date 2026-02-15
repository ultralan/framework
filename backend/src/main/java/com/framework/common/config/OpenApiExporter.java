package com.framework.common.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.properties.SpringDocConfigProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * 启动后自动将 OpenAPI JSON 按分组导出到 api/ 目录，仅 dev 环境生效
 */
@Slf4j
@Component
@Profile("dev")
public class OpenApiExporter {

    @Value("${server.port:8888}")
    private int port;

    @Value("${openapi.export-dir:api}")
    private String exportDir;

    private final SpringDocConfigProperties springDocConfigProperties;

    public OpenApiExporter(SpringDocConfigProperties springDocConfigProperties) {
        this.springDocConfigProperties = springDocConfigProperties;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void exportOpenApi() {
        RestTemplate restTemplate = new RestTemplate();
        ObjectMapper mapper = new ObjectMapper();
        Path dir = Paths.get(exportDir).toAbsolutePath().normalize();

        try {
            Files.createDirectories(dir);
        } catch (Exception e) {
            log.error("创建导出目录失败: {}", dir, e);
            return;
        }

        // 导出全量文档
        exportOne(restTemplate, mapper, "/v3/api-docs", dir.resolve("default_OpenAPI.json"));

        // 按分组导出
        List<SpringDocConfigProperties.GroupConfig> groups = springDocConfigProperties.getGroupConfigs();
        if (groups != null) {
            for (SpringDocConfigProperties.GroupConfig group : groups) {
                String name = group.getGroup();
                exportOne(restTemplate, mapper,
                        "/v3/api-docs/" + name,
                        dir.resolve(name + "_OpenAPI.json"));
            }
        }
    }

    private void exportOne(RestTemplate restTemplate, ObjectMapper mapper, String path, Path output) {
        try {
            String url = "http://localhost:" + port + path;
            String json = restTemplate.getForObject(url, String.class);
            Object obj = mapper.readValue(json, Object.class);
            String pretty = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(obj);
            Files.writeString(output, pretty);
            log.info("OpenAPI 导出成功: {}", output);
        } catch (Exception e) {
            log.error("OpenAPI 导出失败: {}", path, e);
        }
    }
}
