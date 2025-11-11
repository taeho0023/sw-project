package com.example.myapplication;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class StoreActivity extends AppCompatActivity implements StoreAdapter.OnStoreClickListener {

    private static final String CLIENT_ID = "R9Pm5VgCoS0_Ts96Vr77";
    private static final String CLIENT_SECRET = "OlDm8wf2Y5";
    private static final String BASE_URL = "https://openapi.naver.com/";
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1000;
    private static final String TAG = "StoreActivity";
    private static final String DEFAULT_QUERY = "술집"; // 기본 검색 키워드

    // 🚨 제거: 강남 대체 좌표 상수 (DEFAULT_LATITUDE, DEFAULT_LONGITUDE) 제거됨

    private RecyclerView recyclerView;
    private StoreAdapter adapter;
    private NaverSearchService apiService;
    private FusedLocationProviderClient fusedLocationClient;

    private TextView textViewCurrentLocation;
    private Geocoder geocoder;

    // 🚨 제거: isLocationValid 플래그 제거됨

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_store);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        textViewCurrentLocation = findViewById(R.id.text_current_location);
        geocoder = new Geocoder(this, Locale.KOREA);

        // Retrofit 인스턴스 초기화
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(NaverSearchService.class);

        // Fused Location Client 초기화
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        recyclerView = findViewById(R.id.recyclerViewStores);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new StoreAdapter(this, Collections.<LocalItem>emptyList(), this);
        recyclerView.setAdapter(adapter);

        setupBottomNavigation();

        // 초기 로드 시, 위치 기반 검색을 시도
        refreshStoreList();
    }

    // ... (setupBottomNavigation, onCreateOptionsMenu, onOptionsItemSelected 생략) ...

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

    // 옵션 메뉴 XML을 툴바에 연결
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_store_toolbar, menu);
        return true;
    }

    // 메뉴 아이템 클릭 이벤트 처리
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // 새로고침 버튼 ID 처리
        if (item.getItemId() == R.id.action_refresh) {
            refreshStoreList();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // 새로고침 로직: 위치 권한 체크 후 위치 기반 검색을 시작
    private void refreshStoreList() {
        Toast.makeText(this, "주변 가게를 다시 불러옵니다...", Toast.LENGTH_SHORT).show();
        textViewCurrentLocation.setText("검색 위치: 확인 중...");

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            // 권한이 없으면 요청
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
        } else {
            // 권한이 있으면 위치 가져오기 시작
            getCurrentLocationAndSearch();
        }
    }

    // 권한 요청 결과 처리
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // 권한 허용됨: 위치 가져오기 실행
                getCurrentLocationAndSearch();
            } else {
                // 권한 거부됨: 기본 검색으로 대체
                Toast.makeText(this, "위치 권한 거부, 일반 키워드로 검색합니다.", Toast.LENGTH_LONG).show();
                textViewCurrentLocation.setText("검색 위치: 권한 없음 (광역 검색)");
                // 위치 파라미터 0으로 일반 검색 호출
                searchRestaurants(DEFAULT_QUERY, 0, 0);
            }
        }
    }

    // 현재 위치 획득
    private void getCurrentLocationAndSearch() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, new OnSuccessListener<Location>() {
                    @Override
                    public void onSuccess(Location location) {
                        double latitude, longitude;

                        if (location != null) {
                            // 획득한 위치로 주소 변환 및 UI 업데이트
                            updateLocationTextView(location.getLatitude(), location.getLongitude());

                            latitude = location.getLatitude();
                            longitude = location.getLongitude();

                            // 획득한 위치로 Naver API 호출
                            searchRestaurants(DEFAULT_QUERY, latitude, longitude);
                        } else {
                            Toast.makeText(StoreActivity.this, "위치를 찾을 수 없습니다. 광역 검색을 시도합니다.", Toast.LENGTH_LONG).show();
                            textViewCurrentLocation.setText("검색 위치: 위치 획득 실패 (광역 검색)");
                            // 위치 정보가 없을 때 일반 검색 호출
                            searchRestaurants(DEFAULT_QUERY, 0, 0);
                        }
                    }
                });
    }

    // 위도/경도를 주소로 변환하여 TextView에 표시
    private String updateLocationTextView(double latitude, double longitude) {
        String displayArea = "주소를 찾을 수 없음";

        try {
            // Geocoder는 API 레벨 33 미만에서 메인 스레드에서 사용 가능하나, 안정성을 위해 주의 필요
            List<Address> addresses = geocoder.getFromLocation(latitude, longitude, 1);
            if (addresses != null && !addresses.isEmpty()) {
                Address address = addresses.get(0);

                // 시/군/구 레벨의 주소 (예: "강남구" 또는 "서울")를 찾으려 시도
                String area = address.getLocality() != null ? address.getLocality() : (address.getSubLocality() != null ? address.getSubLocality() : address.getThoroughfare());

                if (area != null && !area.isEmpty()) {
                    displayArea = area;
                } else if (address.getAddressLine(0) != null) {
                    displayArea = address.getAddressLine(0);
                }
            }
        } catch (IOException e) {
            Log.e(TAG, "Geocoder IOException: " + e.getMessage());
            displayArea = "주소 변환 오류 발생";
        } catch (IllegalArgumentException e) {
            Log.e(TAG, "Geocoder IllegalArgumentException: " + e.getMessage());
            displayArea = "유효하지 않은 좌표";
        }

        textViewCurrentLocation.setText("검색 위치: " + displayArea);
        return displayArea; // 최종 표시 주소 반환
    }


    // 위치 기반 검색을 포함하도록 기존 searchRestaurants 메서드 수정
    private void searchRestaurants(String query, double latitude, double longitude) {

        Call<NaverSearchResponse> call;

        if (latitude != 0 && longitude != 0) {
            // 위치 기반 검색. 반경 2km 설정 (2000미터)
            int radius = 2000;

            // Naver API는 X=경도, Y=위도 순서이므로, longitude, latitude 순서로 파라미터를 전달합니다.
            call = apiService.searchRestaurantsByLocation(
                    CLIENT_ID, CLIENT_SECRET, query, 20, 1, "random", longitude, latitude, radius
            );
            Log.d(TAG, "위치 기반 검색 시도: X=" + longitude + ", Y=" + latitude + ", Radius=" + radius);
            Toast.makeText(this, "현재 위치 주변(반경 2km) 가게를 검색합니다.", Toast.LENGTH_SHORT).show();
        } else {
            // 일반 키워드 검색 (위치 파라미터가 0, 0일 때)
            call = apiService.searchRestaurants(
                    CLIENT_ID, CLIENT_SECRET, query, 20, 1, "random"
            );
            Log.d(TAG, "일반 키워드 검색 시도: Query=" + query);

            Toast.makeText(this, "위치 정보 없이 광역 검색 중입니다. (먼 가게 포함 가능)", Toast.LENGTH_SHORT).show();
        }

        call.enqueue(new Callback<NaverSearchResponse>() {
            @Override
            public void onResponse(Call<NaverSearchResponse> call, Response<NaverSearchResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<LocalItem> results = response.body().getItems();

                    if (results.isEmpty()) {
                        Toast.makeText(StoreActivity.this, "주변에 '" + query + "' 관련 가게가 없습니다. 다른 키워드를 시도해 보세요.", Toast.LENGTH_LONG).show();
                        adapter.updateList(Collections.emptyList());
                        return;
                    }

                    fetchImagesForStores(results);
                    Log.d(TAG, "검색 성공, 총 개수: " + response.body().getTotal());
                } else {
                    Log.e(TAG, "지역 검색 실패: " + response.code() + ", 메시지: " + response.message());
                    Toast.makeText(StoreActivity.this, "가게 검색에 실패했습니다. (API 응답 오류)", Toast.LENGTH_SHORT).show();
                    adapter.updateList(Collections.emptyList());
                }
            }

            @Override
            public void onFailure(Call<NaverSearchResponse> call, Throwable t) {
                Log.e(TAG, "네트워크 오류: " + t.getMessage());
                Toast.makeText(StoreActivity.this, "네트워크 오류가 발생했습니다.", Toast.LENGTH_SHORT).show();
                adapter.updateList(Collections.emptyList());
            }
        });
    }

    // 개별 가게 이미지 URL을 검색하고 리사이클러 뷰를 업데이트합니다.
    private void fetchImagesForStores(List<LocalItem> storeList) {
        if (storeList.isEmpty()) {
            adapter.updateList(Collections.emptyList());
            return;
        }

        // 모든 이미지 검색 완료를 추적하기 위한 카운터
        AtomicInteger pendingCalls = new AtomicInteger(storeList.size());

        for (LocalItem store : storeList) {
            // LocalItem의 제목을 사용하여 이미지 검색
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

                    // 모든 비동기 호출이 완료되면 UI 스레드에서 어댑터 업데이트
                    if (pendingCalls.decrementAndGet() == 0) {
                        runOnUiThread(() -> adapter.updateList(storeList));
                    }
                }

                @Override
                public void onFailure(Call<ImageSearchResponse> call, Throwable t) {
                    Log.e(TAG, "이미지 검색 실패: " + store.getTitle() + ", 오류: " + t.getMessage());

                    // 이미지 검색 실패 시에도 전체 목록 업데이트를 위해 카운터 감소 및 체크
                    if (pendingCalls.decrementAndGet() == 0) {
                        runOnUiThread(() -> adapter.updateList(storeList));
                    }
                }
            });
        }
    }

    // OnStoreClickListener 인터페이스 메서드 구현
    @Override
    public void onStoreClick(LocalItem store) {
        Intent intent = new Intent(this, StoreDetailActivity.class);
        intent.putExtra("STORE_DATA", store);
        startActivity(intent);
    }
}
