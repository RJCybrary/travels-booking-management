package project.rjcybrary.satabdi.api;

import android.content.Context;

public final class AppState {
    private static Context appContext;

    private AppState() {}

    public static void init(Context context) {
        if (context != null) {
            appContext = context.getApplicationContext();
        }
    }

    public static String token() {
        if (appContext == null) {
            return null;
        }
        return new SessionManager(appContext).getToken();
    }
}
