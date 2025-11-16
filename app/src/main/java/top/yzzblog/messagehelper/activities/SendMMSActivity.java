package top.yzzblog.messagehelper.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import top.yzzblog.messagehelper.R;

public class SendMMSActivity extends AppCompatActivity {

    private static final int REQUEST_PERMISSION = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_send_mms);

        Button sendButton = findViewById(R.id.send_button);
        sendButton.setOnClickListener(v -> sendMMS());
    }

    private void sendMMS() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, REQUEST_PERMISSION);
        } else {
            performSendMMS();
        }
    }

    private void performSendMMS() {
        Intent sendIntent = new Intent(Intent.ACTION_SEND);
        sendIntent.setType("image/jpeg");
        String imageUrl = "content://media/external/images/media/132";
        sendIntent.putExtra(Intent.EXTRA_STREAM, Uri.parse(imageUrl));
        startActivity(Intent.createChooser(sendIntent, "发送彩信"));
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_PERMISSION && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            performSendMMS();
        } else {
            Toast.makeText(this, "需要存储权限才能发送彩信", Toast.LENGTH_SHORT).show();
        }
    }
}