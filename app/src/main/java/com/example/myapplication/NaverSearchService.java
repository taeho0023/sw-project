package com.example.myapplication;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Query;

public interface NaverSearchService {

    // 1. 일반 키워드 지역 검색 API (Local Search) - 기존
    @GET("v1/search/local.json")
    Call<NaverSearchResponse> searchRestaurants(
            @Header("X-Naver-Client-Id") String clientId,
            @Header("X-Naver-Client-Secret") String clientSecret,
            @Query("query") String query,
            @Query("display") int display,
            @Query("start") int start,
            @Query("sort") String sort
    );

    // 🚨 2. 위치 기반 지역 검색 API (Local Search by Location) 추가
    // x(경도), y(위도), radius(반경) 파라미터를 추가하여 주변 가게를 검색합니다.
    @GET("v1/search/local.json")
    Call<NaverSearchResponse> searchRestaurantsByLocation(
            @Header("X-Naver-Client-Id") String clientId,
            @Header("X-Naver-Client-Secret") String clientSecret,
            @Query("query") String query,
            @Query("display") int display,
            @Query("start") int start,
            @Query("sort") String sort,
            @Query("x") double longitude, // 경도 (X)
            @Query("y") double latitude,  // 위도 (Y)
            @Query("radius") int radius   // 반경 (미터 단위)
    );

    // 3. 이미지 검색 API (Image Search) - 기존
    @GET("v1/search/image")
    Call<ImageSearchResponse> searchImage(
            @Header("X-Naver-Client-Id") String clientId,
            @Header("X-Naver-Client-Secret") String clientSecret,
            @Query("query") String query, // 가게 이름이 키워드로 들어감
            @Query("display") int display // 1로 설정하여 하나의 이미지 URL만 가져오는 것이 효율적입니다.
    );
}