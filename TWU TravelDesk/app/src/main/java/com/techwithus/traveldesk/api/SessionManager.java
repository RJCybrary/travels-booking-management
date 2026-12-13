package com.techwithus.traveldesk.api;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREF_NAME = "UserSession";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_NAME = "name";
    private static final String KEY_MOBILE = "mobile";
    private static final String KEY_USER_TYPE = "user_type";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_ROLE = "role";
    private static final String KEY_FEATURES = "features";
    private static final String KEY_PLAN = "plan_name";
    private static final String KEY_SUB_STATUS = "sub_status";
    private static final String KEY_ENDS = "ends_at";
    private static final String KEY_LICENSE = "license_type";
    private static final String KEY_HOSTING = "hosting_ends_at";
    private static final String KEY_HOSTING_STATUS = "hosting_status";

    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }

    // Save user data
    public void saveUserData(String userId, String name, String mobile, String userType, String token, String role, String features, String planName, String subscriptionStatus, String endsAt, String licenseType, String hostingEnds, String hostingStatus) {
        editor.putString(KEY_USER_ID, userId);
        editor.putString(KEY_NAME, name);
        editor.putString(KEY_MOBILE, mobile);
        editor.putString(KEY_USER_TYPE, userType);
        editor.putString(KEY_TOKEN, token);
        editor.putString(KEY_ROLE, role);
        editor.putString(KEY_FEATURES, features);
        editor.putString(KEY_PLAN, planName);
        editor.putString(KEY_SUB_STATUS, subscriptionStatus);
        editor.putString(KEY_ENDS, endsAt);
        editor.putString(KEY_LICENSE, licenseType);
        editor.putString(KEY_HOSTING, hostingEnds);
        editor.putString(KEY_HOSTING_STATUS, hostingStatus);
        editor.apply();
    }

    // Get user data
    public String getUserId() {
        return sharedPreferences.getString(KEY_USER_ID, null);
    }

    public String getUserName() {
        return sharedPreferences.getString(KEY_NAME, null);
    }

    public String getUserMobile() {
        return sharedPreferences.getString(KEY_MOBILE, null);
    }

    public String getUserType() {
        return sharedPreferences.getString(KEY_USER_TYPE, null);
    }

    public String getToken() {
        return sharedPreferences.getString(KEY_TOKEN, null);
    }

    public String getRole() {
        return sharedPreferences.getString(KEY_ROLE, "staff");
    }

    public String subscriptionLabel() {
        String plan = sharedPreferences.getString(KEY_PLAN, "");
        String status = sharedPreferences.getString(KEY_SUB_STATUS, "");
        String ends = sharedPreferences.getString(KEY_HOSTING, "");
        if (ends == null || ends.isEmpty()) {
            ends = sharedPreferences.getString(KEY_ENDS, "");
        }
        String license = sharedPreferences.getString(KEY_LICENSE, "");
        if ("lifetime".equalsIgnoreCase(license)) {
            String label = "Lifetime license";
            if (ends != null && !ends.isEmpty()) {
                label = label + " · Hosting until " + ends;
            }
            if ("due".equalsIgnoreCase(sharedPreferences.getString(KEY_HOSTING_STATUS, ""))) {
                label = label + " · Hosting renewal is due";
            }
            return label;
        }
        if (ends == null || ends.isEmpty()) {
            return "";
        }
        String statusWord = status == null ? "" : status;
        if ("active".equalsIgnoreCase(statusWord)) statusWord = "Active";
        else if ("trial".equalsIgnoreCase(statusWord)) statusWord = "Trial";
        else if ("expired".equalsIgnoreCase(statusWord)) statusWord = "Expired";
        else if ("suspended".equalsIgnoreCase(statusWord)) statusWord = "Stopped";
        if (plan == null || plan.isEmpty()) {
            return statusWord + " until " + ends;
        }
        return plan + " plan, " + statusWord + " until " + ends;
    }

    public boolean can(String feature) {
        if ("superadmin".equals(getRole())) {
            return true;
        }
        String features = sharedPreferences.getString(KEY_FEATURES, "");
        if (features == null || features.isEmpty()) {
            return false;
        }
        for (String part : features.split(",")) {
            if (feature.equals(part.trim())) {
                return true;
            }
        }
        return false;
    }

    public boolean isLoggedIn() {
        String token = getToken();
        return token != null && !token.isEmpty() && sharedPreferences.contains(KEY_USER_ID);
    }

    // Logout user
    public void logout() {
        editor.clear();
        editor.apply();
    }
}
