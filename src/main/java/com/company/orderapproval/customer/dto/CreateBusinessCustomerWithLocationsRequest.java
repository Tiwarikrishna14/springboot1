package com.company.orderapproval.customer.dto;

import com.company.orderapproval.customer.location.dto.CreateBusinessCustomerLocationRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public record CreateBusinessCustomerWithLocationsRequest(
        @NotNull UUID branchId,
        @NotNull @Valid CreateBusinessCustomerRequest customer,
        @NotEmpty List<@NotNull @Valid CreateBusinessCustomerLocationRequest> locations
) {}
