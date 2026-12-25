package in.thinktek.aayaa.viewholder;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ClassAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int classId;
    private int classRootLayout;
    private int classAdapterPosition;

    private int studentId;
    public String studentName;
    public int studentHasImage;
    public String studentImageLink;
    public String studentAbb;
    public String rollNumber;
    public String userSubAccountType;
    private int requestClassTeacherId;
    public String requestTitle;
    public String requestDescription;
    public String createdByUserName;
    public int createdByUserHasImage;
    public String createdByUserAbb;
    public String createdByUserImageLink;
    public String createdByUserSubAccountType;
    public String dateCreated;
    public String dateCreatedTimeStamp;
    public int isReplied;
    public int isApproved;
    public String replyTitle;
    public String dateReplied;
    public String numberOfDays;
    public String startDate;
    public String endDate;
    private String classHeaderType;
    public int isOnline;


    ClassAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ClassAbstractModelItem) {
            ClassAbstractModelItem inItem = (ClassAbstractModelItem) inObject;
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

    public int getClassId() {
        return classId;
    }

    public void setClassId(int classId) {
        this.classId = classId;
    }

    public int getClassRootLayout() {
        return classRootLayout;
    }

    public void setClassRootLayout(int classRootLayout) {
        this.classRootLayout = classRootLayout;
    }

    public int getClassAdapterPosition() {
        return classAdapterPosition;
    }

    public void setClassAdapterPosition(int classAdapterPosition) {
        this.classAdapterPosition = classAdapterPosition;
    }

    public String getClassHeaderType() {
        return classHeaderType;
    }

    public void setClassHeaderType(String classHeaderType) {
        this.classHeaderType = classHeaderType;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public int getStudentHasImage() {
        return studentHasImage;
    }

    public void setStudentHasImage(int studentHasImage) {
        this.studentHasImage = studentHasImage;
    }

    public String getStudentImageLink() {
        return studentImageLink;
    }

    public void setStudentImageLink(String studentImageLink) {
        this.studentImageLink = studentImageLink;
    }

    public String getStudentAbb() {
        return studentAbb;
    }

    public void setStudentAbb(String studentAbb) {
        this.studentAbb = studentAbb;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public void setRollNumber(String rollNumber) {
        this.rollNumber = rollNumber;
    }

    public String getUserSubAccountType() {
        return userSubAccountType;
    }

    public void setUserSubAccountType(String userSubAccountType) {
        this.userSubAccountType = userSubAccountType;
    }

    public int getRequestClassTeacherId() {
        return requestClassTeacherId;
    }

    public void setRequestClassTeacherId(int requestClassTeacherId) {
        this.requestClassTeacherId = requestClassTeacherId;
    }

    public String getRequestTitle() {
        return requestTitle;
    }

    public void setRequestTitle(String requestTitle) {
        this.requestTitle = requestTitle;
    }

    public String getRequestDescription() {
        return requestDescription;
    }

    public void setRequestDescription(String requestDescription) {
        this.requestDescription = requestDescription;
    }

    public String getCreatedByUserName() {
        return createdByUserName;
    }

    public void setCreatedByUserName(String createdByUserName) {
        this.createdByUserName = createdByUserName;
    }

    public int getCreatedByUserHasImage() {
        return createdByUserHasImage;
    }

    public void setCreatedByUserHasImage(int createdByUserHasImage) {
        this.createdByUserHasImage = createdByUserHasImage;
    }

    public String getCreatedByUserAbb() {
        return createdByUserAbb;
    }

    public void setCreatedByUserAbb(String createdByUserAbb) {
        this.createdByUserAbb = createdByUserAbb;
    }

    public String getCreatedByUserImageLink() {
        return createdByUserImageLink;
    }

    public void setCreatedByUserImageLink(String createdByUserImageLink) {
        this.createdByUserImageLink = createdByUserImageLink;
    }

    public String getCreatedByUserSubAccountType() {
        return createdByUserSubAccountType;
    }

    public void setCreatedByUserSubAccountType(String createdByUserSubAccountType) {
        this.createdByUserSubAccountType = createdByUserSubAccountType;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(String dateCreated) {
        this.dateCreated = dateCreated;
    }

    public String getDateCreatedTimeStamp() {
        return dateCreatedTimeStamp;
    }

    public void setDateCreatedTimeStamp(String dateCreatedTimeStamp) {
        this.dateCreatedTimeStamp = dateCreatedTimeStamp;
    }

    public int getIsApproved() {
        return isApproved;
    }

    public void setIsApproved(int isApproved) {
        this.isApproved = isApproved;
    }

    public String getReplyTitle() {
        return replyTitle;
    }

    public void setReplyTitle(String replyTitle) {
        this.replyTitle = replyTitle;
    }

    public String getDateReplied() {
        return dateReplied;
    }

    public void setDateReplied(String dateReplied) {
        this.dateReplied = dateReplied;
    }

    public int getIsReplied() {
        return isReplied;
    }

    public void setIsReplied(int isReplied) {
        this.isReplied = isReplied;
    }

    public String getNumberOfDays() {
        return numberOfDays;
    }

    public void setNumberOfDays(String numberOfDays) {
        this.numberOfDays = numberOfDays;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public int getIsOnline() {
        return isOnline;
    }

    public void setIsOnline(int isOnline) {
        this.isOnline = isOnline;
    }
}
