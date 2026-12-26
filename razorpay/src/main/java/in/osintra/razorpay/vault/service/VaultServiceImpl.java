package in.osintra.razorpay.vault.service;

import in.osintra.razorpay.common.entity.Money;
import in.osintra.razorpay.common.enums.CardBrand;
import in.osintra.razorpay.common.exceptions.ResourceNotFoundException;
import in.osintra.razorpay.common.util.RandomizerUtil;
import in.osintra.razorpay.payment.processor.PaymentProcessorRouter;
import in.osintra.razorpay.payment.processor.dto.PaymentProcessorRequest;
import in.osintra.razorpay.payment.processor.dto.PaymentProcessorResponse;
import in.osintra.razorpay.vault.config.VaultEncryptionConfig;
import in.osintra.razorpay.vault.dto.request.TokenizeRequest;
import in.osintra.razorpay.vault.dto.response.TokenizeResponse;
import in.osintra.razorpay.vault.entity.CardToken;
import in.osintra.razorpay.vault.entity.VaultCard;
import in.osintra.razorpay.vault.repository.ICardTokenRepository;
import in.osintra.razorpay.vault.repository.IVaultCardRepository;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.constraints.LuhnCheck;
import org.springframework.security.crypto.encrypt.BytesEncryptor;
import org.springframework.security.crypto.keygen.KeyGenerators;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class VaultServiceImpl implements IVaultService {

    private final IVaultCardRepository vaultCardRepository;
    private final ICardTokenRepository cardTokenRepository;
    private final BytesEncryptor dekEncryptor;
    private final PaymentProcessorRouter paymentProcessorRouter;

    @Override
    @Transactional
    public TokenizeResponse tokenize(TokenizeRequest request, UUID merchantId) {
        log.info("Started tokenize for merchantId: {}", merchantId);
        String lastFour = request.pan().substring(request.pan().length()-4);
        String bin = request.pan().substring(0,6);
        CardBrand cardBrand = detectBrand(request.pan());

        byte[] dek = KeyGenerators.secureRandom(32).generateKey();
        byte[] encryptedPan = VaultEncryptionConfig.panEncryptor(dek)
                .encrypt(request.pan().getBytes(StandardCharsets.UTF_8));
        byte[] encryptedDek = dekEncryptor.encrypt(dek);
        VaultCard vaultCard = VaultCard.builder()
                .brand(cardBrand)
                .expiryMonth(request.expiryMonth().toString())
                .expiryYear(request.expiryYear().toString())
                .bin(bin)
                .lastFour(lastFour)
                .encryptedDek(encryptedDek)
                .encryptedPan(encryptedPan)
                .build();
        vaultCard = vaultCardRepository.save(vaultCard);

        String token = "tok_" + RandomizerUtil.randomBase64(32);
        CardToken cardToken = CardToken.builder()
                .vaultCard(vaultCard)
                .token(token)
                .customer(request.customerId())
                .merchant(merchantId)
                .build();

        cardToken = cardTokenRepository.save(cardToken);
        return new TokenizeResponse(token, lastFour, cardBrand, request.expiryMonth(), request.expiryYear());
    }

    @Override
    public PaymentProcessorResponse charge(UUID paymentId,String token, Money amount, Map<String, Object> methodDetails) {
        CardToken cardToken = cardTokenRepository.findByTokenAndRevokedAtIsNull(token).orElseThrow(
                () -> new ResourceNotFoundException("CardToken", token));
        VaultCard vaultCard = cardToken.getVaultCard();
        byte[] panBytes = null;
        try {
            byte[] dek = dekEncryptor.decrypt(vaultCard.getEncryptedDek());
            panBytes = VaultEncryptionConfig.panEncryptor(dek).decrypt(vaultCard.getEncryptedPan());
            String pan = new String(panBytes, StandardCharsets.UTF_8);

            String expiry = vaultCard.getExpiryMonth() + "/" + vaultCard.getExpiryYear();

            PaymentProcessorRequest paymentProcessorRequest = PaymentProcessorRequest
                    .card(paymentId, pan, expiry, amount, methodDetails);
            log.info("Vault charge registered, token = {}", token.substring(0, 4));
            Arrays.fill(panBytes, (byte) 0);
            return paymentProcessorRouter.charge(paymentProcessorRequest);
        } catch (Exception e) {
            log.warn("Vault Charge Failed, token={}****", token.substring(0,4));
            return new PaymentProcessorResponse.Failure("VAULT_CHARGE_FAILED", e.getMessage());
        } finally {
            if(panBytes != null) Arrays.fill(panBytes, (byte) 0 );
        }
    }

    private CardBrand detectBrand(String pan) {
        if(pan.startsWith("4")) return CardBrand.VISA;
        if(pan.startsWith("5") || pan.startsWith("2")) return CardBrand.MASTERCARD;
        if(pan.startsWith("37") || pan.startsWith("34")) return CardBrand.AMEX;
        return CardBrand.RUPAY;
    }
}
