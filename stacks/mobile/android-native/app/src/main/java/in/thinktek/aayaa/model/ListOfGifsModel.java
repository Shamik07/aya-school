package in.thinktek.aayaa.model;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class ListOfGifsModel {
    @SerializedName("1")
    private final int gifId;
    @SerializedName("2")
    private final String gifLink;

    public ListOfGifsModel(int gifId, String gifLink) {
        this.gifId = gifId;
        this.gifLink = gifLink;
    }

    public int getGifId() {
        return gifId;
    }

    public String getGifLink() {
        return gifLink;
    }
}
