package com.inventori.fnb.config;

import com.inventori.fnb.service.BatchReferenceStorageService;
import com.inventori.fnb.service.ItemImageStorageService;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class BatchReferenceWebConfig implements WebMvcConfigurer {
    private final BatchReferenceStorageService storage;
    private final ItemImageStorageService itemImages;

    public BatchReferenceWebConfig(BatchReferenceStorageService storage, ItemImageStorageService itemImages) {
        this.storage = storage;
        this.itemImages = itemImages;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = storage.getUploadDirectory().toUri().toString();
        if (!location.endsWith("/")) location += "/";
        registry.addResourceHandler("/batch-references/**")
                .addResourceLocations(location);
        String itemImageLocation = itemImages.getUploadDirectory().toUri().toString();
        if (!itemImageLocation.endsWith("/")) itemImageLocation += "/";
        registry.addResourceHandler("/item-images/**").addResourceLocations(itemImageLocation);
    }
}
