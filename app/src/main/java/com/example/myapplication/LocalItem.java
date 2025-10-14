package com.example.myapplication;

import java.io.Serializable;

// Serializable 구현: Intent로 객체를 전달하고, 이미지 URL 필드를 추가했습니다.
public class LocalItem implements Serializable {

    private static final long serialVersionUID = 1L;

    // API 응답 필드
    private String title;
    private String link;
    private String category;
    private String description;
    private String telephone;
    private String address;
    private String roadAddress;
    private String mapx;
    private String mapy;

    // ✅ 이미지 URL을 저장할 새 필드 추가
    private String imageUrl;

    // 💡 Getter

    public String getTitle() {
        return title;
    }

    public String getLink() {
        return link;
    }

    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public String getTelephone() {
        return telephone;
    }

    public String getAddress() {
        return address;
    }

    public String getRoadAddress() {
        return roadAddress;
    }

    public String getMapx() {
        return mapx;
    }

    public String getMapy() {
        return mapy;
    }

    // ✅ imageUrl Getter 추가
    public String getImageUrl() {
        return imageUrl;
    }

    // 💡 Setter

    public void setTitle(String title) {
        this.title = title;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void setRoadAddress(String roadAddress) {
        this.roadAddress = roadAddress;
    }

    public void setMapx(String mapx) {
        this.mapx = mapx;
    }

    public void setMapy(String mapy) {
        this.mapy = mapy;
    }

    // ✅ imageUrl Setter 추가
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}