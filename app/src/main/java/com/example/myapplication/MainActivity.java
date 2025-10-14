package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.bumptech.glide.Glide;
import com.example.myapplication.databinding.ItemCardContentBinding;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.tabs.TabLayout;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private final List<CardItem> alcoholList = new ArrayList<>();
    private final List<CardItem> foodList = new ArrayList<>();
    private int currentAlcoholIndex = 0;
    private int currentFoodIndex = 0;
    private boolean isShowingAlcohol = true;

    private CardView cardView;
    private GestureDetector gestureDetector;
    private DataManager dataManager;
    private ItemCardContentBinding cardContentBinding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dataManager = DataManager.getInstance();

        initViews();
        loadData();
        setupListeners();
    }

    private void initViews() {
        cardView = findViewById(R.id.card_view);
        View cardContentView = findViewById(R.id.card_content_layout);
        cardContentBinding = ItemCardContentBinding.bind(cardContentView);
    }

    private void loadData() {
        alcoholList.add(new CardItem("https://images.unsplash.com/photo-1589922258838-1f19f19abc4b?q=80&w=1974", "맥주", "시원하고 상쾌한 라거 맥주", "4.5%", "독일", true));
        alcoholList.add(new CardItem("https://images.unsplash.com/photo-1554118879-e453b3632f3d?q=80&w=2070", "소주", "깔끔한 맛이 일품인 증류주", "16.9%", "대한민국", true));
        alcoholList.add(new CardItem("https://images.unsplash.com/photo-1598214795333-3486660920a2?q=80&w=1887", "와인", "깊은 풍미의 레드 와인", "13.5%", "프랑스", true));
        alcoholList.add(new CardItem("https://images.unsplash.com/photo-1627916575307-a74136f48f4a?q=80&w=1964", "막걸리", "부드러운 목넘김의 전통주", "6.0%", "대한민국", true));

        foodList.add(new CardItem("https://images.unsplash.com/photo-1562967914-608f82629710?q=80&w=2073", "치킨", "바삭한 튀김옷의 진수", "N/A", "미국", false));
        foodList.add(new CardItem("https://images.unsplash.com/photo-1513104890138-7c749659a591?q=80&w=2070", "피자", "토핑과 치즈의 완벽한 조화", "N/A", "이탈리아", false));
        foodList.add(new CardItem("https://images.unsplash.com/photo-1598214795333-3486660920a2?q=80&w=1887", "파전", "비 오는 날 생각나는 맛", "N/A", "대한민국", false));

        showCurrentCard();
    }

    private void setupListeners() {
        TabLayout tabLayout = findViewById(R.id.tab_layout);
        tabLayout.addTab(tabLayout.newTab().setText("술"));
        tabLayout.addTab(tabLayout.newTab().setText("안주"));

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                isShowingAlcohol = (tab.getPosition() == 0);
                showCurrentCard();
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        findViewById(R.id.like_button).setOnClickListener(v -> swipeRight());
        findViewById(R.id.dislike_button).setOnClickListener(v -> swipeLeft());

        gestureDetector = new GestureDetector(this, new SwipeGestureListener());
        cardView.setOnTouchListener((v, event) -> {
            // gestureDetector가 터치 이벤트를 처리하도록 전달합니다.
            gestureDetector.onTouchEvent(event);
            // 항상 true를 반환하여 다른 터치 이벤트가 중복으로 발생하는 것을 막습니다.
            return true;
        });

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            // ✅ StoreActivity 실행 로직 추가
            if (itemId == R.id.navigation_store) {
                startActivity(new Intent(MainActivity.this, StoreActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                return true;
            }

            if (itemId == R.id.navigation_favorites) {
                startActivity(new Intent(MainActivity.this, FavoritesActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                return true;
            } else if (itemId == R.id.navigation_profile) {
                startActivity(new Intent(MainActivity.this, ProfileActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                return true;
            }
            return itemId == R.id.navigation_home; // 홈 탭 클릭 시에는 현재 액티비티 유지
        });
    }

    private class SwipeGestureListener extends GestureDetector.SimpleOnGestureListener {
        private static final int SWIPE_THRESHOLD = 100;
        private static final int SWIPE_VELOCITY_THRESHOLD = 100;

        @Override
        public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
            float diffX = e2.getX() - e1.getX();
            if (Math.abs(diffX) > SWIPE_THRESHOLD && Math.abs(velocityX) > SWIPE_VELOCITY_THRESHOLD) {
                if (diffX > 0) {
                    swipeRight();
                } else {
                    swipeLeft();
                }
                return true;
            }
            return false;
        }
    }

    private void showCurrentCard() {
        cardView.setAlpha(1.0f);
        cardView.setRotation(0);
        cardView.setTranslationX(0);

        List<CardItem> currentList = isShowingAlcohol ? alcoholList : foodList;
        int currentIndex = isShowingAlcohol ? currentAlcoholIndex : currentFoodIndex;

        if (currentIndex < currentList.size()) {
            CardItem currentItem = currentList.get(currentIndex);
            updateCardContent(currentItem);
        } else {
            showEmptyCardMessage();
        }
    }

    private void updateCardContent(CardItem item) {
        cardContentBinding.itemNameTextView.setText(item.getName());
        cardContentBinding.itemDescTextView.setText(item.getDescription());
        cardContentBinding.itemAbvTextView.setText("도수: " + item.getAbv());
        cardContentBinding.itemOriginTextView.setText("원산지: " + item.getOrigin());

        Glide.with(this)
                .load(item.getImageUrl())
                .into(cardContentBinding.itemImageView);
    }

    private void showEmptyCardMessage() {
        String category = isShowingAlcohol ? "술" : "안주";
        cardContentBinding.itemNameTextView.setText(category + " 끝!");
        cardContentBinding.itemDescTextView.setText("다른 카테고리를 확인해보세요.");
        cardContentBinding.itemAbvTextView.setText("");
        cardContentBinding.itemOriginTextView.setText("");
        Glide.with(this).clear(cardContentBinding.itemImageView);
    }

    private void swipeLeft() {
        handleSwipe(-1000f, false);
    }

    private void swipeRight() {
        handleSwipe(1000f, true);
    }

    private void handleSwipe(float translationX, boolean isLike) {
        List<CardItem> currentList = isShowingAlcohol ? alcoholList : foodList;
        int currentIndex = isShowingAlcohol ? currentAlcoholIndex : currentFoodIndex;

        if (currentIndex >= currentList.size()) return;

        animateCard(translationX, () -> {
            dataManager.incrementTotalSwipes();
            if (isLike) {
                CardItem currentItem = currentList.get(currentIndex);
                dataManager.addFavorite(currentItem, isShowingAlcohol);
                dataManager.incrementLikes();
            }

            if (isShowingAlcohol) {
                currentAlcoholIndex++;
            } else {
                currentFoodIndex++;
            }
            showCurrentCard();
        });
    }

    private void animateCard(float translationX, Runnable onEndAction) {
        cardView.animate()
                .translationX(translationX)
                .rotation(translationX / 40)
                .alpha(0f)
                .setDuration(500)
                .withEndAction(() -> {
                    cardView.setTranslationX(0);
                    cardView.setRotation(0);
                    cardView.setAlpha(1f);
                    onEndAction.run();
                })
                .start();
    }
}