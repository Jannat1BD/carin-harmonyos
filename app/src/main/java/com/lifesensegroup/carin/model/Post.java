package com.lifesensegroup.carin.model;

import io.realm.RealmObject;

/**
 * Created by Enric Mayas Márquez on 04/04/16.
 * Copyright (C) 2016 Zinc
 */
public class Post extends RealmObject {
    private float quantity;
    private String date;
    private String type;

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public float getQuantity() {
        return quantity;
    }

    public void setQuantity(float quantity) {
        this.quantity = quantity;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
