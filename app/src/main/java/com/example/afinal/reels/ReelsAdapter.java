package com.example.afinal.reels;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.media3.ui.PlayerView;
import androidx.recyclerview.widget.RecyclerView;
import com.example.afinal.R;
import java.util.List;

// ASSEMBLY
// Acts a bridge between the data and the view,
public class ReelsAdapter extends RecyclerView.Adapter<ReelsAdapter.ReelViewHolder> {

    //Fields for the adapter
    private final List<ReelItem> reelList;
    private OnReelActionListener listener;

    public interface OnReelActionListener {
        void onOrderClicked(ReelItem item);
        void onRestaurantClicked(ReelItem item);
    }

    // Constructor for the adapter
    public ReelsAdapter(List<ReelItem> reelList, OnReelActionListener listener) {
        this.reelList = reelList;
        this.listener = listener;
    }

    // Creates the viewholder that will be used to display the reels
    @NonNull @Override
    public ReelViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_reel, parent, false);
        return new ReelViewHolder(view);
    }


    // Binds the data to the viewholder which allows dynamic changes to the view
    @Override
    public void onBindViewHolder(@NonNull ReelViewHolder holder, int position) {
        ReelItem item = reelList.get(position);

        holder.tvRestaurantName.setText(item.getRestaurantName());
        holder.tvDishName.setText(item.getDishName());
        holder.tvPrice.setText(item.getPrice());
        holder.playerView.setTag(item.getVideoUrl());

        holder.tvRestaurantName.setOnClickListener(v -> listener.onRestaurantClicked(item));
    }

    // Gets the number of reels
    @Override public int getItemCount() { return reelList.size(); }

    // Purpose: Creates a viewholder for the reels
    static class ReelViewHolder extends RecyclerView.ViewHolder {
        PlayerView playerView;
        TextView tvRestaurantName, tvDishName, tvPrice;

        // Constructor for the viewholder
        ReelViewHolder(View itemView) {
            super(itemView);
            playerView       = itemView.findViewById(R.id.playerView);
            tvRestaurantName = itemView.findViewById(R.id.tvRestaurantName);
            tvDishName       = itemView.findViewById(R.id.tvDishName);
            tvPrice          = itemView.findViewById(R.id.tvPrice);
        }
    }
}
