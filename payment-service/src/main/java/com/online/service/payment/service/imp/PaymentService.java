package com.online.service.payment.service.imp;

import com.online.service.payment.dto.request.PaymentRequestDTO;
import com.online.service.payment.dto.response.PaymentResponseDTO;

public interface PaymentService {

    public PaymentResponseDTO proceedPayment(PaymentRequestDTO requestDto,String key);
}
