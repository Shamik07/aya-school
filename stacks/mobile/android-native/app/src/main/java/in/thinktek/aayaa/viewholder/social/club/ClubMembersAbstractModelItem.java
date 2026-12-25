package in.thinktek.aayaa.viewholder.social.club;

import android.content.Context;
import android.view.View;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ClubMembersAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private String headerType;
    private int rootLayout;

    private int clubMemberId;
    private int isAdmin;
    private String approvedByAdminUserName;
    private int clubMemberUserPrimeId;
    private int clubMemberUserAccountId;
    private String clubMemberUserSubAccountType;
    private String clubMemberUserName;
    private int clubMemberUserHasImage;
    private String clubMemberUserImageLink;
    private String clubMemberUserAbb;
    private String memberSince;
    private int clubMemberUserIsOnline;
    private int userIsAClubMember;
    private int userIsAClubAdmin;
    private int isPending;
    private View coordinatorLayout;
    private Context context;

    ClubMembersAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ClubMembersAbstractModelItem) {
            ClubMembersAbstractModelItem inItem = (ClubMembersAbstractModelItem) inObject;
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

    public int getClubMemberId() {
        return clubMemberId;
    }

    public void setClubMemberId(int clubMemberId) {
        this.clubMemberId = clubMemberId;
    }

    public String getHeaderType() {
        return headerType;
    }

    public void setHeaderType(String headerType) {
        this.headerType = headerType;
    }

    public int getRootLayout() {
        return rootLayout;
    }

    public void setRootLayout(int rootLayout) {
        this.rootLayout = rootLayout;
    }

    public int getIsAdmin() {
        return isAdmin;
    }

    public void setIsAdmin(int isAdmin) {
        this.isAdmin = isAdmin;
    }

    public String getApprovedByAdminUserName() {
        return approvedByAdminUserName;
    }

    public void setApprovedByAdminUserName(String approvedByAdminUserName) {
        this.approvedByAdminUserName = approvedByAdminUserName;
    }

    public int getClubMemberUserPrimeId() {
        return clubMemberUserPrimeId;
    }

    public void setClubMemberUserPrimeId(int clubMemberUserPrimeId) {
        this.clubMemberUserPrimeId = clubMemberUserPrimeId;
    }

    public int getClubMemberUserAccountId() {
        return clubMemberUserAccountId;
    }

    public void setClubMemberUserAccountId(int clubMemberUserAccountId) {
        this.clubMemberUserAccountId = clubMemberUserAccountId;
    }

    public String getClubMemberUserSubAccountType() {
        return clubMemberUserSubAccountType;
    }

    public void setClubMemberUserSubAccountType(String clubMemberUserSubAccountType) {
        this.clubMemberUserSubAccountType = clubMemberUserSubAccountType;
    }

    public String getClubMemberUserName() {
        return clubMemberUserName;
    }

    public void setClubMemberUserName(String clubMemberUserName) {
        this.clubMemberUserName = clubMemberUserName;
    }

    public int getClubMemberUserHasImage() {
        return clubMemberUserHasImage;
    }

    public void setClubMemberUserHasImage(int clubMemberUserHasImage) {
        this.clubMemberUserHasImage = clubMemberUserHasImage;
    }

    public String getClubMemberUserImageLink() {
        return clubMemberUserImageLink;
    }

    public void setClubMemberUserImageLink(String clubMemberUserImageLink) {
        this.clubMemberUserImageLink = clubMemberUserImageLink;
    }

    public String getClubMemberUserAbb() {
        return clubMemberUserAbb;
    }

    public void setClubMemberUserAbb(String clubMemberUserAbb) {
        this.clubMemberUserAbb = clubMemberUserAbb;
    }

    public String getMemberSince() {
        return memberSince;
    }

    public void setMemberSince(String memberSince) {
        this.memberSince = memberSince;
    }

    public int getClubMemberUserIsOnline() {
        return clubMemberUserIsOnline;
    }

    public void setClubMemberUserIsOnline(int clubMemberUserIsOnline) {
        this.clubMemberUserIsOnline = clubMemberUserIsOnline;
    }

    public int getUserIsAClubMember() {
        return userIsAClubMember;
    }

    public void setUserIsAClubMember(int userIsAClubMember) {
        this.userIsAClubMember = userIsAClubMember;
    }

    public int getUserIsAClubAdmin() {
        return userIsAClubAdmin;
    }

    public void setUserIsAClubAdmin(int userIsAClubAdmin) {
        this.userIsAClubAdmin = userIsAClubAdmin;
    }

    public int getIsPending() {
        return isPending;
    }

    public void setIsPending(int isPending) {
        this.isPending = isPending;
    }

    public View getCoordinatorLayout() {
        return coordinatorLayout;
    }

    public void setCoordinatorLayout(View coordinatorLayout) {
        this.coordinatorLayout = coordinatorLayout;
    }

    public Context getContext() {
        return context;
    }

    public void setContext(Context context) {
        this.context = context;
    }
}