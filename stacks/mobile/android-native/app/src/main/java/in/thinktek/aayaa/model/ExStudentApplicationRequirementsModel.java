package in.thinktek.aayaa.model;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class ExStudentApplicationRequirementsModel {
    @SerializedName("1")
    private final  String exStudentProofTitle;
    @SerializedName("2")
    private final  String exStudentProofDescription;

    public ExStudentApplicationRequirementsModel(String exStudentProofTitle, String exStudentProofDescription) {
        this.exStudentProofTitle = exStudentProofTitle;
        this.exStudentProofDescription = exStudentProofDescription;
    }

    public String getExStudentProofTitle() {
        return exStudentProofTitle;
    }

    public String getExStudentProofDescription() {
        return exStudentProofDescription;
    }
}
