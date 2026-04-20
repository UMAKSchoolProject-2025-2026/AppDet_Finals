package com.example.afinal.reels;

// Class for the reels / MOLD OR BLUEPRINT
public class ReelItem {

    //Fields for the reels
    private final String videoUrl;
    private final String thumbnailUrl;
    private final String restaurantName;
    private final String category;
    private final String reelType;
    private final String caption;
    private final String dishName;
    private final String price;

    //Constructor used for the list of reels

    public ReelItem(String videoUrl, String thumbnailUrl, String restaurantName,
                    String category, String reelType, String caption,
                    String dishName, String price) {
        this.videoUrl       = videoUrl;
        this.thumbnailUrl   = thumbnailUrl;
        this.restaurantName = restaurantName;
        this.category       = category;
        this.reelType       = reelType;
        this.caption        = caption;
        this.dishName       = dishName;
        this.price          = price;
    }

    //Getter and setter methods for the reels
    public boolean isDishReel()       { return "dish".equals(reelType); }

    public String getVideoUrl()       { return videoUrl; }
    public String getThumbnailUrl()   { return thumbnailUrl; }
    public String getRestaurantName() { return restaurantName; }
    public String getCategory()       { return category; }
    public String getReelType()       { return reelType; }
    public String getCaption()        { return caption; }
    public String getDishName()       { return dishName; }
    public String getPrice()          { return price; }
}