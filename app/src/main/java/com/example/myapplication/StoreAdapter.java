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

        // 1. 길찾기 버튼 기능 (주소 기반 Google Maps)
        holder.directionsButton.setOnClickListener(v -> {
            try {
                // 가게 주소를 URL 인코딩
                String encodedAddress = java.net.URLEncoder.encode(store.getAddress(), "UTF-8");
                // Google Maps URI 포맷 사용
                String uri = "http://maps.google.com/maps?daddr=" + encodedAddress;
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
                context.startActivity(intent);
            } catch (java.io.UnsupportedEncodingException e) {
                e.printStackTrace();
                Toast.makeText(context, "길찾기 주소 처리 오류.", Toast.LENGTH_SHORT).show();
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