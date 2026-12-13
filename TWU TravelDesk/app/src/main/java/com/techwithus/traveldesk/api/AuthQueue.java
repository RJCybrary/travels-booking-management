package com.techwithus.traveldesk.api;

import android.content.Context;

import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;

public final class AuthQueue {
    private AuthQueue() {}

    public static RequestQueue queue(Context context) {
        AppState.init(context);
        return Volley.newRequestQueue(context.getApplicationContext());
    }
}
