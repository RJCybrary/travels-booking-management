package com.techwithus.traveldesk.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import com.techwithus.traveldesk.R;
public class NavigationAdapter extends RecyclerView.Adapter<NavigationAdapter.ViewHolder> {
    private final List<String> menuItems;
    private final OnItemClickListener listener;
    private int selectedPosition = 0; // Default selection index

    public interface OnItemClickListener {
        void onItemClick(String item);
    }

    public NavigationAdapter(List<String> menuItems, OnItemClickListener listener) {
        this.menuItems = menuItems;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_navigation_menu, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String item = menuItems.get(position);
        holder.textView.setText(friendlyLabel(item));

        // Change text color based on selection
        if (selectedPosition == position) {
            holder.textView.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.white));
            holder.textView.setBackgroundResource(R.drawable.bg_nav_selected);
        } else {
            holder.textView.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.colorText));
            holder.textView.setBackgroundResource(android.R.color.transparent);
        }

        holder.itemView.setOnClickListener(v -> {
            int previousPosition = selectedPosition;
            selectedPosition = position;
            notifyItemChanged(previousPosition); // Update previous selection
            notifyItemChanged(selectedPosition); // Update new selection
            listener.onItemClick(item);
        });
    }

    @Override
    public int getItemCount() {
        return menuItems.size();
    }

    private static String friendlyLabel(String item) {
        if ("Home".equals(item)) return "Today's trips";
        if ("New Booking".equals(item)) return "Add a trip";
        if ("Buses".equals(item)) return "Buses";
        if ("Customers".equals(item)) return "Customers";
        if ("Users".equals(item)) return "Staff";
        if ("Monthly".equals(item)) return "This month";
        if ("Drivers".equals(item)) return "Drivers";
        if ("Calendar".equals(item)) return "Bus calendar";
        if ("Collections".equals(item)) return "Collections";
        if ("Reports".equals(item)) return "Reports";
        if ("Search".equals(item)) return "Search";
        if ("Activity".equals(item)) return "Activity";
        if ("Maintenance".equals(item)) return "Maintenance";
        if ("Expenses".equals(item)) return "Expenses";
        if ("Profit".equals(item)) return "Profit";
        if ("WhatsApp".equals(item)) return "WhatsApp";
        if ("Backup".equals(item)) return "Export";
        if ("Logout".equals(item)) return "Log out";
        return item;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            textView = itemView.findViewById(R.id.nav_item_text);
        }
    }
}
