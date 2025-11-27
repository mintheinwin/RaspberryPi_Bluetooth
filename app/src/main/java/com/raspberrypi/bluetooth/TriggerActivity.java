package com.raspberrypi.bluetooth;

import android.app.Dialog;
import android.bluetooth.BluetoothDevice;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.raspberrypi.bluetooth.databinding.ActivityTriggerBinding;
import com.raspberrypi.bluetooth.model.BLEDevice;
import com.raspberrypi.bluetooth.model.CommonConstants;
import com.raspberrypi.bluetooth.model.ConnectBLEDeviceServer;
import com.raspberrypi.bluetooth.view.BLEChooseConnectListener;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TriggerActivity extends AppCompatActivity implements View.OnClickListener, BLEChooseConnectListener {
    ActivityTriggerBinding binding;
    private BLEDevice bleDevice;
    private ConnectBLEDeviceServer connectBLEDeviceServer;
    private ExecutorService bleThreatService;
    private Dialog dialog;
    private boolean isSolenoidOpen = false;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTriggerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);
        binding.btnTrigger.setOnClickListener(this);
        binding.btnBack.setOnClickListener(this);
        if (getIntent().getParcelableExtra("blueDevice") != null) {
            bleDevice = getIntent().getParcelableExtra("blueDevice");
            if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                // TODO: Consider calling
                //    ActivityCompat#requestPermissions
                // here to request the missing permissions, and then overriding
                //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                //                                          int[] grantResults)
                // to handle the case where the user grants the permission. See the documentation
                // for ActivityCompat#requestPermissions for more details.
                return;
            }
           // Log.d("blueDevice", bleDevice.getBluetoothDevice().getName());
            startConnectBLE(bleDevice.getBluetoothDevice());
        }
    }


    //Connect RaspberryPi
    public void startConnectBLE(BluetoothDevice bluetoothDevice) {
        connectBLEDeviceServer = new ConnectBLEDeviceServer(getBaseContext(), bluetoothDevice,this);
        // Initialize the ExecutorService
       /* bleThreadExecutorService = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r);
            t.setDaemon(true);
            return t;
        });*/
        bleThreatService = Executors.newSingleThreadExecutor();
        // Start the background task
        bleThreatService.execute(connectBLEDeviceServer);
    }

    @Override
    public void OnConnectStatus(boolean status) {

        new Handler(Looper.getMainLooper()).post(() -> {
            binding.tvTriggerStatus.setText("Bletooth device connect successful");
        });

    }

    @Override
    public void OnBLEMessage(String message) {
        new Handler(Looper.getMainLooper()).post(() -> {
            if (!TextUtils.isEmpty(message)) {

                if (message.contains("opened")) {
                    isSolenoidOpen = true;
                } else if (message.contains("closed")) {
                    isSolenoidOpen = false;
                }

                binding.tvTriggerStatus.setText(message);
                if (message.equalsIgnoreCase(CommonConstants.BLE_SERVER_DOWN)) {
                    // Toast.makeText(getBaseContext(), "Bluetooth Connection lost", Toast.LENGTH_SHORT).show();
                    binding.tvTriggerStatus.setText("Bluetooth Connection lost");
                } else {
                    //Toast.makeText(getBaseContext(), message, Toast.LENGTH_SHORT).show();
                    binding.tvTriggerStatus.setText(message);
                }
            }
        });

    }


    public void startTrigger(String message) {
        if (!isSolenoidOpen) {
            connectBLEDeviceServer.trigger(message);
        } else {
            Toast.makeText(getBaseContext(), "Solenoid opened already.", Toast.LENGTH_SHORT).show();
        }
    }

    public void disconnectBLE() {
        if (connectBLEDeviceServer != null) {
            connectBLEDeviceServer.disconnect();
        }
    }


    private void OnBackMainScreen() {
        disconnectBLE();
        Intent returnIntent = new Intent();
        setResult(CommonConstants.DATA_BLE_CODE, returnIntent);
        finish();
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()){
            case R.id.btn_back:
                OnBackMainScreen();
                break;
            case R.id.btn_trigger:

                float timer = Float.parseFloat("0.5") * 60;
                startTrigger(String.format(CommonConstants.SOLENOID_OPEN, timer));
                break;
        }
    }
}
