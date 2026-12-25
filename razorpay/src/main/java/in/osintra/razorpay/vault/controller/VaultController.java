package in.osintra.razorpay.vault.controller;

import in.osintra.razorpay.vault.dto.request.TokenizeRequest;
import in.osintra.razorpay.vault.dto.response.TokenizeResponse;
import in.osintra.razorpay.vault.service.IVaultService;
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
@RequiredArgsConstructor
@RequestMapping("/v1/result")
public class VaultController {
    private final IVaultService vaultService;
    private final UUID merchantId = UUID.fromString("merchantId");
    @PostMapping("/tokenize")
    public ResponseEntity<TokenizeResponse> tokenize(@RequestBody @Valid TokenizeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(vaultService.tokenize(request, merchantId));
    }
}
