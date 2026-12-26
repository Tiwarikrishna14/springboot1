package com.company.orderapproval.customer;

import com.company.orderapproval.branch.entity.Branch;
import com.company.orderapproval.branch.repository.BranchRepository;
import com.company.orderapproval.common.util.SecurityContextHelper;
import com.company.orderapproval.customer.dto.*;
import com.company.orderapproval.customer.entity.BusinessCustomer;
import com.company.orderapproval.customer.location.dto.*;
import com.company.orderapproval.customer.location.entity.BusinessCustomerLocation;
import com.company.orderapproval.customer.location.repository.BusinessCustomerLocationRepository;
import com.company.orderapproval.customer.location.service.BusinessCustomerLocationServiceImpl;
import com.company.orderapproval.customer.repository.BusinessCustomerRepository;
import com.company.orderapproval.customer.service.BusinessCustomerServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CustomerFieldsTest {
    private final ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();
    private static final String CUSTOMER = """
            {"no":"C001","name":"Customer","postalCode":"400001","phoneNo":"12345",
             "address2":"Floor 2","stateCode":"MH","opsRep":"Operations",
             "salesCode":"S01","contactPersonPhoneNo":"67890"}
            """;
    private static final String LOCATION = """
            {"locationCode":"L001","locationName":"Warehouse","city":"Mumbai",
             "customerPostingGroup":"DOMESTIC","genBusinessPostingGroup":"RETAIL",
             "paymentTerm":"NET30","gsnNo":"GSN001","customerGroupCode":"GROUP1"}
            """;

    @Test
    void customerCreateAndUpdatePersistAndReturnNewFields() throws Exception {
        var repo = mock(BusinessCustomerRepository.class);
        var branches = mock(BranchRepository.class);
        var branch = new Branch();
        branch.setId(UUID.randomUUID());
        branch.setOrganizationId(UUID.randomUUID());
        when(branches.findById(branch.getId())).thenReturn(Optional.of(branch));
        var service = new BusinessCustomerServiceImpl(repo, branches, null, null, null, null);
        try (var security = mockStatic(SecurityContextHelper.class)) {
            security.when(SecurityContextHelper::isSuperAdmin).thenReturn(true);
            var response = service.create(branch.getId(), mapper.readValue(CUSTOMER, CreateBusinessCustomerRequest.class), null);
            var saved = org.mockito.ArgumentCaptor.forClass(BusinessCustomer.class);
            verify(repo).save(saved.capture());
            assertThat(saved.getValue().getAddress2()).isEqualTo("Floor 2");
            assertThat(saved.getValue().getStateCode()).isEqualTo("MH");
            assertCustomerJson(response, "S01");
            when(repo.findById(any())).thenReturn(Optional.of(saved.getValue()));
            var update = mapper.readValue(CUSTOMER.replace("\"no\":\"C001\",", "")
                    .replace("S01", "S02").replace("{", "{\"status\":\"ACTIVE\","), UpdateBusinessCustomerRequest.class);
            assertCustomerJson(service.update(UUID.randomUUID(), update, null), "S02");
            assertThat(saved.getValue().getSalesCode()).isEqualTo("S02");
        }
    }

    private void assertCustomerJson(BusinessCustomerResponse response, String salesCode) {
        var json = mapper.valueToTree(response);
        assertThat(json.path("no").asText()).isEqualTo("C001");
        assertThat(json.path("postalCode").asText()).isEqualTo("400001");
        assertThat(json.path("phoneNo").asText()).isEqualTo("12345");
        assertThat(json.path("address2").asText()).isEqualTo("Floor 2");
        assertThat(json.path("stateCode").asText()).isEqualTo("MH");
        assertThat(json.path("opsRep").asText()).isEqualTo("Operations");
        assertThat(json.path("salesCode").asText()).isEqualTo(salesCode);
        assertThat(json.path("contactPersonPhoneNo").asText()).isEqualTo("67890");
        assertThat(json.has("customerCode") || json.has("pincode") || json.has("phone")).isFalse();
    }

    @Test
    void acceptsLegacyCustomerInputNames() throws Exception {
        var request = mapper.readValue(CUSTOMER.replace("\"no\"", "\"customerCode\"")
                .replace("postalCode", "pincode").replace("phoneNo", "phone"), CreateBusinessCustomerRequest.class);
        assertThat(request.customerCode()).isEqualTo("C001");
        assertThat(request.pincode()).isEqualTo("400001");
        assertThat(request.phone()).isEqualTo("12345");
    }

    @Test
    void requiresAddress2AndStateCodeForCreateAndUpdate() throws Exception {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            var valid = mapper.readValue(CUSTOMER, CreateBusinessCustomerRequest.class);
            assertThat(validator.validate(valid)).isEmpty();
            var invalid = CUSTOMER.replace("Floor 2", " ").replace("\"stateCode\":\"MH\",", "");
            assertThat(validator.validate(mapper.readValue(invalid, CreateBusinessCustomerRequest.class)))
                    .extracting(v -> v.getPropertyPath().toString()).containsExactlyInAnyOrder("address2", "stateCode");
            var update = invalid.replace("\"no\":\"C001\",", "").replace("{", "{\"status\":\"ACTIVE\",");
            assertThat(validator.validate(mapper.readValue(update, UpdateBusinessCustomerRequest.class)))
                    .extracting(v -> v.getPropertyPath().toString()).containsExactlyInAnyOrder("address2", "stateCode");
        }
    }

    @Test
    void locationCreateAndUpdatePersistAndReturnPostingFields() throws Exception {
        var repo = mock(BusinessCustomerLocationRepository.class);
        var customers = mock(BusinessCustomerRepository.class);
        var customer = new BusinessCustomer();
        customer.setId(UUID.randomUUID());
        customer.setOrganizationId(UUID.randomUUID());
        when(customers.findById(customer.getId())).thenReturn(Optional.of(customer));
        var service = new BusinessCustomerLocationServiceImpl(repo, customers, null);
        try (var security = mockStatic(SecurityContextHelper.class)) {
            security.when(SecurityContextHelper::isSuperAdmin).thenReturn(true);
            var response = service.create(customer.getId(), mapper.readValue(LOCATION, CreateBusinessCustomerLocationRequest.class), null);
            var saved = org.mockito.ArgumentCaptor.forClass(BusinessCustomerLocation.class);
            verify(repo).save(saved.capture());
            assertThat(saved.getValue().getPaymentTerm()).isEqualTo("NET30");
            assertLocation(response, "NET30");
            when(repo.findById(any())).thenReturn(Optional.of(saved.getValue()));
            var update = mapper.readValue(LOCATION.replace("\"locationCode\":\"L001\",", "")
                    .replace("NET30", "NET60").replace("{", "{\"status\":\"ACTIVE\","), UpdateBusinessCustomerLocationRequest.class);
            assertLocation(service.update(UUID.randomUUID(), update, null), "NET60");
            assertThat(saved.getValue().getPaymentTerm()).isEqualTo("NET60");
        }
    }

    private void assertLocation(BusinessCustomerLocationResponse response, String paymentTerm) {
        assertThat(response.customerPostingGroup()).isEqualTo("DOMESTIC");
        assertThat(response.genBusinessPostingGroup()).isEqualTo("RETAIL");
        assertThat(response.paymentTerm()).isEqualTo(paymentTerm);
        assertThat(response.gsnNo()).isEqualTo("GSN001");
        assertThat(response.customerGroupCode()).isEqualTo("GROUP1");
    }
}
