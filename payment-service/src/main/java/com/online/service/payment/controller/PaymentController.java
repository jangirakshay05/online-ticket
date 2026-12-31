package com.online.service.payment.controller;

import com.online.service.payment.constant.ApiPaths;
import com.online.service.payment.dto.request.PaymentRequestDTO;
import com.online.service.payment.dto.response.PaymentResponseDTO;
import com.online.service.payment.service.imp.PaymentServiceImp;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value=ApiPaths.V1 +"/payments", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class PaymentController {

   @Autowired
    private PaymentServiceImp paymentServiceImp;


    @RequestMapping(path = "/proceedPayment",method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE,consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PaymentResponseDTO>initiatePayment(@RequestHeader(name ="idempotency-Key" ) String idempotencyKey, @Valid @RequestBody(required = true )PaymentRequestDTO paymentRequest){

      /*  if (paymentRequest == null) {
            return new ResponseEntity<PaymentResponseDTO>("Request is empty",HttpStatus.BAD_REQUEST);

        }*/

        PaymentResponseDTO paymentResponseDTO = paymentServiceImp.proceedPayment(paymentRequest,idempotencyKey);

        return new ResponseEntity<>(paymentResponseDTO, HttpStatus.OK);
    }

}
