package in.thinktek.aayaa.model.lists.schoolUsers.documents;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class DocumentsModel {
    @SerializedName("1")
    private final int documentId;
    @SerializedName("2")
    private final String title;
    @SerializedName("3")
    private final String description;
    @SerializedName("4")
    private final String link;
    @SerializedName("5")
    private final int documentUserId;
    @SerializedName("6")
    private final String dateCreated;

    public DocumentsModel(int documentId, String title, String description,
                          String link, int documentUserId, String dateCreated) {
        this.documentId = documentId;
        this.title = title;
        this.description = description;
        this.link = link;
        this.documentUserId = documentUserId;
        this.dateCreated = dateCreated;
    }

    public int getDocumentId() {
        return documentId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getLink() {
        return link;
    }

    public int getDocumentUserId() {
        return documentUserId;
    }

    public String getDateCreated() {
        return dateCreated;
    }
}
