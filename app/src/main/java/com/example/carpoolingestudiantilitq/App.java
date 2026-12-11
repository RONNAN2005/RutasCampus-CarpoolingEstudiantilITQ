package com.example.carpoolingestudiantilitq;

import android.app.Application;
import com.example.carpoolingestudiantilitq.util.ThemePreferences;

public class App extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        ThemePreferences.applySavedTheme(this);
    }
}
