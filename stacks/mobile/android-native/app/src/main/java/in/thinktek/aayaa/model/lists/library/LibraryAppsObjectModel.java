package in.thinktek.aayaa.model.lists.library;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class LibraryAppsObjectModel {
    @SerializedName("library_apps")
    private final List<LibraryAppsModel> libraryAppsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public LibraryAppsObjectModel(List<LibraryAppsModel> libraryAppsModel, String errorMessage, boolean error) {
        this.libraryAppsModel = libraryAppsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<LibraryAppsModel> getLibraryAppsModel() {
        return libraryAppsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
