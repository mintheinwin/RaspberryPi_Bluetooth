package com.raspberrypi.bluetooth.model;

import android.bluetooth.BluetoothDevice;

import java.util.List;

public interface BLEDeviceScanResultListener {
    void OnScanDeviceLoading();
    void OnScanDeviceSuccess(List<BluetoothDevice> bluetoothDeviceList);
}
