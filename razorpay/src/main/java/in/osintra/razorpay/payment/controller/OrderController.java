package in.osintra.razorpay.payment.controller;

import in.osintra.razorpay.payment.dto.request.CreateOrderRequest;
import in.osintra.razorpay.payment.dto.response.OrderResponse;
import in.osintra.razorpay.payment.service.IOrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/v1/orders")
@RequiredArgsConstructor
public class OrderController {
    private final IOrderService orderService;
    UUID merchantId = UUID.fromString("122341d-sdacvw12vw1-sc"); // TODO: replace with merchant context
    @PostMapping
    public ResponseEntity<OrderResponse> create(@RequestBody @Valid CreateOrderRequest createOrderRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.create(merchantId,createOrderRequest));
    }
}
