package com.framework.common.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Configuration
public class RequestLoggingConfig {

    @Bean
    public FilterRegistrationBean<RequestResponseLoggingFilter> loggingFilter() {
        FilterRegistrationBean<RequestResponseLoggingFilter> bean = new FilterRegistrationBean<>();
        bean.setFilter(new RequestResponseLoggingFilter());
        bean.addUrlPatterns("/*");
        bean.setOrder(Integer.MIN_VALUE + 1);
        return bean;
    }

    @Slf4j
    public static class RequestResponseLoggingFilter extends OncePerRequestFilter {

        @Override
        protected void doFilterInternal(HttpServletRequest request,
                                        HttpServletResponse response,
                                        FilterChain chain) throws ServletException, IOException {
            // 跳过静态资源和文档
            String uri = request.getRequestURI();
            if (uri.startsWith("/webjars") || uri.startsWith("/v3/api-docs")
                    || uri.startsWith("/swagger") || uri.equals("/favicon.ico")) {
                chain.doFilter(request, response);
                return;
            }

            ContentCachingRequestWrapper reqWrapper = new ContentCachingRequestWrapper(request);
            ContentCachingResponseWrapper resWrapper = new ContentCachingResponseWrapper(response);

            long start = System.currentTimeMillis();
            try {
                chain.doFilter(reqWrapper, resWrapper);
            } finally {
                long cost = System.currentTimeMillis() - start;
                String query = request.getQueryString();
                String fullUri = query != null ? uri + "?" + query : uri;
                String reqBody = new String(reqWrapper.getContentAsByteArray(), StandardCharsets.UTF_8);
                String resBody = new String(resWrapper.getContentAsByteArray(), StandardCharsets.UTF_8);

                log.info("\n>>>>> {} {} | {}ms\nRequest : {}\nResponse: {}",
                        request.getMethod(), fullUri, cost,
                        reqBody.isEmpty() ? "-" : reqBody,
                        resBody.isEmpty() ? "-" : resBody);

                // 必须把响应体写回去，否则客户端收到空响应
                resWrapper.copyBodyToResponse();
            }
        }
    }
}
