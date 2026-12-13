package com.techwithus.traveldesk.adapter;

import static com.techwithus.traveldesk.api.Api.BASE_URL;

import android.app.Activity;
import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.google.gson.Gson;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.techwithus.traveldesk.R;
import com.techwithus.traveldesk.api.AuthStringRequest;
import com.techwithus.traveldesk.api.MyApplication;
import com.techwithus.traveldesk.model.BusList;
import com.techwithus.traveldesk.model.LatestBooking;

public class BusListAdapterHome extends RecyclerView.Adapter<BusListAdapterHome.ViewHolder> {
    private List<BusList> busLists;
    private Context mContext;
    private int selectedPos = RecyclerView.NO_POSITION;
    private Activity activity;
    List<LatestBooking> mybooking;
    private LatestBookingAdapterNew adapterNew;
    private String TAG = "HOME_ADAPTER";
    String status;
    public interface OnButtonClickListener {
        public void onClickBusDetails(BusList db_cd__crops,String isFrom);
    }

    public BusListAdapterHome.OnButtonClickListener mListener;

    public BusListAdapterHome(Context context, List<BusList> list, BusListAdapterHome.OnButtonClickListener listener,String status) {
        this.busLists = list;
        this.mContext = context;
        this.mListener = listener;
        this.status = status;
        activity = (Activity) context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.adapter_bus_list_for_home, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BusList busListFinal = busLists.get(position);

        holder.tvBusName.setText(busListFinal.getBusName() + " - " +  busListFinal.getBusOnlyNumber()+ "\n ( " + busListFinal.getBusType() + " ) " );

        View.OnClickListener clickListener = new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (mListener != null)
                    mListener.onClickBusDetails(busListFinal,"Update");
            }
        };
        holder.card_view_item.setOnClickListener(clickListener);
        fetchLatestBookings(holder,status,busListFinal.getBusOnlyNumber());


    }

    @Override
    public int getItemCount() {
        return (busLists != null) ? busLists.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvBusName;
        CardView card_view_item,cardError;
        RecyclerView recyclerView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBusName = itemView.findViewById(R.id.tvBusName);
            card_view_item = itemView.findViewById(R.id.card_view_item);
            cardError = itemView.findViewById(R.id.cardError);
            recyclerView = itemView.findViewById(R.id.recyclerView);

        }
    }
    private void fetchLatestBookings(ViewHolder holder, String status,String busnumber) {
        StringRequest stringRequest = new AuthStringRequest(Request.Method.POST, BASE_URL + "?api=latestbookingnew&status="+status+"&bus_number="+busnumber,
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

                                adapterNew = new LatestBookingAdapterNew(mContext, mybooking, (LatestBookingAdapterNew.OnButtonClickListener) activity);
                                holder.recyclerView.setAdapter(adapterNew);
                                Log.d(TAG + "_COUNT", String.valueOf(bookingData.length()));
                                if (bookingData.length() >= 0) {
                                    holder.recyclerView.setVisibility(View.VISIBLE);
                                    holder.cardError.setVisibility(View.GONE);
                                } else {
                                    holder.cardError.setVisibility(View.VISIBLE);
                                    holder.recyclerView.setVisibility(View.GONE);
                                }
                            } else {
                                holder.cardError.setVisibility(View.VISIBLE);
                                holder.recyclerView.setVisibility(View.GONE);
                            }

                        } catch (JSONException e) {
                            e.printStackTrace();
                            Log.d(TAG + "-MY_BOOKINGS", "JSONException: " + e.getMessage());
                        }

                    } else {
                        Log.e("JSON Data", "JSON data error!");
                        Log.d(TAG + "-MY_BOOKINGS", " JSON data error!");

                    }

                },
                error -> {
                    Log.e("JSON_Data1", "JSON data error! " + error.getMessage());
                    Log.d(TAG + "-MY_BOOKINGS", " error!" + error.getMessage());
                }) {

            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
//                params.put("status", status);
                return params;
            }
        };
        MyApplication.getInstance(mContext).addToRequestQueue(stringRequest);
    }


}


