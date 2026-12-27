package com.example.matchride;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;



public class WelcomeActivity extends AppCompatActivity implements View.OnClickListener {

    Button btnLogOut;
    private AuthViewModel authViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_welcome);
        btnLogOut = findViewById(R.id.button_logout);
        btnLogOut.setOnClickListener(this);
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;


        });
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.button_logout) {
            authViewModel.signOut();
            startActivity(new Intent(this, OpenActivity.class));
            finish();
        }
    }
}