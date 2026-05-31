package com.example.numberbook.model;

import com.google.gson.annotations.SerializedName;

public class Contact {
    @SerializedName("id")
    private int id;

    @SerializedName("name")
    private String name;

    @SerializedName("phone")
    private String phone;

    @SerializedName("source")
    private String source;

    public Contact(String name, String phone) {
        this.name  = name;
        this.phone = phone;
    }

    public String getName()  { return name; }
    public String getPhone() { return phone; }
    public int    getId()    { return id; }
    public String getSource(){ return source; }
}
