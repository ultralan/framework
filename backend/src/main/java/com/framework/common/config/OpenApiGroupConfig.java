package com.framework.common.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import(OpenApiGroupRegistrar.class)
public class OpenApiGroupConfig {
}
