package com.techwithus.traveldesk.fragment;

import static com.techwithus.traveldesk.api.Api.BASE_URL;

import androidx.appcompat.app.AlertDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import com.techwithus.traveldesk.master.jj_utils;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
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
import com.android.volley.toolbox.StringRequest;
import com.techwithus.traveldesk.api.AuthQueue;
import com.techwithus.traveldesk.api.SessionManager;
import com.techwithus.traveldesk.api.AuthStringRequest;
import com.google.gson.Gson;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.DateFormatSymbols;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import com.techwithus.traveldesk.R;
import com.techwithus.traveldesk.adapter.BusListAdapterHome;
import com.techwithus.traveldesk.adapter.LatestBookingAdapterNew;
import com.techwithus.traveldesk.api.MyApplication;
import com.techwithus.traveldesk.model.BusList;
import com.techwithus.traveldesk.model.LatestBooking;
import com.techwithus.traveldesk.progressbar.MyProgressbar;

public class HomeFragment extends Fragment implements View.OnClickListener, LatestBookingAdapterNew.OnButtonClickListener, BusListAdapterHome.OnButtonClickListener  {
    private String TAG = "HOME_FRAG";
    private View view;
    private MyProgressbar myProgressDialog;
    private Button addNewBooking,btnShare;
    private RecyclerView recyclerView;
    private LatestBookingAdapterNew adapterNew;

    ColorStateList def;
    TextView item1, item2, item3;
    TextView select;
    CardView cardError;
    List<LatestBooking> mybooking;

    private BusListAdapterHome adapterBus;
    List<BusList> busList;

    public HomeFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        if (null != getActivity())
            if (view == null) {
                view = inflater.inflate(R.layout.fragment_home, container, false);
            }
        return view;
//        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        myProgressDialog = new MyProgressbar(getContext());
        initView();
        // Now you can use navController for navigation
    }


    private void initView() {

        btnShare = view.findViewById(R.id.btnShare);
        item1 = view.findViewById(R.id.item1);
        item2 = view.findViewById(R.id.item2);
        item3 = view.findViewById(R.id.item3);
        cardError = view.findViewById(R.id.cardError);
        select = view.findViewById(R.id.select);
        item1.setOnClickListener(this);
        item2.setOnClickListener(this);
        item3.setOnClickListener(this);
        def = item2.getTextColors();
        addNewBooking = view.findViewById(R.id.addNewBooking);
        recyclerView = view.findViewById(R.id.recycler_latest_booking);
        addNewBooking.setOnClickListener(view1 -> {
//            FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
//            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
//            fragmentTransaction.replace(R.id.fragment_container, new NewAppointmentFragment());
//            fragmentTransaction.addToBackStack(null); // Add to back stack for navigation
//            fragmentTransaction.commit();
            FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            NewAppointmentFragment fragment = new NewAppointmentFragment();
            fragmentTransaction.replace(R.id.fragment_container, fragment);
            fragmentTransaction.addToBackStack(null);
            fragmentTransaction.commit();


        });


        recyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        fetchLatestBookings("Pending");
//        fetchBusList("Pending");
        btnShare.setOnClickListener(v -> {
            showFilterDialog();
        });
        setupShortcuts();

    }

    private void setupShortcuts() {
        SessionManager session = new SessionManager(requireContext());
        TextView greeting = view.findViewById(R.id.homeGreeting);
        if (greeting != null) {
            String name = session.getUserName();
            greeting.setText(name == null || name.trim().isEmpty() ? "Good day" : "Good day, " + name);
        }
        bindShortcut(R.id.tileNewBooking, session.can("bookings"));
        bindShortcut(R.id.tileBuses, session.can("buses"));
        bindShortcut(R.id.tileCustomers, session.can("customers"));
        bindShortcut(R.id.tileUsers, session.can("users"));
    }

    private void showFilterDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Select Month/Year and Status");

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_filter, null);
        builder.setView(dialogView);

        Spinner statusSpinner = dialogView.findViewById(R.id.statusSpinner);
        Spinner monthSpinner = dialogView.findViewById(R.id.monthSpinner);
        Spinner yearSpinner = dialogView.findViewById(R.id.yearSpinner);
        TextView selectedMonthText = dialogView.findViewById(R.id.selectedMonthText);

        String[] statuses = {"Select Status", "Pending", "Confirmed", "Other"};
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, statuses);
        statusSpinner.setAdapter(statusAdapter);

        String[] months = new DateFormatSymbols().getMonths();
        List<String> monthList = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            monthList.add(months[i]);
        }
        ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, monthList);
        monthSpinner.setAdapter(monthAdapter);

        List<String> yearList = new ArrayList<>();
        for (int year = 2024; year <= 2030; year++) {
            yearList.add(String.valueOf(year));
        }
        ArrayAdapter<String> yearAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, yearList);
        yearSpinner.setAdapter(yearAdapter);

        Calendar calendar = Calendar.getInstance();
        int currentMonth = calendar.get(Calendar.MONTH);
        int currentYear = calendar.get(Calendar.YEAR);

        monthSpinner.setSelection(currentMonth);
        yearSpinner.setSelection(yearList.indexOf(String.valueOf(currentYear)));

        AdapterView.OnItemSelectedListener listener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                int selectedMonth = monthSpinner.getSelectedItemPosition() + 1;
                String selectedYear = yearSpinner.getSelectedItem().toString();
                String monthYear = String.format("%s-%02d", selectedYear, selectedMonth);
                selectedMonthText.setText(monthYear);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        };

        monthSpinner.setOnItemSelectedListener(listener);
        yearSpinner.setOnItemSelectedListener(listener);

        builder.setPositiveButton("Submit", null);
        builder.setNegativeButton("Cancel", null);

        AlertDialog dialog = builder.create();
        dialog.setCanceledOnTouchOutside(false);

        dialog.setOnShowListener(dialogInterface -> {
            Button submitButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            submitButton.setOnClickListener(view -> {
                String selectedStatus = statusSpinner.getSelectedItem().toString();

                if (selectedStatus.equals("Select Status")) {
                    Toast.makeText(getContext(), "Please select a valid status", Toast.LENGTH_SHORT).show();
                    return;
                }

                String selectedMonthYear = selectedMonthText.getText().toString();

                fetchMonthlyShareData(selectedMonthYear, selectedStatus);
                try {
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("month_year", selectedMonthYear);
                    jsonObject.put("status", selectedStatus);
                    Log.d(TAG + "-JSON_OUTPUT", jsonObject.toString());
                    dialog.dismiss();
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            });
        });

        dialog.show();
    }

    private void bindShortcut(int viewId, boolean allowed) {
        View tile = view.findViewById(viewId);
        if (tile == null) {
            return;
        }
        tile.setVisibility(allowed ? View.VISIBLE : View.GONE);
        if (!allowed) {
            return;
        }
        tile.setOnClickListener(v -> openShortcut(viewId));
    }

    private void openShortcut(int viewId) {
        if (getActivity() == null) {
            return;
        }
        Fragment destination;
        if (viewId == R.id.tileBuses) {
            destination = new BusEntryFragment();
        } else if (viewId == R.id.tileCustomers) {
            destination = new CustomersFragment();
        } else if (viewId == R.id.tileUsers) {
            destination = new UserregsitrationFragment();
        } else {
            destination = new NewAppointmentFragment();
        }
        getActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, destination)
                .addToBackStack(null)
                .commit();
    }

    private void fetchMonthlyShareData(String monthYear,String status) {
        myProgressDialog.show();

        String url = BASE_URL + "?api=sharemonthdata&month_year=" + monthYear + "&status="+status;

        StringRequest stringRequest = new AuthStringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        JSONObject res = jsonObject.getJSONObject("Response");

                        String message = res.getString("Message");
                        String success = res.getString("Success");

                        if (success.equals("1")) {
                            JSONObject bookingsGrouped = res.getJSONObject("Bookings");

                            StringBuilder finalOutput = new StringBuilder("TWU TravelDesk\n\n");

                            Iterator<String> keys = bookingsGrouped.keys();
                            while (keys.hasNext()) {
                                String busNumber = keys.next(); // Example: "3297"
                                finalOutput.append("*🚍").append(busNumber+"*").append("\n");

                                JSONArray bookingsArray = bookingsGrouped.getJSONArray(busNumber);
                                for (int i = 0; i < bookingsArray.length(); i++) {
                                    JSONObject booking = bookingsArray.getJSONObject(i);

                                    String fromDate = booking.getString("from_date"); // 2025-04-07
                                    String formattedDate = jj_utils.formatDate(fromDate); // Convert to dd.MM.yy

                                    String from = booking.getString("from_address");
                                    String to = booking.getString("to_address");
//                                    String busType = booking.getString("bus_type");
//                                    // Extract the text inside parentheses
//                                    String insideParentheses = busType.replaceAll(".*\\((.*?)\\).*", "$1");
//
//                                    // Check for AC or Non-AC based on content inside parentheses
//                                    String acType = insideParentheses.toLowerCase().contains("ac") ?
//                                            (insideParentheses.toLowerCase().contains("non-ac") ? "Non-AC" : "AC")
//                                            : "";
//                                    finalOutput.append(formattedDate)
//                                            .append(" ")
//                                            .append("*"+from+"*")
//                                            .append(" - ")
//                                            .append("*"+to+"*")
//                                            .append(" (")
//                                            .append(acType)
//                                            .append(")\n");
                                    String busType = booking.getString("bus_type");

                                    // Extract text inside parentheses
                                    String insideParentheses = busType.replaceAll(".*\\((.*?)\\).*", "$1").toLowerCase();

                                    // Determine if it's AC (but not Non-AC)
                                    String acType = (insideParentheses.contains("ac") && !insideParentheses.contains("non-ac")) ? "AC" : "";

                                    finalOutput.append(formattedDate)
                                            .append(" ")
                                            .append("*").append(from).append("*")
                                            .append(" - ")
                                            .append("*").append(to).append("*");

                                    if (!acType.isEmpty()) {
                                        finalOutput.append(" (").append(acType).append(")");
                                    }

                                    finalOutput.append("\n");

                                }

                                finalOutput.append("\n");
                            }

                            jj_utils.shareViaWhatsApp(getActivity(), String.valueOf(finalOutput));
                            // Use the finalOutput (e.g. show in TextView or share)
                            Log.d(TAG+"-FORMATED_DATA", "Formatted Monthly Bookings:\n" + finalOutput);
//                            tvFormattedBookings.setText(finalOutput.toString()); // Optional

                        } else {
                            Toast.makeText(getContext(), "No Data Found", Toast.LENGTH_SHORT).show();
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




    private void fetchLatestBookings(String status) {
        myProgressDialog.show();
        StringRequest stringRequest = new AuthStringRequest(Request.Method.POST, BASE_URL + "?api=latestbooking",
                response -> {
                    if (response != null) {
                        try {
                            JSONObject jsono = new JSONObject(response);
                            Log.d(TAG + "-MY_BOOKINGS", new Gson().toJson(jsono));
                            JSONObject JSONObject = jsono.getJSONObject("Response");
                            String message = JSONObject.getString("Message");
                            String success = JSONObject.getString("Success");

                            mybooking = new ArrayList<>();
                            if (success.equals("1")) {
                                JSONArray bookingData = JSONObject.getJSONArray("LatestBookings");
                                Log.d(TAG + "_COUNT", String.valueOf(bookingData.length()));
                                for (int i = 0; i < bookingData.length(); i++) {
                                    JSONObject c = bookingData.getJSONObject(i);
                                    String id = c.getString("id");
                                    String bookingID = c.getString("BookingID");
                                    String customerName = c.getString("CustomerName");
                                    String mobile = c.getString("Mobile");
                                    String fromAddress = c.getString("from_address");
                                    String toAddress = c.getString("to_address");
                                    String fromDate = c.getString("from_date");
                                    String busType = c.getString("bus_type");
                                    String BusNumber = c.getString("BusNumber");
                                    String sessionTime = c.getString("session_time");
                                    String totalDistance = c.getString("total_running_distance");
                                    String askingAmount = c.getString("asking_amount");
                                    String s = c.getString("status");

                                    mybooking.add(new LatestBooking(
                                            id, bookingID, customerName, mobile, fromAddress, toAddress,
                                            fromDate, busType, sessionTime, totalDistance, askingAmount, s, BusNumber
                                    ));
                                }

                                adapterNew = new LatestBookingAdapterNew(getContext(), mybooking, HomeFragment.this);
                                recyclerView.setAdapter(adapterNew);
                                Log.d(TAG + "_COUNT", String.valueOf(bookingData.length()));
                                if (bookingData.length() >= 0) {
                                    recyclerView.setVisibility(View.VISIBLE);
                                    cardError.setVisibility(View.GONE);
                                } else {
                                    cardError.setVisibility(View.VISIBLE);
                                    recyclerView.setVisibility(View.GONE);
                                }
                            } else {
                                cardError.setVisibility(View.VISIBLE);
                                recyclerView.setVisibility(View.GONE);
                            }
                            myProgressDialog.dismiss();
                        } catch (JSONException e) {
                            myProgressDialog.dismiss();
                            e.printStackTrace();
                            Log.d(TAG + "-MY_BOOKINGS", "JSONException: " + e.getMessage());
                        }

                    } else {
                        Log.e("JSON Data", "JSON data error!");
                        Log.d(TAG + "-MY_BOOKINGS", " JSON data error!");
                        myProgressDialog.dismiss();
                    }

                },
                error -> {
                    Log.e("JSON_Data1", "JSON data error! " + error.getMessage());
                    Log.d(TAG + "-MY_BOOKINGS", " error!" + error.getMessage());
                    myProgressDialog.dismiss();
                }) {

            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("status", status);
                return params;
            }
        };
        MyApplication.getInstance(getContext()).addToRequestQueue(stringRequest);
    }


    private void fetchBusList(String status) {
        myProgressDialog.show();
        StringRequest stringRequest = new AuthStringRequest(Request.Method.POST, BASE_URL + "?api=getbuslist",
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

                                adapterBus = new BusListAdapterHome(getContext(), busList, HomeFragment.this,status);
                                recyclerView.setAdapter(adapterBus);
                                Log.d(TAG + "_BUS_LIST", new Gson().toJson(busList));
                                if (busData.length() > 0) {
                                    recyclerView.setVisibility(View.VISIBLE);
                                    cardError.setVisibility(View.GONE);
                                } else {
                                    cardError.setVisibility(View.VISIBLE);
                                    recyclerView.setVisibility(View.GONE);
                                }
                            } else {
                                cardError.setVisibility(View.VISIBLE);
                                recyclerView.setVisibility(View.GONE);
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
    public void onClick(View view) {
        int size = item1.getWidth(); // Get width of a single tab

        if (view.getId() == R.id.item1) {
            select.animate().x(0).setDuration(100); // Move to first tab
            item1.setTextColor(Color.WHITE);
            item2.setTextColor(def);
            item3.setTextColor(def);
            item2.setTextColor(Color.BLACK);
            item3.setTextColor(Color.BLACK);
            fetchLatestBookings("Pending");
//            fetchBusList("Pending");
        } else if (view.getId() == R.id.item2) {
            select.animate().x(size).setDuration(100); // Move to second tab
            item1.setTextColor(def);
            item2.setTextColor(Color.WHITE);
            item3.setTextColor(def);
            item1.setTextColor(Color.BLACK);
            item3.setTextColor(Color.BLACK);
            fetchLatestBookings("Confirmed");
//            fetchBusList("Confirmed");
        } else if (view.getId() == R.id.item3) {
            select.animate().x(size * 2).setDuration(100); // Move to third tab
            item1.setTextColor(def);
            item2.setTextColor(def);
            item3.setTextColor(Color.WHITE);
            item1.setTextColor(Color.BLACK);
            item2.setTextColor(Color.BLACK);
            fetchLatestBookings("Other");
//            fetchBusList("Other");
        }
    }

    @Override
    public void onClickStatus(LatestBooking list, String isFrom) {
        if (isFrom.equals("Status")) {
            showStatusDialog(list.getBookingID(), list.getStatus());
        } else if (isFrom.equals("View")) {
            FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            BookingDetailsFragment fragment = new BookingDetailsFragment();

            String bookingId = list.getId();

            if (bookingId != null) {
                Bundle args = new Bundle();
                args.putString("bookingNumber", bookingId);
                fragment.setArguments(args);
            }

            fragmentTransaction.replace(R.id.fragment_container, fragment);
            fragmentTransaction.addToBackStack(null);
            fragmentTransaction.commit();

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
        }  else if (currentStatus.equalsIgnoreCase("Completed")) {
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
                updateBookingStatus(bookingId, selectedStatus, getContext(), this);
            }
        });

        // Set the Cancel button
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        // Show the dialog
        builder.show();
    }

    public void updateBookingStatus(String bookingId, String selectedStatus, Context context, HomeFragment fragment) {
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
                                fragment.refreshFragment();  // Refresh HomeFragment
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

    public void refreshFragment() {
        FragmentManager fragmentManager = requireActivity().getSupportFragmentManager();
        fragmentManager.beginTransaction()
                .replace(R.id.fragment_container, new HomeFragment()) // Replace with your actual Fragment ID
                .commit();
    }

    @Override
    public void onClickBusDetails(BusList db_cd__crops, String isFrom) {

    }

//    @Override
//    public void onResume() {
//        super.onResume();
//        refreshFragment();
//    }


}