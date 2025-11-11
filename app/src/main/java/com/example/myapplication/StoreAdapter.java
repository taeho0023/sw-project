package com.example.myapplication;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class StoreAdapter extends RecyclerView.Adapter<StoreAdapter.StoreViewHolder> {

    private List<LocalItem> storeList;
    private Context context;
    private OnStoreClickListener listener;

    public interface OnStoreClickListener {
        void onStoreClick(LocalItem store);
    }

    public StoreAdapter(Context context, List<LocalItem> storeList, OnStoreClickListener listener) {
        this.context = context;
        this.storeList = storeList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public StoreViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_store, parent, false);
        return new StoreViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StoreViewHolder holder, int position) {
        LocalItem store = storeList.get(position);

        // 이미지 URL 설정
        String imageUrl = store.getImageUrl();

        // Glide를 사용하여 이미지 로드
        if (imageUrl != null && !imageUrl.isEmpty()) {
            Glide.with(context)
                    .load(imageUrl)
                    .placeholder(R.drawable.ic_launcher_foreground)
                    .into(holder.storeImage);
        } else {
            holder.storeImage.setImageResource(0);
            holder.storeImage.setBackgroundResource(R.drawable.ic_launcher_foreground);
        }

        // 데이터 바인딩 로직
        holder.storeName.setText(store.getTitle());
        String detailText = store.getCategory() + " · " + store.getAddress();
        holder.storeDetail.setText(detailText);

        holder.rating.setText("4.0");

        // 카드 전체 클릭 리스너 설정 (상세 Activity 전환)
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onStoreClick(store);
            }
        });

        // 🚨 1. 길찾기 버튼 기능 (네이버 지도로 변경)
        holder.directionsButton.setOnClickListener(v -> {
            try {
                // 네이버 지도는 도로명 주소를 선호하지만, 일반 주소를 사용해도 작동함
                String destination = store.getRoadAddress();
                if (destination == null || destination.isEmpty()) {
                    destination = store.getAddress();
                }

                if (destination == null || destination.isEmpty()) {
                    Toast.makeText(context, "가게 주소 정보가 없어 길찾기가 불가능합니다.", Toast.LENGTH_SHORT).show();
                    return;
                }

                // 주소를 URL 인코딩
                String encodedDestination = java.net.URLEncoder.encode(destination, "UTF-8");

                // 🚨 네이버 지도 앱 실행 URI 스키마
                // start=현재위치(생략하면 네이버가 자동으로 현재 위치 파악)
                // destination=도착지 주소, target=길찾기 유형(all, drive, walk, public)
                String uriString = "naversearchapp://route?public=true&destination=" + encodedDestination + "&target=drive&appname=" + context.getPackageName();

                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uriString));

                // 네이버 지도 앱이 설치되어 있는지 확인
                if (intent.resolveActivity(context.getPackageManager()) != null) {
                    context.startActivity(intent);
                } else {
                    // 앱이 설치되어 있지 않다면 웹 브라우저로 네이버 지도 길찾기 페이지 연결
                    String webUrl = "https://map.naver.com/v5/search/" + encodedDestination;
                    Intent webIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(webUrl));
                    context.startActivity(webIntent);
                }

            } catch (java.io.UnsupportedEncodingException e) {
                e.printStackTrace();
                Toast.makeText(context, "길찾기 주소 처리 오류.", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(context, "길찾기 앱 실행 중 오류가 발생했습니다.", Toast.LENGTH_SHORT).show();
            }
        });

        // 2. '상세 보기' 버튼 기능 (네이버 상세 페이지 링크)
        holder.callButton.setOnClickListener(v -> {
            String linkUrl = store.getLink();
            if (linkUrl != null && !linkUrl.isEmpty()) {
                try {
                    // Intent.ACTION_VIEW로 웹 브라우저를 열어 상세 페이지로 이동
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(linkUrl));
                    context.startActivity(intent);
                } catch (Exception e) {
                    Toast.makeText(context, "가게 상세 정보를 찾을 수 없습니다.", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(context, "가게 상세 정보 링크가 없습니다.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return storeList.size();
    }

    public void updateList(List<LocalItem> newList) {
        this.storeList = newList;
        notifyDataSetChanged();
    }

    public static class StoreViewHolder extends RecyclerView.ViewHolder {

        TextView storeName;
        TextView storeDetail;
        TextView rating;
        ImageView storeImage;
        Button directionsButton;
        Button callButton; // 이제 '상세 보기' 버튼으로 사용

        public StoreViewHolder(View itemView) {
            super(itemView);
            storeName = itemView.findViewById(R.id.text_store_name);
            storeDetail = itemView.findViewById(R.id.text_store_detail);
            rating = itemView.findViewById(R.id.text_rating);
            storeImage = itemView.findViewById(R.id.store_image);
            directionsButton = itemView.findViewById(R.id.button_directions);
            callButton = itemView.findViewById(R.id.button_call);
        }
    }
}
