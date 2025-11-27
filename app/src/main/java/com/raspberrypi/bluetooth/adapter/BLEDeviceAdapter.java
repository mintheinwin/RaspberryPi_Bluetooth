package com.raspberrypi.bluetooth.adapter;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.raspberrypi.bluetooth.R;
import com.raspberrypi.bluetooth.model.BLEDevice;

import java.util.List;

/*
Created by Min Thein Win on June/2024.
*/

public class BLEDeviceAdapter extends RecyclerView.Adapter<BLEDeviceAdapter.ViewHolder> {

    private Context mContext;
    private OnTagBLEDeviceListener onTagBLEDeviceListener;
    private List<BLEDevice> bleDeviceList;
    private int selectedPosition = -1;
    private BLEDevice selectDevice;

    public BLEDeviceAdapter(Context context, List<BLEDevice> deviceList, OnTagBLEDeviceListener onTagBLEDeviceListener) {
        this.mContext = context;
        this.bleDeviceList = deviceList;
        this.onTagBLEDeviceListener = onTagBLEDeviceListener;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.bluetooth_device_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BLEDevice bleDevice = bleDeviceList.get(position);

        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.Q) {
            if (ActivityCompat.checkSelfPermission(mContext, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                return;
            }
        }

        holder.txtName.setText(bleDevice.getBluetoothDevice().getName());
        holder.radioButton.setChecked(bleDevice.isSelected());

        if (bleDevice.isSelected()){
           onTagBLEDeviceListener.OnTagBLEDevice(bleDevice);
        }

        holder.radioButton.setOnClickListener(v -> {
            selectedPosition = holder.getAdapterPosition();
            for (int i = 0; i < bleDeviceList.size(); i++) {
                bleDeviceList.get(i).setSelected(i == selectedPosition);
                onTagBLEDeviceListener.OnTagBLEDevice(bleDeviceList.get(i));
            }
            notifyDataSetChanged();
        });
    }

    @Override
    public int getItemCount() {
        return bleDeviceList.size();
    }

    public BLEDevice getSelectDevice() {
        return selectDevice;
    }

    public void setSelectDevice(BLEDevice selectDevice) {
        this.selectDevice = selectDevice;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        RadioButton radioButton;
        TextView txtName;

        public ViewHolder(View itemView) {
            super(itemView);
            radioButton = itemView.findViewById(R.id.rb_device);
            txtName = itemView.findViewById(R.id.txt_device_name);
        }
    }

    public interface OnTagBLEDeviceListener{
        void OnTagBLEDevice(BLEDevice bleDevice);
    }
}
