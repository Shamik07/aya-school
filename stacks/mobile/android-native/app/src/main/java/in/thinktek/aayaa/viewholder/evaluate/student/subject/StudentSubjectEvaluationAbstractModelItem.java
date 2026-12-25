package in.thinktek.aayaa.viewholder.evaluate.student.subject;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class StudentSubjectEvaluationAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int rootLayout;
    private int adapterPosition;

    private String studentFirstName;
    private String subjectTitle;
    private int studentLevel;
    private int studentAverage;
    private double classExceptionalPercentage;
    private double classHighPercentage;
    private double classAboveAveragePercentage;
    private double classAveragePercentage;
    private double classBelowAveragePercentage;
    private double classLowPercentage;
    private double divisionExceptionalPercentage;
    private double divisionHighPercentage;
    private double divisionAboveAveragePercentage;
    private double divisionAveragePercentage;
    private double divisionBelowAveragePercentage;
    private double divisionLowPercentage;
    private double ayaExceptionalPercentage;
    private double ayaHighPercentage;
    private double ayaAboveAveragePercentage;
    private double ayaAveragePercentage;
    private double ayaBelowAveragePercentage;
    private double ayaLowPercentage;
    private int goalsSet;
    private int predicted;
    private int target;
    private int studentGoalId;

    private String headerTitle;

    StudentSubjectEvaluationAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof StudentSubjectEvaluationAbstractModelItem) {
            StudentSubjectEvaluationAbstractModelItem inItem = (StudentSubjectEvaluationAbstractModelItem) inObject;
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

    public String getStudentFirstName() {
        return studentFirstName;
    }

    public void setStudentFirstName(String studentFirstName) {
        this.studentFirstName = studentFirstName;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public void setSubjectTitle(String subjectTitle) {
        this.subjectTitle = subjectTitle;
    }

    public int getStudentLevel() {
        return studentLevel;
    }

    public void setStudentLevel(int studentLevel) {
        this.studentLevel = studentLevel;
    }

    public int getStudentAverage() {
        return studentAverage;
    }

    public void setStudentAverage(int studentAverage) {
        this.studentAverage = studentAverage;
    }

    public double getClassExceptionalPercentage() {
        return classExceptionalPercentage;
    }

    public void setClassExceptionalPercentage(double classExceptionalPercentage) {
        this.classExceptionalPercentage = classExceptionalPercentage;
    }

    public double getClassHighPercentage() {
        return classHighPercentage;
    }

    public void setClassHighPercentage(double classHighPercentage) {
        this.classHighPercentage = classHighPercentage;
    }

    public double getClassAboveAveragePercentage() {
        return classAboveAveragePercentage;
    }

    public void setClassAboveAveragePercentage(double classAboveAveragePercentage) {
        this.classAboveAveragePercentage = classAboveAveragePercentage;
    }

    public double getClassAveragePercentage() {
        return classAveragePercentage;
    }

    public void setClassAveragePercentage(double classAveragePercentage) {
        this.classAveragePercentage = classAveragePercentage;
    }

    public double getClassBelowAveragePercentage() {
        return classBelowAveragePercentage;
    }

    public void setClassBelowAveragePercentage(double classBelowAveragePercentage) {
        this.classBelowAveragePercentage = classBelowAveragePercentage;
    }

    public double getClassLowPercentage() {
        return classLowPercentage;
    }

    public void setClassLowPercentage(double classLowPercentage) {
        this.classLowPercentage = classLowPercentage;
    }

    public double getDivisionExceptionalPercentage() {
        return divisionExceptionalPercentage;
    }

    public void setDivisionExceptionalPercentage(double divisionExceptionalPercentage) {
        this.divisionExceptionalPercentage = divisionExceptionalPercentage;
    }

    public double getDivisionHighPercentage() {
        return divisionHighPercentage;
    }

    public void setDivisionHighPercentage(double divisionHighPercentage) {
        this.divisionHighPercentage = divisionHighPercentage;
    }

    public double getDivisionAboveAveragePercentage() {
        return divisionAboveAveragePercentage;
    }

    public void setDivisionAboveAveragePercentage(double divisionAboveAveragePercentage) {
        this.divisionAboveAveragePercentage = divisionAboveAveragePercentage;
    }

    public double getDivisionAveragePercentage() {
        return divisionAveragePercentage;
    }

    public void setDivisionAveragePercentage(double divisionAveragePercentage) {
        this.divisionAveragePercentage = divisionAveragePercentage;
    }

    public double getDivisionBelowAveragePercentage() {
        return divisionBelowAveragePercentage;
    }

    public void setDivisionBelowAveragePercentage(double divisionBelowAveragePercentage) {
        this.divisionBelowAveragePercentage = divisionBelowAveragePercentage;
    }

    public double getDivisionLowPercentage() {
        return divisionLowPercentage;
    }

    public void setDivisionLowPercentage(double divisionLowPercentage) {
        this.divisionLowPercentage = divisionLowPercentage;
    }

    public double getAyaExceptionalPercentage() {
        return ayaExceptionalPercentage;
    }

    public void setAyaExceptionalPercentage(double ayaExceptionalPercentage) {
        this.ayaExceptionalPercentage = ayaExceptionalPercentage;
    }

    public double getAyaHighPercentage() {
        return ayaHighPercentage;
    }

    public void setAyaHighPercentage(double ayaHighPercentage) {
        this.ayaHighPercentage = ayaHighPercentage;
    }

    public double getAyaAboveAveragePercentage() {
        return ayaAboveAveragePercentage;
    }

    public void setAyaAboveAveragePercentage(double ayaAboveAveragePercentage) {
        this.ayaAboveAveragePercentage = ayaAboveAveragePercentage;
    }

    public double getAyaAveragePercentage() {
        return ayaAveragePercentage;
    }

    public void setAyaAveragePercentage(double ayaAveragePercentage) {
        this.ayaAveragePercentage = ayaAveragePercentage;
    }

    public double getAyaBelowAveragePercentage() {
        return ayaBelowAveragePercentage;
    }

    public void setAyaBelowAveragePercentage(double ayaBelowAveragePercentage) {
        this.ayaBelowAveragePercentage = ayaBelowAveragePercentage;
    }

    public double getAyaLowPercentage() {
        return ayaLowPercentage;
    }

    public void setAyaLowPercentage(double ayaLowPercentage) {
        this.ayaLowPercentage = ayaLowPercentage;
    }

    public String getHeaderTitle() {
        return headerTitle;
    }

    public void setHeaderTitle(String headerTitle) {
        this.headerTitle = headerTitle;
    }

    public int getGoalsSet() {
        return goalsSet;
    }

    public void setGoalsSet(int goalsSet) {
        this.goalsSet = goalsSet;
    }

    public int getPredicted() {
        return predicted;
    }

    public void setPredicted(int predicted) {
        this.predicted = predicted;
    }

    public int getTarget() {
        return target;
    }

    public void setTarget(int target) {
        this.target = target;
    }

    public int getStudentGoalId() {
        return studentGoalId;
    }

    public void setStudentGoalId(int studentGoalId) {
        this.studentGoalId = studentGoalId;
    }
}