package in.thinktek.aayaa.model.lists.manageUsers;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class ManageUsersPrimeMainModel {
    @SerializedName("1")
    private final int mainId;
    @SerializedName("2")
    private final String userSubAccountType;
    @SerializedName("3")
    private final int userIsOnline;
    @SerializedName("5")
    private final String mainJobTitle;
    @SerializedName("6")
    private final String mainName;
    @SerializedName("7")
    private final String mainAbb;
    @SerializedName("8")
    private final int mainHasImage;
    @SerializedName("9")
    private final String mainImageLink;
    @SerializedName("c")
    private final String dateCreatedTag;

    public ManageUsersPrimeMainModel(int mainId, String userSubAccountType, int userIsOnline,
                                     String mainJobTitle, String mainName,
                                     String mainAbb, int mainHasImage, String mainImageLink,
                                     String dateCreatedTag) {
        this.mainId = mainId;
        this.userSubAccountType = userSubAccountType;
        this.userIsOnline = userIsOnline;
        this.mainJobTitle = mainJobTitle;
        this.mainName = mainName;
        this.mainAbb = mainAbb;
        this.mainHasImage = mainHasImage;
        this.mainImageLink = mainImageLink;
        this.dateCreatedTag = dateCreatedTag;
    }

    public int getMainId() {
        return mainId;
    }

    public String getUserSubAccountType() {
        return userSubAccountType;
    }

    public int getUserIsOnline() {
        return userIsOnline;
    }

    public String getMainJobTitle() {
        return mainJobTitle;
    }

    public String getMainName() {
        return mainName;
    }

    public String getMainAbb() {
        return mainAbb;
    }

    public int getMainHasImage() {
        return mainHasImage;
    }

    public String getMainImageLink() {
        return mainImageLink;
    }

    public String getDateCreatedTag() {
        return dateCreatedTag;
    }
}
