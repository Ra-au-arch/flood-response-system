package com.floodresponse.citizen;

import android.app.Application;
import android.preference.PreferenceManager;
import com.floodresponse.citizen.data.repository.LocalDataManager;
import com.floodresponse.citizen.network.SessionManager;
import org.osmdroid.config.Configuration;

public class FloodCitizenApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        
        // Initialize osmdroid configuration for OpenStreetMap caching
        java.io.File osmdroidCache = new java.io.File(getCacheDir(), "osmdroid");
        if (!osmdroidCache.exists()) {
            osmdroidCache.mkdirs();
        }
        Configuration.getInstance().setOsmdroidBasePath(osmdroidCache);
        Configuration.getInstance().setOsmdroidTileCache(osmdroidCache);
        Configuration.getInstance().load(this, PreferenceManager.getDefaultSharedPreferences(this));
        Configuration.getInstance().setUserAgentValue(getPackageName());

        // Initialize local persistent data repository & SessionManager
        LocalDataManager.init(this);
        SessionManager.init(this);
        com.floodresponse.citizen.network.ApiClient.init(this);
    }
}
