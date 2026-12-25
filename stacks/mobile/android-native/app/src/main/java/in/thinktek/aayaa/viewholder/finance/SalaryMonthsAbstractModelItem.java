package in.thinktek.aayaa.viewholder.finance;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class SalaryMonthsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int rootLayout;
    private int adapterPosition;
    private String headerTitle;

    private int salaryMonthId;
    private String forTheMonthOf;
    private int isUpload;
    private int isReleased;
    private String dateSalaryReleased;
    private String forTheMonthOfAbb;

    private int totalNumberOfEmployees;
    private int totalNumberOfSalaryUploadedEmployees;

    SalaryMonthsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof SalaryMonthsAbstractModelItem) {
            SalaryMonthsAbstractModelItem inItem = (SalaryMonthsAbstractModelItem) inObject;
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

    public String getHeaderTitle() {
        return headerTitle;
    }

    public void setHeaderTitle(String headerTitle) {
        this.headerTitle = headerTitle;
    }

    public int getSalaryMonthId() {
        return salaryMonthId;
    }

    public void setSalaryMonthId(int salaryMonthId) {
        this.salaryMonthId = salaryMonthId;
    }

    public String getForTheMonthOf() {
        return forTheMonthOf;
    }

    public void setForTheMonthOf(String forTheMonthOf) {
        this.forTheMonthOf = forTheMonthOf;
    }

    public int getIsUpload() {
        return isUpload;
    }

    public void setIsUpload(int isUpload) {
        this.isUpload = isUpload;
    }

    public int getIsReleased() {
        return isReleased;
    }

    public void setIsReleased(int isReleased) {
        this.isReleased = isReleased;
    }

    public String getDateSalaryReleased() {
        return dateSalaryReleased;
    }

    public void setDateSalaryReleased(String dateSalaryReleased) {
        this.dateSalaryReleased = dateSalaryReleased;
    }

    public String getForTheMonthOfAbb() {
        return forTheMonthOfAbb;
    }

    public void setForTheMonthOfAbb(String forTheMonthOfAbb) {
        this.forTheMonthOfAbb = forTheMonthOfAbb;
    }

    public int getTotalNumberOfEmployees() {
        return totalNumberOfEmployees;
    }

    public void setTotalNumberOfEmployees(int totalNumberOfEmployees) {
        this.totalNumberOfEmployees = totalNumberOfEmployees;
    }

    public int getTotalNumberOfSalaryUploadedEmployees() {
        return totalNumberOfSalaryUploadedEmployees;
    }

    public void setTotalNumberOfSalaryUploadedEmployees(int totalNumberOfSalaryUploadedEmployees) {
        this.totalNumberOfSalaryUploadedEmployees = totalNumberOfSalaryUploadedEmployees;
    }
}