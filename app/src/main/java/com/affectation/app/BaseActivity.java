package com.affectation.app;

import android.content.Context;
import android.content.res.Configuration;
import androidx.appcompat.app.AppCompatActivity;

public class BaseActivity extends AppCompatActivity {
    @Override
    protected void attachBaseContext(Context newBase) {
        DataManager dm = new DataManager(newBase);
        Configuration config = newBase.getResources().getConfiguration();
        config.fontScale = dm.getFontScale();
        super.attachBaseContext(newBase.createConfigurationContext(config));
    }
}
