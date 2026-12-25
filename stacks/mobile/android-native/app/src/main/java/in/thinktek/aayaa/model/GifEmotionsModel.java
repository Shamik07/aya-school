package in.thinktek.aayaa.model;

import java.io.Serializable;

/**
 * Created by Shamik on 30-08-2016.
 */

public class GifEmotionsModel implements Serializable {
    private String gifEmotionId;
    private int image;

    public GifEmotionsModel() {
    }

    public GifEmotionsModel(int image, String gifEmotionId) {
        this.image = image;
        this.gifEmotionId = gifEmotionId;
    }

    public int getImage() {
        return image;
    }

    public void setImage(int image) {
        this.image = image;
    }

    public String getGifEmotionId() {
        return gifEmotionId;
    }

    public void setGifEmotionId(String gifEmotionId) {
        this.gifEmotionId = gifEmotionId;
    }
}