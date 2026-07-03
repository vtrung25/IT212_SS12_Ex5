package com.abcbank.ekyc.onboarding.service;

import com.abcbank.ekyc.onboarding.dto.RegistrationRequest;
import com.abcbank.ekyc.onboarding.dto.RegistrationResponse;

/**
 * Interface định nghĩa các nghiệp vụ số hóa đăng ký mở tài khoản (Onboarding).
 *
 * @author Senior Backend Developer
 */
public interface OnboardingService {

    /**
     * Xử lý đăng ký tài khoản cơ bản ban đầu trong luồng eKYC.
     * Thực hiện kiểm tra trùng lặp thông tin và khởi tạo tài khoản tạm thời.
     *
     * @param request Chứa thông tin đăng ký cơ bản của khách hàng
     * @return Trả về thông tin tài khoản được khởi tạo thành công kèm mã định danh
     * @throws IllegalArgumentException Nếu xảy ra trùng lặp dữ liệu quan trọng (SĐT, Email, CCCD)
     */
    RegistrationResponse registerBasicAccount(RegistrationRequest request);
}
