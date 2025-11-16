package top.yzzblog.licenseserver.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class LicenseVerifyRequest {
    @NotBlank(message = "授权码不能为空")
    private String licenseCode;

    @NotBlank(message = "设备ID不能为空")
    private String deviceId;
}

