package project.rjcybrary.satabdi.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import project.rjcybrary.satabdi.R;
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
        holder.textView.setText(item);

        // Change text color based on selection
        if (selectedPosition == position) {
            holder.textView.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.colorPrimary)); // Selected color
        } else {
            holder.textView.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.black)); // Default color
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

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            textView = itemView.findViewById(R.id.nav_item_text);
        }
    }
}
