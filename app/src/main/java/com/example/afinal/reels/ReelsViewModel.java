package com.example.afinal.reels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import java.util.List;

//WAREHOUSE / BUFFER STORAGE
//Purpose: Handles communication between the fragment and the repository
public class ReelsViewModel extends ViewModel {
    private final ReelsRepository repository = new ReelsRepository();
    private final MutableLiveData<List<ReelItem>> reels = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private int savedPosition = 0;

    //stores the reels
    public LiveData<List<ReelItem>> getReels() {
        return reels;
    }

    //stores the error
    public LiveData<String> getError() {
        return error;
    }

    //Fetches the reels from the repository and stores them in the viewmodel
    public void loadReels() {
        // Only fetch if we don't have data already (handles rotation)
        if (reels.getValue() != null && !reels.getValue().isEmpty()) return;

        repository.getReels(new ReelsRepository.ReelsCallback() {
            @Override
            public void onSuccess(List<ReelItem> reelList) {
                reels.setValue(reelList);
            }

            @Override
            public void onError(String message) {
                error.setValue(message);
            }
        });
    }

    //Stores the position of the reels
    public void savePosition(int position) {
        this.savedPosition = position;
    }

    //Gets the position of the reels
    public int getSavedPosition() {
        return savedPosition;
    }
}
