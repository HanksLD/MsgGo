package top.yzzblog.licenseserver.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LicenseVerifyResponse {
    private boolean success;
    private String message;
    private LicenseData data;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LicenseData {
        private String licenseCode;
        private String deviceId;
        private String expireDate;
        private int remainingUses;
    }

    public static LicenseVerifyResponse success(String message, LicenseData data) {
        return new LicenseVerifyResponse(true, message, data);
    }

    public static LicenseVerifyResponse failure(String message) {
        return new LicenseVerifyResponse(false, message, null);
    }
}

