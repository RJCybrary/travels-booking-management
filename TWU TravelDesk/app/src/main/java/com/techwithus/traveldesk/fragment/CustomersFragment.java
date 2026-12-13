package com.techwithus.traveldesk.fragment;

import static com.techwithus.traveldesk.api.Api.BASE_URL;

import android.net.Uri;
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
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import com.techwithus.traveldesk.R;
import com.techwithus.traveldesk.api.AuthQueue;
import com.techwithus.traveldesk.api.AuthStringRequest;
import com.techwithus.traveldesk.api.SessionManager;

public class CustomersFragment extends Fragment {
    private EditText searchInput;
    private TextView statusView;
    private ListView listView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_customers, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        searchInput = view.findViewById(R.id.et_customer_search);
        statusView = view.findViewById(R.id.tv_customer_status);
        listView = view.findViewById(R.id.list_customers);
        Button searchButton = view.findViewById(R.id.btn_customer_search);
        searchButton.setOnClickListener(v -> loadCustomers());
        loadCustomers();
    }

    private void loadCustomers() {
        String search = searchInput.getText() == null ? "" : searchInput.getText().toString().trim();
        String url = BASE_URL + "?api=customerlist&search=" + Uri.encode(search);
        statusView.setText("Loading customers...");
        StringRequest request = new AuthStringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        JSONObject payload = json.optJSONObject("Response");
                        if (payload == null) {
                            payload = json;
                        }
                        JSONArray customers = payload.optJSONArray("Customers");
                        List<String> rows = new ArrayList<>();
                        List<String> ids = new ArrayList<>();
                        if (customers != null) {
                            for (int i = 0; i < customers.length(); i++) {
                                JSONObject customer = customers.getJSONObject(i);
                                String name = customer.optString("name");
                                String mobile = customer.optString("mobile_number");
                                String address = customer.optString("address");
                                rows.add(name + "\n" + mobile + (address.isEmpty() ? "" : "\n" + address));
                                ids.add(customer.optString("id"));
                            }
                        }
                        listView.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, rows));
                        listView.setOnItemClickListener((parent, itemView, position, id) -> openHistory(ids.get(position), rows.get(position)));
                        statusView.setText(rows.isEmpty() ? "No customers found." : rows.size() + " customers");
                    } catch (Exception e) {
                        statusView.setText("Could not read customers.");
                    }
                },
                error -> statusView.setText("Could not load customers."));
        AuthQueue.queue(requireContext()).add(request);
    }

    private void openHistory(String customerId, String label) {
        if (!new SessionManager(requireContext()).can("customer_history")) {
            return;
        }
        String url = BASE_URL + "?api=customerhistory&customer_id=" + Uri.encode(customerId);
        statusView.setText("Loading trips for " + label);
        StringRequest request = new AuthStringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        JSONObject payload = json.optJSONObject("Response");
                        JSONArray trips = payload == null ? null : payload.optJSONArray("Trips");
                        List<String> rows = new ArrayList<>();
                        if (trips != null) {
                            for (int i = 0; i < trips.length(); i++) {
                                JSONObject trip = trips.getJSONObject(i);
                                rows.add(trip.optString("from_date") + " · " + trip.optString("from_address") + " to " + trip.optString("to_address")
                                        + "\n" + trip.optString("status") + " · Fare " + trip.optString("asking_amount") + " · Paid " + trip.optString("paid"));
                            }
                        }
                        listView.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, rows));
                        listView.setOnItemClickListener(null);
                        statusView.setText(rows.isEmpty() ? "No trips yet." : rows.size() + " trips");
                    } catch (Exception e) {
                        statusView.setText("Could not read the history.");
                    }
                },
                error -> statusView.setText("Could not load the history."));
        AuthQueue.queue(requireContext()).add(request);
    }
}
