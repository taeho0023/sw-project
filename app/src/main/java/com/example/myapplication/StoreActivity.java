package com.example.myapplication;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar; // ✅ Toolbar import 추가
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView; // TextView import 추가 (툴바 제목 처리용)
import android.widget.Toast;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

// StoreAdapter.OnStoreClickListener 인터페이스 구현
public class StoreActivity extends AppCompatActivity implements StoreAdapter.OnStoreClickListener {

    // 💡 발급받은 네이버 API 키를 여기에 입력하세요.
    private static final String CLIENT_ID = "R9Pm5VgCoS0_Ts96Vr77";
    private static final String CLIENT_SECRET = "OlDm8wf2Y5";

    private static final String BASE_URL = "https://openapi.naver.com/";

    private RecyclerView recyclerView;
    private StoreAdapter adapter;
    private NaverSearchService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_store);

        // ✅ 1. 커스텀 Toolbar를 ActionBar로 설정
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // 툴바의 기본 제목(주변 가게)은 XML TextView로 표시되므로, 기본 제목을 숨깁니다.
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        // Retrofit 인스턴스를 한 번만 초기화
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(NaverSearchService.class);

        recyclerView = findViewById(R.id.recyclerViewStores);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new StoreAdapter(this, Collections.<LocalItem>emptyList(), this);
        recyclerView.setAdapter(adapter);

        setupBottomNavigation();
        searchRestaurants();
    }

    // ... (setupBottomNavigation, fetchImagesForStores, onStoreClick 메서드 생략 - 변경 없음) ...
    private void setupBottomNavigation() {
        BottomNavigationView navView = findViewById(R.id.bottom_navigation);
        navView.setSelectedItemId(R.id.navigation_store);

        navView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.navigation_home) {
                Intent intent = new Intent(this, MainActivity.class);
                startActivity(intent);
                finish(); return true;
            } else if (itemId == R.id.navigation_favorites) {
                Intent intent = new Intent(this, FavoritesActivity.class);
                startActivity(intent);
                finish(); return true;
            } else if (itemId == R.id.navigation_profile) {
                Intent intent = new Intent(this, ProfileActivity.class);
                startActivity(intent);
                finish(); return true;
            }
            return true;
        });
    }

    // ✅ 1. 옵션 메뉴 XML을 툴바에 연결
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // res/menu/menu_store_toolbar.xml 파일을 사용합니다.
        getMenuInflater().inflate(R.menu.menu_store_toolbar, menu);
        return true;
    }

    // ✅ 2. 메뉴 아이템 클릭 이벤트 처리
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // 새로고침 버튼 ID (res/menu/menu_store_toolbar.xml에 정의된 ID)
        if (item.getItemId() == R.id.action_refresh) {
            refreshStoreList();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // ✅ 3. 새로고침 로직: API 호출을 다시 시작
    private void refreshStoreList() {
        Toast.makeText(this, "주변 가게를 다시 불러옵니다...", Toast.LENGTH_SHORT).show();
        searchRestaurants();
    }


    private void searchRestaurants() {
        Call<NaverSearchResponse> call = apiService.searchRestaurants(
                CLIENT_ID, CLIENT_SECRET, "술집", 20, 1, "random"
        );

        call.enqueue(new Callback<NaverSearchResponse>() {
            @Override
            public void onResponse(Call<NaverSearchResponse> call, Response<NaverSearchResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<LocalItem> results = response.body().getItems();

                    fetchImagesForStores(results);

                    Log.d("NaverAPI", "1차 검색 성공, 총 개수: " + response.body().getTotal());
                } else {
                    Log.e("NaverAPI", "1차 지역 검색 실패: " + response.code() + ", 메시지: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<NaverSearchResponse> call, Throwable t) {
                Log.e("NaverAPI", "네트워크 오류: " + t.getMessage());
            }
        });
    }

    private void fetchImagesForStores(List<LocalItem> storeList) {
        if (storeList == null || storeList.isEmpty()) {
            adapter.updateList(Collections.emptyList());
            return;
        }

        AtomicInteger pendingCalls = new AtomicInteger(storeList.size());

        for (LocalItem store : storeList) {
            Call<ImageSearchResponse> imageCall = apiService.searchImage(
                    CLIENT_ID, CLIENT_SECRET, store.getTitle(), 1
            );

            imageCall.enqueue(new Callback<ImageSearchResponse>() {
                @Override
                public void onResponse(Call<ImageSearchResponse> call, Response<ImageSearchResponse> response) {
                    if (response.isSuccessful() && response.body() != null &&
                            !response.body().getItems().isEmpty()) {

                        String imageUrl = response.body().getItems().get(0).getLink();
                        store.setImageUrl(imageUrl);
                    }

                    if (pendingCalls.decrementAndGet() == 0) {
                        runOnUiThread(() -> adapter.updateList(storeList));
                    }
                }

                @Override
                public void onFailure(Call<ImageSearchResponse> call, Throwable t) {
                    if (pendingCalls.decrementAndGet() == 0) {
                        runOnUiThread(() -> adapter.updateList(storeList));
                    }
                    Log.e("NaverAPI", "이미지 검색 실패: " + t.getMessage());
                }
            });
        }
    }

    // ✅ OnStoreClickListener 인터페이스 메서드 구현
    @Override
    public void onStoreClick(LocalItem store) {
        Intent intent = new Intent(this, StoreDetailActivity.class);
        intent.putExtra("STORE_DATA", store);
        startActivity(intent);
    }
}