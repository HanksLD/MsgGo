package top.yzzblog.messagehelper.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import top.yzzblog.messagehelper.R;

public class MmsActivity extends AppCompatActivity {

    private Button sendMmsButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mms);

        sendMmsButton = findViewById(R.id.send_button);
        sendMmsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 打开系统相册选择图片
                Intent intent = new Intent(Intent.ACTION_PICK);
                intent.setType("image/*");
                startActivityForResult(intent, 1);
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            sendMms(imageUri);
        }
    }

    private void sendMms(Uri imageUri) {
        Intent mmsIntent = new Intent(Intent.ACTION_SENDTO);
        mmsIntent.setData(Uri.fromParts("mmsto", "13142172324", null)); // 设置接收者电话号码
        mmsIntent.putExtra("subject", "Hello MMS"); // 设置彩信标题
        mmsIntent.putExtra("sms_body", "This is a test MMS"); // 设置彩信内容
        mmsIntent.putExtra(Intent.EXTRA_STREAM, imageUri); // 添加图片附件
        mmsIntent.setType("image/*");
        startActivity(mmsIntent);
    }
}
