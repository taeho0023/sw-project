package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.databinding.ActivityProfileBinding;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.Locale;

public class ProfileActivity extends AppCompatActivity {

    private ActivityProfileBinding binding;
    private DataManager dataManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dataManager = DataManager.getInstance();

        updateProfileStats();

        binding.resetButton.setOnClickListener(v -> {
            dataManager.resetData();
            updateProfileStats();
        });

        setupBottomNavigation();
    }

    private void updateProfileStats() {
        int totalSwipes = dataManager.getTotalSwipes();
        int likes = dataManager.getLikes();
        int alcoholCount = dataManager.getLikedAlcohols();
        int foodCount = dataManager.getLikedFoods();
        int totalFavorites = alcoholCount + foodCount;

        binding.totalSwipesValue.setText(String.valueOf(totalSwipes));
        binding.likesValue.setText(String.valueOf(likes));

        float likePercentage = (totalSwipes == 0) ? 0 : ((float) likes / totalSwipes) * 100;
        binding.likePercentageValue.setText(String.format(Locale.getDefault(), "%.0f%%", likePercentage));

        binding.alcoholProgress.setMax(totalFavorites);
        binding.alcoholProgress.setProgress(alcoholCount);
        float alcoholPercentage = (totalFavorites == 0) ? 0 : ((float) alcoholCount / totalFavorites) * 100;
        String alcoholProgressText = String.format(Locale.getDefault(), "술 %d/%d (%.0f%%)", alcoholCount, totalFavorites, alcoholPercentage);
        binding.alcoholProgressText.setText(alcoholProgressText);

        binding.foodProgress.setMax(totalFavorites);
        binding.foodProgress.setProgress(foodCount);
        float foodPercentage = (totalFavorites == 0) ? 0 : ((float) foodCount / totalFavorites) * 100;
        String foodProgressText = String.format(Locale.getDefault(), "안주 %d/%d (%.0f%%)", foodCount, totalFavorites, foodPercentage);
        binding.foodProgressText.setText(foodProgressText);

        if (totalSwipes == 0) {
            binding.summaryText.setText("아직 평가한 항목이 없습니다.\n홈에서 스와이프를 시작해보세요!");
        } else {
            binding.summaryText.setText(String.format(Locale.getDefault(), "총 %d번의 평가를 통해\n당신의 취향을 분석했습니다.", totalSwipes));
        }
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNavigationView = binding.bottomNavigation;
        bottomNavigationView.setSelectedItemId(R.id.navigation_profile);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.navigation_home) {
                startActivity(new Intent(getApplicationContext(), MainActivity.class));
                // finish()를 제거하여 화면이 종료되지 않도록 합니다.
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                return true;
            } else if (itemId == R.id.navigation_favorites) {
                startActivity(new Intent(getApplicationContext(), FavoritesActivity.class));
                // finish()를 제거하여 화면이 종료되지 않도록 합니다.
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                return true;
            }
            // 이미 프로필 화면일 경우 true를 반환하여 아무것도 하지 않도록 합니다.
            return itemId == R.id.navigation_profile;
        });
    }
}