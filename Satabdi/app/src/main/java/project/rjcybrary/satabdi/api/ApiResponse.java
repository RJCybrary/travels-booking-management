package project.rjcybrary.satabdi.api;

import com.google.gson.annotations.SerializedName;

// This is the outer class that contains the "Response" object.
public class ApiResponse {
    @SerializedName("Response")
    private ResponseData response;

    public ResponseData getResponse() {
        return response;
    }

    public void setResponse(ResponseData response) {
        this.response = response;
    }
}

