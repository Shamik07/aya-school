package in.thinktek.aayaa.model.lists.schoolStructure;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class SchoolStructureSchoolBusDriverHeadersModel {
    @SerializedName("1")
    private final String headerTitle;

    public SchoolStructureSchoolBusDriverHeadersModel(String headerTitle) {
        this.headerTitle = headerTitle;
    }

    public String getHeaderTitle() {
        return headerTitle;
    }
}
