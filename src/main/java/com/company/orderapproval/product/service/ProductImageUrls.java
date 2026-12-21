package com.company.orderapproval.product.service;

import java.util.regex.Pattern;

/** Repairs legacy public URLs with consecutively duplicated bucket paths. */
public final class ProductImageUrls {
    private static final Pattern DUPLICATED_BUCKET = Pattern.compile(
            "^(https?://[^/]+)(/storage/v1/object/public/[^/?#]+)(?:\\2)+/");

    private ProductImageUrls() {
    }

    public static String normalize(String imagePath) {
        return imagePath == null ? null
                : DUPLICATED_BUCKET.matcher(imagePath).replaceFirst("$1$2/");
    }
}
