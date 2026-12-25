package in.thinktek.aayaa.viewholder.examSection;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ExamSectionExamCoachNotificationsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int examCoachNotificationId;

    private String notificationTitle;

    private String examTitle;
    private String examAbb;
    private int examHasImage;
    private String examImageLink;

    private String subjectTitle;
    private String subjectAbb;

    private String divisionName;
    private String divisionAbb;
    private int divisionHasImage;
    private String divisionImageLink;

    private String teacherName;
    private String teacherAbb;
    private int teacherHasImage;
    private String teacherImageLink;

    private String daysBeforeExam;
    private String notificationDate;
    private String notificationTime;
    private int notificationState;
    private String notificationMessage;

    private int rootLayout;
    private int adapterPosition;
    private String headerTitle;

    ExamSectionExamCoachNotificationsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ExamSectionExamCoachNotificationsAbstractModelItem) {
            ExamSectionExamCoachNotificationsAbstractModelItem inItem = (ExamSectionExamCoachNotificationsAbstractModelItem) inObject;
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

    int getExamCoachNotificationId() {
        return examCoachNotificationId;
    }

    public void setExamCoachNotificationId(int examCoachNotificationId) {
        this.examCoachNotificationId = examCoachNotificationId;
    }

    public String getNotificationTitle() {
        return notificationTitle;
    }

    public void setNotificationTitle(String notificationTitle) {
        this.notificationTitle = notificationTitle;
    }

    public String getExamTitle() {
        return examTitle;
    }

    public void setExamTitle(String examTitle) {
        this.examTitle = examTitle;
    }

    public String getExamAbb() {
        return examAbb;
    }

    public void setExamAbb(String examAbb) {
        this.examAbb = examAbb;
    }

    public int getExamHasImage() {
        return examHasImage;
    }

    public void setExamHasImage(int examHasImage) {
        this.examHasImage = examHasImage;
    }

    public String getExamImageLink() {
        return examImageLink;
    }

    public void setExamImageLink(String examImageLink) {
        this.examImageLink = examImageLink;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public void setSubjectTitle(String subjectTitle) {
        this.subjectTitle = subjectTitle;
    }

    public String getSubjectAbb() {
        return subjectAbb;
    }

    public void setSubjectAbb(String subjectAbb) {
        this.subjectAbb = subjectAbb;
    }

    public String getDivisionName() {
        return divisionName;
    }

    public void setDivisionName(String divisionName) {
        this.divisionName = divisionName;
    }

    public String getDivisionAbb() {
        return divisionAbb;
    }

    public void setDivisionAbb(String divisionAbb) {
        this.divisionAbb = divisionAbb;
    }

    public int getDivisionHasImage() {
        return divisionHasImage;
    }

    public void setDivisionHasImage(int divisionHasImage) {
        this.divisionHasImage = divisionHasImage;
    }

    public String getDivisionImageLink() {
        return divisionImageLink;
    }

    public void setDivisionImageLink(String divisionImageLink) {
        this.divisionImageLink = divisionImageLink;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }

    public String getTeacherAbb() {
        return teacherAbb;
    }

    public void setTeacherAbb(String teacherAbb) {
        this.teacherAbb = teacherAbb;
    }

    public int getTeacherHasImage() {
        return teacherHasImage;
    }

    public void setTeacherHasImage(int teacherHasImage) {
        this.teacherHasImage = teacherHasImage;
    }

    public String getTeacherImageLink() {
        return teacherImageLink;
    }

    public void setTeacherImageLink(String teacherImageLink) {
        this.teacherImageLink = teacherImageLink;
    }

    public String getDaysBeforeExam() {
        return daysBeforeExam;
    }

    public void setDaysBeforeExam(String daysBeforeExam) {
        this.daysBeforeExam = daysBeforeExam;
    }

    public String getNotificationDate() {
        return notificationDate;
    }

    public void setNotificationDate(String notificationDate) {
        this.notificationDate = notificationDate;
    }

    public String getNotificationTime() {
        return notificationTime;
    }

    public void setNotificationTime(String notificationTime) {
        this.notificationTime = notificationTime;
    }

    public int getNotificationState() {
        return notificationState;
    }

    public void setNotificationState(int notificationState) {
        this.notificationState = notificationState;
    }

    public String getNotificationMessage() {
        return notificationMessage;
    }

    public void setNotificationMessage(String notificationMessage) {
        this.notificationMessage = notificationMessage;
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
}