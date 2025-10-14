// ImageItem.java

package com.example.myapplication;

public class ImageItem {
    // API 응답에서 이미지 URL이 담겨 있는 필드입니다.
    private String link;

    // Getter
    public String getLink() {
        return link;
    }
    // (Setter는 Gson이 처리하므로 생략 가능)
}