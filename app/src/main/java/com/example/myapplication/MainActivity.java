package com.example.myapplication;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import android.content.BroadcastReceiver;

public class MainActivity extends AppCompatActivity {
    public String BaseUrl = "ms.cartela-bingo.com"; // Our single state variable
    private static final int REQUEST_SEND_SMS = 100;

    private static final String SMS_SENT = "SMS_SENT";
    private static final String SMS_DELIVERED = "SMS_DELIVERED";
    private TextView showToastText;
    private boolean isSentReceiverRegistered = false;
    private boolean isDeliveredReceiverRegistered = false;
    // ===================== SMS SENT RECEIVER =====================
    private final BroadcastReceiver smsSentReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            handleSmsResult(context, getResultCode());
        }
    };

    // ===================== SMS DELIVERED RECEIVER =====================
    private final BroadcastReceiver smsDeliveredReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String phone = intent.getStringExtra("phone");

            if (getResultCode() == RESULT_OK) {
                Log.d("ALLORA_SMS", "SENT SUCCESS: " + phone);
                updateStatus(phone, "sent");
            } else {
                Log.e("ALLORA_SMS", "SENT FAILED: " + phone);
                updateStatus(phone, "failed");
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnSend = findViewById(R.id.btn_send);
        Button btnTestSend = findViewById(R.id.btn_test_send);

        // Request SMS permission
        ActivityCompat.requestPermissions(
                this,
                new String[]{Manifest.permission.SEND_SMS},
                REQUEST_SEND_SMS
        );

        btnSend.setOnClickListener(v -> {
           getContacts();
        });
        btnTestSend.setOnClickListener(v -> {
            sendSingleSms("251984443463", "Hello E");
        });
    }

    // ===================== REGISTER RECEIVERS =====================

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    @Override
    protected void onResume() {
        super.onResume();

        if (!isSentReceiverRegistered) {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                registerReceiver(smsSentReceiver, new IntentFilter(SMS_SENT), Context.RECEIVER_NOT_EXPORTED);
            } else {
                registerReceiver(smsSentReceiver, new IntentFilter(SMS_SENT));
            }
            isSentReceiverRegistered = true;
        }

        if (!isDeliveredReceiverRegistered) {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                registerReceiver(smsDeliveredReceiver, new IntentFilter(SMS_DELIVERED), Context.RECEIVER_NOT_EXPORTED);
            } else {
                registerReceiver(smsDeliveredReceiver, new IntentFilter(SMS_DELIVERED));
            }
            isDeliveredReceiverRegistered = true;
        }
    }

    // ===================== UNREGISTER RECEIVERS =====================
    @Override
    protected void onPause() {
        super.onPause();

        if (isSentReceiverRegistered) {
            unregisterReceiver(smsSentReceiver);
            isSentReceiverRegistered = false;
        }

        if (isDeliveredReceiverRegistered) {
            unregisterReceiver(smsDeliveredReceiver);
            isDeliveredReceiverRegistered = false;
        }
    }

    // ===================== PERMISSION RESULT =====================
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_SEND_SMS) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "SMS Permission Granted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "SMS Permission Denied", Toast.LENGTH_SHORT).show();
            }
        }
    }
    private void sendSingleSms(String phone, String message) {

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED) {

            Toast.makeText(this, "SMS permission not granted", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            SmsManager sms = SmsManager.getDefault();
            ArrayList<String> parts = sms.divideMessage(message);

            Intent sentIntent = new Intent(SMS_SENT);
            sentIntent.putExtra("phone", phone);

            Intent deliveredIntent = new Intent(SMS_DELIVERED);
            deliveredIntent.putExtra("phone", phone);

            PendingIntent sentPI = PendingIntent.getBroadcast(
                    this,
                    phone.hashCode(),
                    sentIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            PendingIntent deliveredPI = PendingIntent.getBroadcast(
                    this,
                    phone.hashCode(),
                    deliveredIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            ArrayList<PendingIntent> sentList = new ArrayList<>();
            ArrayList<PendingIntent> deliveredList = new ArrayList<>();

            for (int i = 0; i < parts.size(); i++) {
                sentList.add(sentPI);
                deliveredList.add(deliveredPI);
            }

            sms.sendMultipartTextMessage(
                    phone,
                    null,
                    parts,
                    sentList,
                    deliveredList
            );

            Toast.makeText(this, "SMS Sending...", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Log.e("SMS", "Send error", e);
            Toast.makeText(this, "Error sending SMS", Toast.LENGTH_SHORT).show();
        }
    }

    // ===================== HANDLE RESULT =====================
    private void handleSmsResult(Context context, int resultCode) {
        String message;

        switch (resultCode) {
            case Activity.RESULT_OK:
                message = "SMS sent successfully";
                break;

            case SmsManager.RESULT_ERROR_GENERIC_FAILURE:
                message = "Failed: Generic failure";
                break;

            case SmsManager.RESULT_ERROR_NO_SERVICE:
                message = "Failed: No service";
                break;

            case SmsManager.RESULT_ERROR_NULL_PDU:
                message = "Failed: Null PDU";
                break;

            case SmsManager.RESULT_ERROR_RADIO_OFF:
                message = "Failed: Radio off";
                break;

            default:
                message = "Failed: Unknown error";
                break;
        }

        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
    }
    private void showToast(String message) { try { runOnUiThread(() -> { try { if (showToastText != null) showToastText.setText(message); Toast.makeText(this, message, Toast.LENGTH_SHORT).show(); } catch (Exception e) { Log.e("UI", "showToast inner failed", e); } }); } catch (Exception e) { Log.e("UI", "showToast failed", e); } }
    private void getContacts() {
        new Thread(() -> {
            HttpURLConnection connection = null;
            try {
                SSLTrust.trustAllHosts();

                URL url = new URL("https://" + BaseUrl + "/api/get-active-messages");
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setRequestProperty("Accept", "application/json");

                int responseCode = connection.getResponseCode();
                Log.d("SMS", "Code " + responseCode);

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader in = new BufferedReader(
                            new InputStreamReader(connection.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String inputLine;
                    while ((inputLine = in.readLine()) != null) response.append(inputLine);
                    in.close();

                    JSONObject root = new JSONObject(response.toString());
                    String defaultMessage = root.optString("message", "🎉 Hello! 😊 Stay happy!");
                    JSONArray jsonArray = root.getJSONArray("contacts");

                    int sentCount = 0;

                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject contactJson = jsonArray.getJSONObject(i);

                        String phone = contactJson.optString("phoneNumber");

                        runOnUiThread(() -> sendSingleSms(phone, defaultMessage));
                        sentCount++;

                        try {
                            Thread.sleep(5000);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                    }
                    showToast("All " + sentCount + " SMS queued for sending.");

                } else {
                    Log.e("API_REQ", "Failed to get contacts. Code: " + responseCode);
                }

            } catch (Exception e) {
                Log.e("API_REQ", "Error fetching contacts", e);
            } finally {
                if (connection != null) {
                    try {
                        connection.disconnect();
                    } catch (Exception e) {
                        Log.e("API_REQ", "Error disconnecting", e);
                    }
                }
            }
        }).start();
    }

    // ===================== UPDATE STATUS API =====================
    private void updateStatus(String phone, String status) {
        new Thread(() -> {
            try {
                URL url = new URL("https://" + BaseUrl + "/api/sms/update-status");
                SSLTrust.trustAllHosts();

                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);

                JSONObject body = new JSONObject();
                body.put("phoneNumber", phone);
                body.put("status", status);

                conn.getOutputStream().write(body.toString().getBytes("UTF-8"));

                Log.d("ALLORA_SMS_API_STATUS", "Status " + status + " → " + conn.getResponseCode());
                conn.disconnect();

            } catch (Exception e) {
                Log.e("ALLORA_SMS_API_STATUS", "Status update failed", e);
            }
        }).start();
    }
}