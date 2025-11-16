package top.yzzblog.messagehelper.util;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.telephony.TelephonyManager;
import android.util.Log;
import androidx.core.content.ContextCompat;

public class DeviceInfoUtil {
    private static final String TAG = "DeviceInfoUtil";

    /**
     * 获取设备ID和本机电话号码
     * @return String数组，[0]=设备ID, [1]=手机号码
     */
    public static String[] getDeviceIdAndPhoneNumber(Context context) {
        String[] result = new String[2];
        result[0] = "无法获取"; // 设备ID默认值
        result[1] = "无法获取"; // 手机号默认值

        try {
            // 检查权限
            if (!hasPhonePermissions(context)) {
                result[0] = "权限不足";
                result[1] = "权限不足";
                return result;
            }

            TelephonyManager telephonyManager =
                    (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);

            if (telephonyManager == null) {
                return result;
            }

            // 获取设备ID
            result[0] = getDeviceIdSafely(context, telephonyManager);

            // 获取本机电话号码
            result[1] = getPhoneNumberSafely(telephonyManager);

        } catch (Exception e) {
            Log.e(TAG, "获取设备信息异常: " + e.getMessage());
            result[0] = "获取异常";
            result[1] = "获取异常";
        }

        return result;
    }

    private static String getDeviceIdSafely(Context context, TelephonyManager telephonyManager) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                // Android 8.0+ 使用IMEI
                String imei = telephonyManager.getImei();
                return imei != null && !imei.isEmpty() ? imei : "未获取到设备ID";
            } else {
                // 旧版本使用DeviceId
                String deviceId = telephonyManager.getDeviceId();
                return deviceId != null && !deviceId.isEmpty() ? deviceId : "未获取到设备ID";
            }
        } catch (SecurityException e) {
            return "权限异常";
        } catch (Exception e) {
            return "获取失败";
        }
    }

    private static String getPhoneNumberSafely(TelephonyManager telephonyManager) {
        try {
            String phoneNumber = telephonyManager.getLine1Number();

            if (phoneNumber != null && !phoneNumber.trim().isEmpty()) {
                return formatPhoneNumber(phoneNumber);
            } else {
                return "未设置或无法获取";
            }
        } catch (SecurityException e) {
            return "权限异常";
        } catch (Exception e) {
            return "获取失败";
        }
    }

    private static String formatPhoneNumber(String phoneNumber) {
        if (phoneNumber == null) return null;

        // 移除所有非数字字符
        String cleaned = phoneNumber.replaceAll("[^0-9]", "");

        // 处理国际号码前缀
        if (cleaned.startsWith("86") && cleaned.length() == 13) {
            cleaned = cleaned.substring(2);
        } else if (cleaned.startsWith("+86") && cleaned.length() == 14) {
            cleaned = cleaned.substring(3);
        }

        return cleaned;
    }

    private static boolean hasPhonePermissions(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            boolean hasBasicPermission = ContextCompat.checkSelfPermission(context,
                    Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED;

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                return hasBasicPermission &&
                        ContextCompat.checkSelfPermission(context,
                                Manifest.permission.READ_PHONE_NUMBERS) == PackageManager.PERMISSION_GRANTED;
            }

            return hasBasicPermission;
        }
        return true;
    }
}