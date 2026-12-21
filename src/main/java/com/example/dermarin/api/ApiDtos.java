package com.example.dermarin.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public final class ApiDtos {
    private ApiDtos() {}
    public record ServiceView(UUID id,String name,String category,String description,int durationMinutes,Long priceToman) {}
    public record SpecialistView(UUID id,String displayName,String title,String bio,String photoUrl,List<UUID> serviceIds) {}
    public record SlotView(OffsetDateTime startsAt,OffsetDateTime endsAt) {}
    public record CustomerInput(@NotBlank @Size(max=100) String firstName,@NotBlank @Size(max=100) String lastName,
        @NotBlank @Pattern(regexp="^[0-9۰-۹٠-٩+() -]{8,24}$") String mobile,@Email @Size(max=254) String email) {}
    public record BookingInput(@NotNull UUID serviceId,@NotNull UUID specialistId,@NotNull OffsetDateTime startsAt,
        @NotNull @Valid CustomerInput customer,@Size(max=1000) String customerNote) {}
    public record BookingView(UUID id,String trackingCode,String status,OffsetDateTime startsAt,OffsetDateTime endsAt,
        int durationMinutes,Long priceToman) {}
    public record TrackingView(String status,OffsetDateTime startsAt,OffsetDateTime endsAt,String serviceName,String specialistName) {}
    public record ContactInput(@NotBlank @Size(max=160) String name,@NotBlank @Size(max=24) String mobile,@NotBlank @Size(max=2000) String message) {}
    public record LoginInput(@NotBlank String username,@NotBlank String password) {}
    public record UserView(String username,String role) {}
    public record ServiceWrite(@NotBlank @Size(max=160) String name,@NotBlank String category,@Size(max=4000) String description,
        @Min(5) @Max(480) int durationMinutes,@PositiveOrZero Long priceToman,boolean active,boolean onlineBooking) {}
    public record StatusWrite(@NotBlank String status,@Size(max=500) String reason) {}
    public record PaymentWrite(@Positive long amountToman,@NotBlank String method,@Size(max=300) String note) {}
    public record PageView<T>(List<T> items,int page,int size,long total) {}
}

