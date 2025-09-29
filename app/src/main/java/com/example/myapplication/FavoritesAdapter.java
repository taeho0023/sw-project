package com.example.myapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.ArrayList;
import java.util.List;

public class FavoritesAdapter extends RecyclerView.Adapter<FavoritesAdapter.FavoriteViewHolder> {

    private List<CardItem> favoriteList;
    private final OnDeleteClickListener listener;

    // 삭제 버튼 클릭을 Activity에 전달하기 위한 인터페이스
    public interface OnDeleteClickListener {
        void onDeleteClick(CardItem item);
    }

    public FavoritesAdapter(List<CardItem> favoriteList, OnDeleteClickListener listener) {
        this.favoriteList = new ArrayList<>(favoriteList);
        this.listener = listener;
    }

    @NonNull
    @Override
    public FavoriteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_favorite, parent, false);
        return new FavoriteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FavoriteViewHolder holder, int position) {
        CardItem item = favoriteList.get(position);
        holder.bind(item, listener);
    }

    @Override
    public int getItemCount() {
        return favoriteList.size();
    }

    // 필터링된 새 목록으로 어댑터를 업데이트하는 메소드
    public void updateList(List<CardItem> newList) {
        favoriteList.clear();
        favoriteList.addAll(newList);
        notifyDataSetChanged(); // 목록이 변경되었음을 알림
    }

    // ViewHolder 클래스
    static class FavoriteViewHolder extends RecyclerView.ViewHolder {
        private final ImageView itemImage;
        private final TextView itemName, itemDesc, itemAbv, itemOrigin;
        private final ImageButton deleteButton;

        public FavoriteViewHolder(@NonNull View itemView) {
            super(itemView);
            itemImage = itemView.findViewById(R.id.item_image);
            itemName = itemView.findViewById(R.id.item_name);
            itemDesc = itemView.findViewById(R.id.item_desc);
            itemAbv = itemView.findViewById(R.id.item_abv);
            itemOrigin = itemView.findViewById(R.id.item_origin);
            deleteButton = itemView.findViewById(R.id.delete_button);
        }

        public void bind(final CardItem item, final OnDeleteClickListener listener) {
            itemName.setText(item.getName());
            itemDesc.setText(item.getDescription());
            itemAbv.setText("도수: " + item.getAbv());
            itemOrigin.setText("원산지: " + item.getOrigin());

            Glide.with(itemView.getContext())
                    .load(item.getImageUrl())
                    .into(itemImage);

            deleteButton.setOnClickListener(v -> listener.onDeleteClick(item));
        }
    }
}