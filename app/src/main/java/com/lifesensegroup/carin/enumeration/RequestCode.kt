package com.lifesensegroup.carin.enumeration

enum class RequestCode(val value: Int) {
    REQUEST_COARSE_LOCATION_PERMISSIONS(1),
    REQUEST_WRITE_EXTERNAL_STORAGE_PERMISSIONS(2),
    SEND_SUMMARY(3),
    REQUEST_FINE_LOCATION_PERMISSIONS(4),
    ENABLE_BLUETOOTH(5)
}