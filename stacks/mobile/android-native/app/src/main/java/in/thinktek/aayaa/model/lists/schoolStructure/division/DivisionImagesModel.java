package in.thinktek.aayaa.model.lists.schoolStructure.division;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class DivisionImagesModel {

    @SerializedName("1")
    private final int schoolDivImageId;
    @SerializedName("2")
    private final String title;
    @SerializedName("3")
    private final String imageLink;

    public DivisionImagesModel(int schoolDivImageId, String title, String imageLink) {
        this.schoolDivImageId = schoolDivImageId;
        this.title = title;
        this.imageLink = imageLink;
    }

    public int getSchoolDivImageId() {
        return schoolDivImageId;
    }

    public String getTitle() {
        return title;
    }

    public String getImageLink() {
        return imageLink;
    }
}
