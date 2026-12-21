package com.company.orderapproval.config;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class ProductImagePropertiesTest {

    @ParameterizedTest
    @ValueSource(strings = {
            "https://example.supabase.co",
            "https://example.supabase.co/",
            "https://example.supabase.co/storage/v1/object/public/product-images/",
            "https://example.supabase.co/storage/v1/object/public/product-images/storage/v1/object/public/product-images/"
    })
    void normalizesProjectAndBucketUrls(String configuredUrl) {
        ProductImageProperties properties = new ProductImageProperties(
                "supabase", null, null, configuredUrl, null,
                "product-images", null, null, null);

        assertThat(properties.publicUrlBase()).isEqualTo("https://example.supabase.co");
    }
}
