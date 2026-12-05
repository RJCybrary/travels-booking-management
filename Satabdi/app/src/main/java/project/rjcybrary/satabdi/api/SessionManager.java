package project.rjcybrary.satabdi.api;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREF_NAME = "UserSession";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_NAME = "name";
    private static final String KEY_MOBILE = "mobile";
    private static final String KEY_USER_TYPE = "user_type";

    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }

    // Save user data
    public void saveUserData(String userId, String name, String mobile, String userType) {
        editor.putString(KEY_USER_ID, userId);
        editor.putString(KEY_NAME, name);
        editor.putString(KEY_MOBILE, mobile);
        editor.putString(KEY_USER_TYPE, userType);
        editor.apply(); // Apply changes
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

    // Check if user is logged in
    public boolean isLoggedIn() {
        return sharedPreferences.contains(KEY_USER_ID);
    }

    // Logout user
    public void logout() {
        editor.clear();
        editor.apply();
    }
}
