package in.thinktek.aayaa.model.lists.evaluate.employee;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 30-08-2016.
 */

public class EmployeePerformanceReviewsMonthsModel {
    @SerializedName("1")
    private final int employeeMonthlyReviewId;
    @SerializedName("2")
    private final int isCompleted;
    @SerializedName("3")
    private final String title;
    @SerializedName("4")
    private final int totalNumberOfReview;
    @SerializedName("5")
    private final int totalNumberOfReviewPending;
    @SerializedName("6")
    private final String monthTag;

    public EmployeePerformanceReviewsMonthsModel(int employeeMonthlyReviewId, int isCompleted,
                                                 String title, int totalNumberOfReview, int totalNumberOfReviewPending,
                                                 String monthTag) {
        this.employeeMonthlyReviewId = employeeMonthlyReviewId;
        this.isCompleted = isCompleted;
        this.title = title;
        this.totalNumberOfReview = totalNumberOfReview;
        this.totalNumberOfReviewPending = totalNumberOfReviewPending;
        this.monthTag = monthTag;
    }

    public int getEmployeeMonthlyReviewId() {
        return employeeMonthlyReviewId;
    }

    public int getIsCompleted() {
        return isCompleted;
    }

    public String getTitle() {
        return title;
    }

    public int getTotalNumberOfReview() {
        return totalNumberOfReview;
    }

    public int getTotalNumberOfReviewPending() {
        return totalNumberOfReviewPending;
    }

    public String getMonthTag() {
        return monthTag;
    }
}