package com.company.orderapproval.customer.dto;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.company.orderapproval.customer.entity.BusinessCustomerStatus; import java.time.Instant; import java.util.UUID;
public record BusinessCustomerResponse(UUID id,UUID organizationId,UUID branchId,@JsonProperty("no") String customerCode,String name,String city,String state,String address,@JsonProperty("postalCode") String pincode,String email,@JsonProperty("phoneNo") String phone,BusinessCustomerStatus status,Instant createdAt,Instant updatedAt,
        String address2,
        String stateCode,
        String opsRep,
        String salesCode,
        String contactPersonPhoneNo) {}
