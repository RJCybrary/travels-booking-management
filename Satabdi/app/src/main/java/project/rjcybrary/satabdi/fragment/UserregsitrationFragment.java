package project.rjcybrary.satabdi.fragment;

import static project.rjcybrary.satabdi.api.Api.BASE_URL;

import android.app.AlertDialog;
import android.content.Context;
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
import project.rjcybrary.satabdi.R;
import project.rjcybrary.satabdi.adapter.UserListAdapter;
import project.rjcybrary.satabdi.api.MyApplication;
import project.rjcybrary.satabdi.api.SessionManager;
import project.rjcybrary.satabdi.master.jj_utils;
import project.rjcybrary.satabdi.model.UserInfo;
import project.rjcybrary.satabdi.progressbar.MyProgressbar;

public class UserregsitrationFragment extends Fragment implements UserListAdapter.OnButtonClickListener {
    private String TAG = "USER_FRAG";
    private View view;
    private MyProgressbar myProgressDialog;
    private SessionManager sessionManager;
    private EditText etName, etNumber, etEmail;
    private ArrayList<String> genderTypeList;
    private Spinner spinnerGender;
    private Button addUser;
    private UserListAdapter adapterUser;
    List<UserInfo> userList;
    CardView cardError;
    private RecyclerView recyclerview;
    public UserregsitrationFragment() {
        // Required empty public constructor
    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        if (null != getActivity())
            if (view == null) {
                view = inflater.inflate(R.layout.fragment_userregsitration, container, false);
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
        etName = view.findViewById(R.id.etName);
        etNumber = view.findViewById(R.id.etNumber);
        spinnerGender = view.findViewById(R.id.spinnerGender);
        etEmail = view.findViewById(R.id.etEmail);
        recyclerview = view.findViewById(R.id.recycler_user_list);
        addUser = view.findViewById(R.id.addUser);
        cardError = view.findViewById(R.id.cardError);


        recyclerview.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        // Step 1: Create a mapping of user-friendly names to ENUM values
        Map<String, String> busTypeMap = new HashMap<>();
        busTypeMap.put("Male", "M");
        busTypeMap.put("Female", "F");
        busTypeMap.put("Other", "O");
        genderTypeList = new ArrayList<>();
        genderTypeList.add("Select Gender");
        genderTypeList.addAll(busTypeMap.keySet()); // Add keys from the map

        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(),
                android.R.layout.simple_spinner_item, genderTypeList);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGender.setAdapter(adapter);


        addUser.setOnClickListener(view -> {
            if (validateInputs()) {
                try {
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("name", etName.getText().toString());
                    jsonObject.put("mobile", etNumber.getText().toString());
                    jsonObject.put("email", etEmail.getText().toString());

                    // Get Spinner Selected Values
                    String selectedBusType = spinnerGender.getSelectedItem().toString();
                    jsonObject.put("gender", selectedBusType);
                    jsonObject.put("createdby", sessionManager.getUserId());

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
        getUserList();

    }
    private boolean validateInputs() {
        if (etName.getText().toString().trim().isEmpty()) {
            etName.setError("Enter Full Name");
            etName.requestFocus();
            return false;
        }
        if (etNumber.getText().toString().trim().isEmpty()) {
            etNumber.setError("Enter Mobile Number");
            etNumber.requestFocus();
            return false;
        }

        // Validate spinnerBusType
        if (spinnerGender.getSelectedItemPosition() == 0) {
            Toast.makeText(getContext(), "Please select a gender type", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private void sendBusDetailsRequest(JSONObject jsonObject) {
        String url = BASE_URL + "?api=register"; // Ensure correct API endpoint
        Log.d(TAG + "_API_URL", "Requesting: " + url);
        myProgressDialog.show();

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, url, jsonObject,
                response -> {
                    try {
                        Log.d(TAG + "_RESPONSE", "API Response: " + response.toString());

                        boolean success = response.getInt("Success") == 1;
                        String message = response.getString("Message");

                        if (success) {
                            String UserID = response.getString("UserID");
                            new SweetAlertDialog(getContext(), SweetAlertDialog.SUCCESS_TYPE)
                                    .setTitleText("User Added Successfully!")
                                    .setContentText("User ID: " + UserID)
                                    .setConfirmText("OK")
                                    .setConfirmClickListener(sDialog -> {
                                        sDialog.dismiss();
                                        getUserList();

                                    })
                                    .show();

                        } else {
                            jj_utils.showErrorDialog(getContext(),"Failed to Add User!", message);
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        jj_utils.showErrorDialog(getContext(),"Error!", "Invalid API Response.");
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

                    jj_utils.showErrorDialog(getContext(),"Network Error!", "Failed to connect. Please check your internet.");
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

    private void getUserList() {
        myProgressDialog.show();
        StringRequest stringRequest = new StringRequest(Request.Method.POST, BASE_URL + "?api=getuserlist",
                response -> {
                    if (response != null) {
                        try {
                            JSONObject jsono = new JSONObject(response);
                            Log.d(TAG + "-USER_LIST", new Gson().toJson(jsono));

                            JSONObject responseObject = jsono.getJSONObject("Response");
                            String message = responseObject.getString("Message");
                            String success = responseObject.getString("Success");

                            userList = new ArrayList<>();
                            if (success.equals("1")) {
                                JSONArray busData = responseObject.getJSONArray("UserList");
                                Log.d(TAG + "_UserList", new Gson().toJson(busData));

                                for (int i = 0; i < busData.length(); i++) {
                                    JSONObject c = busData.getJSONObject(i);
                                    String id = c.getString("userid");
                                    String name = c.getString("name");
                                    String number = c.getString("mobile");
                                    String gmail = c.getString("email");
                                    String gender = c.getString("gender");
                                    String cretatedby = c.getString("cretatedby");
                                    String activeStatus = c.getString("activestatus");
                                    String deletestatus = c.getString("deletestatus");

                                    userList.add(new UserInfo(id, name, number, gmail,gender,cretatedby));
                                }

                                adapterUser = new UserListAdapter(getContext(), userList, UserregsitrationFragment.this);
                                recyclerview.setAdapter(adapterUser);
                                Log.d(TAG + "_USER_LIST", new Gson().toJson(userList));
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

    @Override
    public void onClickUserDetails(UserInfo list, String isFrom) {
        if (isFrom.equals("Delete")) {
            new AlertDialog.Builder(getContext())
                    .setTitle("Confirm Delete")
                    .setMessage("Are you sure you want to delete this User?")
                    .setPositiveButton("Yes", (dialog, which) -> {
//                        Toast.makeText(getContext(), "Bus "+ list.getId(), Toast.LENGTH_SHORT).show();
                        deleteBusDetails(list.getId(), getContext());
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        }
    }
    public void deleteBusDetails(String busId, Context context) {
        String url = BASE_URL + "?api=deleteuser"; // Replace with your actual API endpoint
        myProgressDialog.show();

        StringRequest request = new StringRequest(Request.Method.POST, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try {
                            JSONObject jsonResponse = new JSONObject(response);
                            boolean success = jsonResponse.getBoolean("success");
                            String message = jsonResponse.getString("message");
                            String deletedBusId = jsonResponse.getString("userid");
//                            String newStatus = jsonResponse.getString("new_status");

                            if (success) {
                                Toast.makeText(context, "User ID: " + deletedBusId + " deleted successfully! ", Toast.LENGTH_SHORT).show();
                                getUserList(); // Refresh your bus list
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