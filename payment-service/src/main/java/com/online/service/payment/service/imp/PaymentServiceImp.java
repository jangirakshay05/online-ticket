package com.online.service.payment.service.imp;

import com.online.service.payment.constant.PaymentMethod;
import com.online.service.payment.constant.PaymentStatus;
import com.online.service.payment.dto.request.PaymentRequestDTO;
import com.online.service.payment.dto.response.PaymentResponseDTO;
import com.online.service.payment.entity.PaymentEntity;
import com.online.service.payment.repo.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.Random;


@Service
@RequiredArgsConstructor
public class PaymentServiceImp implements PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Override
    @Transactional
    public PaymentResponseDTO proceedPayment(PaymentRequestDTO requestDto,String key) {

      /*  if (key == null || key.isBlank() || key.isEmpty()) {

            throw new Exception("key empty");
        }*/


        PaymentEntity paymentEntity = PaymentEntity.builder()
                .paymentId("pay"+ Math.random())
                .idempotencyKey(key)
                .requestHash("ak@05")
                .userId(requestDto.getUserId())
                .bookingId(requestDto.getBookingId())
                .amount(requestDto.getAmount())
                .currency(requestDto.getCurrency())
                .paymentMethod(requestDto.getPaymentMethod())
                .paymentStatus(PaymentStatus.SUCCESS)
                .transactionId("txn123")
                .gatewayName("paytm")
                .gatewayOrderId("paytm-123")
                .failureReason("no reason")
                .build();



        PaymentEntity payEntity = paymentRepository.save(paymentEntity);

        PaymentResponseDTO response = PaymentResponseDTO.builder()
                .userId(payEntity.getUserId())
                .bookingId(payEntity.getBookingId())
                .amount(payEntity.getAmount())
                .build();

        return response;
    }
}
