package in.thinktek.aayaa.model.lists.library;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class LibrarySubjectsObjectModel {
    @SerializedName("library_subjects")
    private final List<LibrarySubjectsModel> librarySubjectsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public LibrarySubjectsObjectModel(List<LibrarySubjectsModel> librarySubjectsModel, String errorMessage, boolean error) {
        this.librarySubjectsModel = librarySubjectsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<LibrarySubjectsModel> getLibrarySubjectsModel() {
        return librarySubjectsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
