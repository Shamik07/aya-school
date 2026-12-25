package in.thinktek.aayaa.model.lists.home.teacherClass;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ClassMainObjectModel {
    @SerializedName("class")
    private final ClassObjectModel classObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ClassMainObjectModel(ClassObjectModel classObjectModel, String errorMessage, boolean error) {
        this.classObjectModel = classObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public ClassObjectModel getClassObjectModel() {
        return classObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
