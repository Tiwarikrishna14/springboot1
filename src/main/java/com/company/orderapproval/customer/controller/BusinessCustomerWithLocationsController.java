package com.company.orderapproval.customer.controller;

import com.company.orderapproval.common.response.ApiResponse;
import com.company.orderapproval.customer.dto.BusinessCustomerWithLocationsResponse;
import com.company.orderapproval.customer.dto.CreateBusinessCustomerWithLocationsRequest;
import com.company.orderapproval.customer.service.BusinessCustomerWithLocationsService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/business-customers/with-locations")
public class BusinessCustomerWithLocationsController {
    private final BusinessCustomerWithLocationsService service;

    public BusinessCustomerWithLocationsController(BusinessCustomerWithLocationsService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("hasAuthority('CUSTOMER_CREATE')")
    public ResponseEntity<ApiResponse<BusinessCustomerWithLocationsResponse>> create(
            @Valid @RequestBody CreateBusinessCustomerWithLocationsRequest request,
            HttpServletRequest http) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(
                "Business customer and locations created successfully", service.create(request, http)));
    }
}
