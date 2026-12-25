package in.thinktek.aayaa.model.lists.vacancy;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class VacancyMessagesModel {
    @SerializedName("1")
    private final int vacancyMessageListId;
    @SerializedName("2")
    private final String subjectTitle;
    @SerializedName("3")
    private final String room;
    @SerializedName("4")
    private final String lastMessage;
    @SerializedName("5")
    private final String userName;
    @SerializedName("6")
    private final int messageUnreadCount;
    @SerializedName("7")
    private final String userPic;
    @SerializedName("8")
    private final int userOnline;
    @SerializedName("9")
    private final String userLastSeen;
    @SerializedName("a")
    private final String messageUserSubAccountType;
    @SerializedName("b")
    private final int muteByUser;
    @SerializedName("c")
    private final String headerType;

    @SerializedName("d")
    private final String vacancyType;
    @SerializedName("e")
    private final int isClosed;
    @SerializedName("f")
    private final String dateCreated;
    @SerializedName("g")
    private final int hasSquareImage;
    @SerializedName("h")
    private final String squareImageLink;
    @SerializedName("i")
    private final int candidateUserId;
    @SerializedName("j")
    private final int candidateJobProfileId;
    @SerializedName("k")
    private final int candidateHasResume;
    @SerializedName("l")
    private final String candidateResumeLink;
    @SerializedName("m")
    private final String vacancyTitle;
    @SerializedName("n")
    private final String vacancyDescription;
    @SerializedName("o")
    private final int subjectExperience;
    @SerializedName("p")
    private final String candidateBio;
    @SerializedName("q")
    private final int vacancySchoolId;
    @SerializedName("r")
    private final int vacancyId;

    public VacancyMessagesModel(int vacancyMessageListId, String subjectTitle, String room, String lastMessage,
                                String userName, int messageUnreadCount, String userPic, int userOnline,
                                String userLastSeen, String messageUserSubAccountType, int muteByUser,
                                String headerType, String vacancyType, int isClosed, String dateCreated,
                                int hasSquareImage, String squareImageLink, int candidateUserId,
                                int candidateJobProfileId, int candidateHasResume, String candidateResumeLink,
                                String vacancyTitle, String vacancyDescription, int subjectExperience,
                                String candidateBio, int vacancySchoolId, int vacancyId) {
        this.vacancyMessageListId = vacancyMessageListId;
        this.subjectTitle = subjectTitle;
        this.room = room;
        this.lastMessage = lastMessage;
        this.userName = userName;
        this.messageUnreadCount = messageUnreadCount;
        this.userPic = userPic;
        this.userOnline = userOnline;
        this.userLastSeen = userLastSeen;
        this.messageUserSubAccountType = messageUserSubAccountType;
        this.muteByUser = muteByUser;
        this.headerType = headerType;
        this.vacancyType = vacancyType;
        this.isClosed = isClosed;
        this.dateCreated = dateCreated;
        this.hasSquareImage = hasSquareImage;
        this.squareImageLink = squareImageLink;
        this.candidateUserId = candidateUserId;
        this.candidateJobProfileId = candidateJobProfileId;
        this.candidateHasResume = candidateHasResume;
        this.candidateResumeLink = candidateResumeLink;
        this.vacancyTitle = vacancyTitle;
        this.vacancyDescription = vacancyDescription;
        this.subjectExperience = subjectExperience;
        this.candidateBio = candidateBio;
        this.vacancySchoolId = vacancySchoolId;
        this.vacancyId = vacancyId;
    }

    public int getVacancyMessageListId() {
        return vacancyMessageListId;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public String getRoom() {
        return room;
    }

    public String getLastMessage() {
        return lastMessage;
    }

    public String getUserName() {
        return userName;
    }

    public int getMessageUnreadCount() {
        return messageUnreadCount;
    }

    public String getUserPic() {
        return userPic;
    }

    public int getUserOnline() {
        return userOnline;
    }

    public String getUserLastSeen() {
        return userLastSeen;
    }

    public String getMessageUserSubAccountType() {
        return messageUserSubAccountType;
    }

    public int getMuteByUser() {
        return muteByUser;
    }

    public String getHeaderType() {
        return headerType;
    }



    public String getVacancyType() {
        return vacancyType;
    }

    public int getIsClosed() {
        return isClosed;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public int getHasSquareImage() {
        return hasSquareImage;
    }

    public String getSquareImageLink() {
        return squareImageLink;
    }

    public int getCandidateUserId() {
        return candidateUserId;
    }

    public int getCandidateJobProfileId() {
        return candidateJobProfileId;
    }

    public int getCandidateHasResume() {
        return candidateHasResume;
    }

    public String getCandidateResumeLink() {
        return candidateResumeLink;
    }

    public String getVacancyTitle() {
        return vacancyTitle;
    }

    public String getVacancyDescription() {
        return vacancyDescription;
    }

    public int getSubjectExperience() {
        return subjectExperience;
    }

    public String getCandidateBio() {
        return candidateBio;
    }

    public int getVacancySchoolId() {
        return vacancySchoolId;
    }

    public int getVacancyId() {
        return vacancyId;
    }
}

