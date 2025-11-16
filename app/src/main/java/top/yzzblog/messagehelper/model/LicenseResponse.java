package top.yzzblog.messagehelper.model;

public class LicenseResponse {
    private boolean success;
    private String message;
    private LicenseData data;

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LicenseData getData() {
        return data;
    }

    public void setData(LicenseData data) {
        this.data = data;
    }

    public static class LicenseData {
        private String licenseCode;
        private String deviceId;
        private String expireDate;
        private int remainingUses;

        public String getLicenseCode() {
            return licenseCode;
        }

        public void setLicenseCode(String licenseCode) {
            this.licenseCode = licenseCode;
        }

        public String getDeviceId() {
            return deviceId;
        }

        public void setDeviceId(String deviceId) {
            this.deviceId = deviceId;
        }

        public String getExpireDate() {
            return expireDate;
        }

        public void setExpireDate(String expireDate) {
            this.expireDate = expireDate;
        }

        public int getRemainingUses() {
            return remainingUses;
        }

        public void setRemainingUses(int remainingUses) {
            this.remainingUses = remainingUses;
        }
    }
}

