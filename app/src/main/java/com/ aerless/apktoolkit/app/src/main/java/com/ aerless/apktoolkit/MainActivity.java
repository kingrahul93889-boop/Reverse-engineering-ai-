package com.aerless.apktoolkit;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class MainActivity extends AppCompatActivity {

    private TextView tvOut;
    private EditText etUrl;
    private File currentApk;

    private final ActivityResultLauncher<Intent> picker = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            r -> {
                if (r.getResultCode() == RESULT_OK && r.getData() != null && r.getData().getData() != null) {
                    Uri uri = r.getData().getData();
                    try {
                        copyApk(uri);
                        log("Picked: " + currentApk.getName() + " (" + currentApk.length() + " bytes)");
                    } catch (Exception e) {
                        log("Pick error: " + e.getMessage());
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvOut = findViewById(R.id.tvOut);
        etUrl = findViewById(R.id.etUrl);

        Button btnPick = findViewById(R.id.btnPickApk);
        Button btnBypass = findViewById(R.id.btnBypass);
        Button btnUpload = findViewById(R.id.btnUpload);

        btnPick.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_GET_CONTENT);
            i.setType("application/vnd.android.package-archive");
            picker.launch(i);
        });

        btnBypass.setOnClickListener(v -> {
            if (currentApk == null) {
                log("আগে APK pick করুন।");
                return;
            }
            log("Bypass action placeholder for: " + currentApk.getName());
        });

        btnUpload.setOnClickListener(v -> {
            String url = etUrl.getText().toString().trim();
            if (currentApk == null) {
                log("আগে APK pick করুন।");
                return;
            }
            log("Upload target: " + (url.isEmpty() ? "(no URL)" : url));
        });
    }

    private void copyApk(Uri uri) throws Exception {
        File outFile = new File(getCacheDir(), "selected.apk");
        try (InputStream in = getContentResolver().openInputStream(uri);
             FileOutputStream out = new FileOutputStream(outFile)) {
            if (in == null) throw new IllegalStateException("Cannot open stream");
            byte[] buf = new byte[8192];
            int len;
            while ((len = in.read(buf)) != -1) {
                out.write(buf, 0, len);
            }
        }
        currentApk = outFile;
    }

    private void log(String msg) {
        tvOut.append("\n" + msg);
    }
}
