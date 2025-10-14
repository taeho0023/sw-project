// ImageSearchResponse.java

package com.example.myapplication;

import java.util.List;

public class ImageSearchResponse {
    // API 응답의 'items' 배열을 List로 받습니다.
    private List<ImageItem> items;

    // Getter
    public List<ImageItem> getItems() {
        return items;
    }
    // (Setter는 Gson이 처리하므로 생략 가능)
}