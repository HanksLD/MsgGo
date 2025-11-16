package top.yzzblog.messagehelper.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.provider.Settings;
import android.util.Log;

import com.google.gson.Gson;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import top.yzzblog.messagehelper.model.LicenseResponse;

public class LicenseManager {
    private static final String TAG = "LicenseManager";
    private static final String PREF_NAME = "license_prefs";
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    
    private Context context;
    private OkHttpClient httpClient;
    private Gson gson;
    private SharedPreferences prefs;

    public LicenseManager(Context context) {
        this.context = context;
        this.httpClient = new OkHttpClient();
        this.gson = new Gson();
        this.prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    /**
     * 获取设备唯一ID
     */
    public String getDeviceId() {
        // 优先使用Android ID，如果获取不到则使用IMEI
        String androidId = Settings.Secure.getString(context.getContentResolver(), Settings.Secure.ANDROID_ID);
        if (androidId != null && !androidId.isEmpty() && !"9774d56d682e549c".equals(androidId)) {
            return androidId;
        }
        
        // 如果Android ID不可用，尝试获取IMEI
        String[] deviceInfo = DeviceInfoUtil.getDeviceIdAndPhoneNumber(context);
        String imei = deviceInfo[0];
        if (imei != null && !imei.isEmpty() && !imei.equals("无法获取") && !imei.equals("权限不足")) {
            return imei;
        }
        
        // 最后使用Android ID（即使可能是默认值）
        return androidId != null ? androidId : "unknown_device";
    }

    /**
     * 检查是否已授权
     */
    public boolean isLicensed() {
        boolean isLicensed = prefs.getBoolean(Config.PREF_IS_LICENSED, false);
        if (!isLicensed) {
            return false;
        }
        
        // 检查授权码是否过期
        String expireDateStr = prefs.getString(Config.PREF_LICENSE_EXPIRE_DATE, null);
        if (expireDateStr != null) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                Date expireDate = sdf.parse(expireDateStr);
                if (expireDate != null && expireDate.before(new Date())) {
                    // 授权已过期
                    clearLicense();
                    return false;
                }
            } catch (ParseException e) {
                Log.e(TAG, "解析过期日期失败", e);
            }
        }
        
        // 检查设备ID是否匹配
        String savedDeviceId = prefs.getString(Config.PREF_DEVICE_ID, null);
        String currentDeviceId = getDeviceId();
        if (savedDeviceId == null || !savedDeviceId.equals(currentDeviceId)) {
            // 设备ID不匹配，清除授权
            clearLicense();
            return false;
        }
        
        return true;
    }

    /**
     * 获取保存的授权码
     */
    public String getSavedLicenseCode() {
        return prefs.getString(Config.PREF_LICENSE_CODE, null);
    }

    /**
     * 验证授权码
     */
    public void verifyLicense(String licenseCode, LicenseCallback callback) {
        String deviceId = getDeviceId();
        
        String json = "{\"licenseCode\":\"" + licenseCode + "\",\"deviceId\":\"" + deviceId + "\"}";
        RequestBody body = RequestBody.create(json, JSON);
        
        Request request = new Request.Builder()
                .url(Config.LICENSE_SERVER_URL + "/license/verify")
                .post(body)
                .build();

        httpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "验证授权码失败", e);
                if (callback != null) {
                    callback.onResult(false, "网络连接失败，请检查网络设置");
                }
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful()) {
                    if (callback != null) {
                        callback.onResult(false, "服务器错误: " + response.code());
                    }
                    return;
                }

                String responseBody = response.body().string();
                Log.d(TAG, "服务器响应: " + responseBody);
                
                try {
                    LicenseResponse licenseResponse = gson.fromJson(responseBody, LicenseResponse.class);
                    if (licenseResponse != null && licenseResponse.isSuccess()) {
                        // 保存授权信息
                        saveLicense(licenseCode, deviceId, licenseResponse.getData());
                        if (callback != null) {
                            callback.onResult(true, licenseResponse.getMessage());
                        }
                    } else {
                        if (callback != null) {
                            callback.onResult(false, licenseResponse != null ? licenseResponse.getMessage() : "授权验证失败");
                        }
                    }
                } catch (Exception e) {
                    Log.e(TAG, "解析响应失败", e);
                    if (callback != null) {
                        callback.onResult(false, "解析服务器响应失败");
                    }
                }
            }
        });
    }

    /**
     * 保存授权信息
     */
    private void saveLicense(String licenseCode, String deviceId, LicenseResponse.LicenseData data) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(Config.PREF_LICENSE_CODE, licenseCode);
        editor.putString(Config.PREF_DEVICE_ID, deviceId);
        editor.putBoolean(Config.PREF_IS_LICENSED, true);
        if (data != null && data.getExpireDate() != null) {
            editor.putString(Config.PREF_LICENSE_EXPIRE_DATE, data.getExpireDate());
        }
        editor.apply();
    }

    /**
     * 清除授权信息
     */
    public void clearLicense() {
        SharedPreferences.Editor editor = prefs.edit();
        editor.remove(Config.PREF_LICENSE_CODE);
        editor.remove(Config.PREF_DEVICE_ID);
        editor.putBoolean(Config.PREF_IS_LICENSED, false);
        editor.remove(Config.PREF_LICENSE_EXPIRE_DATE);
        editor.apply();
    }

    /**
     * 授权验证回调接口
     */
    public interface LicenseCallback {
        void onResult(boolean success, String message);
    }
}

