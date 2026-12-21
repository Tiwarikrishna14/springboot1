package com.company.orderapproval.common.exception;

import com.company.orderapproval.common.response.ApiResponse;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;

import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void returnsProductOrderAssociationMessageForProductForeignKeyViolation() {
        SQLException sqlException = new SQLException(
                "ERROR: update or delete on table products violates foreign key constraint "
                        + "order_items_product_id_fkey on table order_items",
                "23503"
        );

        ResponseEntity<ApiResponse<Void>> response = handler.handleDataIntegrity(
                new DataIntegrityViolationException("Could not execute delete", sqlException)
        );

        assertThat(response.getStatusCode().value()).isEqualTo(409);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().message())
                .isEqualTo("This product is associated with an existing order and cannot be deleted.");
    }

    @Test
    void keepsGenericMessageForOtherIntegrityViolations() {
        ResponseEntity<ApiResponse<Void>> response = handler.handleDataIntegrity(
                new DataIntegrityViolationException("Unique constraint violation")
        );

        assertThat(response.getStatusCode().value()).isEqualTo(409);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().message()).isEqualTo("Data conflict");
    }
}
