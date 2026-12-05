package project.rjcybrary.satabdi.calender;

import java.util.Calendar;

public class DayModel {
    public String dayText;
    public boolean isCurrentMonth;
    public String eventInfo;
    public Calendar date;

    public DayModel(String dayText, boolean isCurrentMonth, String eventInfo, Calendar date) {
        this.dayText = dayText;
        this.isCurrentMonth = isCurrentMonth;
        this.eventInfo = eventInfo;
        this.date = (Calendar) date.clone(); // clone for safety
    }
}

