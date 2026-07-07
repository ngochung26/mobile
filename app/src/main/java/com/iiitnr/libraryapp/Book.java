package com.iiitnr.libraryapp;

import java.util.ArrayList;
import java.util.List;

public class Book {

    private String title, type;
    private int total = 0, available = 0, id;
    
    private String ownerId;
    private double latitude, longitude;
    private float rating = 0.0f;
    private int ratingCount = 0;
    private String description;
    private int status = 0;

    public Book() {
    }

    public Book(String title, String type, int total, int id) {
        this.title = title;
        this.type = type;
        this.total = total;
        this.id = id;
        this.available = total;
        this.ownerId = "ADMIN";
        this.latitude = 0.0;
        this.longitude = 0.0;
        this.status = 0;
    }

    public Book(String title, String type, int total, int id, String ownerId, double latitude, double longitude, String description) {
        this.title = title;
        this.type = type;
        this.total = total;
        this.id = id;
        this.available = total;
        this.ownerId = ownerId;
        this.latitude = latitude;
        this.longitude = longitude;
        this.description = description;
        this.status = 0;
    }


    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public int getAvailable() {
        return available;
    }

    public void setAvailable(int available) {
        this.available = available;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(String ownerId) {
        this.ownerId = ownerId;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public float getRating() {
        return rating;
    }

    public void setRating(float rating) {
        this.rating = rating;
    }

    public int getRatingCount() {
        return ratingCount;
    }

    public void setRatingCount(int ratingCount) {
        this.ratingCount = ratingCount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }
}
