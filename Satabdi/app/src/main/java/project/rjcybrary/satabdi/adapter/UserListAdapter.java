package project.rjcybrary.satabdi.adapter;

import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import project.rjcybrary.satabdi.R;
import project.rjcybrary.satabdi.model.UserInfo;

public class UserListAdapter extends RecyclerView.Adapter<UserListAdapter.ViewHolder> {
    private List<UserInfo> busLists;
    private Context mContext;
    private int selectedPos = RecyclerView.NO_POSITION;
    private Activity activity;

    public interface OnButtonClickListener {
        public void onClickUserDetails(UserInfo db_cd__crops, String isFrom);
    }

    public UserListAdapter.OnButtonClickListener mListener;

    public UserListAdapter(Context context, List<UserInfo> list, UserListAdapter.OnButtonClickListener listener) {
        this.busLists = list;
        this.mContext = context;
        this.mListener = listener;
        activity = (Activity) context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.adapter_bus_list, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        UserInfo userListFinal = busLists.get(position);
        String gender = "";
        if (userListFinal.getGender().equals("M")) {
            gender = "Male";
        } else if (userListFinal.getGender().equals("F")) {
            gender = "Female";
        } else if (userListFinal.getGender().equals("O")) {
            gender = "Other";
        }

        holder.tvBusName.setText(userListFinal.getName() + " - " + userListFinal.getMobile() + "\n ( " + gender + " )");
        // Replace 'R.drawable.ic_new_bus' with your desired drawable resource
        holder.tvBusName.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_person, 0, 0, 0);
        View.OnClickListener clickListener = new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (mListener != null)
                    mListener.onClickUserDetails(userListFinal, "Update");
            }
        };
        holder.card_view_item.setOnClickListener(clickListener);
        holder.ibDeleteBus.setOnClickListener(view -> {
            if (mListener != null)
                mListener.onClickUserDetails(userListFinal, "Delete");
        });

    }

    @Override
    public int getItemCount() {
        return (busLists != null) ? busLists.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvBusName;
        ImageButton ibDeleteBus;
        CardView card_view_item;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBusName = itemView.findViewById(R.id.tvBusName);
            ibDeleteBus = itemView.findViewById(R.id.ibDeleteBus);
            card_view_item = itemView.findViewById(R.id.card_view_item);

        }
    }

}
