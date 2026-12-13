package com.aub.smd.storage.config;

import java.time.Clock;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.aub.smd.storage.service.ImageStorage;
import com.aub.smd.storage.service.ImageValidator;
import com.aub.smd.storage.service.FileSystemImageStorage;

/**
 * Builds the storage beans ({@link ImageStorage}, {@link ImageValidator}) from {@code smd.storage.*}.
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(StorageProperties.class)
class StorageConfig {

    @Bean
    ImageStorage imageStorage(StorageProperties properties, Clock clock) {
        return new FileSystemImageStorage(properties.root(), clock);
    }

    @Bean
    ImageValidator imageValidator(StorageProperties properties) {
        return new ImageValidator(properties.maxFileSize());
    }
}
