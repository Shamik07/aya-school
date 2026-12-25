package in.thinktek.aayaa.viewholder.evaluate.teacher;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class TeacherFeedbackEvaluationAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;

    private double evaluationTeacher;
    private int totalNumberOfLectures;
    private int totalYesLectures;
    private int totalNumberOfActiveDoubts;
    private int totalNumberOfDoubts;
    private String headerType;
    private String objectName;
    private int objectHasImage;
    private String objectImageLink;
    private String objectAbb;
    private String subjectTitle;

    private double evaluationAverage;
    private double evaluationHighest;
    private double evaluationLowest;

    private int rootLayout;
    private int adapterPosition;
    private String headerTitle;

    TeacherFeedbackEvaluationAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof TeacherFeedbackEvaluationAbstractModelItem) {
            TeacherFeedbackEvaluationAbstractModelItem inItem = (TeacherFeedbackEvaluationAbstractModelItem) inObject;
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

    double getEvaluationTeacher() {
        return evaluationTeacher;
    }

    public void setEvaluationTeacher(double evaluationTeacher) {
        this.evaluationTeacher = evaluationTeacher;
    }

    int getTotalNumberOfLectures() {
        return totalNumberOfLectures;
    }

    public void setTotalNumberOfLectures(int totalNumberOfLectures) {
        this.totalNumberOfLectures = totalNumberOfLectures;
    }

    int getTotalYesLectures() {
        return totalYesLectures;
    }

    public void setTotalYesLectures(int totalYesLectures) {
        this.totalYesLectures = totalYesLectures;
    }

    int getTotalNumberOfActiveDoubts() {
        return totalNumberOfActiveDoubts;
    }

    public void setTotalNumberOfActiveDoubts(int totalNumberOfActiveDoubts) {
        this.totalNumberOfActiveDoubts = totalNumberOfActiveDoubts;
    }

    int getTotalNumberOfDoubts() {
        return totalNumberOfDoubts;
    }

    public void setTotalNumberOfDoubts(int totalNumberOfDoubts) {
        this.totalNumberOfDoubts = totalNumberOfDoubts;
    }

    public String getHeaderType() {
        return headerType;
    }

    public void setHeaderType(String headerType) {
        this.headerType = headerType;
    }

    String getObjectName() {
        return objectName;
    }

    public void setObjectName(String objectName) {
        this.objectName = objectName;
    }

    int getObjectHasImage() {
        return objectHasImage;
    }

    public void setObjectHasImage(int objectHasImage) {
        this.objectHasImage = objectHasImage;
    }

    String getObjectImageLink() {
        return objectImageLink;
    }

    public void setObjectImageLink(String objectImageLink) {
        this.objectImageLink = objectImageLink;
    }

    public String getObjectAbb() {
        return objectAbb;
    }

    public void setObjectAbb(String objectAbb) {
        this.objectAbb = objectAbb;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public void setSubjectTitle(String subjectTitle) {
        this.subjectTitle = subjectTitle;
    }

    public double getEvaluationAverage() {
        return evaluationAverage;
    }

    public void setEvaluationAverage(double evaluationAverage) {
        this.evaluationAverage = evaluationAverage;
    }

    public double getEvaluationHighest() {
        return evaluationHighest;
    }

    public void setEvaluationHighest(double evaluationHighest) {
        this.evaluationHighest = evaluationHighest;
    }

    public double getEvaluationLowest() {
        return evaluationLowest;
    }

    public void setEvaluationLowest(double evaluationLowest) {
        this.evaluationLowest = evaluationLowest;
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