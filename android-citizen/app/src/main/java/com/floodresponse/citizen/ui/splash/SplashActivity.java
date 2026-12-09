package com.floodresponse.citizen.ui.splash;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import com.floodresponse.citizen.R;
import com.floodresponse.citizen.network.SessionManager;
import com.floodresponse.citizen.ui.auth.LoginActivity;
import com.floodresponse.citizen.ui.home.MainActivity;

@SuppressLint("CustomSplashScreen")
public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // 1.2-second splash transition checking persistent session
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (SessionManager.getInstance().isLoggedIn()) {
                Intent intent = new Intent(SplashActivity.this, MainActivity.class);
                startActivity(intent);
            } else {
                Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
                startActivity(intent);
            }
            finish();
        }, 1200);
    }
}
