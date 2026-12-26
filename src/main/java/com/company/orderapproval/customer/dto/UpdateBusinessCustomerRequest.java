package com.company.orderapproval.customer.dto;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.company.orderapproval.customer.entity.BusinessCustomerStatus; import jakarta.validation.constraints.*;
public record UpdateBusinessCustomerRequest(@NotBlank @Size(max=255) String name,@Size(max=120) String city,@Size(max=120) String state,@Size(max=500) String address,@Size(max=20) @JsonProperty("postalCode") @JsonAlias("pincode") String pincode,@Email @Size(max=320) String email,@Size(max=40) @JsonProperty("phoneNo") @JsonAlias("phone") String phone,@NotNull BusinessCustomerStatus status,
        @NotBlank @Size(max=500) String address2,
        @NotBlank @Size(max=20) String stateCode,
        @Size(max=120) String opsRep,
        @Size(max=64) String salesCode,
        @Size(max=40) String contactPersonPhoneNo) {}
