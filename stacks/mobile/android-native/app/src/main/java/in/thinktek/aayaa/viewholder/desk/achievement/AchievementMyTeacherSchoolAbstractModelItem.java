package in.thinktek.aayaa.viewholder.desk.achievement;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class AchievementMyTeacherSchoolAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int achievementId;
    private String achievementTitle;
    private String achievementDescription;
    private String achievementPoints;
    private int achievementHasImage;
    private String achievementImageLink;
    private String achievementAbb;
    private String achievementAwardedBy;
    private String achievementDate;

    private int studentUserHasImage;
    private String studentUserImageLink;
    private String studentUserAbb;
    private String studentUserSubAccountType;
    private String studentRollNumber;
    private String classDivisionTag;

    private int isAwarded;
    private int isCreatedBySchool;

    private int rootLayout;
    private String headerTitle;

    AchievementMyTeacherSchoolAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof AchievementMyTeacherSchoolAbstractModelItem) {
            AchievementMyTeacherSchoolAbstractModelItem inItem = (AchievementMyTeacherSchoolAbstractModelItem) inObject;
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

    public int getAchievementId() {
        return achievementId;
    }

    public void setAchievementId(int achievementId) {
        this.achievementId = achievementId;
    }

    public String getAchievementTitle() {
        return achievementTitle;
    }

    public void setAchievementTitle(String achievementTitle) {
        this.achievementTitle = achievementTitle;
    }

    public String getAchievementDescription() {
        return achievementDescription;
    }

    public void setAchievementDescription(String achievementDescription) {
        this.achievementDescription = achievementDescription;
    }

    public String getAchievementPoints() {
        return achievementPoints;
    }

    public void setAchievementPoints(String achievementPoints) {
        this.achievementPoints = achievementPoints;
    }

    public int getAchievementHasImage() {
        return achievementHasImage;
    }

    public void setAchievementHasImage(int achievementHasImage) {
        this.achievementHasImage = achievementHasImage;
    }

    public String getAchievementImageLink() {
        return achievementImageLink;
    }

    public void setAchievementImageLink(String achievementImageLink) {
        this.achievementImageLink = achievementImageLink;
    }

    public String getAchievementAbb() {
        return achievementAbb;
    }

    public void setAchievementAbb(String achievementAbb) {
        this.achievementAbb = achievementAbb;
    }

    public String getAchievementAwardedBy() {
        return achievementAwardedBy;
    }

    public void setAchievementAwardedBy(String achievementAwardedBy) {
        this.achievementAwardedBy = achievementAwardedBy;
    }

    public String getAchievementDate() {
        return achievementDate;
    }

    public void setAchievementDate(String achievementDate) {
        this.achievementDate = achievementDate;
    }

    public int getStudentUserHasImage() {
        return studentUserHasImage;
    }

    public void setStudentUserHasImage(int studentUserHasImage) {
        this.studentUserHasImage = studentUserHasImage;
    }

    public String getStudentUserImageLink() {
        return studentUserImageLink;
    }

    public void setStudentUserImageLink(String studentUserImageLink) {
        this.studentUserImageLink = studentUserImageLink;
    }

    public String getStudentUserAbb() {
        return studentUserAbb;
    }

    public void setStudentUserAbb(String studentUserAbb) {
        this.studentUserAbb = studentUserAbb;
    }

    public String getStudentUserSubAccountType() {
        return studentUserSubAccountType;
    }

    public void setStudentUserSubAccountType(String studentUserSubAccountType) {
        this.studentUserSubAccountType = studentUserSubAccountType;
    }

    public String getStudentRollNumber() {
        return studentRollNumber;
    }

    public void setStudentRollNumber(String studentRollNumber) {
        this.studentRollNumber = studentRollNumber;
    }

    public String getClassDivisionTag() {
        return classDivisionTag;
    }

    public void setClassDivisionTag(String classDivisionTag) {
        this.classDivisionTag = classDivisionTag;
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

    public int getIsAwarded() {
        return isAwarded;
    }

    public void setIsAwarded(int isAwarded) {
        this.isAwarded = isAwarded;
    }

    public int getIsCreatedBySchool() {
        return isCreatedBySchool;
    }

    public void setIsCreatedBySchool(int isCreatedBySchool) {
        this.isCreatedBySchool = isCreatedBySchool;
    }
}