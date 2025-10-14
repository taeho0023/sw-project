package com.example.myapplication;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

public class StoreDetailActivity extends AppCompatActivity {

    public static final String EXTRA_STORE_DATA = "STORE_DATA";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // activity_store_detail.xml 레이아웃 파일과 연결
        setContentView(R.layout.activity_store_detail);

        // 1. Intent에서 LocalItem 데이터 받기
        // LocalItem이 Serializable을 구현했기 때문에 getSerializableExtra()를 사용합니다.
        LocalItem store = (LocalItem) getIntent().getSerializableExtra(EXTRA_STORE_DATA);

        if (store != null) {
            // 2. 받은 데이터를 화면 요소에 표시
            TextView nameTextView = findViewById(R.id.detail_store_name);
            TextView addressTextView = findViewById(R.id.detail_store_address);

            // 가게 이름과 주소를 설정
            nameTextView.setText(store.getTitle());
            addressTextView.setText(store.getAddress());

            // 툴바 제목을 가게 이름으로 설정 (선택 사항)
            setTitle(store.getTitle());

        } else {
            // 데이터가 제대로 넘어오지 않았을 때 에러 메시지 표시
            Toast.makeText(this, "가게 정보를 불러올 수 없습니다.", Toast.LENGTH_LONG).show();
            finish(); // Activity 종료
        }
    }
}