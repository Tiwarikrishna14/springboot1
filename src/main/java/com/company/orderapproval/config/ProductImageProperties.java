package com.company.orderapproval.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.file.Path;
import java.nio.file.Paths;

@ConfigurationProperties(prefix = "app.product-images")
public record ProductImageProperties(
        String provider,
        String uploadDir,
        String pathPrefix,
        String publicUrlBase,
        String supabaseUrl,
        String supabaseBucket,
        String supabaseRegion,
        String supabaseAccessKey,
        String supabaseSecretKey
) {

    public ProductImageProperties {
        if (provider == null || provider.isBlank()) {
            provider = "supabase";
        }
        if (uploadDir == null || uploadDir.isBlank()) {
            uploadDir = "uploads/products";
        }
        if (pathPrefix == null || pathPrefix.isBlank()) {
            pathPrefix = "/uploads/products";
        }
        if (supabaseBucket == null || supabaseBucket.isBlank()) {
            supabaseBucket = "product-images";
        }
        provider = provider.trim().toLowerCase();
        uploadDir = uploadDir.trim();
        publicUrlBase = publicUrlBase == null ? null : publicUrlBase.trim().replaceAll("/+$", "");
        supabaseUrl = supabaseUrl == null ? null : supabaseUrl.trim().replaceAll("/+$", "");
        if (publicUrlBase == null || publicUrlBase.isBlank()) {
            publicUrlBase = "https://bunoceaaawmrgpnokwul.supabase.co";
        }
        supabaseBucket = supabaseBucket.trim();
        // Accept either the project URL or a copied public bucket URL.
        String bucketSuffix = "/storage/v1/object/public/" + supabaseBucket;
        while (publicUrlBase.endsWith(bucketSuffix)) {
            publicUrlBase = publicUrlBase.substring(0, publicUrlBase.length() - bucketSuffix.length());
        }
        supabaseRegion = supabaseRegion == null ? null : supabaseRegion.trim();
        supabaseAccessKey = supabaseAccessKey == null ? null : supabaseAccessKey.trim();
        supabaseSecretKey = supabaseSecretKey == null ? null : supabaseSecretKey.trim();
        pathPrefix = normalizePathPrefix(pathPrefix);
    }

    public Path uploadPath() {
        return Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    private static String normalizePathPrefix(String value) {
        String normalized = value.trim().replace('\\', '/');
        if (!normalized.startsWith("/")) {
            normalized = "/" + normalized;
        }
        while (normalized.endsWith("/") && normalized.length() > 1) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        return normalized;
    }
}
