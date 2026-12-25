package in.thinktek.aayaa.viewholder.finance;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;
import in.thinktek.aayaa.model.lists.finances.SalaryModel;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class SalaryListAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int rootLayout;
    private int salaryListAdapterPosition;

    private int salaryId;
    private double earnings;
    private double deductions;
    private int numberOfEarningsComponent;
    private int numberOfDeductionsComponent;
    private String userSubAccountType;
    private String userName;
    private int userHasImage;
    private String userImageLink;
    private String userAbb;
    private String jobTitle;
    private String earningsTitleOne;
    private double earningsAmountOne;
    private String earningsTitleTwo;
    private double earningsAmountTwo;
    private String earningsTitleThree;
    private double earningsAmountThree;
    private String earningsTitleFour;
    private double earningsAmountFour;
    private String earningsTitleFive;
    private double earningsAmountFive;
    private String earningsTitleSix;
    private double earningsAmountSix;
    private String earningsTitleSeven;
    private double earningsAmountSeven;
    private String earningsTitleEight;
    private double earningsAmountEight;
    private String earningsTitleNine;
    private double earningsAmountNine;
    private String earningsTitleTen;
    private double earningsAmountTen;
    private String deductionsTitleOne;
    private double deductionsAmountOne;
    private String deductionsTitleTwo;
    private double deductionsAmountTwo;
    private String deductionsTitleThree;
    private double deductionsAmountThree;
    private String deductionsTitleFour;
    private double deductionsAmountFour;
    private String deductionsTitleFive;
    private double deductionsAmountFive;
    private String deductionsTitleSix;
    private double deductionsAmountSix;
    private String deductionsTitleSeven;
    private double deductionsAmountSeven;
    private String deductionsTitleEight;
    private double deductionsAmountEight;
    private String deductionsTitleNine;
    private double deductionsAmountNine;
    private String deductionsTitleTen;
    private double deductionsAmountTen;

    private int isCreator;
    private String type;
    private SalaryModel salaryModel;
    private int isTemplate;

    SalaryListAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof SalaryListAbstractModelItem) {
            SalaryListAbstractModelItem inItem = (SalaryListAbstractModelItem) inObject;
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

    public void setRootLayout(int salaryListRootLayout) {
        this.rootLayout = salaryListRootLayout;
    }

    public int getSalaryListAdapterPosition() {
        return salaryListAdapterPosition;
    }

    public void setSalaryListAdapterPosition(int salaryListAdapterPosition) {
        this.salaryListAdapterPosition = salaryListAdapterPosition;
    }

    public int getSalaryId() {
        return salaryId;
    }

    public void setSalaryId(int salaryId) {
        this.salaryId = salaryId;
    }

    public double getEarnings() {
        return earnings;
    }

    public void setEarnings(double earnings) {
        this.earnings = earnings;
    }

    public double getDeductions() {
        return deductions;
    }

    public void setDeductions(double deductions) {
        this.deductions = deductions;
    }

    public int getNumberOfEarningsComponent() {
        return numberOfEarningsComponent;
    }

    public void setNumberOfEarningsComponent(int numberOfEarningsComponent) {
        this.numberOfEarningsComponent = numberOfEarningsComponent;
    }

    public int getNumberOfDeductionsComponent() {
        return numberOfDeductionsComponent;
    }

    public void setNumberOfDeductionsComponent(int numberOfDeductionsComponent) {
        this.numberOfDeductionsComponent = numberOfDeductionsComponent;
    }

    public String getUserSubAccountType() {
        return userSubAccountType;
    }

    public void setUserSubAccountType(String userSubAccountType) {
        this.userSubAccountType = userSubAccountType;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public int getUserHasImage() {
        return userHasImage;
    }

    public void setUserHasImage(int userHasImage) {
        this.userHasImage = userHasImage;
    }

    public String getUserImageLink() {
        return userImageLink;
    }

    public void setUserImageLink(String userImageLink) {
        this.userImageLink = userImageLink;
    }

    public String getUserAbb() {
        return userAbb;
    }

    public void setUserAbb(String userAbb) {
        this.userAbb = userAbb;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    public String getEarningsTitleOne() {
        return earningsTitleOne;
    }

    public void setEarningsTitleOne(String earningsTitleOne) {
        this.earningsTitleOne = earningsTitleOne;
    }

    public double getEarningsAmountOne() {
        return earningsAmountOne;
    }

    public void setEarningsAmountOne(double earningsAmountOne) {
        this.earningsAmountOne = earningsAmountOne;
    }

    public String getEarningsTitleTwo() {
        return earningsTitleTwo;
    }

    public void setEarningsTitleTwo(String earningsTitleTwo) {
        this.earningsTitleTwo = earningsTitleTwo;
    }

    public double getEarningsAmountTwo() {
        return earningsAmountTwo;
    }

    public void setEarningsAmountTwo(double earningsAmountTwo) {
        this.earningsAmountTwo = earningsAmountTwo;
    }

    public String getEarningsTitleThree() {
        return earningsTitleThree;
    }

    public void setEarningsTitleThree(String earningsTitleThree) {
        this.earningsTitleThree = earningsTitleThree;
    }

    public double getEarningsAmountThree() {
        return earningsAmountThree;
    }

    public void setEarningsAmountThree(double earningsAmountThree) {
        this.earningsAmountThree = earningsAmountThree;
    }

    public String getEarningsTitleFour() {
        return earningsTitleFour;
    }

    public void setEarningsTitleFour(String earningsTitleFour) {
        this.earningsTitleFour = earningsTitleFour;
    }

    public double getEarningsAmountFour() {
        return earningsAmountFour;
    }

    public void setEarningsAmountFour(double earningsAmountFour) {
        this.earningsAmountFour = earningsAmountFour;
    }

    public String getEarningsTitleFive() {
        return earningsTitleFive;
    }

    public void setEarningsTitleFive(String earningsTitleFive) {
        this.earningsTitleFive = earningsTitleFive;
    }

    public double getEarningsAmountFive() {
        return earningsAmountFive;
    }

    public void setEarningsAmountFive(double earningsAmountFive) {
        this.earningsAmountFive = earningsAmountFive;
    }

    public String getEarningsTitleSix() {
        return earningsTitleSix;
    }

    public void setEarningsTitleSix(String earningsTitleSix) {
        this.earningsTitleSix = earningsTitleSix;
    }

    public double getEarningsAmountSix() {
        return earningsAmountSix;
    }

    public void setEarningsAmountSix(double earningsAmountSix) {
        this.earningsAmountSix = earningsAmountSix;
    }

    public String getEarningsTitleSeven() {
        return earningsTitleSeven;
    }

    public void setEarningsTitleSeven(String earningsTitleSeven) {
        this.earningsTitleSeven = earningsTitleSeven;
    }

    public double getEarningsAmountSeven() {
        return earningsAmountSeven;
    }

    public void setEarningsAmountSeven(double earningsAmountSeven) {
        this.earningsAmountSeven = earningsAmountSeven;
    }

    public String getEarningsTitleEight() {
        return earningsTitleEight;
    }

    public void setEarningsTitleEight(String earningsTitleEight) {
        this.earningsTitleEight = earningsTitleEight;
    }

    public double getEarningsAmountEight() {
        return earningsAmountEight;
    }

    public void setEarningsAmountEight(double earningsAmountEight) {
        this.earningsAmountEight = earningsAmountEight;
    }

    public String getEarningsTitleNine() {
        return earningsTitleNine;
    }

    public void setEarningsTitleNine(String earningsTitleNine) {
        this.earningsTitleNine = earningsTitleNine;
    }

    public double getEarningsAmountNine() {
        return earningsAmountNine;
    }

    public void setEarningsAmountNine(double earningsAmountNine) {
        this.earningsAmountNine = earningsAmountNine;
    }

    public String getEarningsTitleTen() {
        return earningsTitleTen;
    }

    public void setEarningsTitleTen(String earningsTitleTen) {
        this.earningsTitleTen = earningsTitleTen;
    }

    public double getEarningsAmountTen() {
        return earningsAmountTen;
    }

    public void setEarningsAmountTen(double earningsAmountTen) {
        this.earningsAmountTen = earningsAmountTen;
    }

    public String getDeductionsTitleOne() {
        return deductionsTitleOne;
    }

    public void setDeductionsTitleOne(String deductionsTitleOne) {
        this.deductionsTitleOne = deductionsTitleOne;
    }

    public double getDeductionsAmountOne() {
        return deductionsAmountOne;
    }

    public void setDeductionsAmountOne(double deductionsAmountOne) {
        this.deductionsAmountOne = deductionsAmountOne;
    }

    public String getDeductionsTitleTwo() {
        return deductionsTitleTwo;
    }

    public void setDeductionsTitleTwo(String deductionsTitleTwo) {
        this.deductionsTitleTwo = deductionsTitleTwo;
    }

    public double getDeductionsAmountTwo() {
        return deductionsAmountTwo;
    }

    public void setDeductionsAmountTwo(double deductionsAmountTwo) {
        this.deductionsAmountTwo = deductionsAmountTwo;
    }

    public String getDeductionsTitleThree() {
        return deductionsTitleThree;
    }

    public void setDeductionsTitleThree(String deductionsTitleThree) {
        this.deductionsTitleThree = deductionsTitleThree;
    }

    public double getDeductionsAmountThree() {
        return deductionsAmountThree;
    }

    public void setDeductionsAmountThree(double deductionsAmountThree) {
        this.deductionsAmountThree = deductionsAmountThree;
    }

    public String getDeductionsTitleFour() {
        return deductionsTitleFour;
    }

    public void setDeductionsTitleFour(String deductionsTitleFour) {
        this.deductionsTitleFour = deductionsTitleFour;
    }

    public double getDeductionsAmountFour() {
        return deductionsAmountFour;
    }

    public void setDeductionsAmountFour(double deductionsAmountFour) {
        this.deductionsAmountFour = deductionsAmountFour;
    }

    public String getDeductionsTitleFive() {
        return deductionsTitleFive;
    }

    public void setDeductionsTitleFive(String deductionsTitleFive) {
        this.deductionsTitleFive = deductionsTitleFive;
    }

    public double getDeductionsAmountFive() {
        return deductionsAmountFive;
    }

    public void setDeductionsAmountFive(double deductionsAmountFive) {
        this.deductionsAmountFive = deductionsAmountFive;
    }

    public String getDeductionsTitleSix() {
        return deductionsTitleSix;
    }

    public void setDeductionsTitleSix(String deductionsTitleSix) {
        this.deductionsTitleSix = deductionsTitleSix;
    }

    public double getDeductionsAmountSix() {
        return deductionsAmountSix;
    }

    public void setDeductionsAmountSix(double deductionsAmountSix) {
        this.deductionsAmountSix = deductionsAmountSix;
    }

    public String getDeductionsTitleSeven() {
        return deductionsTitleSeven;
    }

    public void setDeductionsTitleSeven(String deductionsTitleSeven) {
        this.deductionsTitleSeven = deductionsTitleSeven;
    }

    public double getDeductionsAmountSeven() {
        return deductionsAmountSeven;
    }

    public void setDeductionsAmountSeven(double deductionsAmountSeven) {
        this.deductionsAmountSeven = deductionsAmountSeven;
    }

    public String getDeductionsTitleEight() {
        return deductionsTitleEight;
    }

    public void setDeductionsTitleEight(String deductionsTitleEight) {
        this.deductionsTitleEight = deductionsTitleEight;
    }

    public double getDeductionsAmountEight() {
        return deductionsAmountEight;
    }

    public void setDeductionsAmountEight(double deductionsAmountEight) {
        this.deductionsAmountEight = deductionsAmountEight;
    }

    public String getDeductionsTitleNine() {
        return deductionsTitleNine;
    }

    public void setDeductionsTitleNine(String deductionsTitleNine) {
        this.deductionsTitleNine = deductionsTitleNine;
    }

    public double getDeductionsAmountNine() {
        return deductionsAmountNine;
    }

    public void setDeductionsAmountNine(double deductionsAmountNine) {
        this.deductionsAmountNine = deductionsAmountNine;
    }

    public String getDeductionsTitleTen() {
        return deductionsTitleTen;
    }

    public void setDeductionsTitleTen(String deductionsTitleTen) {
        this.deductionsTitleTen = deductionsTitleTen;
    }

    public double getDeductionsAmountTen() {
        return deductionsAmountTen;
    }

    public void setDeductionsAmountTen(double deductionsAmountTen) {
        this.deductionsAmountTen = deductionsAmountTen;
    }

    public int getIsCreator() {
        return isCreator;
    }

    public void setIsCreator(int isCreator) {
        this.isCreator = isCreator;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public SalaryModel getSalaryModel() {
        return salaryModel;
    }

    public void setSalaryModel(SalaryModel salaryModel) {
        this.salaryModel = salaryModel;
    }

    public int getIsTemplate() {
        return isTemplate;
    }

    public void setIsTemplate(int isTemplate) {
        this.isTemplate = isTemplate;
    }
}