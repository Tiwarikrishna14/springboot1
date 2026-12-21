package com.company.orderapproval.product.service;

import com.company.orderapproval.common.exception.BadRequestException;
import com.company.orderapproval.config.ProductImageProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Component
@ConditionalOnProperty(name = "app.product-images.provider", havingValue = "local")
@RequiredArgsConstructor
public class LocalProductImageProvider implements ProductImageProvider {

    private final ProductImageProperties properties;

    @Override
    public String store(byte[] content, String extension, String contentType) {
        Path uploadRoot = properties.uploadPath();
        String storedFilename = UUID.randomUUID() + "." + extension;
        Path destination = uploadRoot.resolve(storedFilename).normalize();
        try {
            Files.createDirectories(uploadRoot);
            if (!destination.startsWith(uploadRoot)) {
                throw new BadRequestException("Invalid product image filename");
            }
            Files.write(destination, content);
            return properties.pathPrefix() + "/" + storedFilename;
        } catch (IOException ex) {
            throw new BadRequestException("Failed to store product image");
        }
    }

    @Override
    public void delete(String imagePath) {
        if (imagePath == null || imagePath.isBlank()
                || !imagePath.trim().replace('\\', '/').startsWith(properties.pathPrefix() + "/")) {
            return;
        }

        String filename = imagePath.substring(imagePath.lastIndexOf('/') + 1);
        Path uploadRoot = properties.uploadPath();
        Path imageFile = uploadRoot.resolve(filename).normalize();
        if (!imageFile.startsWith(uploadRoot)) {
            return;
        }

        try {
            Files.deleteIfExists(imageFile);
        } catch (IOException ignored) {
            // Product records should still update/delete if old image cleanup fails.
        }
    }
}
