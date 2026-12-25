package in.thinktek.aayaa.viewholder.fees;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class FeesCourseYearlyAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;

    private int primeSchoolFeePlanId;
    private int isPublic;
    private String planTitle;
    private String planDescription;
    private int hasInstallments;
    private String numberOfDaysBetweenInstallments;
    private int numberOfInstallments;
    private String totalPreTaxCost;
    private String taxRate;
    private String taxTitle;
    private String taxCost;
    private String totalPostTax;
    private String dateCreated;
    private int iterator;
    private String numberOfStudents;
    private String numberOfPaidStudents;

    public String courseYearTitle;
    public String courseTitle;

    private int adapterPosition;
    private int rootLayout;
    private String headerTitle;

    FeesCourseYearlyAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof FeesCourseYearlyAbstractModelItem) {
            FeesCourseYearlyAbstractModelItem inItem = (FeesCourseYearlyAbstractModelItem) inObject;
            return this.id.equals(inItem.id);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getPrimeSchoolFeePlanId() {
        return primeSchoolFeePlanId;
    }

    public void setPrimeSchoolFeePlanId(int primeSchoolFeePlanId) {
        this.primeSchoolFeePlanId = primeSchoolFeePlanId;
    }

    public int getIsPublic() {
        return isPublic;
    }

    public void setIsPublic(int isPublic) {
        this.isPublic = isPublic;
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

    public String getNumberOfDaysBetweenInstallments() {
        return numberOfDaysBetweenInstallments;
    }

    public void setNumberOfDaysBetweenInstallments(String numberOfDaysBetweenInstallments) {
        this.numberOfDaysBetweenInstallments = numberOfDaysBetweenInstallments;
    }

    public int getNumberOfInstallments() {
        return numberOfInstallments;
    }

    public void setNumberOfInstallments(int numberOfInstallments) {
        this.numberOfInstallments = numberOfInstallments;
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

    public String getTotalPostTax() {
        return totalPostTax;
    }

    public void setTotalPostTax(String totalPostTax) {
        this.totalPostTax = totalPostTax;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(String dateCreated) {
        this.dateCreated = dateCreated;
    }

    public int getIterator() {
        return iterator;
    }

    public void setIterator(int iterator) {
        this.iterator = iterator;
    }

    public String getNumberOfStudents() {
        return numberOfStudents;
    }

    public void setNumberOfStudents(String numberOfStudents) {
        this.numberOfStudents = numberOfStudents;
    }

    public String getNumberOfPaidStudents() {
        return numberOfPaidStudents;
    }

    public void setNumberOfPaidStudents(String numberOfPaidStudents) {
        this.numberOfPaidStudents = numberOfPaidStudents;
    }

    public int getAdapterPosition() {
        return adapterPosition;
    }

    public void setAdapterPosition(int adapterPosition) {
        this.adapterPosition = adapterPosition;
    }

    public int getRootLayout() {
        return rootLayout;
    }

    public void setRootLayout(int rootLayout) {
        this.rootLayout = rootLayout;
    }

    public String getHeaderTitle() {
        return headerTitle;
    }

    public void setHeaderTitle(String headerTitle) {
        this.headerTitle = headerTitle;
    }

    public String getCourseYearTitle() {
        return courseYearTitle;
    }

    public void setCourseYearTitle(String courseYearTitle) {
        this.courseYearTitle = courseYearTitle;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public void setCourseTitle(String courseTitle) {
        this.courseTitle = courseTitle;
    }
}