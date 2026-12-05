package project.rjcybrary.satabdi.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import project.rjcybrary.satabdi.R;
import project.rjcybrary.satabdi.master.jj_utils;
import project.rjcybrary.satabdi.model.PaymentDetail;

public class PaymentAdapter extends RecyclerView.Adapter<PaymentAdapter.PaymentViewHolder> {

    private Context context;
    private List<PaymentDetail> paymentList;

    public PaymentAdapter(Context context, List<PaymentDetail> paymentList) {
        this.context = context;
        this.paymentList = paymentList;
    }

    @NonNull
    @Override
    public PaymentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.adapter_advance_amount_list, parent, false);
        return new PaymentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PaymentViewHolder holder, int position) {
        PaymentDetail detail = paymentList.get(position);
        String from_date = jj_utils.convertDatFormat(detail.getPaymentDate());

            holder.tvAmount.setText("(" + from_date + ")" + detail.getPaymentMethod() + " ₹" + detail.getPaymentReceived());

    }

    @Override
    public int getItemCount() {
        return paymentList.size();
    }

    public static class PaymentViewHolder extends RecyclerView.ViewHolder {
        TextView tvAmount;

        public PaymentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAmount = itemView.findViewById(R.id.tvAmount);
        }
    }
}
