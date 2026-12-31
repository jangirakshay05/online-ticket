package com.online.service.payment.dto.response;


import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Builder
@Getter
public class PaymentResponseDTO {

    private Long userId;

    private Long bookingId;

    private BigDecimal amount;
}
