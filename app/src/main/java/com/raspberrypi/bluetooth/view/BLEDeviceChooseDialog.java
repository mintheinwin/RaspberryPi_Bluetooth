package com.raspberrypi.bluetooth.view;

import android.annotation.SuppressLint;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.raspberrypi.bluetooth.R;
import com.raspberrypi.bluetooth.adapter.BLEDeviceAdapter;
import com.raspberrypi.bluetooth.model.BLEDevice;

import java.util.List;

/*
Created by Min Thein Win on May/2024.
*/
public class BLEDeviceChooseDialog extends BLEDialogHolderFragment implements BLEDeviceAdapter.OnTagBLEDeviceListener {
    private View inflated;
    private BLEDeviceAdapter bleDeviceAdapter;
    private BLEDevice bleDevice;

    @SuppressLint("ClickableViewAccessibility")
    public BLEDeviceChooseDialog(AppCompatActivity activity, List<BLEDevice> bluetoothDeviceList, DialogListener callback) {
        super(activity, callback);
        super.stub.setLayoutResource(R.layout.dialog_choose_ble_device);
        inflated = super.stub.inflate();

        CustomRecyclerView recyclerView = inflated.findViewById(R.id.rv);
        TextView tv_not_found = inflated.findViewById(R.id.tv_not_found);
        recyclerView.setLayoutManager(new LinearLayoutManager(activity));
        if (bluetoothDeviceList.size() > 0) {
            recyclerView.setVisibility(View.VISIBLE);
            tv_not_found.setVisibility(View.GONE);
        } else {
            tv_not_found.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        }

        bleDeviceAdapter = new BLEDeviceAdapter(activity.getBaseContext(), bluetoothDeviceList, this::OnTagBLEDevice);
        recyclerView.setVerticalScrollBarEnabled(true);
        recyclerView.setHorizontalScrollBarEnabled(false);
        recyclerView.setAdapter(bleDeviceAdapter);
        bleDeviceAdapter.notifyDataSetChanged();
        TextView title = inflated.findViewById(R.id.txt_title);
        Button btnSave = inflated.findViewById(R.id.save_btn);
        Button btnCancel = inflated.findViewById(R.id.cancel_btn);

        // Display Popup dialog
        showDialog();

        title.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    int[] textLocation = new int[2];
                    title.getLocationOnScreen(textLocation);

                    if (event.getRawX() <= textLocation[0] + title.getTotalPaddingLeft()) {
                        // Left drawable was tapped
                        return true;
                    }


                    if (event.getRawX() >= textLocation[0] + title.getWidth() - title.getTotalPaddingRight()) {

                        // Right drawable was tapped
                         dismissDialog();
                         callback.OnClose();
                        return true;
                    }
                }
                return true;
            }
        });

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (bleDevice!=null) {
                    dismissDialog();
                    BLEDevice device = bleDevice;
                    callback.OnConfirm(device);
                }else {
                    Toast.makeText(v.getContext(), "Please Choose Device",Toast.LENGTH_SHORT).show();
                }

            }
        });
        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismissDialog();
                callback.OnTryAgain();
            }
        });

    }

    @Override
    public void OnTagBLEDevice(BLEDevice bleDevice) {
        this.bleDevice = bleDevice;
    }
}
