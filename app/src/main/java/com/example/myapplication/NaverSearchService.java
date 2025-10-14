package com.example.myapplication;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Query;

public interface NaverSearchService {

    // 1. 기존 지역 검색 API (Local Search)
    @GET("v1/search/local.json")
    Call<NaverSearchResponse> searchRestaurants(
            @Header("X-Naver-Client-Id") String clientId,
            @Header("X-Naver-Client-Secret") String clientSecret,
            @Query("query") String query,
            @Query("display") int display,
            @Query("start") int start,
            @Query("sort") String sort
    );

    // ✅ 2. 이미지 검색 API (Image Search) 추가
    // Local Search에서 얻은 가게 이름을 쿼리로 사용하여 이미지를 검색합니다.
    @GET("v1/search/image")
    Call<ImageSearchResponse> searchImage(
            @Header("X-Naver-Client-Id") String clientId,
            @Header("X-Naver-Client-Secret") String clientSecret,
            @Query("query") String query, // 가게 이름이 키워드로 들어감
            @Query("display") int display // 1로 설정하여 하나의 이미지 URL만 가져오는 것이 효율적입니다.
    );
}