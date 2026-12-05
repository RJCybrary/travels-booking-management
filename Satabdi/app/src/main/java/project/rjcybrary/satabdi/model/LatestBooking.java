package project.rjcybrary.satabdi.model;
public class LatestBooking {
    private String id;
    private String bookingID;
    private String customerName;
    private String mobile;
    private String fromAddress;
    private String toAddress;
    private String fromDate;
    private String busType;
    private String sessionTime;
    private String totalDistance;
    private String askingAmount;
    private String paymentReceived;
    private String paymentMethod;
    private String paymentDate;
    private String status;
    private String runningType;
    private String busNumber;

    // Constructor
    public LatestBooking(String id, String bookingID, String customerName, String mobile,
                         String fromAddress, String toAddress, String fromDate, String busType,
                         String sessionTime, String totalDistance, String askingAmount,
                         String status, String busNumber) {
        this.id = id;
        this.bookingID = bookingID;
        this.customerName = customerName;
        this.mobile = mobile;
        this.fromAddress = fromAddress;
        this.toAddress = toAddress;
        this.fromDate = fromDate;
        this.busType = busType;
        this.sessionTime = sessionTime;
        this.totalDistance = totalDistance;
        this.askingAmount = askingAmount;
        this.paymentReceived = paymentReceived;
        this.paymentMethod = paymentMethod;
        this.paymentDate = paymentDate;
        this.status = status;
        this.busNumber =busNumber;
    }


    public String getBusNumber() {
        return busNumber;
    }

    public void setBusNumber(String busNumber) {
        this.busNumber = busNumber;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getBookingID() { return bookingID; }
    public void setBookingID(String bookingID) { this.bookingID = bookingID; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }

    public String getFromAddress() { return fromAddress; }
    public void setFromAddress(String fromAddress) { this.fromAddress = fromAddress; }

    public String getToAddress() { return toAddress; }
    public void setToAddress(String toAddress) { this.toAddress = toAddress; }

    public String getFromDate() { return fromDate; }
    public void setFromDate(String fromDate) { this.fromDate = fromDate; }

    public String getBusType() { return busType; }
    public void setBusType(String busType) { this.busType = busType; }

    public String getSessionTime() { return sessionTime; }
    public void setSessionTime(String sessionTime) { this.sessionTime = sessionTime; }

    public String getTotalDistance() { return totalDistance; }
    public void setTotalDistance(String totalDistance) { this.totalDistance = totalDistance; }

    public String getAskingAmount() { return askingAmount; }
    public void setAskingAmount(String askingAmount) { this.askingAmount = askingAmount; }

    public String getPaymentReceived() { return paymentReceived; }
    public void setPaymentReceived(String paymentReceived) { this.paymentReceived = paymentReceived; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getPaymentDate() { return paymentDate; }
    public void setPaymentDate(String paymentDate) { this.paymentDate = paymentDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getRunningType() { return runningType; }
    public void setRunningType(String runningType) { this.runningType = runningType; }
}
