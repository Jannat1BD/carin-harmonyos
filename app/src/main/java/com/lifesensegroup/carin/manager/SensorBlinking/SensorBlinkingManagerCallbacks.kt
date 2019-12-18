package com.lifesensegroup.carin.manager.SensorBlinking

import com.lifesensegroup.carin.manager.SensorBlinking.callback.SensorLedCallback
import no.nordicsemi.android.ble.BleManagerCallbacks

interface SensorBlinkingManagerCallbacks : BleManagerCallbacks, SensorLedCallback