package in.thinktek.aayaa.model.lists.library;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class LibraryGamesObjectModel {
    @SerializedName("library_games")
    private final List<LibraryGamesModel> libraryGamesModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public LibraryGamesObjectModel(List<LibraryGamesModel> libraryGamesModel, String errorMessage, boolean error) {
        this.libraryGamesModel = libraryGamesModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<LibraryGamesModel> getLibraryGamesModel() {
        return libraryGamesModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
