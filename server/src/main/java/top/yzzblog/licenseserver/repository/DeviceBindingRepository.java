package top.yzzblog.licenseserver.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import top.yzzblog.licenseserver.entity.DeviceBinding;

import java.util.Optional;

@Repository
public interface DeviceBindingRepository extends JpaRepository<DeviceBinding, Long> {
    Optional<DeviceBinding> findByLicenseCodeAndDeviceId(String licenseCode, String deviceId);
    Optional<DeviceBinding> findByLicenseCodeAndDeviceIdAndIsActiveTrue(String licenseCode, String deviceId);
    boolean existsByLicenseCodeAndDeviceIdAndIsActiveTrue(String licenseCode, String deviceId);
}

