package project.rjcybrary.satabdi.fragment;

import static project.rjcybrary.satabdi.api.Api.BASE_URL;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.gson.Gson;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.pedant.SweetAlert.SweetAlertDialog;
import project.rjcybrary.satabdi.HomeActivity;
import project.rjcybrary.satabdi.R;
import project.rjcybrary.satabdi.adapter.BusListAdapter;
import project.rjcybrary.satabdi.api.MyApplication;
import project.rjcybrary.satabdi.api.SessionManager;
import project.rjcybrary.satabdi.model.BusList;
import project.rjcybrary.satabdi.progressbar.MyProgressbar;


public class BusEntryFragment extends Fragment implements BusListAdapter.OnButtonClickListener {
    private String TAG = "BUS_FRAG";
    private View view;
    private MyProgressbar myProgressDialog;
    private SessionManager sessionManager;

    private EditText etBusName, etBusNumber, etBusCapacity;

    private Spinner spinnerBusType;
    private Button addBus;
    private ArrayList<String> busTypeList;
    private BusListAdapter adapterBus;
    List<BusList> busList;
    CardView cardError;
    private RecyclerView recyclerview;

    public BusEntryFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        if (null != getActivity())
            if (view == null) {
                view = inflater.inflate(R.layout.fragment_bus_entry, container, false);
            }
        return view;
//        return inflater.inflate(R.layout.fragment_new_appointment, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        myProgressDialog = new MyProgressbar(getContext());
        sessionManager = new SessionManager(getContext());
        initView();
    }

    private void initView() {
        etBusName = view.findViewById(R.id.etBusName);
        etBusNumber = view.findViewById(R.id.etBusNumber);
        spinnerBusType = view.findViewById(R.id.spinnerBusType);
        etBusCapacity = view.findViewById(R.id.etBusCapacity);
        addBus = view.findViewById(R.id.addBus);
        cardError = view.findViewById(R.id.cardError);
        recyclerview = view.findViewById(R.id.recycler_bus_list);
        recyclerview.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        fetchBusList();

        // Step 1: Create a mapping of user-friendly names to ENUM values
        Map<String, String> busTypeMap = new HashMap<>();
        busTypeMap.put("Sleeper AC", "Sleeper AC");
        busTypeMap.put("Sleeper Non-AC", "Sleeper Non-AC");
        busTypeMap.put("Seater AC", "Seater AC");
        busTypeMap.put("Seater Non-AC", "Seater Non-AC");
        busTypeList = new ArrayList<>();
        busTypeList.add("Select Bus Type");
        busTypeList.addAll(busTypeMap.keySet()); // Add keys from the map

        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(),
                android.R.layout.simple_spinner_item, busTypeList);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerBusType.setAdapter(adapter);


        addBus.setOnClickListener(view -> {
            if (validateInputs()) {
                try {
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("bus_name", etBusName.getText().toString());
                    jsonObject.put("bus_number", etBusNumber.getText().toString());
                    jsonObject.put("bus_capacity", etBusCapacity.getText().toString());

                    // Get Spinner Selected Values
                    String selectedBusType = spinnerBusType.getSelectedItem().toString();
                    jsonObject.put("bus_type", selectedBusType);
                    jsonObject.put("added_by", sessionManager.getUserId());


                    // Send Data to API
                    sendBusDetailsRequest(jsonObject);

                    // JSON Output
                    Log.d("JSON_DATA", jsonObject.toString());
//                    Toast.makeText(getContext(), "Booking Confirmed!", Toast.LENGTH_SHORT).show();
                } catch (JSONException e) {
                    e.printStackTrace();
                    Toast.makeText(getContext(), "Error generating JSON!", Toast.LENGTH_SHORT).show();
                }
            }
        });

    }

    private void sendBusDetailsRequest(JSONObject jsonObject) {
        String url = BASE_URL + "?api=addbus"; // Ensure correct API endpoint
        Log.d(TAG + "_API_URL", "Requesting: " + url);
        myProgressDialog.show();

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, url, jsonObject,
                response -> {
                    try {
                        Log.d(TAG + "_RESPONSE", "API Response: " + response.toString());

                        boolean success = response.getInt("Success") == 1;
                        String message = response.getString("Message");

                        if (success) {
                            String busID = response.getString("BusID");
                            new SweetAlertDialog(getContext(), SweetAlertDialog.SUCCESS_TYPE)
                                    .setTitleText("Bus Added Successfully!")
                                    .setContentText("Bus ID: " + busID)
                                    .setConfirmText("OK")
                                    .setConfirmClickListener(sDialog -> {
                                        sDialog.dismiss();
                                        fetchBusList();
//                                        Intent intent = new Intent(getContext(), HomeActivity.class);
//                                        intent.putExtra("busID", busID);
//                                        startActivity(intent);
                                    })
                                    .show();
                        } else {
                            showErrorDialog("Failed to Add Bus!", message);
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        showErrorDialog("Error!", "Invalid API Response.");
                    } finally {
                        myProgressDialog.dismiss();
                    }
                },
                error -> {
                    if (error.networkResponse != null) {
                        Log.e(TAG + "_ERROR_STATUS", "Status Code: " + error.networkResponse.statusCode);
                        Log.e(TAG + "_ERROR_DATA", "Response Data: " + new String(error.networkResponse.data));
                    }
                    Log.e(TAG + "_ERROR_VOLLEY", "Volley Error: " + error.toString());

                    showErrorDialog("Network Error!", "Failed to connect. Please check your internet.");
                    myProgressDialog.dismiss();
                }) {
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");
                return headers;
            }
        };

        RequestQueue requestQueue = Volley.newRequestQueue(requireContext());
        requestQueue.add(jsonObjectRequest);
    }


    private void fetchBusList() {
        myProgressDialog.show();
        StringRequest stringRequest = new StringRequest(Request.Method.POST, BASE_URL + "?api=getbuslist",
                response -> {
                    if (response != null) {
                        try {
                            JSONObject jsono = new JSONObject(response);
                            Log.d(TAG + "-BUS_LIST", new Gson().toJson(jsono));

                            JSONObject responseObject = jsono.getJSONObject("Response");
                            String message = responseObject.getString("Message");
                            String success = responseObject.getString("Success");

                            busList = new ArrayList<>();
                            if (success.equals("1")) {
                                JSONArray busData = responseObject.getJSONArray("BusList");
                                Log.d(TAG + "_BusList", new Gson().toJson(busData));

                                for (int i = 0; i < busData.length(); i++) {
                                    JSONObject c = busData.getJSONObject(i);
                                    String id = c.getString("id");
                                    String busName = c.getString("bus_name");
                                    String busNumber = c.getString("bus_number");
                                    String onlyNumber = busNumber.substring(busNumber.length() - 4);
                                    String busType = c.getString("bustype");
                                    String busCapacity = c.getString("buscapacity");
                                    String addedBy = c.getString("added_by");
                                    String activeStatus = c.getString("activeStatus");
                                    String deleteStatus = c.getString("deleteStatus");

                                    busList.add(new BusList(id, busName, busNumber, busType, onlyNumber, busCapacity));
                                }

                                adapterBus = new BusListAdapter(getContext(), busList, BusEntryFragment.this);
                                recyclerview.setAdapter(adapterBus);
                                Log.d(TAG + "_BUS_LIST", new Gson().toJson(busList));
                                if (busData.length() > 0) {
                                    recyclerview.setVisibility(View.VISIBLE);
                                    cardError.setVisibility(View.GONE);
                                } else {
                                    cardError.setVisibility(View.VISIBLE);
                                    recyclerview.setVisibility(View.GONE);
                                }
                            } else {
                                cardError.setVisibility(View.VISIBLE);
                                recyclerview.setVisibility(View.GONE);
                            }
                            myProgressDialog.dismiss();
                        } catch (JSONException e) {
                            myProgressDialog.dismiss();
                            e.printStackTrace();
                            Log.d(TAG + "-BUS_LIST", "JSONException: " + e.getMessage());
                        }
                    } else {
                        Log.e("JSON Data", "JSON data error!");
                        Log.d(TAG + "-BUS_LIST", " JSON data error!");
                        myProgressDialog.dismiss();
                    }
                },
                error -> {
                    Log.e("JSON_Data1", "JSON data error! " + error.getMessage());
                    Log.d(TAG + "-BUS_LIST", " error!" + error.getMessage());
                    myProgressDialog.dismiss();
                });

        MyApplication.getInstance(getContext()).addToRequestQueue(stringRequest);
    }


    private void showErrorDialog(String title, String message) {
        new SweetAlertDialog(getContext(), SweetAlertDialog.ERROR_TYPE)
                .setTitleText(title)
                .setContentText(message)
                .setConfirmText("OK")
                .setConfirmClickListener(SweetAlertDialog::dismissWithAnimation)
                .show();
        Toast.makeText(getContext(), message, Toast.LENGTH_LONG).show();
    }

    private boolean validateInputs() {
        if (etBusName.getText().toString().trim().isEmpty()) {
            etBusName.setError("Enter Bus Name");
            etBusName.requestFocus();
            return false;
        }
        if (etBusNumber.getText().toString().trim().isEmpty()) {
            etBusNumber.setError("Enter Bus Number");
            etBusNumber.requestFocus();
            return false;
        }
        if (etBusCapacity.getText().toString().trim().isEmpty()) {
            etBusCapacity.setError("Enter Bus Capacity");
            etBusCapacity.requestFocus();
            return false;
        }
        // Validate spinnerBusType
        if (spinnerBusType.getSelectedItemPosition() == 0) {
            Toast.makeText(getContext(), "Please select a bus type", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    @Override
    public void onClickBusDetails(BusList list, String isFrom) {
        if (isFrom.equals("Delete")) {
            new AlertDialog.Builder(getContext())
                    .setTitle("Confirm Delete")
                    .setMessage("Are you sure you want to delete this Bus?")
                    .setPositiveButton("Yes", (dialog, which) -> {
//                        Toast.makeText(getContext(), "Bus "+ list.getId(), Toast.LENGTH_SHORT).show();
                        deleteBusDetails(list.getId(), getContext());
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        }

    }
    public void deleteBusDetails(String busId, Context context) {
        String url = BASE_URL + "?api=deletebus"; // Replace with your actual API endpoint
        myProgressDialog.show();

        StringRequest request = new StringRequest(Request.Method.POST, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try {
                            JSONObject jsonResponse = new JSONObject(response);
                            boolean success = jsonResponse.getBoolean("success");
                            String message = jsonResponse.getString("message");
                            String deletedBusId = jsonResponse.getString("id");
//                            String newStatus = jsonResponse.getString("new_status");

                            if (success) {
                                Toast.makeText(context, "Bus ID: " + deletedBusId + " deleted successfully! ", Toast.LENGTH_SHORT).show();
                                fetchBusList(); // Refresh your bus list
                            } else {
                                Toast.makeText(context, "Failed: " + message, Toast.LENGTH_SHORT).show();
                            }
                            myProgressDialog.dismiss();
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(context, "Response error!", Toast.LENGTH_SHORT).show();
                            myProgressDialog.dismiss();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(context, "Network error!", Toast.LENGTH_SHORT).show();
                        myProgressDialog.dismiss();
                    }
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id", busId);
                params.put("deleteStatus", "Y");
                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(context);
        queue.add(request);
    }

}