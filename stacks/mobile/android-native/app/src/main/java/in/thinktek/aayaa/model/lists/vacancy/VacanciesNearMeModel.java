package in.thinktek.aayaa.model.lists.vacancy;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class VacanciesNearMeModel {
    @SerializedName("1")
    private final int vacancyId;
    @SerializedName("2")
    private final String vacancyCreatedByName;
    @SerializedName("3")
    private final String vacancyCreatedByAbb;
    @SerializedName("4")
    private final int vacancyCreatedByHasImage;
    @SerializedName("5")
    private final String vacancyCreatedByImageLink;
    @SerializedName("6")
    private final String vacancyCircleColor;

    @SerializedName("7")
    private final String vacancyTitle;
    @SerializedName("8")
    private final String vacancyDescription;
    @SerializedName("9")
    private final String vacancyStreamCourseYearTag;
    @SerializedName("a")
    private final String vacancySubjectTitle;

    @SerializedName("b")
    private final String vacancySalaryTag;
    @SerializedName("c")
    private final String vacancyExpTag;
    @SerializedName("d")
    private final String vacancyTimeTag;

    @SerializedName("e")
    private final String vacancyNumberOfHours;
    @SerializedName("f")
    private final int vacancyHasImage;
    @SerializedName("g")
    private final String vacancyImageLink;
    @SerializedName("h")
    private final double vacancyLatitude;
    @SerializedName("i")
    private final double vacancyLongitude;

    @SerializedName("j")
    private final String distance;

    @SerializedName("k")
    private final String vacancyNumberOfApplicants;
    @SerializedName("l")
    private final String vacancyDateCreated;
    @SerializedName("m")
    private final int hasAppliedToTheVacancy;
    @SerializedName("o")
    private final String vacancyAddress;
    @SerializedName("z")
    private final int isCreator;

    public VacanciesNearMeModel(int vacancyId, String vacancyCreatedByName, String vacancyCreatedByAbb,
                                int vacancyCreatedByHasImage, String vacancyCreatedByImageLink,
                                String vacancyCircleColor, String vacancyTitle, String vacancyDescription,
                                String vacancyStreamCourseYearTag, String vacancySubjectTitle,
                                String vacancySalaryTag, String vacancyExpTag, String vacancyTimeTag,
                                String vacancyNumberOfHours, int vacancyHasImage, String vacancyImageLink,
                                double vacancyLatitude, double vacancyLongitude, String distance,
                                String vacancyNumberOfApplicants, String vacancyDateCreated,
                                int hasAppliedToTheVacancy, String vacancyAddress,
                                int isCreator) {
        this.vacancyId = vacancyId;
        this.vacancyCreatedByName = vacancyCreatedByName;
        this.vacancyCreatedByAbb = vacancyCreatedByAbb;
        this.vacancyCreatedByHasImage = vacancyCreatedByHasImage;
        this.vacancyCreatedByImageLink = vacancyCreatedByImageLink;
        this.vacancyCircleColor = vacancyCircleColor;
        this.vacancyTitle = vacancyTitle;
        this.vacancyDescription = vacancyDescription;
        this.vacancyStreamCourseYearTag = vacancyStreamCourseYearTag;
        this.vacancySubjectTitle = vacancySubjectTitle;
        this.vacancySalaryTag = vacancySalaryTag;
        this.vacancyExpTag = vacancyExpTag;
        this.vacancyTimeTag = vacancyTimeTag;
        this.vacancyNumberOfHours = vacancyNumberOfHours;
        this.vacancyHasImage = vacancyHasImage;
        this.vacancyImageLink = vacancyImageLink;
        this.vacancyLatitude = vacancyLatitude;
        this.vacancyLongitude = vacancyLongitude;
        this.distance = distance;
        this.vacancyNumberOfApplicants = vacancyNumberOfApplicants;
        this.vacancyDateCreated = vacancyDateCreated;
        this.hasAppliedToTheVacancy = hasAppliedToTheVacancy;
        this.vacancyAddress = vacancyAddress;
        this.isCreator = isCreator;
    }

    public int getVacancyId() {
        return vacancyId;
    }

    public String getVacancyCreatedByName() {
        return vacancyCreatedByName;
    }

    public String getVacancyCreatedByAbb() {
        return vacancyCreatedByAbb;
    }

    public int getVacancyCreatedByHasImage() {
        return vacancyCreatedByHasImage;
    }

    public String getVacancyCreatedByImageLink() {
        return vacancyCreatedByImageLink;
    }

    public String getVacancyCircleColor() {
        return vacancyCircleColor;
    }

    public String getVacancyTitle() {
        return vacancyTitle;
    }

    public String getVacancyDescription() {
        return vacancyDescription;
    }

    public String getVacancyStreamCourseYearTag() {
        return vacancyStreamCourseYearTag;
    }

    public String getVacancySubjectTitle() {
        return vacancySubjectTitle;
    }

    public String getVacancySalaryTag() {
        return vacancySalaryTag;
    }

    public String getVacancyExpTag() {
        return vacancyExpTag;
    }

    public String getVacancyTimeTag() {
        return vacancyTimeTag;
    }

    public String getVacancyNumberOfHours() {
        return vacancyNumberOfHours;
    }

    public int getVacancyHasImage() {
        return vacancyHasImage;
    }

    public String getVacancyImageLink() {
        return vacancyImageLink;
    }

    public double getVacancyLatitude() {
        return vacancyLatitude;
    }

    public double getVacancyLongitude() {
        return vacancyLongitude;
    }

    public String getDistance() {
        return distance;
    }

    public String getVacancyNumberOfApplicants() {
        return vacancyNumberOfApplicants;
    }

    public String getVacancyDateCreated() {
        return vacancyDateCreated;
    }

    public int getHasAppliedToTheVacancy() {
        return hasAppliedToTheVacancy;
    }

    public String getVacancyAddress() {
        return vacancyAddress;
    }

    public int getIsCreator() {
        return isCreator;
    }
}
