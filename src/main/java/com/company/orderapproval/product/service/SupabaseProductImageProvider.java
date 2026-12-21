package com.company.orderapproval.product.service;

import com.company.orderapproval.common.exception.BadRequestException;
import com.company.orderapproval.config.ProductImageProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.net.URI;
import java.util.UUID;

@Component
@ConditionalOnProperty(name = "app.product-images.provider", havingValue = "supabase", matchIfMissing = true)
@RequiredArgsConstructor
public class SupabaseProductImageProvider implements ProductImageProvider {

    private final ProductImageProperties properties;

    @Override
    public String store(byte[] content, String extension, String contentType) {
        String filename = UUID.randomUUID() + "." + extension;
        try (S3Client client = client()) {
            client.putObject(
                    PutObjectRequest.builder()
                            .bucket(properties.supabaseBucket())
                            .key(filename)
                            .contentType(contentType)
                            .build(),
                    RequestBody.fromBytes(content)
            );
            return publicUrl(filename);
        } catch (BadRequestException ex) {
            throw ex;
        } catch (RuntimeException ex) {
            throw new BadRequestException("Failed to upload product image to Supabase Storage");
        }
    }

    @Override
    public void delete(String imagePath) {
        String prefix = publicPrefix();
        if (imagePath == null || !imagePath.startsWith(prefix)) {
            return;
        }

        String filename = imagePath.substring(prefix.length());
        if (filename.isBlank() || filename.contains("/")) {
            return;
        }

        try (S3Client client = client()) {
            client.deleteObject(DeleteObjectRequest.builder()
                    .bucket(properties.supabaseBucket())
                    .key(filename)
                    .build());
        } catch (RuntimeException ignored) {
            // Product records should still update/delete if old image cleanup fails.
        }
    }

    private S3Client client() {
        if (properties.supabaseUrl() == null || properties.supabaseUrl().isBlank()
                || properties.supabaseRegion() == null || properties.supabaseRegion().isBlank()
                || properties.supabaseAccessKey() == null || properties.supabaseAccessKey().isBlank()
                || properties.supabaseSecretKey() == null || properties.supabaseSecretKey().isBlank()) {
            throw new BadRequestException(
                    "Supabase Storage is not configured. Set SUPABASE_URL, SUPABASE_REGION, SUPABASE_ACCESS_KEY, and SUPABASE_SECRET_KEY."
            );
        }

        return S3Client.builder()
                // Supabase's compatible API uses the JDK transport to avoid Apache version conflicts.
                .httpClientBuilder(UrlConnectionHttpClient.builder())
                .endpointOverride(URI.create(properties.supabaseUrl()))
                .region(Region.of(properties.supabaseRegion()))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(properties.supabaseAccessKey(), properties.supabaseSecretKey())
                ))
                .forcePathStyle(true)
                .build();
    }

    private String publicUrl(String filename) {
        return publicPrefix() + filename;
    }

    private String publicPrefix() {
        return properties.publicUrlBase()
                + "/storage/v1/object/public/"
                + properties.supabaseBucket()
                + "/";
    }
}
