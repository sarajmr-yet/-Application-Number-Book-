package com.example.numberbook.network;

import com.example.numberbook.model.ApiResponse;
import com.example.numberbook.model.Contact;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface ApiService {

    @POST("api/insertContact.php")
    Call<ApiResponse> insertContact(@Body Contact contact);

    @GET("api/getAllContacts.php")
    Call<List<Contact>> getAllContacts();

    @GET("api/searchContact.php")
    Call<List<Contact>> searchContacts(@Query("keyword") String keyword);
}
