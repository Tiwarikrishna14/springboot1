package com.company.orderapproval.customer.service;

import com.company.orderapproval.common.exception.ConflictException;
import com.company.orderapproval.customer.dto.BusinessCustomerWithLocationsResponse;
import com.company.orderapproval.customer.dto.CreateBusinessCustomerWithLocationsRequest;
import com.company.orderapproval.customer.location.dto.BusinessCustomerLocationResponse;
import com.company.orderapproval.customer.location.service.BusinessCustomerLocationService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Locale;
import java.util.List;

@Service
public class BusinessCustomerWithLocationsService {
    private final BusinessCustomerService customers;
    private final BusinessCustomerLocationService locations;

    public BusinessCustomerWithLocationsService(BusinessCustomerService customers,
                                               BusinessCustomerLocationService locations) {
        this.customers = customers;
        this.locations = locations;
    }

    @Transactional
    public BusinessCustomerWithLocationsResponse create(CreateBusinessCustomerWithLocationsRequest request,
                                                       HttpServletRequest http) {
        var codes = new HashSet<String>();
        for (var location : request.locations()) {
            if (!codes.add(location.locationCode().trim().toUpperCase(Locale.ROOT))) {
                throw new ConflictException("Duplicate location code in request");
            }
        }

        var customer = customers.create(request.branchId(), request.customer(), http);
        var createdLocations = new ArrayList<BusinessCustomerLocationResponse>();
        for (var location : request.locations()) {
            createdLocations.add(locations.create(customer.id(), location, http));
        }
        return new BusinessCustomerWithLocationsResponse(customer, List.copyOf(createdLocations));
    }
}
