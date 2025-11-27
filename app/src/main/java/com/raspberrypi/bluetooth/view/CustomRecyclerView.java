package com.raspberrypi.bluetooth.view;

import android.content.Context;
import android.util.AttributeSet;

import androidx.recyclerview.widget.RecyclerView;

public class CustomRecyclerView extends RecyclerView {

    public CustomRecyclerView(Context context) {
        super(context);
    }

    public CustomRecyclerView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public CustomRecyclerView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
    }

    @Override
    public void onScrolled(int dx, int dy) {
        super.onScrolled(dx, dy);
        awakenScrollBars(); // This will make the scrollbars visible whenever scrolling occurs
    }

    @Override
    protected boolean awakenScrollBars() {
        return super.awakenScrollBars(30000); // The scrollbars will remain visible for 4 seconds after scrolling
    }
}