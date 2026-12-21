package in.osintra.razorpay.payment.controller;

import in.osintra.razorpay.payment.dto.request.PaymentInitRequest;
import in.osintra.razorpay.payment.dto.response.PaymentResponse;
import in.osintra.razorpay.payment.service.IPaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/v1/payments")
@RequiredArgsConstructor
public class PaymentController {
    private final IPaymentService paymentService;
    private UUID merchantId = UUID.fromString("default-uuid");
    @PostMapping
    public ResponseEntity<PaymentResponse> intiate(@RequestBody @Valid PaymentInitRequest request) {
        return ResponseEntity.ok(paymentService.intiate(merchantId, request));
    }
}
