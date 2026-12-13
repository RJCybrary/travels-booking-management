package com.techwithus.traveldesk.fragment;

import static com.techwithus.traveldesk.api.Api.BASE_URL;

import androidx.appcompat.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.techwithus.traveldesk.api.AuthJsonRequest;
import com.techwithus.traveldesk.api.AuthQueue;
import com.techwithus.traveldesk.api.AuthStringRequest;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.techwithus.traveldesk.R;
import com.techwithus.traveldesk.adapter.PaymentAdapter;
import com.techwithus.traveldesk.api.MyApplication;
import com.techwithus.traveldesk.api.SessionManager;
import com.techwithus.traveldesk.master.jj_utils;
import com.techwithus.traveldesk.model.PaymentDetail;
import com.techwithus.traveldesk.progressbar.MyProgressbar;


public class BookingDetailsFragment extends Fragment {
    private String TAG = "DETAILS_FRAG";
    private View view;
    private MyProgressbar myProgressDialog;
    private SessionManager sessionManager;
    ArrayList<PaymentDetail> paymentList;

    private TextView tvBookingId,tvFrom,tvTo,tvFromDate,tvBusType,tvSession,tvTotalKm,tvTotalAmount,tvBalanceAmount,tvUsername,tvUsermobile,tvCreatedby,tvStatus;
    private RecyclerView rvAdvanceAmount;
    private ImageButton ibStatus;
    private CardView cardUpdatePayment,cardShare,cardStatus;
    private ImageButton ibShare,ibPayment,ibDelete;
    private String shareMessage = "";
    private Button updateBooking;

    public BookingDetailsFragment() {
        // Required empty public constructor
    }
    private String bookingNumber,booking_id,status;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        if (null != getActivity())
            if (view == null) {
                view = inflater.inflate(R.layout.fragment_booking_details, container, false);
            }
        return view;
//        return inflater.inflate(R.layout.fragment_new_appointment, container, false);
    }
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        myProgressDialog = new MyProgressbar(getContext());
        sessionManager = new SessionManager(getContext());
        if (getArguments() != null) {
            bookingNumber = getArguments().getString("bookingNumber", null); // null if not passed
        }
        initView();
        // Now you can use navController for navigation
    }
    private void initView() {
        tvBookingId = view.findViewById(R.id.tvBookingId);
        tvFrom = view.findViewById(R.id.tvFrom);
        tvTo = view.findViewById(R.id.tvTo);
        tvFromDate = view.findViewById(R.id.tvFromDate);
        tvBusType = view.findViewById(R.id.tvBusType);
        tvSession = view.findViewById(R.id.tvSession);
        tvTotalKm = view.findViewById(R.id.tvTotalKm);
        tvTotalAmount = view.findViewById(R.id.tvTotalAmount);
        tvBalanceAmount = view.findViewById(R.id.tvBalanceAmount);
        tvUsername = view.findViewById(R.id.tvUsername);
        tvUsermobile = view.findViewById(R.id.tvUsermobile);
        tvCreatedby = view.findViewById(R.id.tvCreatedby);
        rvAdvanceAmount = view.findViewById(R.id.rvAdvanceAmount);
        cardUpdatePayment = view.findViewById(R.id.cardUpdatePayment);
        cardShare = view.findViewById(R.id.cardShare);
        cardStatus = view.findViewById(R.id.cardStatus);
        tvStatus = view.findViewById(R.id.tvStatus);
        ibStatus = view.findViewById(R.id.ibStatus);
        ibShare = view.findViewById(R.id.ibShare);
        ibPayment = view.findViewById(R.id.ibPayment);
        updateBooking = view.findViewById(R.id.updateBooking);
        ibDelete = view.findViewById(R.id.ibDelete);
        fetchBookingDetailsById(bookingNumber);
        ibPayment.setOnClickListener(view1 -> {
            updateDailogPayment();
        });
        ibShare.setOnClickListener(v -> {
            if (shareMessage == null || shareMessage.isEmpty()) {
                Toast.makeText(getContext(), "No booking details to share", Toast.LENGTH_SHORT).show();
                return;
            }
            com.techwithus.traveldesk.api.SessionManager session = new com.techwithus.traveldesk.api.SessionManager(requireContext());
            String customerText = session.can("share_customer") ? "Booking confirmation\n" + shareMessage : shareMessage;
            if (session.can("share_driver")) {
                String driverText = "Driver trip\n" + shareMessage;
                new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                        .setTitle("Share this trip")
                        .setItems(new String[]{"Share with customer", "Share with driver"}, (dialog, which) ->
                                shareViaWhatsApp(which == 0 ? customerText : driverText))
                        .show();
            } else {
                shareViaWhatsApp(customerText);
            }
        });
        ibStatus.setOnClickListener(view1 -> {
            showStatusDialog(booking_id, status);
        });
        updateBooking.setOnClickListener(view1 -> {
            FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            NewAppointmentFragment fragment = new NewAppointmentFragment();
            if (bookingNumber != null) {
                Bundle args = new Bundle();
                args.putString("bookingNumber", bookingNumber);
                fragment.setArguments(args);
            }

            fragmentTransaction.replace(R.id.fragment_container, fragment);
            fragmentTransaction.addToBackStack(null);
            fragmentTransaction.commit();
        });
        ibDelete.setOnClickListener(view1 -> {
            onDeleteUser();
        });
    }
    private void updateDailogPayment() {
        // Inflate the layout
        LayoutInflater inflater = LayoutInflater.from(getContext());
        View dialogView = inflater.inflate(R.layout.dialog_payment_details, null);

        // Access views inside the dialog
        EditText etAdvanceAmount = dialogView.findViewById(R.id.et_advance_amount);
        Spinner spinnerPaymentMethod = dialogView.findViewById(R.id.spinner_payment_method);

        // Step 1: Create a mapping of user-friendly names to ENUM values
        Map<String, String> paymentEnumMap = new HashMap<>();
        paymentEnumMap.put("Cash Payment", "Cash");
        paymentEnumMap.put("Online Payment (UPI, Digital Payment, etc.)", "Online");

        // Step 2: Initialize and Populate Spinner
        List<String> paymentMethods = new ArrayList<>();
        paymentMethods.add("Select Payment Method"); // Placeholder
        paymentMethods.addAll(paymentEnumMap.keySet());

        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(),
                android.R.layout.simple_spinner_item, paymentMethods);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPaymentMethod.setAdapter(adapter);

        etAdvanceAmount.setText(tvBalanceAmount.getText().toString());

        // Build the AlertDialog
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setView(dialogView)
                .setCancelable(true)
                .setPositiveButton("Submit", (dialog, which) -> {
                    // Get entered data
                    String advance = etAdvanceAmount.getText().toString().trim();
                    String selectedMethod = spinnerPaymentMethod.getSelectedItem().toString();

                    // Map selected method to API value
                    String mappedMethod = paymentEnumMap.get(selectedMethod);
                    if (mappedMethod == null) {
                        Toast.makeText(getContext(), "Please select a valid payment method!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Build JSON object
                    JSONObject jsonBody = new JSONObject();
                    try {
                        jsonBody.put("booking_id", booking_id);
                        jsonBody.put("advance_amount", Double.parseDouble(advance));
                        jsonBody.put("payment_method", mappedMethod);

                        Log.d(TAG + "_REQ_BODY", "Sending JSON: " + jsonBody.toString());
                        updatePaymentDetailsRequest(jsonBody);

                    } catch (JSONException e) {
                        e.printStackTrace();
                        jj_utils.showErrorDialog(getContext(), "Error!", "Failed to build JSON object.");
                    }
                })
                .setNegativeButton("Cancel", null);

        AlertDialog dialog = builder.create();
        dialog.show();
    }
    private void updatePaymentDetailsRequest(JSONObject jsonObject) {
        String url = BASE_URL + "?api=updatepayment";
        Log.d(TAG + "_API_URL", "Requesting: " + url);
        myProgressDialog.show();

        JsonObjectRequest jsonObjectRequest = new AuthJsonRequest(Request.Method.POST, url, jsonObject,
                response -> {
                    try {
                        Log.d(TAG + "_RESPONSE", "API call finished");

                        boolean success = response.getInt("Success") == 1;
                        String message = response.getString("Message");

                        if (success) {
                            jj_utils.showSuccessDialog(getContext(), "Payment saved", message, null);
                            fetchBookingDetailsById(bookingNumber);
                        } else {
                             jj_utils.showErrorDialog(getContext(),"Update Failed!", message + "\n\nData Sent:\n" + jsonObject.toString());
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        jj_utils.showErrorDialog(getContext(),"Error!", "Invalid API Response.\n\nData Sent:\n" + jsonObject.toString());
                    } finally {
                        myProgressDialog.dismiss();
                    }
                },
                error -> {
                    if (error.networkResponse != null) {
                        Log.e(TAG + "_ERROR_STATUS", "Status Code: " + error.networkResponse.statusCode);
                        Log.e(TAG + "_ERROR_DATA", "Request failed");
                    }
                    Log.e(TAG + "_ERROR_VOLLEY", "Volley Error: " + error.toString());

                    jj_utils.showErrorDialog(getContext(),"Network Error!",
                            "Failed to connect. Please check your internet.\n\nData Sent:\n" + jsonObject.toString());
                    myProgressDialog.dismiss();
                });

        RequestQueue requestQueue = AuthQueue.queue(requireContext());
        requestQueue.add(jsonObjectRequest);
    }
    private void fetchBookingDetailsById(String bookingId) {
        myProgressDialog.show();

        String url = BASE_URL + "?api=getdetailsbyid&booking_id=" + bookingId;

        StringRequest stringRequest = new AuthStringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        JSONObject res = jsonObject.getJSONObject("Response");
                        double totalPaid = 0.00;
                        String message = res.getString("Message");
                        String success = res.getString("Success");

                        if (success.equals("1")) {
                            // BookingDetails

                            JSONObject booking = res.getJSONObject("BookingDetails");
                            booking_id = booking.getString("booking_id");
                            String fromAddress = booking.getString("from_address");
                            String toAddress = booking.getString("to_address");
                            String busType = booking.getString("bus_type");
                            String originalDate = booking.getString("from_date");

                            String from_date = jj_utils.convertDatFormat(originalDate);

                            String session_time = booking.getString("session_time");
                            String askingAmount = booking.getString("asking_amount");
                            String total_running_distance = booking.getString("total_running_distance");
                            String other_remark = booking.getString("other_remark");
                            String runningtype = booking.getString("runningtype");
                            String booked_by = booking.getString("booked_by");
                            String username = booking.getString("username");
                            status = booking.getString("status");
                            String customer_id = booking.getString("customer_id");
                            String customername = booking.getString("customername");
                            String mobile_number = booking.getString("mobile_number");

                            tvBookingId.setText("Booking Id:- " + booking_id);
                            tvFrom.setText(fromAddress);
                            tvTo.setText(toAddress);
                            tvBusType.setText(busType);
                            tvFromDate.setText(from_date);
                            tvSession.setText(session_time);
                            tvTotalKm.setText(total_running_distance);
                            tvTotalAmount.setText(askingAmount);
                            tvUsername.setText(customername);
                            tvUsermobile.setText(mobile_number);
                            tvCreatedby.setText(username);

                            tvStatus.setText(status);

                            // Change color and icon based on status
                            if (status.equalsIgnoreCase("Confirmed")) {
                                tvStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.colorGreen));
                                ibStatus.setImageResource(R.drawable.ic_confirmed_order);
                            } else if (status.equalsIgnoreCase("Pending")) {
                                tvStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.colorOrange));
                                ibStatus.setImageResource(R.drawable.ic_pending_order);
                            } else if (status.equalsIgnoreCase("Cancelled")) {
                                tvStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.colorRed));
                                ibStatus.setImageResource(R.drawable.ic_cancelled_order);
                            }

                            // Example logging
                            Log.d(TAG, "Booking from: " + fromAddress + " to: " + toAddress);

                            // PaymentDetails
                            JSONArray paymentArray = res.getJSONArray("PaymentDetails");
                             paymentList = new ArrayList<>();

                            for (int i = 0; i < paymentArray.length(); i++) {
                                JSONObject p = paymentArray.getJSONObject(i);
                                String receivedStr = p.getString("payment_received");

                                // Convert received amount to double for calculation
                                double received = 0.00;
                                try {
                                    received = Double.parseDouble(receivedStr);
                                } catch (NumberFormatException e) {
                                    e.printStackTrace(); // or handle invalid value
                                }

                                totalPaid += received;
                                paymentList.add(new PaymentDetail(
                                        p.getString("id"),
                                        p.getString("booking_id"),
                                        p.getString("payment_received"),
                                        p.getString("payment_method"),
                                        p.getString("payment_date")
                                ));
                            }

                            // Get askingAmount from bookingDetails

                            double totalAmount = 0.00;
                            try {
                                totalAmount = Double.parseDouble(askingAmount);
                            } catch (NumberFormatException e) {
                                e.printStackTrace(); // or handle invalid value
                            }

                                // Calculate balance
                            double balance = totalAmount - totalPaid;
                            tvBalanceAmount.setText(String.valueOf(balance));

                            rvAdvanceAmount.setLayoutManager(new LinearLayoutManager(getContext()));
                            PaymentAdapter adapter = new PaymentAdapter(getContext(), paymentList);
                            rvAdvanceAmount.setAdapter(adapter);

                            // Do something with paymentList
                            Log.d(TAG, "Total payments: " + paymentList.size());
                            for (PaymentDetail detail : paymentList) {
                                Log.d(TAG, "Payment: ₹" + detail.getPaymentReceived() + " via " + detail.getPaymentMethod());
                            }


                            // Message Format

                            String displayDate = from_date; // format if needed

                            String formattedBus = "*Bus Type-:* " + busType;
                            String route = "*Route:-* " + fromAddress + " *To* " + toAddress;
                            String totalKm = "*Total KM:-* " + total_running_distance + " *Km* ";
                            String paymentCalc = "*Payment:-* "+ String.format("%.0f - %.0f = %.0f/-", totalAmount, totalPaid, balance);
                            String customerLine = "*Customer:-* " + customername;
                            String contact = "*Conatct:-* " + mobile_number;
                            String remark = "*Remark:-* " + other_remark;
                            String timeLine = "*Time:-* " + session_time;
                            String bookedBy = "*Booked By:-* " + username;

                            shareMessage = "TWU TravelDesk\n" +
                                    displayDate + "\n" +
                                    formattedBus + "\n" +
                                    route + "\n" +
                                    totalKm + "\n" +
                                    paymentCalc + "\n" +
                                    customerLine + "\n" +
                                    contact + "\n" +
                                    remark + "\n" +
                                    timeLine + "\n" +
                                    bookedBy + "\n";


                            // You can now use `paymentList` for UI or processing
                        } else {
                            Toast.makeText(getContext(), "No Booking Found", Toast.LENGTH_SHORT).show();
                        }

                    } catch (JSONException e) {
                        e.printStackTrace();
                        Log.e(TAG, "JSON Error: " + e.getMessage());
                    } finally {
                        myProgressDialog.dismiss();
                    }
                },
                error -> {
                    myProgressDialog.dismiss();
                    Log.e(TAG, "Volley Error: " + error.getMessage());
                    Toast.makeText(getContext(), "Network error!", Toast.LENGTH_SHORT).show();
                });

        MyApplication.getInstance(getContext()).addToRequestQueue(stringRequest);
    }
    private void shareViaWhatsApp(String message) {
        Intent sendIntent = new Intent();
        sendIntent.setAction(Intent.ACTION_SEND);
        sendIntent.putExtra(Intent.EXTRA_TEXT, message);
        sendIntent.setType("text/plain");

        // Let user choose from WhatsApp, WhatsApp Business, etc.
        Intent chooser = Intent.createChooser(sendIntent, "Share booking via");
        try {
            startActivity(chooser);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(getContext(), "No app available to share message", Toast.LENGTH_SHORT).show();
        }
    }
    private void showStatusDialog(String bookingId, String currentStatus) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Change Booking Status");

        // Create RadioGroup for the options
        final RadioGroup radioGroup = new RadioGroup(getContext());
        radioGroup.setOrientation(LinearLayout.VERTICAL);

        // Create RadioButtons
        RadioButton rbPending = new RadioButton(getContext());
        rbPending.setText("Pending");
        rbPending.setId(View.generateViewId());

        RadioButton rbConfirmed = new RadioButton(getContext());
        rbConfirmed.setText("Confirmed");
        rbConfirmed.setId(View.generateViewId());

        RadioButton rbCompleted = new RadioButton(getContext());
        rbCompleted.setText("Completed");
        rbCompleted.setId(View.generateViewId());

        RadioButton rbCancelled = new RadioButton(getContext());
        rbCancelled.setText("Cancelled");
        rbCancelled.setId(View.generateViewId());

        RadioButton rbRjected = new RadioButton(getContext());
        rbRjected.setText("Rejected");
        rbRjected.setId(View.generateViewId());

        // Add buttons to the group
        radioGroup.addView(rbPending);
        radioGroup.addView(rbConfirmed);
        radioGroup.addView(rbCompleted);
        radioGroup.addView(rbCancelled);
        radioGroup.addView(rbRjected);


        // Set the default selection based on current status
        if (currentStatus.equalsIgnoreCase("Pending")) {
            rbPending.setChecked(true);
        } else if (currentStatus.equalsIgnoreCase("Confirmed")) {
            rbConfirmed.setChecked(true);
        } else if (currentStatus.equalsIgnoreCase("Completed")) {
            rbCompleted.setChecked(true);
        } else if (currentStatus.equalsIgnoreCase("Cancelled")) {
            rbCancelled.setChecked(true);
        } else if (currentStatus.equalsIgnoreCase("Rejected")) {
            rbRjected.setChecked(true);
        }

        builder.setView(radioGroup);

        // Set the OK button
        builder.setPositiveButton("OK", (dialog, which) -> {
            int selectedId = radioGroup.getCheckedRadioButtonId();
            if (selectedId != -1) {
                RadioButton selectedRadioButton = radioGroup.findViewById(selectedId);
                String selectedStatus = selectedRadioButton.getText().toString();

                // Call API with selected status
                Log.d(TAG + "_CLICKED", "Bpooking Id : " + bookingId + " Status : " + selectedStatus);
                updateBookingStatus(bookingId, selectedStatus, getContext());
            }
        });

        // Set the Cancel button
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        // Show the dialog
        builder.show();
    }
    public void updateBookingStatus(String bookingId, String selectedStatus, Context context) {
        String url = BASE_URL + "?api=updateStatus"; // Replace with your actual API URL
        myProgressDialog.show();
        StringRequest request = new AuthStringRequest(Request.Method.POST, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try {
                            JSONObject jsonResponse = new JSONObject(response);
                            boolean success = jsonResponse.getBoolean("success");
                            String message = jsonResponse.getString("message");

                            if (success) {
                                Toast.makeText(context, "Booking Updated Successfully!", Toast.LENGTH_SHORT).show();
                                fetchBookingDetailsById(bookingNumber);
                            } else {
                                Toast.makeText(context, "Failed: " + message, Toast.LENGTH_SHORT).show();
                            }
                            myProgressDialog.dismiss();
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(context, "Response Error!", Toast.LENGTH_SHORT).show();
                            myProgressDialog.dismiss();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(context, "Network Error!", Toast.LENGTH_SHORT).show();
                        myProgressDialog.dismiss();
                    }
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("booking_id", bookingId);
                params.put("status", selectedStatus);
                return params;
            }
        };

        RequestQueue queue = AuthQueue.queue(context);
        queue.add(request);
    }
    public void deleteBusDetails(String busId, Context context) {
        String url = BASE_URL + "?api=deletebooking"; // Replace with your actual API endpoint
        myProgressDialog.show();
        StringRequest request = new AuthStringRequest(Request.Method.POST, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try {
                            JSONObject jsonResponse = new JSONObject(response);
                            boolean success = jsonResponse.getBoolean("success");
                            String message = jsonResponse.getString("message");
                            String deletedBusId = jsonResponse.getString("bookingid");
                            // String newStatus = jsonResponse.getString("new_status");

                            if (success) {
                                Toast.makeText(context, "Booking ID: " + deletedBusId + " deleted successfully! ", Toast.LENGTH_SHORT).show();
                                jj_utils.goToHomeActivity(requireContext());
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

        RequestQueue queue = AuthQueue.queue(context);
        queue.add(request);
    }

    private void onDeleteUser() {
        new AlertDialog.Builder(getContext())
                .setTitle("Confirm Delete")
                .setMessage("Are you sure you want to delete this User?")
                .setPositiveButton("Yes", (dialog, which) -> {
//                        Toast.makeText(getContext(), "Bus "+ list.getId(), Toast.LENGTH_SHORT).show();
                    deleteBusDetails(bookingNumber, getContext());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}