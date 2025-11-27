package com.raspberrypi.bluetooth.view;

public interface BLEChooseConnectListener {
    void OnConnectStatus(boolean status);
    void OnBLEMessage(String message);
}
