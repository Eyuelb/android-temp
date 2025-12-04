package com.example.myapplication;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

public class MainActivity extends AppCompatActivity {
    private static final int REQUEST_CALL_PHONE = 1;
    private static final int REQUEST_READ_SMS = 2;
    private static final int REQUEST_RECEIVE_SMS = 3;
    private static final int REQUEST_READ_PHONE_STATE = 4;
    private static final int REQUEST_SEND_SMS = 5;
    private static final int REQUEST_INTERNET = 6;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        ActivityCompat.requestPermissions(
                this,
                new String[]{
                        Manifest.permission.CALL_PHONE,
                        Manifest.permission.READ_PHONE_STATE,
                        Manifest.permission.READ_SMS,
                        Manifest.permission.RECEIVE_SMS,
                        Manifest.permission.SEND_SMS,
                        Manifest.permission.INTERNET


                },
                123456
        );

        Button btnSend = findViewById(R.id.btn_send);

        btnSend.setOnClickListener(v -> {
            try {
                String phoneNumber = "251977427800";
                String message = "Hello, this is a test SMS";

                SmsManager sms = SmsManager.getDefault();
                sms.sendTextMessage(phoneNumber, null, message, null, null);

                Toast.makeText(this, "SMS Sent!", Toast.LENGTH_SHORT).show();

            } catch (SecurityException e) {
                Toast.makeText(this, "Permission denied for sending SMS", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Log.e("UI", "Failed to send SMS", e);
                Toast.makeText(this, "Error sending SMS", Toast.LENGTH_SHORT).show();
            }
        });

    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (grantResults.length > 0) {
            switch (requestCode) {
                case REQUEST_CALL_PHONE:
                    if (grantResults[0] != PackageManager.PERMISSION_GRANTED) {
                        Toast.makeText(this, "CALL_PHONE Permission denied", Toast.LENGTH_SHORT).show();
                    }
                    break;
                case REQUEST_READ_SMS:
                    if (grantResults[0] != PackageManager.PERMISSION_GRANTED) {
                        Toast.makeText(this, "READ_SMS Permission denied", Toast.LENGTH_SHORT).show();
                    }
                    break;
                case REQUEST_RECEIVE_SMS:
                    if (grantResults[0] != PackageManager.PERMISSION_GRANTED) {
                        Toast.makeText(this, "RECEIVE_SMS Permission denied", Toast.LENGTH_SHORT).show();
                    }
                    break;
                case REQUEST_READ_PHONE_STATE:
                    if (grantResults[0] != PackageManager.PERMISSION_GRANTED) {
                        Toast.makeText(this, "READ_PHONE_STATE Permission denied", Toast.LENGTH_SHORT).show();
                    }
                    break;
                case REQUEST_SEND_SMS:
                    if (grantResults[0] != PackageManager.PERMISSION_GRANTED) {
                        Toast.makeText(this, "SEND_SMS Permission denied", Toast.LENGTH_SHORT).show();
                    }
                    break;
                case REQUEST_INTERNET:
                    if (grantResults[0] != PackageManager.PERMISSION_GRANTED) {
                        Toast.makeText(this, "REQUEST_INTERNET Permission denied", Toast.LENGTH_SHORT).show();
                    }
                    break;
            }
        }
    }
}