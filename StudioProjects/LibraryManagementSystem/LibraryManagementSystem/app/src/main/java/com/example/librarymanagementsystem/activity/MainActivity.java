package com.example.librarymanagementsystem.activity;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.librarymanagementsystem.R;
import com.example.librarymanagementsystem.fragment.BooksFragment;
import com.example.librarymanagementsystem.fragment.HomeFragment;
import com.example.librarymanagementsystem.fragment.ReportsFragment;
import com.example.librarymanagementsystem.fragment.ReturnFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * FR-02 Dashboard.
 * Now hosts Bottom Navigation and Fragments.
 */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                selectedFragment = new HomeFragment();
            } else if (itemId == R.id.nav_books) {
                selectedFragment = new BooksFragment();
            } else if (itemId == R.id.nav_return) {
                selectedFragment = new ReturnFragment();
            } else if (itemId == R.id.nav_reports) {
                selectedFragment = new ReportsFragment();
            }

            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, selectedFragment)
                        .commit();
            }
            return true;
        });

        // Load default fragment
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new HomeFragment())
                    .commit();
        }
    }
}
