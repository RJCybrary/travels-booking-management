package project.rjcybrary.satabdi.api;

import java.util.List;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import project.rjcybrary.satabdi.model.LatestBookingResponse;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Query;

public interface Api {

    String BASE_URL = "https://techwithus.in/travels-booking/api/";
    @Multipart
    @POST("UploadQuery")
    Call<ApiResponse> uploadQuery(
            @Part("empcode") RequestBody empcode,
            @Part("branchId") RequestBody branchId,
            @Part("latitude") RequestBody latitude,
            @Part("longitude") RequestBody longitude,
            @Part("visitPurpose") RequestBody visitPurpose,
            @Part("address") RequestBody address,
            @Part List<MultipartBody.Part> images
    );

    @GET("?api=latestbooking")
    Call<LatestBookingResponse> getLatestBookings(@Query("status") String status);
    @GET("satabdi/")
    Call<LatestBookingResponse> getLatestBookingsww(@Query("api") String apiType, @Query("status") String status);

//    @FormUrlEncoded
//    @POST("Insert_EmpVisitDetails")
//    Call<ApiResponse> uploadQuery(
//            @Field("empcode") String empcode,
//            @Field("branchId") String branchId,
//            @Field("latitude") String latitude,
//            @Field("longitute") String longitute,
//            @Field("visitPurpose") String visitPurpose,
//            @Field("address") String address
//    );


}
