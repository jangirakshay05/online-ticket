package com.online.service.payment.repo;

import com.online.service.payment.dto.request.PaymentRequestDTO;
import com.online.service.payment.entity.PaymentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<PaymentEntity, Long> {


 /*   @Override
    Optional<PaymentEntity> findById(Long aLong);

    Optional<PaymentEntity> findByIdempotencyKey(String idempotencyKey);

    public PaymentEntity savePaymentDetails(PaymentEntity entity);*/


}
