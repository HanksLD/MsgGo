package top.yzzblog.licenseserver.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import top.yzzblog.licenseserver.dto.LicenseVerifyRequest;
import top.yzzblog.licenseserver.dto.LicenseVerifyResponse;
import top.yzzblog.licenseserver.entity.DeviceBinding;
import top.yzzblog.licenseserver.entity.LicenseCode;
import top.yzzblog.licenseserver.repository.DeviceBindingRepository;
import top.yzzblog.licenseserver.repository.LicenseCodeRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

@Service
public class LicenseService {

    @Autowired
    private LicenseCodeRepository licenseCodeRepository;

    @Autowired
    private DeviceBindingRepository deviceBindingRepository;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Transactional
    public LicenseVerifyResponse verifyLicense(LicenseVerifyRequest request) {
        String licenseCode = request.getLicenseCode();
        String deviceId = request.getDeviceId();

        // 1. 查找授权码
        Optional<LicenseCode> licenseOpt = licenseCodeRepository.findByLicenseCodeAndIsActiveTrue(licenseCode);
        if (!licenseOpt.isPresent()) {
            return LicenseVerifyResponse.failure("授权码不存在或已被禁用");
        }

        LicenseCode license = licenseOpt.get();

        // 2. 检查授权码是否过期
        if (license.getExpireDate().isBefore(LocalDate.now())) {
            return LicenseVerifyResponse.failure("授权码已过期");
        }

        // 3. 检查使用次数
        if (license.getUsedCount() >= license.getMaxUses()) {
            return LicenseVerifyResponse.failure("授权码使用次数已达上限");
        }

        // 4. 检查设备绑定
        Optional<DeviceBinding> bindingOpt = deviceBindingRepository
                .findByLicenseCodeAndDeviceIdAndIsActiveTrue(licenseCode, deviceId);

        if (bindingOpt.isPresent()) {
            // 设备已绑定，更新验证时间
            DeviceBinding binding = bindingOpt.get();
            binding.setLastVerifyTime(LocalDateTime.now());
            deviceBindingRepository.save(binding);

            // 返回成功
            return buildSuccessResponse(license, deviceId);
        } else {
            // 设备未绑定，检查是否有其他设备已绑定此授权码
            long activeBindingCount = deviceBindingRepository.findAll().stream()
                    .filter(b -> b.getLicenseCode().equals(licenseCode) && b.getIsActive())
                    .count();

            if (activeBindingCount > 0) {
                return LicenseVerifyResponse.failure("该授权码已绑定到其他设备，一个授权码只能绑定一台设备");
            }

            // 创建新的设备绑定
            DeviceBinding newBinding = new DeviceBinding();
            newBinding.setLicenseCode(licenseCode);
            newBinding.setDeviceId(deviceId);
            newBinding.setIsActive(true);
            deviceBindingRepository.save(newBinding);

            // 增加使用次数
            license.setUsedCount(license.getUsedCount() + 1);
            licenseCodeRepository.save(license);

            // 返回成功
            return buildSuccessResponse(license, deviceId);
        }
    }

    private LicenseVerifyResponse buildSuccessResponse(LicenseCode license, String deviceId) {
        LicenseVerifyResponse.LicenseData data = new LicenseVerifyResponse.LicenseData();
        data.setLicenseCode(license.getLicenseCode());
        data.setDeviceId(deviceId);
        data.setExpireDate(license.getExpireDate().format(DATE_FORMATTER));
        data.setRemainingUses(license.getMaxUses() - license.getUsedCount());

        return LicenseVerifyResponse.success("授权验证成功", data);
    }
}

