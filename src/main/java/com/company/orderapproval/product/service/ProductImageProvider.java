package com.company.orderapproval.product.service;

public interface ProductImageProvider {

    String store(byte[] content, String extension, String contentType);

    void delete(String imagePath);
}
