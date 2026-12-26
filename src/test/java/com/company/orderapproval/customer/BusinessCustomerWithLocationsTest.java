package com.company.orderapproval.customer;

import com.company.orderapproval.common.exception.ConflictException;
import com.company.orderapproval.common.exception.GlobalExceptionHandler;
import com.company.orderapproval.customer.controller.BusinessCustomerWithLocationsController;
import com.company.orderapproval.customer.dto.*;
import com.company.orderapproval.customer.location.dto.BusinessCustomerLocationResponse;
import com.company.orderapproval.customer.location.service.BusinessCustomerLocationService;
import com.company.orderapproval.customer.service.BusinessCustomerService;
import com.company.orderapproval.customer.service.BusinessCustomerWithLocationsService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.AnnotationTransactionAttributeSource;
import org.springframework.transaction.interceptor.TransactionInterceptor;

import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class BusinessCustomerWithLocationsTest {
    private final ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();
    private final BusinessCustomerService customers = mock(BusinessCustomerService.class);
    private final BusinessCustomerLocationService locations = mock(BusinessCustomerLocationService.class);
    private final BusinessCustomerWithLocationsService service = new BusinessCustomerWithLocationsService(customers, locations);
    private static final String BODY = """
            {
              "branchId":"00000000-0000-0000-0000-000000000001",
              "customer":{"no":"C01","name":"Customer","address2":"Floor 2","stateCode":"MH"},
              "locations":[
                {"locationCode":"L01","locationName":"Warehouse","city":"Mumbai","paymentTerm":"NET30"},
                {"locationCode":"L02","locationName":"Office","city":"Pune","customerGroupCode":"GROUP1"}
              ]
            }
            """;

    private BusinessCustomerResponse stubCustomer() throws Exception {
        var customer = mapper.readValue("{\"id\":\"00000000-0000-0000-0000-000000000002\",\"no\":\"C01\"}", BusinessCustomerResponse.class);
        when(customers.create(any(), any(), any())).thenReturn(customer);
        return customer;
    }

    @Test
    void endpointReturnsCustomerAndAllLocations() throws Exception {
        var customer = stubCustomer();
        var first = mapper.readValue("{\"locationCode\":\"L01\",\"paymentTerm\":\"NET30\"}", BusinessCustomerLocationResponse.class);
        var second = mapper.readValue("{\"locationCode\":\"L02\",\"customerGroupCode\":\"GROUP1\"}", BusinessCustomerLocationResponse.class);
        when(locations.create(eq(customer.id()), any(), any())).thenReturn(first, second);
        var mvc = MockMvcBuilders.standaloneSetup(new BusinessCustomerWithLocationsController(service))
                .setControllerAdvice(new GlobalExceptionHandler()).build();
        mvc.perform(post("/api/v1/business-customers/with-locations").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.customer.no").value("C01"))
                .andExpect(jsonPath("$.data.locations.length()").value(2))
                .andExpect(jsonPath("$.data.locations[0].paymentTerm").value("NET30"))
                .andExpect(jsonPath("$.data.locations[1].customerGroupCode").value("GROUP1"));
        verify(customers).create(eq(UUID.fromString("00000000-0000-0000-0000-000000000001")),
                argThat(c -> c.address2().equals("Floor 2") && c.stateCode().equals("MH")), any());
        verify(locations).create(eq(customer.id()), argThat(l -> "NET30".equals(l.paymentTerm())), any());
        verify(locations).create(eq(customer.id()), argThat(l -> "GROUP1".equals(l.customerGroupCode())), any());
    }

    @Test
    void validatesNestedCustomerAndEveryLocationBeforeSaving() throws Exception {
        var mvc = MockMvcBuilders.standaloneSetup(new BusinessCustomerWithLocationsController(service))
                .setControllerAdvice(new GlobalExceptionHandler()).build();
        mvc.perform(post("/api/v1/business-customers/with-locations").contentType(MediaType.APPLICATION_JSON)
                        .content(BODY.replace("Floor 2", " ").replace("Pune", " ")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors['customer.address2']").exists())
                .andExpect(jsonPath("$.errors['locations[1].city']").exists());
        verifyNoInteractions(customers, locations);
    }

    @Test
    void rejectsMissingCustomerEmptyLocationsAndNullLocation() throws Exception {
        var mvc = MockMvcBuilders.standaloneSetup(new BusinessCustomerWithLocationsController(service))
                .setControllerAdvice(new GlobalExceptionHandler()).build();
        for (String body : new String[]{"{}", "{\"locations\":[]}", "{\"locations\":[null]}"}) {
            mvc.perform(post("/api/v1/business-customers/with-locations").contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest());
        }
        verifyNoInteractions(customers, locations);
    }

    @Test
    void rejectsDuplicateLocationCodesBeforeSaving() throws Exception {
        var request = mapper.readValue(BODY.replace("L02", " l01 "), CreateBusinessCustomerWithLocationsRequest.class);
        assertThatThrownBy(() -> service.create(request, null)).isInstanceOf(ConflictException.class);
        verifyNoInteractions(customers, locations);
    }

    @Test
    void rollsBackOuterTransactionWhenSecondLocationFails() throws Exception {
        stubCustomer();
        when(locations.create(any(), any(), any())).thenReturn(mock(BusinessCustomerLocationResponse.class))
                .thenThrow(new ConflictException("Location conflict"));
        var manager = mock(PlatformTransactionManager.class);
        var transaction = mock(TransactionStatus.class);
        when(manager.getTransaction(any())).thenReturn(transaction);
        var proxy = transactionalProxy(manager);
        var request = mapper.readValue(BODY, CreateBusinessCustomerWithLocationsRequest.class);
        assertThatThrownBy(() -> proxy.create(request, null)).isInstanceOf(ConflictException.class);
        verify(locations, times(2)).create(any(), any(), any());
        verify(manager).rollback(transaction);
        verify(manager, never()).commit(any());
    }

    @Test
    void commitsOuterTransactionAfterAllLocationsSucceed() throws Exception {
        stubCustomer();
        when(locations.create(any(), any(), any())).thenReturn(mock(BusinessCustomerLocationResponse.class));
        var manager = mock(PlatformTransactionManager.class);
        var transaction = mock(TransactionStatus.class);
        when(manager.getTransaction(any())).thenReturn(transaction);
        var request = mapper.readValue(BODY, CreateBusinessCustomerWithLocationsRequest.class);
        assertThat(transactionalProxy(manager).create(request, null).locations()).hasSize(2);
        verify(manager).commit(transaction);
        verify(manager, never()).rollback(any());
    }

    private BusinessCustomerWithLocationsService transactionalProxy(PlatformTransactionManager manager) {
        var factory = new ProxyFactory(service);
        factory.addAdvice(new TransactionInterceptor(manager, new AnnotationTransactionAttributeSource()));
        return (BusinessCustomerWithLocationsService) factory.getProxy();
    }
}
