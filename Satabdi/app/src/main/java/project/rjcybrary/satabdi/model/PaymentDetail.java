package project.rjcybrary.satabdi.model;

public class PaymentDetail {

    private String id;
    private String bookingId;
    private String paymentReceived;
    private String paymentMethod;
    private String paymentDate;

    public PaymentDetail(String id, String bookingId, String paymentReceived, String paymentMethod, String paymentDate) {
        this.id = id;
        this.bookingId = bookingId;
        this.paymentReceived = paymentReceived;
        this.paymentMethod = paymentMethod;
        this.paymentDate = paymentDate;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getBookingId() {
        return bookingId;
    }

    public void setBookingId(String bookingId) {
        this.bookingId = bookingId;
    }

    public String getPaymentReceived() {
        return paymentReceived;
    }

    public void setPaymentReceived(String paymentReceived) {
        this.paymentReceived = paymentReceived;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(String paymentDate) {
        this.paymentDate = paymentDate;
    }
}
