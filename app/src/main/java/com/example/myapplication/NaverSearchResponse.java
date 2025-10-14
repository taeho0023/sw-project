// NaverSearchResponse.java

package com.example.myapplication;

import java.util.List;

public class NaverSearchResponse {
    private String lastBuildDate;
    private int total;
    private int start;
    private int display;
    private List<LocalItem> items;

    // 'getTotal()' 오류 해결을 위한 Getter
    public int getTotal() {
        return total;
    }

    public List<LocalItem> getItems() {
        return items;
    }
    // 필요한 다른 Getter들도 여기에 정의해야 합니다.
}