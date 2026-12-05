package project.rjcybrary.satabdi.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class LatestBookingResponse {

    @SerializedName("Message")
    private String message;

    @SerializedName("Success")
    private int success;

    @SerializedName("LatestBookings")
    private List<LatestBooking> latestBookings;

    public String getMessage() {
        return message;
    }

    public int getSuccess() {
        return success;
    }

    public List<LatestBooking> getLatestBookings() {
        return latestBookings;
    }

    public static class LatestBooking {
        @SerializedName("id")
        private int id;

        @SerializedName("BookingID")
        private String bookingID;

        @SerializedName("CustomerName")
        private String customerName;

        @SerializedName("Mobile")
        private String mobile;

        @SerializedName("from_address")
        private String fromAddress;

        @SerializedName("to_address")
        private String toAddress;

        @SerializedName("from_date")
        private String fromDate;

        @SerializedName("bus_type")
        private String busType;

        @SerializedName("session_time")
        private String sessionTime;

        @SerializedName("total_running_distance")
        private int totalRunningDistance;  // Changed to int

        @SerializedName("runningtype")
        private String runningType;

        @SerializedName("asking_amount")
        private String askingAmount;

        @SerializedName("status")
        private String status;

        // New Payment Fields
        @SerializedName("payment_received")
        private String paymentReceived;

        @SerializedName("payment_method")
        private String paymentMethod;

        @SerializedName("payment_date")
        private String paymentDate;

        public LatestBooking(int id, String bookingID, String customerName, String mobile, String fromAddress, String toAddress, String fromDate, String busType, String sessionTime, int totalRunningDistance, String runningType, String askingAmount, String status, String paymentReceived, String paymentMethod, String paymentDate) {
            this.id = id;
            this.bookingID = bookingID;
            this.customerName = customerName;
            this.mobile = mobile;
            this.fromAddress = fromAddress;
            this.toAddress = toAddress;
            this.fromDate = fromDate;
            this.busType = busType;
            this.sessionTime = sessionTime;
            this.totalRunningDistance = totalRunningDistance;
            this.runningType = runningType;
            this.askingAmount = askingAmount;
            this.status = status;
            this.paymentReceived = paymentReceived;
            this.paymentMethod = paymentMethod;
            this.paymentDate = paymentDate;
        }

        // Getters
        public int getId() { return id; }
        public String getBookingID() { return bookingID; }
        public String getCustomerName() { return customerName; }
        public String getMobile() { return mobile; }
        public String getFromAddress() { return fromAddress; }
        public String getToAddress() { return toAddress; }
        public String getFromDate() { return fromDate; }
        public String getBusType() { return busType; }
        public String getSessionTime() { return sessionTime; }
        public int getTotalRunningDistance() { return totalRunningDistance; } // Updated return type
        public String getRunningType() { return runningType; }
        public String getAskingAmount() { return askingAmount; }
        public String getStatus() { return status; }
        public String getPaymentReceived() { return paymentReceived; }
        public String getPaymentMethod() { return paymentMethod; }
        public String getPaymentDate() { return paymentDate; }
    }
}
