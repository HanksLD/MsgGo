package top.yzzblog.licenseserver.entity;

import lombok.Data;
import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "device_bindings", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"license_code", "device_id"})
})
@Data
public class DeviceBinding {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "license_code", nullable = false, length = 100)
    private String licenseCode;

    @Column(name = "device_id", nullable = false, length = 200)
    private String deviceId;

    @Column(name = "bind_time", nullable = false, updatable = false)
    private LocalDateTime bindTime;

    @Column(name = "last_verify_time")
    private LocalDateTime lastVerifyTime;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @PrePersist
    protected void onCreate() {
        bindTime = LocalDateTime.now();
        lastVerifyTime = LocalDateTime.now();
    }
}

