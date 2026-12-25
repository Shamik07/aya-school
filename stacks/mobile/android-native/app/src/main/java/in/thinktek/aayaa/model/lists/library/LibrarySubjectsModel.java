package in.thinktek.aayaa.model.lists.library;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class LibrarySubjectsModel {
    @SerializedName("1")
    private final int librarySubjectId;
    @SerializedName("2")
    private final String librarySubjectTitle;
    @SerializedName("3")
    private final int librarySubjectHasImage;
    @SerializedName("4")
    private final String librarySubjectImageLink;
    @SerializedName("5")
    private final String librarySubjectAbb;

    public LibrarySubjectsModel(int library_subject_id, String library_subject_title, int library_subject_has_image,
                                String library_subject_image_link, String library_subject_abb) {
        librarySubjectId = library_subject_id;
        librarySubjectTitle = library_subject_title;
        librarySubjectHasImage = library_subject_has_image;
        librarySubjectImageLink = library_subject_image_link;
        librarySubjectAbb = library_subject_abb;
    }

    public int getLibrarySubjectId() {
        return librarySubjectId;
    }

    public String getLibrarySubjectTitle() {
        return librarySubjectTitle;
    }

    public int getLibrarySubjectHasImage() {
        return librarySubjectHasImage;
    }

    public String getLibrarySubjectImageLink() {
        return librarySubjectImageLink;
    }

    public String getLibrarySubjectAbb() {
        return librarySubjectAbb;
    }
}
