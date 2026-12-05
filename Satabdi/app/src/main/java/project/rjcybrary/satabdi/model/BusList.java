package project.rjcybrary.satabdi.model;

public class BusList {
    private String id;
    private String busName;
    private String busNumber;
    private String busType;
    private String busOnlyNumber;
    private String busCapacity;


    public BusList(String id, String busName, String busNumber, String busType, String busOnlyNumber, String busCapacity) {
        this.id = id;
        this.busName = busName;
        this.busNumber = busNumber;
        this.busType = busType;
        this.busOnlyNumber = busOnlyNumber;
        this.busCapacity = busCapacity;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getBusName() {
        return busName;
    }

    public void setBusName(String busName) {
        this.busName = busName;
    }

    public String getBusNumber() {
        return busNumber;
    }

    public void setBusNumber(String busNumber) {
        this.busNumber = busNumber;
    }

    public String getBusType() {
        return busType;
    }

    public void setBusType(String busType) {
        this.busType = busType;
    }

    public String getBusOnlyNumber() {
        return busOnlyNumber;
    }

    public void setBusOnlyNumber(String busOnlyNumber) {
        this.busOnlyNumber = busOnlyNumber;
    }

    public String getBusCapacity() {
        return busCapacity;
    }

    public void setBusCapacity(String busCapacity) {
        this.busCapacity = busCapacity;
    }
}
