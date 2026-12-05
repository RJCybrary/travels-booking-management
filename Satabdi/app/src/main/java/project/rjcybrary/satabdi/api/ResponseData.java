package project.rjcybrary.satabdi.api;

import com.google.gson.annotations.SerializedName;

// This class represents the "Response" object containing "Message" and "Success".
public class ResponseData {
    @SerializedName("Message")
    private String message;

    @SerializedName("Success")
    private String success;

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getSuccess() {
        return success;
    }

    public void setSuccess(String success) {
        this.success = success;
    }
}
