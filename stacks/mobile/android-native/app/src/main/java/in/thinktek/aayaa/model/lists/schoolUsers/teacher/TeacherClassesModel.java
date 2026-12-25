package in.thinktek.aayaa.model.lists.schoolUsers.teacher;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class TeacherClassesModel {
    @SerializedName("1")
    private final int schoolClassId;
    @SerializedName("2")
    private final String className;
    @SerializedName("3")
    private final int classHasImage;
    @SerializedName("4")
    private final String classImageLink;
    @SerializedName("5")
    private final String classAbb;

    public TeacherClassesModel(int schoolClassId, String className,
                               int classHasImage, String classImageLink,
                               String classAbb) {
        this.schoolClassId = schoolClassId;
        this.className = className;
        this.classHasImage = classHasImage;
        this.classImageLink = classImageLink;
        this.classAbb = classAbb;
    }

    public int getSchoolClassId() {
        return schoolClassId;
    }

    public String getClassName() {
        return className;
    }

    public int getClassHasImage() {
        return classHasImage;
    }

    public String getClassImageLink() {
        return classImageLink;
    }

    public String getClassAbb() {
        return classAbb;
    }
}
