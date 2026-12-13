package project.rjcybrary.satabdi.api;

import java.util.HashMap;
import java.util.Map;

public final class AuthHeaders {
    private AuthHeaders() {}

    public static Map<String, String> current() {
        Map<String, String> headers = new HashMap<>();
        String token = AppState.token();
        if (token != null && !token.isEmpty()) {
            headers.put("Authorization", "Bearer " + token);
            headers.put("X-Auth-Token", token);
        }
        return headers;
    }
}
