package project.rjcybrary.satabdi.fragment;

import android.content.res.ColorStateList;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.GridView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import project.rjcybrary.satabdi.R;
import project.rjcybrary.satabdi.adapter.BusListAdapterHome;
import project.rjcybrary.satabdi.adapter.LatestBookingAdapterNew;
import project.rjcybrary.satabdi.calender.CalendarAdapter;
import project.rjcybrary.satabdi.calender.DayModel;
import project.rjcybrary.satabdi.model.BusList;
import project.rjcybrary.satabdi.model.LatestBooking;
import project.rjcybrary.satabdi.progressbar.MyProgressbar;


public class CalHomeFragment extends Fragment {


    public CalHomeFragment() {
        // Required empty public constructor
    }

    private String TAG = "CAL_FRAG";
    private View view;
    private MyProgressbar myProgressDialog;
    private GridView calendarGrid;
    private TextView tvMonthYear;
    private Button btnPrev, btnNext;
    Calendar calendar = Calendar.getInstance();
    SimpleDateFormat sdf = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        if (null != getActivity())
            if (view == null) {
                view = inflater.inflate(R.layout.fragment_cal_home, container, false);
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
        tvMonthYear = view.findViewById(R.id.tvMonthYear);
        btnPrev = view.findViewById(R.id.btnPrev);
        btnNext = view.findViewById(R.id.btnNext);
        calendarGrid = view.findViewById(R.id.calendarGrid);

        setupCalendar();
        btnPrev.setOnClickListener(v -> {
            calendar.add(Calendar.MONTH, -1);
            setupCalendar();
        });
        btnNext.setOnClickListener(v -> {
            calendar.add(Calendar.MONTH, 1);
            setupCalendar();
        });

    }

    private void setupCalendar() {
        tvMonthYear.setText(sdf.format(calendar.getTime()));
        ArrayList<DayModel> dayList = new ArrayList<>();

        Calendar tempCal = (Calendar) calendar.clone();
        tempCal.set(Calendar.DAY_OF_MONTH, 1);
        int firstDayOfWeek = tempCal.get(Calendar.DAY_OF_WEEK) - 1;
        tempCal.add(Calendar.DAY_OF_MONTH, -firstDayOfWeek);

        for (int i = 0; i < 42; i++) {
            boolean isCurrentMonth = tempCal.get(Calendar.MONTH) == calendar.get(Calendar.MONTH);
            String eventInfo = getEventInfoFor(tempCal);
            dayList.add(new DayModel(String.valueOf(tempCal.get(Calendar.DAY_OF_MONTH)), isCurrentMonth, eventInfo, tempCal));
            tempCal.add(Calendar.DAY_OF_MONTH, 1);
        }

        calendarGrid.setAdapter(new CalendarAdapter(getContext(), dayList));
    }

    private String getEventInfoFor(Calendar cal) {
        int day = cal.get(Calendar.DAY_OF_MONTH);
        int month = cal.get(Calendar.MONTH);
        if (day == 5 && month == Calendar.APRIL) return "🚗 Booking";
        if (day == 10) return "📞 Callback";
        return "";
    }

}