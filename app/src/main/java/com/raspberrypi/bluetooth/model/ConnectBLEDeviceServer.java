package com.raspberrypi.bluetooth.model;

import android.Manifest;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.text.TextUtils;
import android.util.Log;

import androidx.core.app.ActivityCompat;

import com.raspberrypi.bluetooth.view.BLEChooseConnectListener;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.UUID;

/*
Created by Min Thein Win on June/2024.
*/

public class ConnectBLEDeviceServer implements Runnable {
    private volatile boolean running = true;
    private UUID myUUID;
    private BluetoothSocket bluetoothSocket = null;
    private BluetoothDevice bluetoothDevice;
    // private AppCompatActivity activityCompat;
    private Context context;
    private final String UUID_STRING_WELL_KNOWN_SPP = "00001101-0000-1000-8000-00805F9B34FB";
    private BluetoothDevice activeBLEDevice;
    //private ThreadConnected myThreadConnected;

    private InputStream connectedInputStream;
    private OutputStream connectedOutputStream;

    private BLEChooseConnectListener bleChooseConnectListener;
    private int failCount = 0;
    private String bleResponseMsg;

    public ConnectBLEDeviceServer(Context context, BluetoothDevice device, BLEChooseConnectListener bleListener) {
        // this.activityCompat = activityCompat;
        this.context = context;
        this.bleChooseConnectListener = bleListener;
        this.bluetoothDevice = device;
        this.myUUID = UUID.fromString(UUID_STRING_WELL_KNOWN_SPP);
        try {
            if (Build.VERSION.SDK_INT > Build.VERSION_CODES.Q) {
                if (ActivityCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                    return;
                }
                bluetoothSocket = device.createRfcommSocketToServiceRecord(myUUID);
            } else {
                bluetoothSocket = device.createRfcommSocketToServiceRecord(myUUID);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void run() {
        boolean success = false;
        while (running) {
            try {
                if (Build.VERSION.SDK_INT > Build.VERSION_CODES.Q) {
                    if (ActivityCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                        return;
                    }
                    bluetoothSocket.connect();
                } else {
                    bluetoothSocket.connect();
                }
            } catch (IOException e) {
                try {
                    bluetoothSocket = (BluetoothSocket) bluetoothDevice.getClass().getMethod("createRfcommSocket", new Class[]{int.class}).invoke(bluetoothDevice, 1);
                    bluetoothSocket.connect();
                } catch (Exception e2) {
                    Log.e("", "Couldn't establish Bluetooth connection!");
                    try {
                        String name = bluetoothDevice.getAddress();
                        Log.d("Fail-Connected", name);
                        bluetoothSocket.close();
                        failCount += 1;

                        if (failCount > 3) {
                            failCount = 0;
                            running = false;
                           // EventBus.getDefault().post(new ResultEvent.BLEConnectEvent(context, false));
                            bleChooseConnectListener.OnConnectStatus(false);
                        }

                        //  bleChooseConnectListener.OnConnectStatus(false);
                    } catch (IOException e1) {
                        // TODO Auto-generated catch block
                        e1.printStackTrace();
                    }
                }
            }

            if (bluetoothSocket.isConnected()) {
                //connect successful
                String name = bluetoothDevice.getAddress();
                Log.d("device-success-thread", name);

                //bleChooseConnectListener.OnConnectStatus(true);
               // EventBus.getDefault().post(new ResultEvent.BLEConnectEvent(context, true));
                bleChooseConnectListener.OnConnectStatus(true);

                InputStream in = null;
                OutputStream out = null;

                try {
                    in = bluetoothSocket.getInputStream();
                    out = bluetoothSocket.getOutputStream();
                } catch (IOException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                    //EventBus.getDefault().post(new ResultEvent.BLEConnectEvent(context, false));
                    // bleChooseConnectListener.OnConnectStatus(false);
                }

                connectedInputStream = in;
                connectedOutputStream = out;

                byte[] buffer = new byte[1024];
                int bytes;
                //send status "connected" message
                trigger("connected");
                while (running) {
                    try {

                        bytes = connectedInputStream.read(buffer);
                        String strReceived = new String(buffer, 0, bytes);
                        bleResponseMsg = strReceived;
                       // EventBus.getDefault().post(new ResultEvent.BLEResponseMsgEvent(context, bleResponseMsg));
                        bleChooseConnectListener.OnBLEMessage(bleResponseMsg);
                        /*activityCompat.runOnUiThread(new Runnable() {

                        @Override
                        public void run() {
                            //textStatus.setText(msgReceived);
                            Toast.makeText(activityCompat.getBaseContext(),msgReceived,Toast.LENGTH_SHORT).show();
                        }
                    });*/
                        // EventBus.getDefault().post(new ResultEvent.BLEConnectEvent(context, true));
                        //bleChooseConnectListener.OnConnectStatus(true);

                    } catch (IOException e) {
                        // TODO Auto-generated catch block
                        e.printStackTrace();
                        /* activityCompat.runOnUiThread(new Runnable() {

                        @Override
                        public void run() {
                            Toast.makeText(activityCompat.getBaseContext(),msgConnectionLost,Toast.LENGTH_SHORT).show();

                        }
                    });*/
                        running = false;
                        //server reject device
                        final String msgConnectionLost = "Connection lost:\n" + e.getMessage();
                        if (TextUtils.isEmpty(bleResponseMsg)) {
                            //not send status when server rejected device
                           // EventBus.getDefault().post(new ResultEvent.BLEResponseMsgEvent(context, CommonConstants.BLE_SERVER_DOWN));
                            bleChooseConnectListener.OnBLEMessage(CommonConstants.BLE_SERVER_DOWN);
                        } else if (!TextUtils.isEmpty(bleResponseMsg)) {
                            if (!bleResponseMsg.equalsIgnoreCase(CommonConstants.BLE_BUSY)) {
                                //EventBus.getDefault().post(new ResultEvent.BLEResponseMsgEvent(context, CommonConstants.BLE_SERVER_DOWN));
                                bleChooseConnectListener.OnBLEMessage(CommonConstants.BLE_SERVER_DOWN);
                            }
                        }

                    }
                    if (!running) {
                        break;
                    }
                }
            }
            if (!running) {
                break;
            }
        }
    }

    public BluetoothDevice getActiveBLEDevice() {
        return activeBLEDevice;
    }

    public void setActiveBLEDevice(BluetoothDevice activeBLEDevice) {
        this.activeBLEDevice = activeBLEDevice;
    }

    public void trigger(String message) {
        try {
            byte[] bytesToSend = message.trim().getBytes();
            if (connectedOutputStream != null) {
                connectedOutputStream.write(bytesToSend);
            }
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    public void disconnect() {
        if (bluetoothSocket != null) {
            try {
                running = false;
                bluetoothSocket.close();
            } catch (IOException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        }
    }
}
