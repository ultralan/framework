package com.framework;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.EnableScheduling;

@Slf4j
@EnableScheduling
@SpringBootApplication
public class FrameworkApplication {

    public static void main(String[] args) {
        Environment env = SpringApplication.run(FrameworkApplication.class, args).getEnvironment();
        String port = env.getProperty("server.port", "8888");
        log.info("Swagger Doc: http://localhost:{}/swagger-ui/index.html", port);
    }
}
