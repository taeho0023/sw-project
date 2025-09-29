package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.myapplication.databinding.ActivityFavoritesBinding;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.tabs.TabLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class FavoritesActivity extends AppCompatActivity {

    private ActivityFavoritesBinding binding;
    private DataManager dataManager;
    private FavoritesAdapter adapter;
    private List<CardItem> allFavorites = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFavoritesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dataManager = DataManager.getInstance();

        setupRecyclerView();
        setupTabs();
        setupDeleteAllButton();
        setupBottomNavigation();

        loadFavorites();
    }

    private void loadFavorites() {
        allFavorites = new ArrayList<>(dataManager.getFavorites());
        updateEmptyViewVisibility();
        // 현재 선택된 탭에 맞게 목록을 다시 필터링합니다.
        int selectedTabPosition = binding.tabLayout.getSelectedTabPosition();
        filterList(selectedTabPosition);
        updateTabTitles();
    }

    private void setupRecyclerView() {
        adapter = new FavoritesAdapter(new ArrayList<>(), item -> {
            // 개별 아이템 삭제 로직
            dataManager.removeFavorite(item); // DataManager에서 아이템 삭제
            loadFavorites(); // 목록을 다시 불러와 화면 전체를 갱신
        });
        binding.favoritesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.favoritesRecyclerView.setAdapter(adapter);
    }

    private void setupTabs() {
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("전체"));
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("술"));
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("안주"));

        binding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                filterList(tab.getPosition());
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void filterList(int tabPosition) {
        List<CardItem> filteredList;
        if (tabPosition == 1) { // 술 탭
            filteredList = allFavorites.stream().filter(CardItem::isAlcohol).collect(Collectors.toList());
        } else if (tabPosition == 2) { // 안주 탭
            filteredList = allFavorites.stream().filter(item -> !item.isAlcohol()).collect(Collectors.toList());
        } else { // 전체 탭
            filteredList = new ArrayList<>(allFavorites);
        }
        adapter.updateList(filteredList);
    }

    private void updateTabTitles() {
        long alcoholCount = allFavorites.stream().filter(CardItem::isAlcohol).count();
        long foodCount = allFavorites.size() - alcoholCount;

        // 탭이 null이 아닌지 확인 후 제목 설정
        if (binding.tabLayout.getTabAt(0) != null) {
            binding.tabLayout.getTabAt(0).setText("전체 (" + allFavorites.size() + ")");
        }
        if (binding.tabLayout.getTabAt(1) != null) {
            binding.tabLayout.getTabAt(1).setText("술 (" + alcoholCount + ")");
        }
        if (binding.tabLayout.getTabAt(2) != null) {
            binding.tabLayout.getTabAt(2).setText("안주 (" + foodCount + ")");
        }
    }

    private void updateEmptyViewVisibility() {
        if (allFavorites.isEmpty()) {
            binding.emptyFavoritesText.setVisibility(View.VISIBLE);
            binding.favoritesRecyclerView.setVisibility(View.GONE);
        } else {
            binding.emptyFavoritesText.setVisibility(View.GONE);
            binding.favoritesRecyclerView.setVisibility(View.VISIBLE);
        }
    }

    private void setupDeleteAllButton() {
        binding.deleteAllButton.setOnClickListener(v -> {
            dataManager.clearFavorites(); // DataManager에서 전체 삭제
            loadFavorites(); // 화면 갱신
        });
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNavigationView = binding.bottomNavigation;
        bottomNavigationView.setSelectedItemId(R.id.navigation_favorites); // '찜' 메뉴 활성화
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.navigation_home) {
                startActivity(new Intent(getApplicationContext(), MainActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                return true;
            } else if (itemId == R.id.navigation_profile) {
                startActivity(new Intent(getApplicationContext(), ProfileActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                return true;
            }
            // 이미 찜 목록 화면이므로, 찜 아이콘을 다시 눌렀을 때는 아무것도 하지 않음
            return itemId == R.id.navigation_favorites;
        });
    }
}