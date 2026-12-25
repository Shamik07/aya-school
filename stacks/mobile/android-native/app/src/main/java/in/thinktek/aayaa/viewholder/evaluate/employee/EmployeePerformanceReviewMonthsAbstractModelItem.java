package in.thinktek.aayaa.viewholder.evaluate.employee;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class EmployeePerformanceReviewMonthsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int rootLayout;
    private int adapterPosition;

    private int employeeMonthlyReviewId;
    private int isCompleted;
    private String title;
    private int totalNumberOfReview;
    private int totalNumberOfReviewPending;
    private String monthTag;

    private String headerTitle;

    EmployeePerformanceReviewMonthsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof EmployeePerformanceReviewMonthsAbstractModelItem) {
            EmployeePerformanceReviewMonthsAbstractModelItem inItem = (EmployeePerformanceReviewMonthsAbstractModelItem) inObject;
            return this.id.equals(inItem.id);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getRootLayout() {
        return rootLayout;
    }

    public void setRootLayout(int rootLayout) {
        this.rootLayout = rootLayout;
    }

    public int getAdapterPosition() {
        return adapterPosition;
    }

    public void setAdapterPosition(int adapterPosition) {
        this.adapterPosition = adapterPosition;
    }

    public int getEmployeeMonthlyReviewId() {
        return employeeMonthlyReviewId;
    }

    public void setEmployeeMonthlyReviewId(int employeeMonthlyReviewId) {
        this.employeeMonthlyReviewId = employeeMonthlyReviewId;
    }

    public int getIsCompleted() {
        return isCompleted;
    }

    public void setIsCompleted(int isCompleted) {
        this.isCompleted = isCompleted;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getTotalNumberOfReview() {
        return totalNumberOfReview;
    }

    public void setTotalNumberOfReview(int totalNumberOfReview) {
        this.totalNumberOfReview = totalNumberOfReview;
    }

    public int getTotalNumberOfReviewPending() {
        return totalNumberOfReviewPending;
    }

    public void setTotalNumberOfReviewPending(int totalNumberOfReviewPending) {
        this.totalNumberOfReviewPending = totalNumberOfReviewPending;
    }

    public String getMonthTag() {
        return monthTag;
    }

    public void setMonthTag(String monthTag) {
        this.monthTag = monthTag;
    }

    public String getHeaderTitle() {
        return headerTitle;
    }

    public void setHeaderTitle(String headerTitle) {
        this.headerTitle = headerTitle;
    }
}