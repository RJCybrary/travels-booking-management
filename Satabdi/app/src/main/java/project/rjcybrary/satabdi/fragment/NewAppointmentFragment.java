package project.rjcybrary.satabdi.fragment;

import static project.rjcybrary.satabdi.api.Api.BASE_URL;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.textfield.TextInputEditText;
import com.google.gson.Gson;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import cn.pedant.SweetAlert.SweetAlertDialog;
import project.rjcybrary.satabdi.HomeActivity;
import project.rjcybrary.satabdi.R;
import project.rjcybrary.satabdi.api.MyApplication;
import project.rjcybrary.satabdi.api.SessionManager;
import project.rjcybrary.satabdi.master.ApiMaster;
import project.rjcybrary.satabdi.master.jj_utils;
import project.rjcybrary.satabdi.model.PaymentDetail;
import project.rjcybrary.satabdi.progressbar.MyProgressbar;

public class NewAppointmentFragment extends Fragment {

    private String TAG = "NEW_APP_FRAG";
    private View view;
    private MyProgressbar myProgressDialog;
    private SessionManager sessionManager;
    private TextInputEditText longTextEditor;
    private Button bookAppointment, updateAppointment;
    private EditText editTextBookingDate, editTextSession, et_from_city,
            et_to_city, et_kilometer, et_total_amount, et_advance_amount, et_customer, et_mobile, et_address;
    private Calendar calendarFromDate, calendarToDate;
    private TextView tvTitle;

    private Spinner spinnerRunningTpe, spinnerBusType;
    private ArrayList<String> running_type, bus_type_list = new ArrayList<>();
    private HashMap<String, String> runningTypeMap, busTypeMap = new HashMap<>(); // Store ID and type

    private Spinner spinnerPaymentMethod;
    private String bookingNumber, booking_id, selectedBusType;
    private ArrayList<String> paymentMethods;
    ArrayList<PaymentDetail> paymentList;
    ArrayAdapter<String> adapterBusType;

    public NewAppointmentFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        if (null != getActivity())
            if (view == null) {
                view = inflater.inflate(R.layout.fragment_new_appointment, container, false);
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
        editTextBookingDate = view.findViewById(R.id.editTextFromDate);
        spinnerBusType = view.findViewById(R.id.spinnerBusType);
        editTextSession = view.findViewById(R.id.editTextSession);
        et_from_city = view.findViewById(R.id.et_from_city);
        et_to_city = view.findViewById(R.id.et_to_city);
        et_kilometer = view.findViewById(R.id.et_kilometer);
        et_total_amount = view.findViewById(R.id.et_total_amount);
        et_advance_amount = view.findViewById(R.id.et_advance_amount);
        et_customer = view.findViewById(R.id.et_customer);
        et_mobile = view.findViewById(R.id.et_mobile);
        et_address = view.findViewById(R.id.et_address);
        longTextEditor = view.findViewById(R.id.longTextEditor);
        bookAppointment = view.findViewById(R.id.bookAppointment);
        spinnerRunningTpe = view.findViewById(R.id.spinner_running_type);
        spinnerPaymentMethod = view.findViewById(R.id.spinner_payment_method);
        updateAppointment = view.findViewById(R.id.updateAppointment);
        tvTitle = view.findViewById(R.id.tvTitle);

        running_type = new ArrayList<>();
        runningTypeMap = new HashMap<>();


        calendarFromDate = Calendar.getInstance();
        calendarToDate = Calendar.getInstance();
        // Set onClickListeners to open date picker
        editTextBookingDate.setOnClickListener(v -> openDatePicker(true));

        fetchRunningTypeData();
        fetchBusListData();
        // Step 1: Create a mapping of user-friendly names to ENUM values
        Map<String, String> paymentEnumMap = new HashMap<>();
        paymentEnumMap.put("Cash Payment", "Cash");
        paymentEnumMap.put("Online Payment (UPI, Digital Payment, etc.)", "Online");

// Step 2: Initialize and Populate Spinner
        paymentMethods = new ArrayList<>();
        paymentMethods.add("Select Payment Method");
        paymentMethods.addAll(paymentEnumMap.keySet()); // Add keys from the map

        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(),
                android.R.layout.simple_spinner_item, paymentMethods);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPaymentMethod.setAdapter(adapter);

// Step 3: Handle Selection and Get ENUM Value
        spinnerPaymentMethod.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedPayment = parent.getItemAtPosition(position).toString();

                // Get the corresponding ENUM value
                String selectedPaymentEnum = paymentEnumMap.get(selectedPayment);

                if (selectedPaymentEnum != null) {
                    Toast.makeText(getContext(), "Selected: " + selectedPaymentEnum, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        // Show or hide the button based on bookingId
        if (bookingNumber == null) {
            updateAppointment.setVisibility(View.GONE); // Hide
            bookAppointment.setVisibility(View.VISIBLE); // Show
            tvTitle.setText("New Booking");
        } else {
            updateAppointment.setVisibility(View.VISIBLE); // Show
            bookAppointment.setVisibility(View.GONE); // Hide
            tvTitle.setText("Update Booking");
            fetchBookingDetailsById(bookingNumber);
        }


        bookAppointment.setOnClickListener(view -> {
            if (validateInputs()) {
                try {
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("from_date", editTextBookingDate.getText().toString());
                    jsonObject.put("session", editTextSession.getText().toString());
                    jsonObject.put("from_city", et_from_city.getText().toString());
                    jsonObject.put("to_city", et_to_city.getText().toString());
                    jsonObject.put("kilometer", et_kilometer.getText().toString());
                    jsonObject.put("total_amount", et_total_amount.getText().toString());
                    jsonObject.put("advance_amount", et_advance_amount.getText().toString());
                    jsonObject.put("customer_name", et_customer.getText().toString());
                    jsonObject.put("mobile", et_mobile.getText().toString());
                    jsonObject.put("address", et_address.getText().toString());
                    jsonObject.put("notes", longTextEditor.getText().toString());

                    // Get Spinner Selected Values
                    String selectedRunningType = spinnerRunningTpe.getSelectedItem().toString();
                    // Sending to API
                    String selectedPayment = spinnerPaymentMethod.getSelectedItem().toString();
                    // Sending to API
                    String selectedBusType = spinnerBusType.getSelectedItem().toString();

                    jsonObject.put("bus_type", selectedBusType);
                    // Get selected IDs
                    String selectedRunningTypeId = runningTypeMap.get(selectedRunningType);
                    String selectedPaymentEnum = paymentEnumMap.get(selectedPayment);
//                    jsonObject.put("selected_running_type", selectedRunningTypeId);
                    jsonObject.put("selected_payment_method", selectedPaymentEnum);
                    jsonObject.put("booked_by", sessionManager.getUserId());


                    // Send Data to API
                    sendBookingRequest(jsonObject);

                    // JSON Output
                    Log.d("JSON_DATA", jsonObject.toString());
//                    Toast.makeText(getContext(), "Booking Confirmed!", Toast.LENGTH_SHORT).show();
                } catch (JSONException e) {
                    e.printStackTrace();
                    Toast.makeText(getContext(), "Error generating JSON!", Toast.LENGTH_SHORT).show();
                }
            }
        });

        updateAppointment.setOnClickListener(view1 -> {
            if (validateInputs()) {
                try {
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("bookingNumber", bookingNumber);
                    jsonObject.put("from_date", editTextBookingDate.getText().toString());
                    jsonObject.put("session", editTextSession.getText().toString());
                    jsonObject.put("from_city", et_from_city.getText().toString());
                    jsonObject.put("to_city", et_to_city.getText().toString());
                    jsonObject.put("kilometer", et_kilometer.getText().toString());
                    jsonObject.put("total_amount", et_total_amount.getText().toString());
                    jsonObject.put("advance_amount", et_advance_amount.getText().toString());
                    jsonObject.put("customer_name", et_customer.getText().toString());
                    jsonObject.put("mobile", et_mobile.getText().toString());
                    jsonObject.put("address", et_address.getText().toString());
                    jsonObject.put("notes", longTextEditor.getText().toString());
                    // Sending to API
                    String selectedPayment = spinnerPaymentMethod.getSelectedItem().toString();
                    // Sending to API
                    String selectedBusType = spinnerBusType.getSelectedItem().toString();

                    jsonObject.put("bus_type", selectedBusType);
                    String selectedPaymentEnum = paymentEnumMap.get(selectedPayment);
                    jsonObject.put("selected_payment_method", selectedPaymentEnum);
                    jsonObject.put("booked_by", sessionManager.getUserId());


                    // Send Data to API
                    updateBookingRequest(jsonObject);

                    // JSON Output
                    Log.d(TAG + "-JSON_UPD", jsonObject.toString());
//                    Toast.makeText(getContext(), "Booking Confirmed!", Toast.LENGTH_SHORT).show();
                } catch (JSONException e) {
                    e.printStackTrace();
                    Toast.makeText(getContext(), "Error generating JSON!", Toast.LENGTH_SHORT).show();
                }
            }
        });

    }

    private void fetchBookingDetailsById(String bookingNumber) {
        Map<String, String> params = new HashMap<>();
        params.put("booking_id", bookingNumber);

        ApiMaster.calGetApi(
                getContext(),
                "getdetailsbyid",
                params,
                response -> {
                    try {
                        JSONObject res = response.getJSONObject("Response");
                        double totalPaid = 0.00;
                        String message = res.getString("Message");
                        String success = res.getString("Success");

                        if (success.equals("1")) {
                            JSONObject booking = res.getJSONObject("BookingDetails");
                            // Use your booking data here
                            booking_id = booking.getString("booking_id");
                            String fromAddress = booking.getString("from_address");
                            String toAddress = booking.getString("to_address");
                            selectedBusType = booking.getString("bus_type");
                            String originalDate = booking.getString("from_date");
                            tvTitle.setText("Update Booking:- " + booking_id);
                            String from_date = jj_utils.convertDatFormat(originalDate);

                            String session_time = booking.getString("session_time");
                            String askingAmount = booking.getString("asking_amount");
                            String total_running_distance = booking.getString("total_running_distance");
                            String other_remark = booking.getString("other_remark");
                            String booked_by = booking.getString("booked_by");
                            String username = booking.getString("username");
                            String status = booking.getString("status");
                            String customer_id = booking.getString("customer_id");
                            String customername = booking.getString("customername");
                            String mobile_number = booking.getString("mobile_number");
                            String cusAddress = booking.getString("address");
                            Log.d(TAG + "-Booking_DTL", new Gson().toJson(booking));
//                            tvBookingId.setText("Booking Id:- " + booking_id);
                            et_from_city.setText(fromAddress);
                            et_to_city.setText(toAddress);
                            spinnerBusType.setTag(selectedBusType);
                            editTextBookingDate.setText(from_date);
                            editTextSession.setText(session_time);
                            et_kilometer.setText(total_running_distance);
                            et_total_amount.setText(askingAmount);
                            et_customer.setText(customername);
                            et_mobile.setText(mobile_number);
                            et_address.setText(cusAddress);
                            longTextEditor.setText(other_remark);

                            Log.d(TAG + "-BUS_TYPE", selectedBusType);
                            // Save selected busType as class variable

                            fetchBusListData();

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

                            // Do something with paymentList
                            Log.d(TAG, "Total payments: " + paymentList.size());
                            for (PaymentDetail detail : paymentList) {
                                Log.d(TAG, "Payment: ₹" + detail.getPaymentReceived() + " via " + detail.getPaymentMethod());
                            }
                            Log.d("BOOKING_API", "Booking ID: " + booking.getString("booking_id"));
                        } else {
                            Toast.makeText(getContext(), "No Booking Found", Toast.LENGTH_SHORT).show();
                        }

                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> {
                    Log.e("BOOKING_API", "Error: " + error.getMessage());
                    Toast.makeText(getContext(), "API Error", Toast.LENGTH_SHORT).show();
                }
        );


    }


    private void fetchBookingDetailsByIdOLd(String bookingNumber) {
        myProgressDialog.show();

        String url = BASE_URL + "?api=getdetailsbyid&booking_id=" + bookingNumber;

        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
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
                            selectedBusType = booking.getString("bus_type");
                            String originalDate = booking.getString("from_date");
                            tvTitle.setText("Update Booking:- " + booking_id);
                            String from_date = jj_utils.convertDatFormat(originalDate);

                            String session_time = booking.getString("session_time");
                            String askingAmount = booking.getString("asking_amount");
                            String total_running_distance = booking.getString("total_running_distance");
                            String other_remark = booking.getString("other_remark");
                            String booked_by = booking.getString("booked_by");
                            String username = booking.getString("username");
                            String status = booking.getString("status");
                            String customer_id = booking.getString("customer_id");
                            String customername = booking.getString("customername");
                            String mobile_number = booking.getString("mobile_number");
                            String cusAddress = booking.getString("address");
                            Log.d(TAG + "-Booking_DTL", new Gson().toJson(booking));
//                            tvBookingId.setText("Booking Id:- " + booking_id);
                            et_from_city.setText(fromAddress);
                            et_to_city.setText(toAddress);
                            spinnerBusType.setTag(selectedBusType);
                            editTextBookingDate.setText(from_date);
                            editTextSession.setText(session_time);
                            et_kilometer.setText(total_running_distance);
                            et_total_amount.setText(askingAmount);
                            et_customer.setText(customername);
                            et_mobile.setText(mobile_number);
                            et_address.setText(cusAddress);
                            longTextEditor.setText(other_remark);

                            Log.d(TAG + "-BUS_TYPE", selectedBusType);
                            // Save selected busType as class variable

                            fetchBusListData();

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

                            // Do something with paymentList
                            Log.d(TAG, "Total payments: " + paymentList.size());
                            for (PaymentDetail detail : paymentList) {
                                Log.d(TAG, "Payment: ₹" + detail.getPaymentReceived() + " via " + detail.getPaymentMethod());
                            }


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

    private void fetchRunningTypeData() {
        String url = BASE_URL + "?api=getrunningtype";

        RequestQueue requestQueue = Volley.newRequestQueue(getContext());
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONObject responseObject = response.getJSONObject("Response");

                        if (responseObject.getInt("Success") == 1) {
                            JSONArray invoiceList = responseObject.getJSONArray("InvoiceList");
                            running_type.add("Select Running Type");

                            for (int i = 0; i < invoiceList.length(); i++) {
                                JSONObject item = invoiceList.getJSONObject(i);
                                String id = item.getString("id");
                                String type = item.getString("type");
                                running_type.add(type);
                                runningTypeMap.put(type, id); // Store id with type as key
                            }

                            // Populate Spinner
                            ArrayAdapter<String> adapter = new ArrayAdapter<>(getActivity(),
                                    android.R.layout.simple_spinner_item, running_type);
                            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                            spinnerRunningTpe.setAdapter(adapter);

                            // Handle selection
                            spinnerRunningTpe.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                                @Override
                                public void onItemSelected(AdapterView<?> parent, android.view.View view, int position, long id) {
                                    String selectedType = parent.getItemAtPosition(position).toString();

                                    // Get selected ID from map
                                    String selectedId = runningTypeMap.get(selectedType);

                                    if (selectedId != null) {
                                        Toast.makeText(getContext(), "Selected ID: " + selectedId, Toast.LENGTH_SHORT).show();
                                    }
                                }

                                @Override
                                public void onNothingSelected(AdapterView<?> parent) {
                                }
                            });

                        } else {
                            Toast.makeText(getContext(), "No data found!", Toast.LENGTH_SHORT).show();
                        }

                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(getContext(), "Error parsing data!", Toast.LENGTH_SHORT).show();
                    }
                }, error -> {
            Toast.makeText(getContext(), "API Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
        });

        requestQueue.add(jsonObjectRequest);
    }

    private void fetchBusListData() {
        String url = BASE_URL + "?api=getbuslist";

        // Ensure lists/maps are initialized to prevent NullPointerException
        if (bus_type_list == null) {
            bus_type_list = new ArrayList<>();
        }
        if (busTypeMap == null) {
            busTypeMap = new HashMap<>();
        }

        RequestQueue requestQueue = Volley.newRequestQueue(getContext());
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONObject responseObject = response.getJSONObject("Response");

                        if (responseObject.getInt("Success") == 1) {
                            JSONArray invoiceList = responseObject.getJSONArray("BusList");
                            bus_type_list.clear();  // Clear old data before adding new
                            bus_type_list.add("Select Bus Type");

                            for (int i = 0; i < invoiceList.length(); i++) {
                                JSONObject item = invoiceList.getJSONObject(i);
                                String id = item.getString("id");
                                String busNumber = item.getString("bus_number");
                                String bustype = item.getString("bustype");
                                String buscapacity = item.getString("buscapacity");

                                // Extract last 4 digits of bus number safely
                                String onlyNumber = busNumber.length() >= 4 ?
                                        busNumber.substring(busNumber.length() - 4) : busNumber;

                                String bus_type = onlyNumber + " (" + buscapacity + "-" + bustype + ") ";
                                bus_type_list.add(bus_type);
                                busTypeMap.put(bus_type, id); // Store ID with type as key
                            }

                            // Populate Spinner
                            adapterBusType = new ArrayAdapter<>(getActivity(),
                                    android.R.layout.simple_spinner_item, bus_type_list);
                            adapterBusType.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                            spinnerBusType.setAdapter(adapterBusType);


                            // Now set selection after adapter is initialized
                            if (selectedBusType != null) {
                                for (int i = 0; i < adapterBusType.getCount(); i++) {
                                    String item = adapterBusType.getItem(i);
                                    if (item != null && item.contains(selectedBusType.trim())) {
                                        spinnerBusType.setSelection(i);
                                        Log.d(TAG, "Matching against spinner item: " + item);
                                        break;
                                    }
                                }
                            }


                            // Handle selection
                            spinnerBusType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                                @Override
                                public void onItemSelected(AdapterView<?> parent, android.view.View view, int position, long id) {
                                    String selectedType = parent.getItemAtPosition(position).toString();

                                    // Get selected ID from map
                                    String selectedId = busTypeMap.get(selectedType);

                                    if (selectedId != null) {
//                                        Toast.makeText(getContext(), "Selected ID: " + selectedId, Toast.LENGTH_SHORT).show();
                                    }
                                }

                                @Override
                                public void onNothingSelected(AdapterView<?> parent) {
                                }
                            });

                        } else {
                            Toast.makeText(getContext(), "No data found!", Toast.LENGTH_SHORT).show();
                        }

                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(getContext(), "Error parsing data!", Toast.LENGTH_SHORT).show();
                    }
                }, error -> {
            Toast.makeText(getContext(), "API Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
        });

        requestQueue.add(jsonObjectRequest);
    }

    private void openDatePicker(boolean isFromDate) {
        Calendar selectedCalendar = isFromDate ? calendarFromDate : calendarToDate;

        new DatePickerDialog(getContext(), (view, year, month, dayOfMonth) -> {
            selectedCalendar.set(Calendar.YEAR, year);
            selectedCalendar.set(Calendar.MONTH, month);
            selectedCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);

            SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
            if (isFromDate) {
                editTextBookingDate.setText(dateFormat.format(selectedCalendar.getTime()));
                calendarToDate.setTime(selectedCalendar.getTime()); // Set the "To Date" minimum to the selected "From Date"
            }
        }, selectedCalendar.get(Calendar.YEAR), selectedCalendar.get(Calendar.MONTH), selectedCalendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    // Function to Validate All Inputs
    private boolean validateInputs() {
        if (editTextBookingDate.getText().toString().trim().isEmpty()) {
            editTextBookingDate.setError("Select From Date");
            editTextBookingDate.requestFocus();
            return false;
        }
        if (editTextSession.getText().toString().trim().isEmpty()) {
            editTextSession.setError("Select Session");
            editTextSession.requestFocus();
            return false;
        }
        if (et_from_city.getText().toString().trim().isEmpty()) {
            et_from_city.setError("Enter From City");
            et_from_city.requestFocus();
            return false;
        }
        if (et_to_city.getText().toString().trim().isEmpty()) {
            et_to_city.setError("Enter To City");
            et_to_city.requestFocus();
            return false;
        }

        if (et_kilometer.getText().toString().trim().isEmpty()) {
            et_kilometer.setError("Enter Approx KM");
            et_kilometer.requestFocus();
            return false;
        }
        if (et_total_amount.getText().toString().trim().isEmpty()) {
            et_total_amount.setError("Enter Total Amount");
            et_total_amount.requestFocus();
            return false;
        }

        if (et_customer.getText().toString().trim().isEmpty()) {
            et_customer.setError("Enter Customer Name");
            et_customer.requestFocus();
            return false;
        }
        if (et_mobile.getText().toString().trim().isEmpty()) {
            et_mobile.setError("Enter Mobile Number");
            et_mobile.requestFocus();
            return false;
        }
        if (et_address.getText().toString().trim().isEmpty()) {
            et_address.setError("Enter Address");
            et_address.requestFocus();
            return false;
        }

        // Validate spinner_payment_method
        if (spinnerBusType.getSelectedItemPosition() == 0) {
            Toast.makeText(getContext(), "Please Bus Type", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void sendBookingRequest(JSONObject jsonObject) {
        String url = BASE_URL + "?api=newbooking"; // Ensure correct API endpoint
        Log.d(TAG + "_API_URL", "Requesting: " + url);
        myProgressDialog.show();

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, url, jsonObject,
                response -> {
                    try {
                        Log.d(TAG + "_RESPONSE", "API Response: " + response.toString());

                        boolean success = response.getInt("Success") == 1;
                        String message = response.getString("Message");

                        if (success) {
                            String bookingID = response.getString("BookingID");
                            int customerID = response.optInt("CustomerID", -1);
                            int paymentID = response.optInt("PaymentID", -1);

                            new SweetAlertDialog(getContext(), SweetAlertDialog.SUCCESS_TYPE)
                                    .setTitleText("Booking Confirmed!")
                                    .setContentText("Your booking has been successfully created.\nBooking ID: " + bookingID)
                                    .setConfirmText("OK")
                                    .setConfirmClickListener(sDialog -> {
                                        sDialog.dismiss();
                                        Intent intent = new Intent(getContext(), HomeActivity.class);
                                        intent.putExtra("bookingID", bookingID);
                                        intent.putExtra("customerID", customerID);
                                        intent.putExtra("paymentID", paymentID);
                                        startActivity(intent);
                                    })
                                    .show();
                            Toast.makeText(getContext(), "Booking Confirmed: " + bookingID, Toast.LENGTH_LONG).show();
                        } else {
                            showErrorDialog("Booking Failed!", message);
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

    private void updateBookingRequest(JSONObject jsonObject) {
        String url = BASE_URL + "?api=updatebooking"; // ✅ Update your endpoint to 'updatebooking'
        Log.d(TAG + "_API_URL", "Requesting: " + url);
        myProgressDialog.show();

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, url, jsonObject,
                response -> {
                    try {
                        Log.d(TAG + "_RESPONSE", "API Response: " + response.toString());

                        boolean success = response.getInt("Success") == 1;
                        String message = response.getString("Message");

                        if (success) {
                            String bookingID = response.optString("BookingID", bookingNumber); // fallback to current ID
                            int customerID = response.optInt("CustomerID", -1);
                            int paymentID = response.optInt("PaymentID", -1);

                            new SweetAlertDialog(getContext(), SweetAlertDialog.SUCCESS_TYPE)
                                    .setTitleText("Booking Updated!")
                                    .setContentText("Booking successfully updated.\nBooking ID: " + bookingID)
                                    .setConfirmText("OK")
                                    .setConfirmClickListener(sDialog -> {
                                        sDialog.dismiss();
                                        jj_utils.goToHomeActivity(requireContext());
                                    })
                                    .show();

                            Toast.makeText(getContext(), "Booking Updated: " + bookingID, Toast.LENGTH_LONG).show();
                        } else {
                            showErrorDialog("Update Failed!", message);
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

    private void showErrorDialog(String title, String message) {
        new SweetAlertDialog(getContext(), SweetAlertDialog.ERROR_TYPE)
                .setTitleText(title)
                .setContentText(message)
                .setConfirmText("OK")
                .setConfirmClickListener(SweetAlertDialog::dismissWithAnimation)
                .show();
        Toast.makeText(getContext(), message, Toast.LENGTH_LONG).show();
    }


}