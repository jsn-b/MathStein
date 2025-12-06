package com.mathpractice.app;

import android.app.admin.DeviceAdminReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

public class AdmReceiver  extends DeviceAdminReceiver {
    @Override
    public void onEnabled(Context cntxt, Intent intent)
    {
        Toast.makeText(cntxt.getApplicationContext(), "Protected from uninstalls",Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDisabled(Context cntxt, Intent intent)
    {
        Toast.makeText(cntxt.getApplicationContext(), "...",Toast.LENGTH_SHORT).show();
    }
}
