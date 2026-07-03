package com.abcbank.ekyc.onboarding.service.impl;

import com.abcbank.ekyc.onboarding.dto.RegistrationRequest;
import com.abcbank.ekyc.onboarding.dto.RegistrationResponse;
import com.abcbank.ekyc.onboarding.entity.OnboardingAccount;
import com.abcbank.ekyc.onboarding.entity.OnboardingStatus;
import com.abcbank.ekyc.onboarding.repository.OnboardingAccountRepository;
import com.abcbank.ekyc.onboarding.service.OnboardingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.security.SecureRandom;

/**
 * Lớp triển khai các nghiệp vụ số hóa đăng ký mở tài khoản (Onboarding).
 *
 * @author Senior Backend Developer
 */
@Service
public class OnboardingServiceImpl implements OnboardingService {

    private final OnboardingAccountRepository repository;
    private final SecureRandom secureRandom = new SecureRandom();

    @Autowired
    public OnboardingServiceImpl(OnboardingAccountRepository repository) {
        this.repository = repository;
    }

    /**
     * Thực hiện luồng nghiệp vụ đăng ký mở tài khoản cơ bản.
     */
    @Override
    @Transactional
    public RegistrationResponse registerBasicAccount(RegistrationRequest request) {
        
        // LOGIC 1: Kiểm tra trùng lặp thông tin số điện thoại (Tránh đăng ký trùng lặp phiên)
        if (repository.existsByPhone(request.getPhone())) {
            throw new IllegalArgumentException("Số điện thoại '" + request.getPhone() + "' đã được đăng ký sử dụng trong hệ thống.");
        }

        // LOGIC 2: Kiểm tra trùng lặp thông tin địa chỉ Email
        if (repository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Địa chỉ Email '" + request.getEmail() + "' đã được sử dụng trong hệ thống.");
        }

        // LOGIC 3: Kiểm tra trùng lặp Số Căn cước công dân (Đảm bảo mỗi công dân chỉ sở hữu 1 mã CIF/Tài khoản)
        if (repository.existsByCitizenId(request.getCitizenId())) {
            throw new IllegalArgumentException("Số Căn cước công dân '" + request.getCitizenId() + "' đã tồn tại trên hệ thống ngân hàng.");
        }

        // LOGIC 4: Tạo số tài khoản thanh toán tự động (Mô phỏng cấp số từ Core Banking)
        // Hệ thống ngân hàng số ABC Bank quy định tài khoản số hóa bắt đầu bằng đầu số "99" (Digital Channel)
        String generatedAccountNumber = generateDigitalAccountNumber();

        // LOGIC 5: Khởi tạo thực thể OnboardingAccount với trạng thái PENDING
        // Mặc định tài khoản ở trạng thái PENDING và chỉ được ACTIVE sau khi vượt qua bước eKYC (Face match & Liveness)
        OnboardingAccount account = new OnboardingAccount(
                request.getFullName(),
                request.getPhone(),
                request.getEmail(),
                request.getCitizenId(),
                OnboardingStatus.PENDING
        );
        account.setAccountNumber(generatedAccountNumber);

        // Lưu thông tin vào Cơ sở dữ liệu thông qua JPA Repository
        OnboardingAccount savedAccount = repository.save(account);

        // LOGIC 6: Chuyển đổi dữ liệu Entity sang DTO Response để trả về cho người dùng
        return new RegistrationResponse(
                savedAccount.getAccountId(),
                savedAccount.getAccountNumber(),
                savedAccount.getStatus().name()
        );
    }

    /**
     * Hàm sinh số tài khoản ngân hàng ngẫu nhiên có độ dài 10 ký tự, bắt đầu bằng "99".
     *
     * @return Chuỗi chứa số tài khoản được tạo tự động
     */
    private String generateDigitalAccountNumber() {
        StringBuilder sb = new StringBuilder("99");
        for (int i = 0; i < 8; i++) {
            sb.append(secureRandom.nextInt(10));
        }
        return sb.toString();
    }
}
