package project.rjcybrary.satabdi.master;

import static project.rjcybrary.satabdi.api.Api.BASE_URL;

import android.content.Context;
import android.net.Uri;
import android.util.Log;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Map;

import project.rjcybrary.satabdi.api.AuthStringRequest;
import project.rjcybrary.satabdi.api.MyApplication;

public class ApiMaster {

    public static void calGetApi(Context context,
                                 String endpoint,
                                 Map<String, String> params,
                                 Response.Listener<JSONObject> successListener,
                                 Response.ErrorListener errorListener) {

        StringBuilder urlBuilder = new StringBuilder(BASE_URL);
        urlBuilder.append("?api=").append(endpoint);

        if (params != null && !params.isEmpty()) {
            for (Map.Entry<String, String> entry : params.entrySet()) {
                urlBuilder.append("&").append(entry.getKey()).append("=")
                        .append(Uri.encode(entry.getValue()));
            }
        }

        String finalUrl = urlBuilder.toString();
        Log.d("API_CALL", "Requesting URL: " + finalUrl);

        StringRequest stringRequest = new AuthStringRequest(Request.Method.GET, finalUrl,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        successListener.onResponse(jsonObject);
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Log.e("API_CALL", "JSON Parse Error: " + e.getMessage());
                        errorListener.onErrorResponse(new VolleyError("Invalid JSON response"));
                    }
                },
                errorListener
        );

        MyApplication.getInstance(context).addToRequestQueue(stringRequest);
    }

}
