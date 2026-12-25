package in.thinktek.aayaa.model.lists.library;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class LibraryBooksObjectModel {
    @SerializedName("library_books")
    private final List<LibraryBooksModel> libraryBooksModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public LibraryBooksObjectModel(List<LibraryBooksModel> libraryBooksModel, String errorMessage, boolean error) {
        this.libraryBooksModel = libraryBooksModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<LibraryBooksModel> getLibraryBooksModel() {
        return libraryBooksModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
