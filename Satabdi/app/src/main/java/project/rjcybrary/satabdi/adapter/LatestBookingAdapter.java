package project.rjcybrary.satabdi.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

import project.rjcybrary.satabdi.R;
import project.rjcybrary.satabdi.model.LatestBookingResponse;

public class LatestBookingAdapter extends RecyclerView.Adapter<LatestBookingAdapter.ViewHolder> {
    private List<LatestBookingResponse.LatestBooking> bookingList;

    public LatestBookingAdapter(List<LatestBookingResponse.LatestBooking> bookingList) {
        this.bookingList = bookingList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.adapter_latest_booking, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        LatestBookingResponse.LatestBooking booking = bookingList.get(position);
        holder.tvBookingID.setText(booking.getBookingID());
        holder.tvCustomerName.setText(booking.getCustomerName());
        holder.tvMobile.setText(booking.getMobile());
        holder.tvFrom.setText(booking.getFromAddress());
        holder.tvTo.setText(booking.getToAddress() + "  ");
        holder.tvFromDate.setText(booking.getFromDate());
        holder.tvBusType.setText(booking.getBusType());
        holder.tvTo.setText(booking.getToAddress());
        holder.tvSession.setText(booking.getSessionTime());
        holder.tvStatus.setText("Status: " + booking.getStatus());
        holder.tvTotalKm.setText(booking.getTotalRunningDistance() + "Km");
        holder.tvAdvance.setText(booking.getPaymentReceived() + "/-");
    }

    @Override
    public int getItemCount() {
        return bookingList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvBookingID, tvCustomerName, tvFrom,tvTo, tvSession, tvStatus,tvFromDate,tvBusType,tvTotalKm,tvAdvance,tvMobile;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBookingID = itemView.findViewById(R.id.tvBookingID);
            tvCustomerName = itemView.findViewById(R.id.tvCustomerName);
            tvFrom= itemView.findViewById(R.id.tvFrom);
            tvTo = itemView.findViewById(R.id.tvTo);
            tvSession = itemView.findViewById(R.id.tvSession);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvFromDate = itemView.findViewById(R.id.tvFromDate);
            tvBusType = itemView.findViewById(R.id.tvBusType);
            tvTotalKm = itemView.findViewById(R.id.tvTotalKm);
            tvAdvance = itemView.findViewById(R.id.tvAdvance);
            tvMobile = itemView.findViewById(R.id.tvMobile);
        }
    }
}
