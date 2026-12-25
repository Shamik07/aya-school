package in.thinktek.aayaa.model.lists.library;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class LibraryVideosObjectModel {
    @SerializedName("library_videos")
    private final List<LibraryVideosModel> libraryVideosModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public LibraryVideosObjectModel(List<LibraryVideosModel> libraryVideosModel,
                                    String errorMessage, boolean error) {
        this.libraryVideosModel = libraryVideosModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<LibraryVideosModel> getLibraryVideosModel() {
        return libraryVideosModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
