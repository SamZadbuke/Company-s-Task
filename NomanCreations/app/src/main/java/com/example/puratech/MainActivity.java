package com.example.puratech;



import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.WindowManager;
import android.webkit.WebViewClient;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.puratechsolutions.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Check network connection first
        if (!isNetworkConnected(this)) {
            Toast.makeText(this, "No internet connection", Toast.LENGTH_LONG).show();
            finish(); // Optional: Close activity if there's no connection
            return;
        }

        // Initialize ViewBinding and WebView
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.Webview.getSettings().setJavaScriptEnabled(true);
        binding.Webview.getSettings().setDomStorageEnabled(true);
        binding.Webview.loadUrl("https://puratech.co.in/");
        binding.Webview.setWebViewClient(new WebViewClient());

        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE
        );

    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK && binding.Webview.canGoBack()) {
            binding.Webview.goBack();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    // Utility method to check network connectivity
    public static boolean isNetworkConnected(Context context) {
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);

        if (cm != null) {
            NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
            return activeNetwork != null && activeNetwork.isConnected();
        }

        return false;
    }
}

