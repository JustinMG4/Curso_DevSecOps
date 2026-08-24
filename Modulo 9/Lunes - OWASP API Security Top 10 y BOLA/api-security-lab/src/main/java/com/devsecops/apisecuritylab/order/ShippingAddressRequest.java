package com.devsecops.apisecuritylab.order;

import jakarta.validation.constraints.NotBlank;

public record ShippingAddressRequest(@NotBlank String address) {
}
