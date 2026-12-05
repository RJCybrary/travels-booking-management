package project.rjcybrary.satabdi.api;


import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.List;

import project.rjcybrary.satabdi.R;

public class CommonSpinnerAdapter extends BaseAdapter {
    private Context context;
    private List<CommonSpinnerModel> lists;
    private LayoutInflater inflter;
    int selectedItem = -1;

    public CommonSpinnerAdapter(Context context, List<CommonSpinnerModel> lists) {
        this.context = context;
        this.lists = lists;
        inflter = (LayoutInflater.from(context));
    }

    @Override
    public int getCount() {
        if (lists != null) {
            return lists.size();
        }
        return 0;
    }

    @Override
    public Object getItem(int i) {
        return null;
    }

    @Override
    public long getItemId(int i) {
        return 0;
    }

    @SuppressLint({"ViewHolder", "InflateParams"})
    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        view = inflter.inflate(R.layout.adapter_spinner_list, null);
        TextView names = view.findViewById(R.id.text_spinner_text);
        if (i == 0) {
            names.setTextColor(context.getResources().getColor(R.color.black));
        }
        names.setText(lists.get(i).getName());

        return view;
    }
}