package com.techwithus.traveldesk.calender;

import androidx.appcompat.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.widget.BaseAdapter;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

import com.techwithus.traveldesk.R;
public class CalendarAdapter extends BaseAdapter {
    Context context;
    ArrayList<DayModel> dayList;

    public CalendarAdapter(Context context, ArrayList<DayModel> dayList) {
        this.context = context;
        this.dayList = dayList;
    }

    @Override
    public int getCount() { return dayList.size(); }

    @Override
    public Object getItem(int i) { return dayList.get(i); }

    @Override
    public long getItemId(int i) { return i; }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        DayModel model = dayList.get(position);
        if (convertView == null)
            convertView = LayoutInflater.from(context).inflate(R.layout.calendar_cell, parent, false);

        TextView dayText = convertView.findViewById(R.id.dayText);
        TextView eventText = convertView.findViewById(R.id.eventText);

        dayText.setText(model.dayText);
        eventText.setText(model.eventInfo);

        Calendar today = Calendar.getInstance();
        boolean isToday =
                today.get(Calendar.YEAR) == model.date.get(Calendar.YEAR) &&
                        today.get(Calendar.MONTH) == model.date.get(Calendar.MONTH) &&
                        today.get(Calendar.DAY_OF_MONTH) == model.date.get(Calendar.DAY_OF_MONTH);

        if (!model.isCurrentMonth) {
            dayText.setTextColor(Color.LTGRAY);
        } else {
            dayText.setTextColor(Color.BLACK);
        }

        if (isToday) {
            convertView.setBackgroundColor(Color.parseColor("#FFCDD2")); // pinkish
        }

        convertView.setOnClickListener(v -> {
            String dayName = new SimpleDateFormat("EEEE", Locale.getDefault()).format(model.date.getTime());
            String msg = "Today is " + dayName + "\n" +
                    (model.eventInfo.isEmpty() ? "No events 🎉" : "Special: " + model.eventInfo);
            new AlertDialog.Builder(context)
                    .setTitle(model.dayText + " " + dayName)
                    .setMessage(msg)
                    .setPositiveButton("OK", null)
                    .show();
        });

        return convertView;
    }

}
