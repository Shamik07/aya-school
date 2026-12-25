package in.thinktek.aayaa.viewholder.vacancies;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class VacancyMessagesAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int rootLayout;
    private int adapterPosition;

    private int vacancyMessageListId;
    private String subjectTitle;
    private String room;
    private String lastMessage;
    private String userName;
    private int messageUnreadCount;
    private String userPic;
    private int userOnline;
    private String userLastSeen;
    private String messageUserSubAccountType;
    private int muteByUser;
    private String headerType;
    private String vacancyType;
    private int isClosed;
    private String dateCreated;
    private int hasSquareImage;
    private String squareImageLink;
    private int candidateUserId;
    private int candidateJobProfileId;
    private int candidateHasResume;
    private String candidateResumeLink;
    private String vacancyTitle;
    private String vacancyDescription;
    private int subjectExperience;
    private String candidateBio;
    private int vacancySchoolId;
    private int vacancyId;
    private int isCandidate;

    VacancyMessagesAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof VacancyMessagesAbstractModelItem) {
            VacancyMessagesAbstractModelItem inItem = (VacancyMessagesAbstractModelItem) inObject;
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

    int getRootLayout() {
        return rootLayout;
    }

    public void setRootLayout(int rootLayout) {
        this.rootLayout = rootLayout;
    }

    public int getVacancyMessageListId() {
        return vacancyMessageListId;
    }

    public void setVacancyMessageListId(int vacancyMessageListId) {
        this.vacancyMessageListId = vacancyMessageListId;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public void setSubjectTitle(String subjectTitle) {
        this.subjectTitle = subjectTitle;
    }

    public String getRoom() {
        return room;
    }

    public void setRoom(String room) {
        this.room = room;
    }

    public String getLastMessage() {
        return lastMessage;
    }

    public void setLastMessage(String lastMessage) {
        this.lastMessage = lastMessage;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public int getMessageUnreadCount() {
        return messageUnreadCount;
    }

    public void setMessageUnreadCount(int messageUnreadCount) {
        this.messageUnreadCount = messageUnreadCount;
    }

    public String getUserPic() {
        return userPic;
    }

    public void setUserPic(String userPic) {
        this.userPic = userPic;
    }

    public int getUserOnline() {
        return userOnline;
    }

    public void setUserOnline(int userOnline) {
        this.userOnline = userOnline;
    }

    public String getUserLastSeen() {
        return userLastSeen;
    }

    public void setUserLastSeen(String userLastSeen) {
        this.userLastSeen = userLastSeen;
    }

    public String getMessageUserSubAccountType() {
        return messageUserSubAccountType;
    }

    public void setMessageUserSubAccountType(String messageUserSubAccountType) {
        this.messageUserSubAccountType = messageUserSubAccountType;
    }

    public int getMuteByUser() {
        return muteByUser;
    }

    public void setMuteByUser(int muteByUser) {
        this.muteByUser = muteByUser;
    }

    public String getHeaderType() {
        return headerType;
    }

    public void setHeaderType(String headerType) {
        this.headerType = headerType;
    }

    public String getVacancyType() {
        return vacancyType;
    }

    public void setVacancyType(String vacancyType) {
        this.vacancyType = vacancyType;
    }

    public int getIsClosed() {
        return isClosed;
    }

    public void setIsClosed(int isClosed) {
        this.isClosed = isClosed;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(String dateCreated) {
        this.dateCreated = dateCreated;
    }

    public int getHasSquareImage() {
        return hasSquareImage;
    }

    public void setHasSquareImage(int hasSquareImage) {
        this.hasSquareImage = hasSquareImage;
    }

    public String getSquareImageLink() {
        return squareImageLink;
    }

    public void setSquareImageLink(String squareImageLink) {
        this.squareImageLink = squareImageLink;
    }

    public int getCandidateUserId() {
        return candidateUserId;
    }

    public void setCandidateUserId(int candidateUserId) {
        this.candidateUserId = candidateUserId;
    }

    public int getCandidateJobProfileId() {
        return candidateJobProfileId;
    }

    public void setCandidateJobProfileId(int candidateJobProfileId) {
        this.candidateJobProfileId = candidateJobProfileId;
    }

    public int getCandidateHasResume() {
        return candidateHasResume;
    }

    public void setCandidateHasResume(int candidateHasResume) {
        this.candidateHasResume = candidateHasResume;
    }

    public String getCandidateResumeLink() {
        return candidateResumeLink;
    }

    public void setCandidateResumeLink(String candidateResumeLink) {
        this.candidateResumeLink = candidateResumeLink;
    }

    public String getVacancyTitle() {
        return vacancyTitle;
    }

    public void setVacancyTitle(String vacancyTitle) {
        this.vacancyTitle = vacancyTitle;
    }

    public String getVacancyDescription() {
        return vacancyDescription;
    }

    public void setVacancyDescription(String vacancyDescription) {
        this.vacancyDescription = vacancyDescription;
    }

    public int getSubjectExperience() {
        return subjectExperience;
    }

    public void setSubjectExperience(int subjectExperience) {
        this.subjectExperience = subjectExperience;
    }

    public String getCandidateBio() {
        return candidateBio;
    }

    public void setCandidateBio(String candidateBio) {
        this.candidateBio = candidateBio;
    }

    public int getVacancySchoolId() {
        return vacancySchoolId;
    }

    public void setVacancySchoolId(int vacancySchoolId) {
        this.vacancySchoolId = vacancySchoolId;
    }

    public int getVacancyId() {
        return vacancyId;
    }

    public void setVacancyId(int vacancyId) {
        this.vacancyId = vacancyId;
    }

    public int getIsCandidate() {
        return isCandidate;
    }

    public void setIsCandidate(int isCandidate) {
        this.isCandidate = isCandidate;
    }

    public int getAdapterPosition() {
        return adapterPosition;
    }

    public void setAdapterPosition(int adapterPosition) {
        this.adapterPosition = adapterPosition;
    }
}