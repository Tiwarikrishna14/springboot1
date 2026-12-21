package com.company.orderapproval.product.service;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class ProductImageUrlsTest {
    @Test
    void repairsLegacyUrlsWithoutChangingTheObjectOrHost() {
        String host = "https://bunoceaaawmrgpnokwul.supabase.co";
        String bucket = "/storage/v1/object/public/product-images";
        String object = "/82a60c8c-e4c2-4cbe-8cbe-e0f38a09c6e6.png";
        assertThat(ProductImageUrls.normalize(host + bucket + bucket + object))
                .isEqualTo(host + bucket + object);
        assertThat(ProductImageUrls.normalize(host + bucket + bucket + bucket + object))
                .isEqualTo(host + bucket + object);
        assertThat(ProductImageUrls.normalize(host + bucket + object))
                .isEqualTo(host + bucket + object);
        assertThat(ProductImageUrls.normalize(null)).isNull();
        assertThat(ProductImageUrls.normalize("/uploads/products/image.png"))
                .isEqualTo("/uploads/products/image.png");
    }
}
