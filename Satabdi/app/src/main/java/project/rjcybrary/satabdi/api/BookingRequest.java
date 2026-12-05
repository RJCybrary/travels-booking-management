package project.rjcybrary.satabdi.api;

public class BookingRequest {
    private String name;
    private String phone;
    private String date;
    private String time;

    public BookingRequest(String name, String phone, String date, String time) {
        this.name = name;
        this.phone = phone;
        this.date = date;
        this.time = time;
    }
}
