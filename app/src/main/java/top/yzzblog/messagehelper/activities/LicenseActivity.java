package top.yzzblog.messagehelper.activities;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import top.yzzblog.messagehelper.R;
import top.yzzblog.messagehelper.util.LicenseManager;
import top.yzzblog.messagehelper.util.ToastUtil;

public class LicenseActivity extends AppCompatActivity {
    private LicenseManager licenseManager;
    private EditText licenseCodeInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_license);
        
        licenseManager = new LicenseManager(this);
        
        // 显示对话框
        showLicenseDialog();
    }

    private void showLicenseDialog() {
        // 每次创建新的输入框
        licenseCodeInput = new EditText(this);
        licenseCodeInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        licenseCodeInput.setHint("请输入授权码");
        // 设置内边距
        int padding = (int) (16 * getResources().getDisplayMetrics().density);
        licenseCodeInput.setPadding(padding, padding, padding, padding);
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("授权验证");
        builder.setMessage("请输入您的授权码以继续使用本应用");
        builder.setView(licenseCodeInput);
        
        builder.setPositiveButton("验证", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String licenseCode = licenseCodeInput.getText().toString().trim();
                if (licenseCode.isEmpty()) {
                    ToastUtil.show(LicenseActivity.this, "请输入授权码");
                    showLicenseDialog(); // 重新显示对话框
                    return;
                }
                
                verifyLicense(licenseCode);
            }
        });
        
        builder.setNegativeButton("退出", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                finish();
            }
        });
        
        builder.setCancelable(false);
        builder.show();
    }

    private void verifyLicense(String licenseCode) {
        // 显示加载提示
        ToastUtil.show(this, "正在验证授权码...");
        
        licenseManager.verifyLicense(licenseCode, new LicenseManager.LicenseCallback() {
            @Override
            public void onResult(boolean success, String message) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (success) {
                            ToastUtil.show(LicenseActivity.this, "授权验证成功！");
                            // 授权成功，启动主界面
                            setResult(RESULT_OK);
                            finish();
                        } else {
                            ToastUtil.show(LicenseActivity.this, "授权验证失败: " + message);
                            // 验证失败，重新显示输入对话框
                            showLicenseDialog();
                        }
                    }
                });
            }
        });
    }
}

