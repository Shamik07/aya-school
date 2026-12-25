package in.thinktek.aayaa.model.individual.appStructure;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualChapterObjectModel {
    @SerializedName("individual_chapter")
    private final IndividualChapterModel individualChapterModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualChapterObjectModel(IndividualChapterModel individualChapterModel, String errorMessage, boolean error) {
        this.individualChapterModel = individualChapterModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualChapterModel getIndividualChapterModel() {
        return individualChapterModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
