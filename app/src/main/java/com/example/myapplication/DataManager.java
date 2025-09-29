package com.example.myapplication;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class DataManager {
    private static DataManager instance;

    // String 대신 CardItem 객체를 저장하여 더 많은 정보를 담도록 변경
    private final Set<CardItem> favorites = new HashSet<>();
    private int totalSwipes = 0;
    private int likes = 0;

    // 프로필 화면 통계를 위한 변수 추가
    private int likedAlcohols = 0;
    private int likedFoods = 0;

    // 외부에서 new DataManager()로 생성하지 못하도록 막습니다.
    private DataManager() {}

    // 이 메소드를 통해서만 DataManager 객체를 가져올 수 있습니다.
    public static synchronized DataManager getInstance() {
        if (instance == null) {
            instance = new DataManager();
        }
        return instance;
    }

    /**
     * '좋아요'한 아이템을 목록에 추가합니다.
     * @param item '좋아요'한 CardItem 객체
     * @param isAlcohol 해당 아이템이 '술' 카테고리인지 여부
     */
    public void addFavorite(CardItem item, boolean isAlcohol) {
        if (item != null) {
            // Set은 중복을 허용하지 않으므로, add()가 true를 반환하면 새로운 아이템이 추가된 것입니다.
            boolean isNew = favorites.add(item);
            if (isNew) { // 새로운 아이템일 경우에만 카테고리별 카운트를 증가시킵니다.
                if (isAlcohol) {
                    likedAlcohols++;
                } else {
                    likedFoods++;
                }
            }
        }
    }

    // 반환 타입을 List<CardItem>으로 변경
    public List<CardItem> getFavorites() {
        return new ArrayList<>(favorites);
    }

    public void incrementTotalSwipes() {
        totalSwipes++;
    }

    public void incrementLikes() {
        likes++;
    }

    public int getTotalSwipes() {
        return totalSwipes;
    }

    public int getLikes() {
        return likes;
    }

    // 프로필 통계를 위한 getter 메소드
    public int getLikedAlcohols() {
        return likedAlcohols;
    }

    public int getLikedFoods() {
        return likedFoods;
    }
    public void removeFavorite(CardItem item) {
        favorites.remove(item);
        // 필요하다면 likes, likedAlcohols, likedFoods 카운트도 줄여야 합니다.
    }

    public void clearFavorites() {
        favorites.clear();
        // likes, likedAlcohols, likedFoods 등 관련 변수 모두 0으로 초기화
    }

    // 모든 데이터를 초기화합니다.
    public void resetData() {
        favorites.clear();
        totalSwipes = 0;
        likes = 0;
        likedAlcohols = 0;
        likedFoods = 0;
    }
}