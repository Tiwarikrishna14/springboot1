package com.company.orderapproval.customer.dto;

import com.company.orderapproval.customer.location.dto.BusinessCustomerLocationResponse;

import java.util.List;

public record BusinessCustomerWithLocationsResponse(
        BusinessCustomerResponse customer,
        List<BusinessCustomerLocationResponse> locations
) {}
