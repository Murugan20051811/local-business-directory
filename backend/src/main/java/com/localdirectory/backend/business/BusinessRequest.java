package com.localdirectory.backend.business;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.DayOfWeek;
import java.util.List;

public record BusinessRequest(

        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name must be at most 100 characters")
        String name,

        @Size(max = 1000, message = "Description must be at most 1000 characters")
        String description,

        @NotBlank(message = "Category is required")
        String categorySlug,

        @Size(max = 10, message = "At most 10 tags")
        List<@Size(max = 30, message = "Each tag must be at most 30 characters") String> tags,

        @NotNull(message = "Address is required")
        @Valid
        AddressRequest address,

        @NotNull(message = "Latitude is required")
        @DecimalMin(value = "-90.0", message = "Latitude must be between -90 and 90")
        @DecimalMax(value = "90.0", message = "Latitude must be between -90 and 90")
        Double latitude,

        @NotNull(message = "Longitude is required")
        @DecimalMin(value = "-180.0", message = "Longitude must be between -180 and 180")
        @DecimalMax(value = "180.0", message = "Longitude must be between -180 and 180")
        Double longitude,

        @Pattern(regexp = "^[0-9+()\\-\\s]{6,20}$", message = "Phone number is not valid")
        String phone,

        @Email(message = "Email is not valid")
        @Size(max = 120, message = "Email must be at most 120 characters")
        String email,

        @Size(max = 200, message = "Website must be at most 200 characters")
        @Pattern(regexp = "^https?://\\S+$", message = "Website must start with http:// or https://")
        String website,

        @Min(value = 1, message = "Price range must be 1 to 3")
        @Max(value = 3, message = "Price range must be 1 to 3")
        int priceRange,

        @Size(max = 7, message = "At most 7 days of hours")
        List<@Valid HoursRequest> hours) {

    public record AddressRequest(
            @NotBlank(message = "Street is required")
            @Size(max = 150, message = "Street must be at most 150 characters")
            String street,

            @NotBlank(message = "City is required")
            @Size(max = 80, message = "City must be at most 80 characters")
            String city,

            @Size(max = 80, message = "State must be at most 80 characters")
            String state,

            @NotBlank(message = "Postal code is required")
            @Size(max = 12, message = "Postal code must be at most 12 characters")
            String postalCode) {
    }

    public record HoursRequest(
            @NotNull(message = "Day is required")
            DayOfWeek day,

            @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$", message = "Opening time must be HH:mm")
            String open,

            @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$", message = "Closing time must be HH:mm")
            String close,

            boolean closed) {
    }
}