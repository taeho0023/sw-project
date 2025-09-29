package com.example.myapplication;

public class CardItem {
    private String imageUrl;
    private String name;
    private String description;
    private String abv;
    private String origin;
    private final boolean isAlcohol;

    // 1. 생성자에 boolean isAlcohol 파라미터를 추가합니다.
    public CardItem(String imageUrl, String name, String description, String abv, String origin, boolean isAlcohol) {
        this.imageUrl = imageUrl;
        this.name = name;
        this.description = description;
        this.abv = abv;
        this.origin = origin;
        this.isAlcohol = isAlcohol; // 이제 외부에서 받아온 값으로 초기화됩니다.
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getAbv() {
        return abv;
    }

    public String getOrigin() {
        return origin;
    }

    public boolean isAlcohol() {
        return isAlcohol;
    }
} // 2. 불필요했던 마지막 괄호를 삭제했습니다.