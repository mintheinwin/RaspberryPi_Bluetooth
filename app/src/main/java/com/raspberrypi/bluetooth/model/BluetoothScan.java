package com.raspberrypi.bluetooth.model;

import static android.Manifest.permission.ACCESS_BACKGROUND_LOCATION;
import static android.Manifest.permission.ACCESS_COARSE_LOCATION;
import static android.Manifest.permission.ACCESS_FINE_LOCATION;
import static android.Manifest.permission.BLUETOOTH_ADMIN;
import static android.Manifest.permission.BLUETOOTH_CONNECT;
import static android.Manifest.permission.BLUETOOTH_SCAN;
import static android.Manifest.permission.READ_EXTERNAL_STORAGE;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/*
Created by Min Thein Win on 06/June/2024.
*/
public class BluetoothScan {
    private Context mContext;
    private String PERMISSIONS_REQUIRED[] = new String[]{BLUETOOTH_SCAN, BLUETOOTH_CONNECT, BLUETOOTH_ADMIN, ACCESS_FINE_LOCATION, ACCESS_COARSE_LOCATION, ACCESS_BACKGROUND_LOCATION, READ_EXTERNAL_STORAGE};
    private BluetoothAdapter bluetoothAdapter;
    private Set<BluetoothDevice> pairedDevices;
    private final String UUID_STRING_WELL_KNOWN_SPP = "00001101-0000-1000-8000-00805F9B34FB";
    private UUID myUUID;

    private BLEDeviceScanResultListener bleDeviceScanResultListener;

    private AppCompatActivity appCompatActivity;
    private Thread thread;

    public BluetoothScan(AppCompatActivity appCompatActivity, BLEDeviceScanResultListener bleDeviceScanResultListener) {
        this.appCompatActivity = appCompatActivity;
        this.mContext = appCompatActivity.getApplicationContext();
        this.bleDeviceScanResultListener = bleDeviceScanResultListener;
        this.myUUID = UUID.fromString(UUID_STRING_WELL_KNOWN_SPP);
        ActivityCompat.requestPermissions(appCompatActivity, PERMISSIONS_REQUIRED, 100);
        this.bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
    }

    public void execute() {
     thread=new Thread(new Runnable() {
            @Override
            public void run() {
                final List<BluetoothDevice> bluetoothDeviceList= startScanBLE();
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override
                    public void run() {
                       bleDeviceScanResultListener.OnScanDeviceSuccess(bluetoothDeviceList);
                    }
                });
            }
        });
     thread.start();
    }

    public List<BluetoothDevice> startScanBLE() {
        List<BluetoothDevice> deviceList = new ArrayList<>();

        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.Q) {
            if (ActivityCompat.checkSelfPermission(mContext, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                return null;
            }
            pairedDevices = bluetoothAdapter.getBondedDevices();
        } else {
            pairedDevices = bluetoothAdapter.getBondedDevices();
        }

        if (pairedDevices.size() > 0) {
            for (BluetoothDevice device : pairedDevices) {
                CheckBLEDeviceServer checkBLEDeviceServer = new CheckBLEDeviceServer(appCompatActivity, device);
                checkBLEDeviceServer.run();
                if (checkBLEDeviceServer.getActiveBLEDevice() != null) {
                    deviceList.add(checkBLEDeviceServer.getActiveBLEDevice());
                }
            }
        }
        return deviceList;
    }

    public void stopThread(){
        if (thread!=null){
            try {
                thread.join();
                thread.interrupt();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }
}