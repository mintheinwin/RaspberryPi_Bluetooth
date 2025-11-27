package com.raspberrypi.bluetooth.view;

import android.app.Dialog;
import android.graphics.drawable.ColorDrawable;
import android.view.ViewStub;
import android.view.Window;

import androidx.appcompat.app.AppCompatActivity;

import com.raspberrypi.bluetooth.R;
import com.raspberrypi.bluetooth.model.BLEDevice;

import java.lang.ref.WeakReference;

public class BLEDialogHolderFragment {

    DialogListener callback;
    private WeakReference<AppCompatActivity> activity;
    final Dialog dialog;
    ViewStub stub;

    // CONSTRUCTOR
    public BLEDialogHolderFragment(AppCompatActivity activity, DialogListener callback) {
        this.activity = new WeakReference<>(activity);
        this.callback = callback;

        //dialog = new Dialog(activity, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        dialog = new Dialog(activity, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(false);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(activity.getColor(R.color.black_overlay)));
        // Assign base holder
        dialog.setContentView(R.layout.dialog_holder);

        // ViewStub (in base holder) will hold specific layout based on the child class
        this.stub = dialog.findViewById(R.id.dialog_content);
    }

    // Display Dialog
    public void showDialog() {
        this.dialog.show();
    }

    // Hide Dialog
    public void dismissDialog() {
        this.dialog.dismiss();
    }

    // Interface for listener
    public interface DialogListener {
        void OnConfirm(BLEDevice bleDevice);
        void OnTryAgain();
        void OnClose();
    }

}
