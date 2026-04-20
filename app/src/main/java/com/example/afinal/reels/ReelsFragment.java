package com.example.afinal.reels;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;
import com.example.afinal.R;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

//OUTPUT
//The Job of this class is to construct the reels and respond to user input

public class ReelsFragment extends Fragment implements ReelsAdapter.OnReelActionListener {

    private ViewPager2 viewPager;
    private ReelsViewModel viewModel;

    //Number of videos pre-loaded in the pool.
    private static final int POOL_SIZE = 3;
    private final List<ExoPlayer> playerPool    = new ArrayList<>();
    private final Map<Integer, ExoPlayer> playerCache = new HashMap<>();
    private List<ReelItem> reelList = new ArrayList<>();


    // Turns fragment into a view
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_reels, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        //Finds the viewpager2 in the layout and sets the adapter
        viewPager = view.findViewById(R.id.viewPager);
        viewPager.setOffscreenPageLimit(1);

        // Reduce swipe sensitivity slightly for accidental swipes
        viewPager.getChildAt(0);

        //Gets the ReelViewModel
        viewModel = new ViewModelProvider(this).get(ReelsViewModel.class);

        //Initalizes the pool
        initializePlayerPool();
        observeViewModel();

        // Triggers fetch only if data isn't already loaded
        viewModel.loadReels();
    }

    // Loads 3 exoplayers and stores them in a list called playerPool
    private void initializePlayerPool() {
        if (!playerPool.isEmpty()) return;
        for (int i = 0; i < POOL_SIZE; i++) {
            ExoPlayer p = new ExoPlayer.Builder(requireContext())
                    .build();
            p.setRepeatMode(Player.REPEAT_MODE_ONE);
            playerPool.add(p);
        }
    }

    private void observeViewModel() {
        //When the reels are loaded, setup the viewpager
        viewModel.getReels().observe(getViewLifecycleOwner(), reels -> {
            reelList = reels;
            setupViewPager(reels);
        });


        //When the reels fail to load, display a toast
        viewModel.getError().observe(getViewLifecycleOwner(), message -> {
            if (getContext() != null) {
                Toast.makeText(requireContext(),
                        "Failed to load reels: " + message,
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    //Wires the ViewPager2 to the data
    private void setupViewPager(List<ReelItem> reels) {
        // If adapter already set, just restore position we don't reset
        if (viewPager.getAdapter() != null) {
            int pos = viewModel.getSavedPosition();
            viewPager.setCurrentItem(pos, false);
            updatePlayerAssignment(pos);
            return;
        }

        //Creates the adapter and wires it to the viewpager
        ReelsAdapter adapter = new ReelsAdapter(reels, this);
        viewPager.setAdapter(adapter);

        //Fires when the user swipes to a new page
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {

            //figures out which page is currently being viewed
            @Override
            public void onPageSelected(int position) {
                viewModel.savePosition(position);
                updatePlayerAssignment(position);
            }
        });

        //Sets the initial position to the saved position or the first page
        viewPager.post(() -> {
            int startPos = viewModel.getSavedPosition();
            if (startPos < reels.size()) {
                viewPager.setCurrentItem(startPos, false);
            }
            updatePlayerAssignment(viewPager.getCurrentItem());
        });
    }


    //Updates the players that are being viewed
    private void updatePlayerAssignment(int currentPosition) {
        if (reelList.isEmpty()) return;

        // Build the window: previous, current, next
        Set<Integer> wanted = new HashSet<>();
        wanted.add(currentPosition);
        if (currentPosition > 0) wanted.add(currentPosition - 1);
        if (currentPosition < reelList.size() - 1) wanted.add(currentPosition + 1);

        // Release players outside the window back to the pool
        Iterator<Map.Entry<Integer, ExoPlayer>> it = playerCache.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, ExoPlayer> entry = it.next();
            if (!wanted.contains(entry.getKey())) {
                ExoPlayer p = entry.getValue();
                PlayerView pv = getPlayerViewAt(entry.getKey());
                if (pv != null) pv.setPlayer(null);
                p.stop();
                p.clearMediaItems();
                it.remove();
            }
        }

        // Assign pooled players to positions in the window
        for (int pos : wanted) {
            if (!playerCache.containsKey(pos)) {
                ExoPlayer available = findAvailablePlayer();
                if (available == null) continue;
                available.setMediaItem(
                        MediaItem.fromUri(reelList.get(pos).getVideoUrl()));
                available.prepare();
                available.setVolume(0f);
                available.setPlayWhenReady(false);
                playerCache.put(pos, available);
            }
        }

        // Attach players to views — unmute and play only the current one
        for (int pos : wanted) {
            ExoPlayer p  = playerCache.get(pos);
            PlayerView pv = getPlayerViewAt(pos);
            if (p == null || pv == null) continue;

            pv.setPlayer(p);

            if (pos == currentPosition) {
                p.setVolume(1f);
                p.setPlayWhenReady(true);
                p.play();
            } else {
                p.setVolume(0f);
                p.setPlayWhenReady(false);
            }
        }
    }

    //Finds an available player from the pool
    private ExoPlayer findAvailablePlayer() {
        for (ExoPlayer p : playerPool) {
            if (!playerCache.containsValue(p)) return p;
        }
        return null;
    }

    // Gets the PlayerView at the given position
    private PlayerView getPlayerViewAt(int position) {
        if (viewPager == null) return null;
        View child = viewPager.getChildAt(0);
        if (!(child instanceof RecyclerView)) return null;
        RecyclerView rv = (RecyclerView) child;
        RecyclerView.ViewHolder vh = rv.findViewHolderForAdapterPosition(position);
        if (vh == null) return null;
        return vh.itemView.findViewById(R.id.playerView);
    }


    //To be used in the Future
    @Override
    public void onOrderClicked(ReelItem item) {
        // TODO: wire to cart
        Toast.makeText(requireContext(),
                "Added " + item.getDishName() + " to cart",
                Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onRestaurantClicked(ReelItem item) {
        // TODO: navigate to restaurant profile
        Toast.makeText(requireContext(),
                "Opening " + item.getRestaurantName(),
                Toast.LENGTH_SHORT).show();
    }

    // ── Fragment lifecycle ───────────────────────────────────────────────────

    @Override
    public void onStart() {
        super.onStart();
        // Re-attach and play when returning to the fragment
        if (viewPager != null && !reelList.isEmpty()) {
            updatePlayerAssignment(viewModel.getSavedPosition());
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        // Pause all players when app goes to background
        for (ExoPlayer p : playerPool) p.pause();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (viewPager != null && !reelList.isEmpty()) {
            updatePlayerAssignment(viewPager.getCurrentItem());
        }
    }

    @Override
    public void onStop() {
        super.onStop();
        // Save position to ViewModel before fragment stops
        if (viewPager != null) {
            viewModel.savePosition(viewPager.getCurrentItem());
        }
        // Stop all players but don't release — pool is reused on return
        for (ExoPlayer p : playerPool) {
            p.stop();
            p.clearMediaItems();
        }
        playerCache.clear();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Release all players and clear references
        for (ExoPlayer p : playerPool) p.release();
        playerPool.clear();
        playerCache.clear();
        viewPager = null;
    }
}