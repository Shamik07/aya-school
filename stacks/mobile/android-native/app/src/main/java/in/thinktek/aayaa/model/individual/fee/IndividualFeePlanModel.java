package in.thinktek.aayaa.model.individual.fee;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualFeePlanModel {
    @SerializedName("1")
    private final int primeSchoolFeePlanId;
    @SerializedName("2")
    private final int isPublic;

    @SerializedName("3")
    private final int numberOfInstallments;
    @SerializedName("4")
    private final String title;
    @SerializedName("5")
    private final String description;
    @SerializedName("6")
    private final int hasInstallments;
    @SerializedName("7")
    private final double totalPreTax;
    @SerializedName("8")
    private final int isDeleted;

    @SerializedName("9")
    private final double taxRate;
    @SerializedName("a")
    private final String taxTitle;
    @SerializedName("b")
    private final double taxAmount;
    @SerializedName("c")
    private final double totalPostTax;
    @SerializedName("d")
    private final String numberOfDaysBetweenInstallments;

    @SerializedName("e")
    private final int courseId;
    @SerializedName("f")
    private final String courseName;
    @SerializedName("g")
    private final String courseAbb;
    @SerializedName("h")
    private final int courseHasImage;
    @SerializedName("i")
    private final String courseImageLink;

    @SerializedName("j")
    private final int courseYearId;
    @SerializedName("k")
    private final String courseYearName;
    @SerializedName("l")
    private final String courseYearAbb;
    @SerializedName("m")
    private final int courseYearHasImage;
    @SerializedName("n")
    private final String courseYearImageLink;

    @SerializedName("o")
    private final String numberOfCurrentStudentsInFeePlan;
    @SerializedName("p")
    private final String numberOfCurrentPaidStudentsInFeePlan;
    @SerializedName("q")
    private final String numberOfCurrentPendingStudentsInFeePlan;

    @SerializedName("r")
    private final String createdByUserName;
    @SerializedName("s")
    private final int createdByUserHasImage;
    @SerializedName("t")
    private final String createdByUserImageLink;
    @SerializedName("u")
    private final String createdByUserAbb;
    @SerializedName("v")
    private final String createdByUserSubAccountType;

    @SerializedName("w")
    private final String dateCreated;
    @SerializedName("x")
    private final String dateModified;
    @SerializedName("y")
    private final int isCreator;
    @SerializedName("z")
    private final String numberOfCurrentOverDueStudentsInFeePlan;

    public IndividualFeePlanModel(int primeSchoolFeePlanId, int isPublic,
                                  int numberOfInstallments, String title,
                                  String description, int hasInstallments,
                                  double totalPreTax, int isDeleted, double taxRate,
                                  String taxTitle, double taxAmount,
                                  double totalPostTax, String numberOfDaysBetweenInstallments,
                                  int courseId, String courseName, String courseAbb,
                                  int courseHasImage, String courseImageLink, int courseYearId,
                                  String courseYearName, String courseYearAbb, int courseYearHasImage,
                                  String courseYearImageLink, String numberOfCurrentStudentsInFeePlan,
                                  String numberOfCurrentPaidStudentsInFeePlan,
                                  String numberOfCurrentPendingStudentsInFeePlan, String createdByUserName,
                                  int createdByUserHasImage, String createdByUserImageLink,
                                  String createdByUserAbb, String createdByUserSubAccountType,
                                  String dateCreated, String dateModified, int isCreator,
                                  String numberOfCurrentOverDueStudentsInFeePlan) {
        this.primeSchoolFeePlanId = primeSchoolFeePlanId;
        this.isPublic = isPublic;
        this.numberOfInstallments = numberOfInstallments;
        this.title = title;
        this.description = description;
        this.hasInstallments = hasInstallments;
        this.totalPreTax = totalPreTax;
        this.isDeleted = isDeleted;
        this.taxRate = taxRate;
        this.taxTitle = taxTitle;
        this.taxAmount = taxAmount;
        this.totalPostTax = totalPostTax;
        this.numberOfDaysBetweenInstallments = numberOfDaysBetweenInstallments;
        this.courseId = courseId;
        this.courseName = courseName;
        this.courseAbb = courseAbb;
        this.courseHasImage = courseHasImage;
        this.courseImageLink = courseImageLink;
        this.courseYearId = courseYearId;
        this.courseYearName = courseYearName;
        this.courseYearAbb = courseYearAbb;
        this.courseYearHasImage = courseYearHasImage;
        this.courseYearImageLink = courseYearImageLink;
        this.numberOfCurrentStudentsInFeePlan = numberOfCurrentStudentsInFeePlan;
        this.numberOfCurrentPaidStudentsInFeePlan = numberOfCurrentPaidStudentsInFeePlan;
        this.numberOfCurrentPendingStudentsInFeePlan = numberOfCurrentPendingStudentsInFeePlan;
        this.createdByUserName = createdByUserName;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserImageLink = createdByUserImageLink;
        this.createdByUserAbb = createdByUserAbb;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.dateCreated = dateCreated;
        this.dateModified = dateModified;
        this.isCreator = isCreator;
        this.numberOfCurrentOverDueStudentsInFeePlan = numberOfCurrentOverDueStudentsInFeePlan;
    }

    public int getPrimeSchoolFeePlanId() {
        return primeSchoolFeePlanId;
    }

    public int getIsPublic() {
        return isPublic;
    }

    public int getNumberOfInstallments() {
        return numberOfInstallments;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public int getHasInstallments() {
        return hasInstallments;
    }

    public double getTotalPreTax() {
        return totalPreTax;
    }

    public int getIsDeleted() {
        return isDeleted;
    }

    public double getTaxRate() {
        return taxRate;
    }

    public String getTaxTitle() {
        return taxTitle;
    }

    public double getTaxAmount() {
        return taxAmount;
    }

    public double getTotalPostTax() {
        return totalPostTax;
    }

    public String getNumberOfDaysBetweenInstallments() {
        return numberOfDaysBetweenInstallments;
    }

    public int getCourseId() {
        return courseId;
    }

    public String getCourseName() {
        return courseName;
    }

    public String getCourseAbb() {
        return courseAbb;
    }

    public int getCourseHasImage() {
        return courseHasImage;
    }

    public String getCourseImageLink() {
        return courseImageLink;
    }

    public int getCourseYearId() {
        return courseYearId;
    }

    public String getCourseYearName() {
        return courseYearName;
    }

    public String getCourseYearAbb() {
        return courseYearAbb;
    }

    public int getCourseYearHasImage() {
        return courseYearHasImage;
    }

    public String getCourseYearImageLink() {
        return courseYearImageLink;
    }

    public String getNumberOfCurrentStudentsInFeePlan() {
        return numberOfCurrentStudentsInFeePlan;
    }

    public String getNumberOfCurrentPaidStudentsInFeePlan() {
        return numberOfCurrentPaidStudentsInFeePlan;
    }

    public String getNumberOfCurrentPendingStudentsInFeePlan() {
        return numberOfCurrentPendingStudentsInFeePlan;
    }

    public String getCreatedByUserName() {
        return createdByUserName;
    }

    public int getCreatedByUserHasImage() {
        return createdByUserHasImage;
    }

    public String getCreatedByUserImageLink() {
        return createdByUserImageLink;
    }

    public String getCreatedByUserAbb() {
        return createdByUserAbb;
    }

    public String getCreatedByUserSubAccountType() {
        return createdByUserSubAccountType;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public String getDateModified() {
        return dateModified;
    }

    public int getIsCreator() {
        return isCreator;
    }

    public String getNumberOfCurrentOverDueStudentsInFeePlan() {
        return numberOfCurrentOverDueStudentsInFeePlan;
    }
}
