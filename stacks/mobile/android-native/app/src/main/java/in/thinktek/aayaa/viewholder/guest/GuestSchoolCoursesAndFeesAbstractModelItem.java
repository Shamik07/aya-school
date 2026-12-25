package in.thinktek.aayaa.viewholder.guest;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class GuestSchoolCoursesAndFeesAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;

    private int coursesOfferedPrimeSchoolFeePlanId;
    public String courseTitle;
    public String totalPostTax;
    int isPlan;
    private String lastUpdated;

    public String planTitle;
    public String planDescription;
    public int hasInstallments;
    public String numberOfInstallments;
    private String numberOfDaysBetweenInstallments;
    public String totalPreTaxCost;
    public String taxRate;
    public String taxTitle;
    public String taxCost;
    private String courseYearTitle;

    private int rootLayout;
    private int adapterPosition;

    GuestSchoolCoursesAndFeesAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof GuestSchoolCoursesAndFeesAbstractModelItem) {
            GuestSchoolCoursesAndFeesAbstractModelItem inItem = (GuestSchoolCoursesAndFeesAbstractModelItem) inObject;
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

    public int getCoursesOfferedPrimeSchoolFeePlanId() {
        return coursesOfferedPrimeSchoolFeePlanId;
    }

    public void setCoursesOfferedPrimeSchoolFeePlanId(int coursesOfferedPrimeSchoolFeePlanId) {
        this.coursesOfferedPrimeSchoolFeePlanId = coursesOfferedPrimeSchoolFeePlanId;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public void setCourseTitle(String courseTitle) {
        this.courseTitle = courseTitle;
    }

    public String getTotalPostTax() {
        return totalPostTax;
    }

    public void setTotalPostTax(String totalPostTax) {
        this.totalPostTax = totalPostTax;
    }

    public int getIsPlan() {
        return isPlan;
    }

    public void setIsPlan(int isPlan) {
        this.isPlan = isPlan;
    }

    public String getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(String lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public String getPlanTitle() {
        return planTitle;
    }

    public void setPlanTitle(String planTitle) {
        this.planTitle = planTitle;
    }

    public String getPlanDescription() {
        return planDescription;
    }

    public void setPlanDescription(String planDescription) {
        this.planDescription = planDescription;
    }

    public int getHasInstallments() {
        return hasInstallments;
    }

    public void setHasInstallments(int hasInstallments) {
        this.hasInstallments = hasInstallments;
    }

    public String getNumberOfInstallments() {
        return numberOfInstallments;
    }

    public void setNumberOfInstallments(String numberOfInstallments) {
        this.numberOfInstallments = numberOfInstallments;
    }

    public String getNumberOfDaysBetweenInstallments() {
        return numberOfDaysBetweenInstallments;
    }

    public void setNumberOfDaysBetweenInstallments(String numberOfDaysBetweenInstallments) {
        this.numberOfDaysBetweenInstallments = numberOfDaysBetweenInstallments;
    }

    public String getTotalPreTaxCost() {
        return totalPreTaxCost;
    }

    public void setTotalPreTaxCost(String totalPreTaxCost) {
        this.totalPreTaxCost = totalPreTaxCost;
    }

    public String getTaxRate() {
        return taxRate;
    }

    public void setTaxRate(String taxRate) {
        this.taxRate = taxRate;
    }

    public String getTaxTitle() {
        return taxTitle;
    }

    public void setTaxTitle(String taxTitle) {
        this.taxTitle = taxTitle;
    }

    public String getTaxCost() {
        return taxCost;
    }

    public void setTaxCost(String taxCost) {
        this.taxCost = taxCost;
    }

    public String getCourseYearTitle() {
        return courseYearTitle;
    }

    public void setCourseYearTitle(String courseYearTitle) {
        this.courseYearTitle = courseYearTitle;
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
}