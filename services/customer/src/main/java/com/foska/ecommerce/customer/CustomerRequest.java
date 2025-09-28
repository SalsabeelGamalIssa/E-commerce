package com.foska.ecommerce.customer;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

public record CustomerRequest(

    String id,
    @NotNull(message = "Customer firstname is required")
    String firstname,
    @NotNull(message = "Customer email is required")
    @Email(message = "Customer email is incorrect")
    String email,
    Address address,
    @NotNull(message = "Customer lastname is required")
    String lastname)
{}