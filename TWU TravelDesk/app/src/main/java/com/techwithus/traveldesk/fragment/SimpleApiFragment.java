package com.techwithus.traveldesk.fragment;

import static com.techwithus.traveldesk.api.Api.BASE_URL;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.techwithus.traveldesk.api.MyApplication;
import com.techwithus.traveldesk.R;
import com.techwithus.traveldesk.api.AuthJsonRequest;
import com.techwithus.traveldesk.api.AuthStringRequest;
import com.techwithus.traveldesk.master.jj_utils;

public class SimpleApiFragment extends Fragment {
    private static final String ARG_TITLE = "title";
    private static final String ARG_API = "api";

    public static SimpleApiFragment create(String title, String api) {
        SimpleApiFragment fragment = new SimpleApiFragment();
        Bundle args = new Bundle();
        args.putString(ARG_TITLE, title);
        args.putString(ARG_API, api);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_simple_api, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        String title = getArguments() == null ? "" : getArguments().getString(ARG_TITLE, "");
        String api = getArguments() == null ? "" : getArguments().getString(ARG_API, "");
        TextView titleView = view.findViewById(R.id.tv_simple_title);
        TextView statusView = view.findViewById(R.id.tv_simple_status);
        EditText first = view.findViewById(R.id.et_simple_one);
        EditText second = view.findViewById(R.id.et_simple_two);
        Button save = view.findViewById(R.id.btn_simple_save);
        ListView listView = view.findViewById(R.id.list_simple);
        titleView.setText(title);
        boolean canSave = "drivers".equals(api) || "whatsapp".equals(api);
        first.setVisibility(canSave ? View.VISIBLE : View.GONE);
        second.setVisibility(canSave ? View.VISIBLE : View.GONE);
        save.setVisibility(canSave || "backup".equals(api) ? View.VISIBLE : View.GONE);
        if ("whatsapp".equals(api)) {
            first.setHint("Mobile");
            second.setHint("Message");
        }
        if ("backup".equals(api)) {
            save.setText("Share export");
        }
        save.setOnClickListener(v -> {
            if ("backup".equals(api)) {
                load(api, statusView, listView, true);
                return;
            }
            JSONObject body = new JSONObject();
            try {
                if ("drivers".equals(api)) {
                    body.put("name", first.getText().toString().trim());
                    body.put("mobile", second.getText().toString().trim());
                } else {
                    body.put("mobile", first.getText().toString().trim());
                    body.put("message", second.getText().toString().trim());
                }
            } catch (JSONException ignored) {
                statusView.setText("Could not save");
                return;
            }
            AuthJsonRequest request = new AuthJsonRequest(Request.Method.POST, BASE_URL + "?api=" + api, body,
                    response -> {
                        statusView.setText(response.optString("Message", "Saved"));
                        load(api, statusView, listView, false);
                    },
                    error -> statusView.setText("Could not save"));
            MyApplication.getInstance(requireContext()).addToRequestQueue(request);
        });
        load(api, statusView, listView, false);
    }

    private void load(String api, TextView statusView, ListView listView, boolean share) {
        StringRequest request = new AuthStringRequest(Request.Method.GET, BASE_URL + "?api=" + api,
                response -> {
                    if (share) {
                        jj_utils.shareViaWhatsApp(requireActivity(), response);
                        statusView.setText("Export ready to share");
                        return;
                    }
                    listView.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, linesOf(response)));
                    statusView.setText(messageOf(response));
                },
                error -> statusView.setText("Could not load"));
        MyApplication.getInstance(requireContext()).addToRequestQueue(request);
    }

    private String messageOf(String response) {
        try {
            JSONObject json = new JSONObject(response);
            JSONObject payload = json.optJSONObject("Response");
            if (payload != null && payload.has("Message")) {
                return payload.optString("Message");
            }
            return json.optString("Message", "Done");
        } catch (Exception e) {
            return "Done";
        }
    }

    private List<String> linesOf(String response) {
        List<String> lines = new ArrayList<>();
        try {
            JSONObject json = new JSONObject(response);
            JSONObject payload = json.optJSONObject("Response");
            if (payload == null) {
                payload = json;
            }
            Iterator<String> keys = payload.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                Object value = payload.get(key);
                if (value instanceof JSONArray) {
                    JSONArray array = (JSONArray) value;
                    for (int i = 0; i < array.length(); i++) {
                        lines.add(readable(array.get(i)));
                    }
                } else if ("trips".equals(key) || "collected".equals(key) || "outstanding".equals(key) || "expenses".equals(key) || "profit".equals(key) || "pending".equals(key) || "connected".equals(key) || "allowance".equals(key)) {
                    lines.add(key + ": " + value);
                }
            }
        } catch (Exception ignored) {
            lines.add("Nothing to show");
        }
        if (lines.isEmpty()) {
            lines.add("Nothing here yet.");
        }
        return lines;
    }

    private String readable(Object value) {
        if (!(value instanceof JSONObject)) {
            return String.valueOf(value);
        }
        JSONObject row = (JSONObject) value;
        StringBuilder text = new StringBuilder();
        Iterator<String> keys = row.keys();
        while (keys.hasNext()) {
            String key = keys.next();
            if (text.length() > 0) {
                text.append(" · ");
            }
            text.append(row.optString(key));
        }
        return text.toString();
    }
}
