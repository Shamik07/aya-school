package in.thinktek.aayaa.model.lists.social.club;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class ClubMembersModel {
    @SerializedName("1")
    private final int clubMemberId;
    @SerializedName("2")
    private final int isAdmin;
    @SerializedName("3")
    private final String approvedByAdminUserName;
    @SerializedName("4")
    private final int clubMemberUserPrimeId;
    @SerializedName("5")
    private final int clubMemberUserAccountId;
    @SerializedName("6")
    private final String clubMemberUserSubAccountType;
    @SerializedName("7")
    private final String clubMemberUserName;
    @SerializedName("8")
    private final int clubMemberUserHasImage;
    @SerializedName("9")
    private final String clubMemberUserImageLink;
    @SerializedName("a")
    private final String clubMemberUserAbb;
    @SerializedName("b")
    private final String memberSince;
    @SerializedName("c")
    private final int clubMemberUserIsOnline;
    @SerializedName("d")
    private final int userIsAClubMember;
    @SerializedName("e")
    private final int userIsAClubAdmin;
    @SerializedName("f")
    private final int isPending;

    public ClubMembersModel(int clubMemberId, int isAdmin, String approvedByAdminUserName,
                            int clubMemberUserPrimeId, int clubMemberUserAccountId,
                            String clubMemberUserSubAccountType, String clubMemberUserName,
                            int clubMemberUserHasImage, String clubMemberUserImageLink,
                            String clubMemberUserAbb, String memberSince, int clubMemberUserIsOnline,
                            int userIsAClubMember, int userIsAClubAdmin, int isPending) {
        this.clubMemberId = clubMemberId;
        this.isAdmin = isAdmin;
        this.approvedByAdminUserName = approvedByAdminUserName;
        this.clubMemberUserPrimeId = clubMemberUserPrimeId;
        this.clubMemberUserAccountId = clubMemberUserAccountId;
        this.clubMemberUserSubAccountType = clubMemberUserSubAccountType;
        this.clubMemberUserName = clubMemberUserName;
        this.clubMemberUserHasImage = clubMemberUserHasImage;
        this.clubMemberUserImageLink = clubMemberUserImageLink;
        this.clubMemberUserAbb = clubMemberUserAbb;
        this.memberSince = memberSince;
        this.clubMemberUserIsOnline = clubMemberUserIsOnline;
        this.userIsAClubMember = userIsAClubMember;
        this.userIsAClubAdmin = userIsAClubAdmin;
        this.isPending = isPending;
    }

    public int getClubMemberId() {
        return clubMemberId;
    }

    public int getIsAdmin() {
        return isAdmin;
    }

    public String getApprovedByAdminUserName() {
        return approvedByAdminUserName;
    }

    public int getClubMemberUserPrimeId() {
        return clubMemberUserPrimeId;
    }

    public int getClubMemberUserAccountId() {
        return clubMemberUserAccountId;
    }

    public String getClubMemberUserSubAccountType() {
        return clubMemberUserSubAccountType;
    }

    public String getClubMemberUserName() {
        return clubMemberUserName;
    }

    public int getClubMemberUserHasImage() {
        return clubMemberUserHasImage;
    }

    public String getClubMemberUserImageLink() {
        return clubMemberUserImageLink;
    }

    public String getClubMemberUserAbb() {
        return clubMemberUserAbb;
    }

    public String getMemberSince() {
        return memberSince;
    }

    public int getClubMemberUserIsOnline() {
        return clubMemberUserIsOnline;
    }

    public int getUserIsAClubMember() {
        return userIsAClubMember;
    }

    public int getUserIsAClubAdmin() {
        return userIsAClubAdmin;
    }

    public int getIsPending() {
        return isPending;
    }
}
