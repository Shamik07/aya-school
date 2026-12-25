package in.thinktek.aayaa.model.individual;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualJobProfileModel {
    @SerializedName("1")
    private final int jobProfileId;
    @SerializedName("2")
    private final int hasResume;
    @SerializedName("3")
    private final String resumeLink;
    @SerializedName("4")
    private final String highestQualification;
    @SerializedName("5")
    private final int exp;
    @SerializedName("6")
    private final String lastJob;
    @SerializedName("7")
    private final String dateOfBirth;
    @SerializedName("8")
    private final double homeLat;
    @SerializedName("9")
    private final double homeLan;
    @SerializedName("a")
    private final String bio;
    @SerializedName("b")
    private final String age;
    @SerializedName("c")
    private final String dateCreated;
    @SerializedName("d")
    private final String dateModified;

    public IndividualJobProfileModel(int jobProfileId, int hasResume, String resumeLink,
                                     String highestQualification, int exp, String lastJob,
                                     String dateOfBirth, double homeLat, double homeLan,
                                     String bio, String age, String dateCreated,
                                     String dateModified) {
        this.jobProfileId = jobProfileId;
        this.hasResume = hasResume;
        this.resumeLink = resumeLink;
        this.highestQualification = highestQualification;
        this.exp = exp;
        this.lastJob = lastJob;
        this.dateOfBirth = dateOfBirth;
        this.homeLat = homeLat;
        this.homeLan = homeLan;
        this.bio = bio;
        this.age = age;
        this.dateCreated = dateCreated;
        this.dateModified = dateModified;
    }

    public int getJobProfileId() {
        return jobProfileId;
    }

    public int getHasResume() {
        return hasResume;
    }

    public String getResumeLink() {
        return resumeLink;
    }

    public String getHighestQualification() {
        return highestQualification;
    }

    public int getExp() {
        return exp;
    }

    public String getLastJob() {
        return lastJob;
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public double getHomeLat() {
        return homeLat;
    }

    public double getHomeLan() {
        return homeLan;
    }

    public String getBio() {
        return bio;
    }

    public String getAge() {
        return age;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public String getDateModified() {
        return dateModified;
    }
}
