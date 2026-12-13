package com.techwithus.traveldesk;

import static com.techwithus.traveldesk.api.Api.BASE_URL;

import android.Manifest;
import androidx.appcompat.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.method.LinkMovementMethod;
import android.text.style.ForegroundColorSpan;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.techwithus.traveldesk.api.AuthQueue;
import com.google.gson.Gson;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

import com.techwithus.traveldesk.api.SessionManager;
import com.techwithus.traveldesk.progressbar.MyProgressbar;

public class LoginActivity extends AppCompatActivity {
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 100;
    private EditText et_user_id, et_password;
    private TextView textView;
    private Button btn_login;
    String TAG = "LOGIN_ACTV";
    private MyProgressbar myProgressDialog;

    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        myProgressDialog = new MyProgressbar(this);
        initView();
    }
    @RequiresApi(api = Build.VERSION_CODES.M)
    private void initView() {
        textView = findViewById(R.id.tv_developed_by);
        et_user_id = findViewById(R.id.et_user_id);
        et_password = findViewById(R.id.et_password);
        btn_login = findViewById(R.id.btn_login);

        // Initialize SessionManager
        SessionManager sessionManager = new SessionManager(this);

        // Check if user is already logged in
        if (sessionManager.isLoggedIn()) {
            // Redirect to HomeActivity
            Intent intent = new Intent(this, HomeActivity.class);
            startActivity(intent);
            finish(); // Close LoginActivity
            return;  // Stop further execution
        }

        getRuntimePermissions();

        String device = Settings.Secure.getString(
                getContentResolver(),
                Settings.Secure.ANDROID_ID
        );

        btn_login.setOnClickListener(view -> {
            if (hasLocationPermission()) {
                Log.d(TAG + "-CHECK", et_user_id.getText().toString().trim() + " = " + et_password.getText().toString().trim() + " = " + device);
                getLogin(et_user_id.getText().toString().trim(), et_password.getText().toString().trim());
            } else {
                requestLocationPermission();
            }
        });


// Creating a SpannableString
        String text = "TWU TravelDesk · by Tech With Us";
        SpannableString spannableString = new SpannableString(text);
        int brandStart = text.indexOf("Tech With Us");
        int tealColor = ContextCompat.getColor(this, R.color.twuTeal);
        if (brandStart >= 0) {
            spannableString.setSpan(new ForegroundColorSpan(tealColor), brandStart, text.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }


// Setting text to TextView
        textView.setText(spannableString);
        textView.setMovementMethod(LinkMovementMethod.getInstance()); // Ensures clickable spans work if needed

    }

    public void getLogin(String id, String password) {
        String url =BASE_URL+"?api=login";
        myProgressDialog.show();

        StringRequest stringRequest = new StringRequest(Request.Method.POST, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Login response received");
                        try {
                            JSONObject jsono = new JSONObject(response);
                            JSONObject jsonResponse = jsono.getJSONObject("Response");

                            String message = jsonResponse.getString("Message");
                            String success = jsonResponse.getString("Success");

                            if (success.equals("1")) {
                                Toast.makeText(LoginActivity.this, message, Toast.LENGTH_SHORT).show();

                                JSONObject userDetails = jsonResponse.getJSONObject("UserDetails");

                                String userId = userDetails.getString("user_id");
                                String name = userDetails.getString("name");
                                String mobile = userDetails.getString("mobile");
                                String userType = userDetails.getString("user_type");
                                String role = userDetails.optString("role", "staff");
                                String token = userDetails.optString("token", jsonResponse.optString("token", ""));

                                if ("superadmin".equals(role)) {
                                    Toast.makeText(LoginActivity.this, "Super admin uses the admin portal.", Toast.LENGTH_LONG).show();
                                    myProgressDialog.dismiss();
                                    return;
                                }
                                if (token.isEmpty()) {
                                    Toast.makeText(LoginActivity.this, "Login did not return a session.", Toast.LENGTH_SHORT).show();
                                    myProgressDialog.dismiss();
                                    return;
                                }

                                StringBuilder features = new StringBuilder();
                                JSONArray featureArray = userDetails.optJSONArray("features");
                                if (featureArray != null) {
                                    for (int i = 0; i < featureArray.length(); i++) {
                                        if (features.length() > 0) {
                                            features.append(',');
                                        }
                                        features.append(featureArray.optString(i));
                                    }
                                }

                                String planName = "";
                                String subscriptionStatus = "";
                                String endsAt = "";
                                JSONObject subscription = userDetails.optJSONObject("subscription");
                                if (subscription != null) {
                                    planName = subscription.optString("plan_name");
                                    subscriptionStatus = subscription.optString("status");
                                    endsAt = subscription.optString("ends_at");
                                }
                                String licenseType = subscription == null ? "" : subscription.optString("license_type");
                                String hostingEnds = subscription == null ? "" : subscription.optString("hosting_ends_at");
                                String hostingStatus = subscription == null ? "" : subscription.optString("hosting_status");

                                SessionManager sessionManager = new SessionManager(LoginActivity.this);
                                sessionManager.saveUserData(userId, name, mobile, userType, token, role, features.toString(), planName, subscriptionStatus, endsAt, licenseType, hostingEnds, hostingStatus);

                                // Navigate to HomeActivity
                                Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
                                startActivity(intent);
                                finish(); // Close LoginActivity

                            } else {
                                Toast.makeText(LoginActivity.this, message, Toast.LENGTH_SHORT).show();
                            }
                        } catch (JSONException e) {
                            Log.e(TAG, "Error parsing response: " + e.getMessage());
                            Toast.makeText(LoginActivity.this, "Error processing the response", Toast.LENGTH_SHORT).show();
                        }
                        myProgressDialog.dismiss();
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        String detail = error.toString();
                        if (error.networkResponse != null) {
                            detail += " HTTP " + error.networkResponse.statusCode;
                            if (error.networkResponse.data != null) {
                                detail += " " + new String(error.networkResponse.data);
                            }
                        }
                        Log.e(TAG, "Error: " + detail, error.getCause());
                        Toast.makeText(LoginActivity.this, "Failed to connect. Please try again later.", Toast.LENGTH_SHORT).show();
                        myProgressDialog.dismiss();
                    }
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("user_name", id);
                params.put("password", password);
                return params;
            }
        };

        AuthQueue.queue(LoginActivity.this).add(stringRequest);
    }


    private boolean getRuntimePermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!hasRequiredPermissions()) {
                requestPermissions(
                        new String[]{
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION,
                                Manifest.permission.CAMERA
                        },
                        LOCATION_PERMISSION_REQUEST_CODE
                );
                return false;
            }
        }
        return true;
    }

    private boolean hasRequiredPermissions() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED;
    }

    private boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    private void requestLocationPermission() {
        new AlertDialog.Builder(this)
                .setTitle("Location Permission Required")
                .setMessage("Please grant location permission to use the app features.")
                .setPositiveButton("Grant Permission", (dialog, which) -> requestPermissions(
                        new String[]{
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                        },
                        LOCATION_PERMISSION_REQUEST_CODE
                ))
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .show();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Location permission granted!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Location permission denied. App features may not work correctly.", Toast.LENGTH_LONG).show();
            }
        }
    }

//    private boolean getRuntimePermissions() {
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
//            if ((ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION)
//                    != PackageManager.PERMISSION_GRANTED) ||
//                    (ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_COARSE_LOCATION)
//                            != PackageManager.PERMISSION_GRANTED) ||
//                    (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
//                            != PackageManager.PERMISSION_GRANTED)) {
//
//                requestPermissions(
//                        new String[]{
//                                android.Manifest.permission.ACCESS_FINE_LOCATION,
//                                android.Manifest.permission.ACCESS_COARSE_LOCATION,
//                                Manifest.permission.CAMERA
//                        },
//                        0
//                );
//                return false;
//            }
//        }
//        return true;
//    }


}