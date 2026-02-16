package com.framework.common.config;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.beans.factory.support.BeanDefinitionBuilder;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.context.annotation.ImportBeanDefinitionRegistrar;
import org.springframework.core.type.AnnotationMetadata;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 自动扫描所有 @RestController，按控制器粒度注册 GroupedOpenApi bean definition。
 * 通过 @Import 在配置类解析阶段执行，早于 springdoc 的 @ConditionalOnBean 判定。
 */
public class OpenApiGroupRegistrar implements ImportBeanDefinitionRegistrar {

    private static final String BASE_PACKAGE = "com.framework";

    @Override
    public void registerBeanDefinitions(AnnotationMetadata metadata, BeanDefinitionRegistry registry) {
        var scanner = new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new AnnotationTypeFilter(RestController.class));

        for (var bd : scanner.findCandidateComponents(BASE_PACKAGE)) {
            try {
                Class<?> clazz = Class.forName(bd.getBeanClassName());
                RequestMapping rm = clazz.getAnnotation(RequestMapping.class);
                if (rm == null || rm.value().length == 0) continue;

                String path = rm.value()[0];
                Tag tag = clazz.getAnnotation(Tag.class);
                String displayName = tag != null ? tag.name() : clazz.getSimpleName();
                String group = path.replaceAll("^/", "").replace("/", "-");

                var beanDef = BeanDefinitionBuilder
                        .genericBeanDefinition(GroupedOpenApi.class,
                                () -> GroupedOpenApi.builder()
                                        .group(group)
                                        .displayName(displayName)
                                        .pathsToMatch(path + "/**")
                                        .build())
                        .getBeanDefinition();

                registry.registerBeanDefinition("groupedOpenApi_" + group, beanDef);
            } catch (ClassNotFoundException ignored) {
            }
        }
    }
}
