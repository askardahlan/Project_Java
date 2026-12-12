package com.inventori.fnb.config;

import com.inventori.fnb.service.BatchReferenceStorageService;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class BatchReferenceWebConfig implements WebMvcConfigurer {
    private final BatchReferenceStorageService storage;

    public BatchReferenceWebConfig(BatchReferenceStorageService storage) {
        this.storage = storage;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = storage.getUploadDirectory().toUri().toString();
        if (!location.endsWith("/")) location += "/";
        registry.addResourceHandler("/batch-references/**")
                .addResourceLocations(location);
    }
}
