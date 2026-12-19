package in.osintra.razorpay.merchant.service;

import in.osintra.razorpay.common.enums.MerchantStatus;
import in.osintra.razorpay.common.enums.UserRole;
import in.osintra.razorpay.common.exceptions.DuplicateResourceException;
import in.osintra.razorpay.merchant.dto.request.MerchantSignUpRequest;
import in.osintra.razorpay.merchant.dto.response.MerchantResponse;
import in.osintra.razorpay.merchant.entity.AppUser;
import in.osintra.razorpay.merchant.entity.Merchant;
import in.osintra.razorpay.merchant.repository.IAppUserRepository;
import in.osintra.razorpay.merchant.repository.IMerchantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService implements IAuthService {

    private final IAppUserRepository appUserRepository;
    private final IMerchantRepository merchantRepository;

    @Override
    @Transactional
    public MerchantResponse signup(MerchantSignUpRequest request) {
        if(merchantRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Merchant with email already exists: " + request.email(),
                    "DUPLICATE_MERCHANT_EMAIL");
        }
        Merchant merchant = Merchant.builder()
                .businessName(request.businessName())
                .businessType(request.businessType())
                .name(request.name())
                .email(request.email())
                .status(MerchantStatus.PENDING_KYC)
                .build();

        merchant = merchantRepository.save(merchant);

        AppUser appUser = AppUser.builder()
                .email(request.email())
                .merchant(merchant)
                .passwordHash(request.password()) //TODO: encrypt the password
                .role(UserRole.OWNER)
                .build();

        appUser = appUserRepository.save(appUser);
        return new MerchantResponse(merchant.getId(), merchant.getName(), merchant.getEmail(),
                merchant.getBusinessName(), merchant.getBusinessType(), merchant.getStatus());
    }

}
