package in.thinktek.aayaa.model.lists.schoolUsers.student;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class KidsFriendsAndTeachersModel {
    @SerializedName("1")
    private final String teacherName;
    @SerializedName("2")
    private final String teacherSkypeId;
    @SerializedName("3")
    private final String teacherImageLink;
    @SerializedName("4")
    private final String teacherUserSubAccountType;

    public KidsFriendsAndTeachersModel(String teacherName, String teacherSkypeId,
                                       String teacherImageLink, String teacherUserSubAccountType) {
        this.teacherName = teacherName;
        this.teacherSkypeId = teacherSkypeId;
        this.teacherImageLink = teacherImageLink;
        this.teacherUserSubAccountType = teacherUserSubAccountType;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public String getTeacherSkypeId() {
        return teacherSkypeId;
    }

    public String getTeacherImageLink() {
        return teacherImageLink;
    }

    public String getTeacherUserSubAccountType() {
        return teacherUserSubAccountType;
    }
}
