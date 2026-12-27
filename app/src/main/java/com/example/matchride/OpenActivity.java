package com.example.matchride;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;

public class OpenActivity extends AppCompatActivity implements LoginListener,SignUpListener {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AuthViewModel authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        if (authViewModel.getCurrentUser() != null) {
            startActivity(new Intent(this, WelcomeActivity.class));
            finish();
            return;
        }
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_open);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        if(savedInstanceState == null) {
            loadLogin();
        }
    }

    public void loadLogin() {
        FragmentManager fm = getSupportFragmentManager();
        fm.beginTransaction()
                .replace(R.id.openFrame, LoginFragment.class,null)
                .setReorderingAllowed(true)
                .commit();
    }

    public void openSignUp(){
        FragmentManager fm = getSupportFragmentManager();
        fm.beginTransaction()
                .replace(R.id.openFrame, SignUpFragment.class,null)
                .setReorderingAllowed(true)
                .addToBackStack("name")
                .commit();
    }
    public void openLogin(){
        FragmentManager fm = getSupportFragmentManager();
        fm.beginTransaction()
                .replace(R.id.openFrame, LoginFragment.class,null)
                .setReorderingAllowed(true)
                .addToBackStack("name")
                .commit();
    }

    @Override
    public void onSignup() {
        openSignUp();
    }

    @Override
    public void onLogin() {
        openLogin();
    }

    @Override
    public void onSignUpSuccess() {
        startActivity(new Intent(this,WelcomeActivity.class));
        finish();
    }
}

