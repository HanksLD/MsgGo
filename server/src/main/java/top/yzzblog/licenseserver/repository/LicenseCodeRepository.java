package top.yzzblog.licenseserver.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import top.yzzblog.licenseserver.entity.LicenseCode;

import java.util.Optional;

@Repository
public interface LicenseCodeRepository extends JpaRepository<LicenseCode, Long> {
    Optional<LicenseCode> findByLicenseCode(String licenseCode);
    Optional<LicenseCode> findByLicenseCodeAndIsActiveTrue(String licenseCode);
}

