package com.example.masillaemallae;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.LinearInterpolator;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.masillaemallae.databinding.ActivityMainBinding;
import com.google.android.material.tabs.TabLayout;

import java.util.Arrays;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding; // ViewBinding 변수

    // 카드에 표시될 데이터
    private final List<String> alcohols = Arrays.asList("소주", "맥주", "막걸리", "와인", "위스키", "칵테일");
    private final List<String> foods = Arrays.asList("치킨", "피자", "파전", "삼겹살", "족발", "곱창");

    private int alcoholIndex = 0;
    private int foodIndex = 0;

    // 스와이프를 위한 변수
    private float dX;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // ViewBinding 초기화
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // 시스템 바 영역을 피하도록 패딩 설정 (필수는 아님)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setupTabs();
        setupButtons();
        setupCardTouchListener(); // 카드 터치 리스너 설정 추가
        updateCardContent(); // 첫 번째 카드 표시
    }

    // 탭 설정
    private void setupTabs() {
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("술"));
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("안주"));

        binding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                // 탭이 선택될 때마다 카드 내용을 업데이트
                updateCardContent();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });
    }

    // 버튼 클릭 리스너 설정
    private void setupButtons() {
        binding.likeButton.setOnClickListener(v -> animateCardOut(true));
        binding.dislikeButton.setOnClickListener(v -> animateCardOut(false));
    }

    // 카드 스와이프를 위한 터치 리스너 설정
    @SuppressLint("ClickableViewAccessibility")
    private void setupCardTouchListener() {
        binding.cardView.setOnTouchListener((view, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    // 터치가 시작된 지점의 좌표를 저장
                    dX = view.getX() - event.getRawX();
                    return true;

                case MotionEvent.ACTION_MOVE:
                    // 손가락 움직임에 따라 카드를 실시간으로 이동시키고 회전
                    float newX = event.getRawX() + dX;
                    float rotation = (newX / (float) getResources().getDisplayMetrics().widthPixels) * 30f;
                    view.animate()
                            .x(newX)
                            .rotation(rotation)
                            .setDuration(0)
                            .start();
                    return true;

                case MotionEvent.ACTION_UP:
                    // 손가락을 뗐을 때 카드의 위치를 확인
                    float upX = view.getX();
                    float screenWidth = getResources().getDisplayMetrics().widthPixels;

                    // 화면의 1/4 이상 좌우로 움직였으면 스와이프로 간주
                    if (upX > screenWidth / 4) {
                        animateCardOut(true); // 오른쪽 스와이프 (Like)
                    } else if (upX < -screenWidth / 4) {
                        animateCardOut(false); // 왼쪽 스와이프 (Dislike)
                    } else {
                        // 충분히 움직이지 않았으면 카드를 원래 위치로 되돌림
                        view.animate()
                                .translationX(0)
                                .rotation(0)
                                .setDuration(300)
                                .start();
                    }
                    return true;
            }
            return false;
        });
    }


    // 카드 내용 업데이트
    private void updateCardContent() {
        int selectedTabPosition = binding.tabLayout.getSelectedTabPosition();
        String cardText = "";

        if (selectedTabPosition == 0) { // '술' 탭
            if (alcoholIndex < alcohols.size()) {
                cardText = alcohols.get(alcoholIndex);
            } else {
                cardText = "술 끝!";
            }
        } else { // '안주' 탭
            if (foodIndex < foods.size()) {
                cardText = foods.get(foodIndex);
            } else {
                cardText = "안주 끝!";
            }
        }
        binding.cardContentText.setText(cardText);
    }

    // 카드가 화면 밖으로 날아가는 애니메이션
    private void animateCardOut(boolean isLike) {
        // 이미 움직이고 있는 카드는 또 애니메이션을 실행하지 않도록 방지
        if (binding.cardView.getAlpha() < 1f) {
            return;
        }

        float targetX = isLike ? 1000f : -1000f; // '좋아요'는 오른쪽, '싫어요'는 왼쪽으로
        float rotation = isLike ? 30f : -30f;

        binding.cardView.animate()
                .translationX(targetX)
                .rotation(rotation)
                .alpha(0f)
                .setDuration(500)
                .setInterpolator(new LinearInterpolator())
                .withEndAction(() -> {
                    // 애니메이션이 끝난 후 실행될 코드
                    int selectedTabPosition = binding.tabLayout.getSelectedTabPosition();
                    if (selectedTabPosition == 0) {
                        alcoholIndex++;
                    } else {
                        foodIndex++;
                    }

                    // 카드를 원래 위치로 즉시 되돌리고 다음 내용을 표시
                    binding.cardView.setTranslationX(0);
                    binding.cardView.setRotation(0);
                    binding.cardView.setAlpha(1f);
                    updateCardContent();
                })
                .start();
    }
}

