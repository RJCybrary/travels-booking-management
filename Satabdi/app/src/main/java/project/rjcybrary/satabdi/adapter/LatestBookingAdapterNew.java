package project.rjcybrary.satabdi.adapter;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import project.rjcybrary.satabdi.R;
import project.rjcybrary.satabdi.model.LatestBooking;

public class LatestBookingAdapterNew extends RecyclerView.Adapter<LatestBookingAdapterNew.ViewHolder> {
    private List<LatestBooking> bookingList;
    private Context mContext;
    private int selectedPos = RecyclerView.NO_POSITION;
    private Activity activity;

    public interface OnButtonClickListener {
        public void onClickStatus(LatestBooking list,String isFrom);
    }

    public LatestBookingAdapterNew.OnButtonClickListener mListener;

    public LatestBookingAdapterNew(Context context, List<LatestBooking> bookingList, LatestBookingAdapterNew.OnButtonClickListener listener) {
        this.bookingList = bookingList;
        this.mContext = context;
        this.mListener = listener;
        activity = (Activity) context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.adapter_latest_booking_new, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        LatestBooking booking = bookingList.get(position);

        holder.tvBookingID.setText(booking.getBookingID());
        holder.tvCustomerName.setText(booking.getCustomerName());
        holder.tvMobile.setText(booking.getMobile());
        holder.tvFrom.setText(booking.getFromAddress());
        holder.tvTo.setText(booking.getToAddress());
//        holder.tvFromDate.setText(booking.getFromDate());
        String fromDate = booking.getFromDate(); // Original format: "2025-03-24"
        SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd"); // Existing format
        SimpleDateFormat outputFormat = new SimpleDateFormat("dd-MM-yyyy"); // Desired format

        try {
            Date date = inputFormat.parse(fromDate);
            String formattedDate = outputFormat.format(date);
            holder.tvFromDate.setText(formattedDate  + " - "); // Output: "24-03-2025"
            // Get today's date
            String todayDate = outputFormat.format(new Date());

            Date today = outputFormat.parse(todayDate);
            Date selectedDate = outputFormat.parse(formattedDate);

            if (selectedDate.before(today)) {
                // 🔴 Date is in the past → Set red text
                holder.tvFromDate.setTextColor(Color.RED);
            } else {
                // ✅ Today or future → Set normal color (black or default)
                holder.tvFromDate.setTextColor(Color.BLACK);
            }
        } catch (ParseException e) {
            e.printStackTrace();
            holder.tvFromDate.setText(fromDate + " - "); // Fallback in case of error
        }


        holder.tvBusType.setText(booking.getBusType());
        holder.tvSession.setText(booking.getSessionTime());
        holder.tvStatus.setText(booking.getStatus());
        holder.tvTotalKm.setText(booking.getTotalDistance() + " Km");
        holder.tvBusNumber.setText(booking.getBusNumber());

        int askingAmount = (int) Double.parseDouble(booking.getAskingAmount());
//        int paymentReceived = (int) Double.parseDouble(booking.getPaymentReceived());
//        int balanceAmount = askingAmount - paymentReceived;

//        holder.tvTotalAmount.setText(removeDecimal(booking.getAskingAmount()) + "/-");
//        holder.tvAdvance.setText("-  " + removeDecimal(booking.getPaymentReceived()) + "/-");
//        holder.tvBalanceAmount.setText(balanceAmount + "/-");

        if (booking.getStatus().equals("Pending")) {
            holder.tvStatus.setBackgroundResource(R.drawable.bg_pending);
        } else if (booking.getStatus().equals("Confirmed")) {
            holder.tvStatus.setBackgroundResource(R.drawable.bg_confirmed);
        } else if (booking.getStatus().equals("Cancelled")) {
            holder.tvStatus.setBackgroundResource(R.drawable.bg_cancelled);
        }else if (booking.getStatus().equals("Completed")) {
            holder.tvStatus.setBackgroundResource(R.drawable.bg_completed);
        }else if (booking.getStatus().equals("Rejected")) {
            holder.tvStatus.setBackgroundResource(R.drawable.bg_rejected);
        }


        holder.tvView.setOnClickListener(view -> {
            if (mListener != null)
                mListener.onClickStatus(booking,"View");
        });
        holder.tvStatus.setOnClickListener(view -> {
            if (mListener != null)
                mListener.onClickStatus(booking,"Status");
        });


//        View.OnClickListener clickListener = new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                if (mListener != null)
//                    mListener.onClickStatus(booking);
//
//            }
//        };
//        holder.itemView.setOnClickListener(clickListener);

    }

    @Override
    public int getItemCount() {
        return (bookingList != null) ? bookingList.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvBookingID, tvCustomerName, tvMobile, tvFrom, tvTo, tvFromDate, tvBusType, tvSession,tvView, tvStatus, tvTotalKm, tvAdvance, tvTotalAmount, tvBalanceAmount,tvBusNumber;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBookingID = itemView.findViewById(R.id.tvBookingID);
            tvCustomerName = itemView.findViewById(R.id.tvCustomerName);
            tvMobile = itemView.findViewById(R.id.tvMobile);
            tvFrom = itemView.findViewById(R.id.tvFrom);
            tvTo = itemView.findViewById(R.id.tvTo);
            tvFromDate = itemView.findViewById(R.id.tvFromDate);
            tvBusType = itemView.findViewById(R.id.tvBusType);
            tvSession = itemView.findViewById(R.id.tvSession);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvView = itemView.findViewById(R.id.tvView);
            tvTotalKm = itemView.findViewById(R.id.tvTotalKm);
            tvAdvance = itemView.findViewById(R.id.tvAdvance);
            tvTotalAmount = itemView.findViewById(R.id.tvTotalAmount);
            tvBalanceAmount = itemView.findViewById(R.id.tvBalanceAmount);
            tvBusNumber = itemView.findViewById(R.id.tvBusNumber);
        }
    }

    // Helper method to remove .00 if present
    private String removeDecimal(String amount) {
        if (amount.contains(".00")) {
            return amount.replace(".00", ""); // Remove .00
        }
        return amount; // Return original if no .00
    }
}
