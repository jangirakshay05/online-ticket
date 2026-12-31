package com.online.service.payment.dto.request;

import com.online.service.payment.constant.PaymentMethod;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

//@Builder
@Data
@NoArgsConstructor
public class PaymentRequestDTO {

    @NotNull
    private Long bookingId;

    @NotNull
    private Long userId;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal amount;

    @NotBlank
    @Pattern(regexp = "^[A-Z]{3}$")
    private String currency;


    private PaymentMethod paymentMethod;
}