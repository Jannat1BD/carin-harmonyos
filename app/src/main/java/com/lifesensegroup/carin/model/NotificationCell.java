package com.lifesensegroup.carin.model;

/**
 * Created by Enric Mayas Márquez on 04/02/16.
 * Copyright (C) 2016 Zinc
 */
public class NotificationCell {
    private String message;
    private boolean isRead;
    private long timeInMillis;

    public boolean isRead() {
        return isRead;
    }

    public void setIsRead(boolean isRead) {
        this.isRead = isRead;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public long getTimeInMillis() {
        return timeInMillis;
    }

    public void setTimeInMillis(long timeInMillis) {
        this.timeInMillis = timeInMillis;
    }

    public NotificationCell(boolean isRead, String message, long timeInMillis) {
        this.isRead = isRead;
        this.message = message;
        this.timeInMillis = timeInMillis;
    }
}
