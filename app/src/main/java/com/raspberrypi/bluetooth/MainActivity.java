package com.raspberrypi.bluetooth;

import static android.Manifest.permission.BLUETOOTH_ADMIN;
import static android.Manifest.permission.BLUETOOTH_CONNECT;
import static android.Manifest.permission.BLUETOOTH_SCAN;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.raspberrypi.bluetooth.databinding.ActivityMainBinding;
import com.raspberrypi.bluetooth.model.BLEDevice;
import com.raspberrypi.bluetooth.model.BLEDeviceScanResultListener;
import com.raspberrypi.bluetooth.model.BluetoothScan;
import com.raspberrypi.bluetooth.model.CommonConstants;
import com.raspberrypi.bluetooth.view.BLEDeviceChooseDialog;
import com.raspberrypi.bluetooth.view.BLEDialogHolderFragment;

import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements BLEDeviceScanResultListener, View.OnClickListener, BLEDialogHolderFragment.DialogListener{

    private ActivityMainBinding binding;
    private int BLUETOOTH_PERMISSION_REQUEST_CODE = 102;

    private BluetoothScan bluetoothScan;
    private List<BLEDevice> bleDeviceList;
    private BluetoothAdapter bluetoothAdapter;
    private BLEDevice selectBLEDevice;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);

        requestAdminRolePermission();

        binding.btnSearchBle.setOnClickListener(this);

        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        //noinspection SimplifiableIfStatement
        if (id == R.id.action_settings) {
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private boolean isAccessBluetoothPermission() {
        int result1 = ContextCompat.checkSelfPermission(getApplicationContext(), BLUETOOTH_SCAN);
        int result2 = ContextCompat.checkSelfPermission(getApplicationContext(), BLUETOOTH_CONNECT);
        int result3 = ContextCompat.checkSelfPermission(getApplicationContext(), BLUETOOTH_ADMIN);
       // return result1 == PackageManager.PERMISSION_GRANTED && result2 == PackageManager.PERMISSION_GRANTED && result3 == PackageManager.PERMISSION_GRANTED;
        return result3 == PackageManager.PERMISSION_GRANTED;
    }

    private void requestAdminRolePermission() {
        if (!isAccessBluetoothPermission()) {
           /* ActivityCompat.requestPermissions(this, new String[]{BLUETOOTH_SCAN}, BLUETOOTH_PERMISSION_REQUEST_CODE);
            ActivityCompat.requestPermissions(this, new String[]{BLUETOOTH_CONNECT}, BLUETOOTH_PERMISSION_REQUEST_CODE);*/
            ActivityCompat.requestPermissions(this, new String[]{BLUETOOTH_ADMIN, BLUETOOTH_SCAN, BLUETOOTH_CONNECT}, BLUETOOTH_PERMISSION_REQUEST_CODE);
        }
    }

    ActivityResultLauncher<Intent> activityBleResultLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), new ActivityResultCallback<ActivityResult>() {
        @Override
        public void onActivityResult(ActivityResult result) {
            if (result.getResultCode() == RESULT_OK) {
                // Bluetooth is enabled
            } else {
                // The user declined to enable Bluetooth
            }
        }
    });

    @Override
    public void OnScanDeviceLoading() {
        binding.bleLoading.setVisibility(View.VISIBLE);
        binding.tvBleResult.setText(getString(R.string.scan_ble_process));
        binding.tvBleResult.setVisibility(View.VISIBLE);
    }

    @Override
    public void OnScanDeviceSuccess(List<BluetoothDevice> bluetoothDeviceList) {

        bluetoothScan.stopThread();
        binding.bleLoading.setVisibility(View.INVISIBLE);
        binding.tvBleResult.setVisibility(View.INVISIBLE);
        bleDeviceList = new ArrayList<>();
        if (bluetoothDeviceList != null){
        for (BluetoothDevice bleDevice : bluetoothDeviceList) {
            if (Build.VERSION.SDK_INT > Build.VERSION_CODES.Q) {
                if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                    return;
                }
                bleDeviceList.add(new BLEDevice(bleDevice, false));
            } else {
                bleDeviceList.add(new BLEDevice(bleDevice, false));
            }
        }
        }

        new BLEDeviceChooseDialog(this, bleDeviceList, this);
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()){
            case R.id.btn_search_ble:
                if (isAccessBluetoothPermission()) {
                    if (bluetoothAdapter.isEnabled()) {
                        OnScanDeviceLoading();
                        bluetoothScan = new BluetoothScan(this, this);
                        bluetoothScan.execute();
                    } else {
                        Intent enableBtIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
                        activityBleResultLauncher.launch(enableBtIntent);
                    }
                }
                break;
        }

    }

    @Override
    public void OnConfirm(BLEDevice bleDevice) {
        selectBLEDevice = bleDevice;
        Intent intent = new Intent(this,TriggerActivity.class);
        intent.putExtra("blueDevice",bleDevice);
        activityResultLauncher.launch(intent);
    }

    @Override
    public void OnTryAgain() {
        OnScanDeviceLoading();
        bluetoothScan = new BluetoothScan(this, this);
        bluetoothScan.execute();
    }

    @Override
    public void OnClose() {
        binding.btnSearchBle.setEnabled(true);
    }


    // Define the contract
    ActivityResultLauncher<Intent> activityResultLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), new ActivityResultCallback<ActivityResult>() {
        @Override
        public void onActivityResult(ActivityResult result) {
            if (result.getResultCode() == CommonConstants.DATA_BLE_CODE) {
                Intent data = result.getData();
                if (data != null) {
                    BLEDevice bleDevice = data.getParcelableExtra("blueDevice");
                    if (bleDevice!=null) {
                      selectBLEDevice=bleDevice;
                    }
                }
            }
        }
    });
}