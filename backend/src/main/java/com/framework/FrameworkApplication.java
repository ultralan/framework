package com.framework;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.core.env.Environment;

@Slf4j
@SpringBootApplication
public class FrameworkApplication {

    public static void main(String[] args) {
        Environment env = SpringApplication.run(FrameworkApplication.class, args).getEnvironment();
        String port = env.getProperty("server.port", "8888");
        log.info("Swagger Doc: http://localhost:{}/doc.html", port);
    }
}
