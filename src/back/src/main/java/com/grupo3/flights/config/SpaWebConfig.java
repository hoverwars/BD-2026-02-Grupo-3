package com.grupo3.flights.config;

import java.io.IOException;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

/**
 * Serves the built frontend from {@code classpath:/static/} (filled by the Dockerfile). The frontend
 * is a single-page application, so its pages all answer with {@code index.html}.
 */
@Configuration(proxyBeanMethods = false)
public class SpaWebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/")
                .resourceChain(true)
                .addResolver(new SpaResourceResolver());
    }

    private static final class SpaResourceResolver extends PathResourceResolver {

        private final Resource index = new ClassPathResource("static/index.html");

        @Override
        protected Resource getResource(String resourcePath, Resource location) throws IOException {
            Resource resource = super.getResource(resourcePath, location);
            if (resource != null) {
                return resource;
            }
            return isPage(resourcePath) && index.exists() ? index : null;
        }

        /** Unknown API routes and missing files (with an extension) stay 404. */
        private static boolean isPage(String path) {
            boolean isApi = path.equals("api") || path.startsWith("api/");
            boolean isFile = path.substring(path.lastIndexOf('/') + 1).contains(".");
            return !isApi && !isFile;
        }
    }
}
