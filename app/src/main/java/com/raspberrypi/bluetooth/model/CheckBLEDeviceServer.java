package com.raspberrypi.bluetooth.model;

import android.Manifest;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import java.io.IOException;
import java.util.UUID;

/*
Created by Min Thein Win on 06/June/2024.
*/

public class CheckBLEDeviceServer implements Runnable{
    private UUID myUUID;
    private BluetoothSocket bluetoothSocket = null;
    private BluetoothDevice bluetoothDevice;
    private AppCompatActivity activityCompat;
    private Context context;
    private final String UUID_STRING_WELL_KNOWN_SPP = "00001101-0000-1000-8000-00805F9B34FB";
    private BluetoothDevice activeBLEDevice;

    public CheckBLEDeviceServer(AppCompatActivity activityCompat, BluetoothDevice device){
        this.activityCompat=activityCompat;
        this.context= activityCompat.getBaseContext();
        this.bluetoothDevice = device;
        this.myUUID = UUID.fromString(UUID_STRING_WELL_KNOWN_SPP);
        try {
            if (Build.VERSION.SDK_INT > Build.VERSION_CODES.Q) {
                if (ActivityCompat.checkSelfPermission(activityCompat, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                    return;
                }
                bluetoothSocket = device.createRfcommSocketToServiceRecord(myUUID);
            }else {
                bluetoothSocket= device.createRfcommSocketToServiceRecord(myUUID);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    @Override
    public void run() {
        boolean success = false;
        try {
            if (Build.VERSION.SDK_INT > Build.VERSION_CODES.Q) {
                if (ActivityCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                    return;
                }
                bluetoothSocket.connect();
            }else {
                bluetoothSocket.connect();
            }
        } catch (IOException e) {
            try {
                bluetoothSocket = (BluetoothSocket) bluetoothDevice.getClass().getMethod("createRfcommSocket", new Class[]{int.class}).invoke(bluetoothDevice, 1);
                bluetoothSocket.connect();
                if (bluetoothSocket.isConnected()) {
                    success = true;
                }
            } catch (Exception e2) {
                Log.e("", "Couldn't establish Bluetooth connection!");
                try {
                    String name= bluetoothDevice.getAddress();
                    Log.d("Fail-Connected",name);
                    bluetoothSocket.close();
                } catch (IOException e1) {
                    // TODO Auto-generated catch block
                    e1.printStackTrace();
                }
            }
        }

        if (bluetoothSocket.isConnected()) {
            //connect successful
            String name= bluetoothDevice.getAddress();
            Log.d("device-success-thread",name);
            try {
                setActiveBLEDevice(bluetoothDevice);
                bluetoothSocket.close();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public BluetoothDevice getActiveBLEDevice() {
        return activeBLEDevice;
    }

    public void setActiveBLEDevice(BluetoothDevice activeBLEDevice) {
        this.activeBLEDevice = activeBLEDevice;
    }
}
