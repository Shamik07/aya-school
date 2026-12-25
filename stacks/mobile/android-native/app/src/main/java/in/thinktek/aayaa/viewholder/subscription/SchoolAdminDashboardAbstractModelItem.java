package in.thinktek.aayaa.viewholder.subscription;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class SchoolAdminDashboardAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {


    private String id;
    private int rootLayout;
    private int adapterPosition;

    private int numberOfOnlineStudents;
    private int numberOfOnlineExStudents;
    private int numberOfOnlineTeachers;
    private int numberOfOnlineStaff;
    private int numberOfOnlinePrincipals;
    private int numberOfOnlineTrustees;
    private int numberOfOnlineSchoolAdmins;
    private int numberOfOnlineGuardians;
    private int numberOfOnlineUsers;

    private int numberOfActiveStudents;
    private int numberOfActiveUsers;
    private int numberOfActiveExStudents;
    private int numberOfActiveTeachers;
    private int numberOfActiveStaff;
    private int numberOfActivePrincipals;
    private int numberOfActiveTrustees;
    private int numberOfActiveSchoolAdmins;
    private int numberOfActiveGuardians;

    private int numberOfStudents;
    private int numberOfExStudents;
    private int numberOfTeachers;
    private int numberOfStaff;
    private int numberOfPrincipals;
    private int numberOfTrustees;
    private int numberOfSchoolAdmins;
    private int numberOfGuardians;
    private int numberOfUsers;

    private int numberOfSmsStudents;
    private int numberOfSmsExStudents;
    private int numberOfSmsTeachers;
    private int numberOfSmsStaff;
    private int numberOfSmsPrincipals;
    private int numberOfSmsTrustees;
    private int numberOfSmsSchoolAdmins;
    private int numberOfSmsGuardians;
    private int numberOfSmsUsers;

    SchoolAdminDashboardAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof SchoolAdminDashboardAbstractModelItem) {
            SchoolAdminDashboardAbstractModelItem inItem = (SchoolAdminDashboardAbstractModelItem) inObject;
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

    public int getNumberOfActiveUsers() {
        return numberOfActiveUsers;
    }

    public void setNumberOfActiveUsers(int numberOfActiveUsers) {
        this.numberOfActiveUsers = numberOfActiveUsers;
    }

    public int getNumberOfActiveExStudents() {
        return numberOfActiveExStudents;
    }

    public void setNumberOfActiveExStudents(int numberOfActiveExStudents) {
        this.numberOfActiveExStudents = numberOfActiveExStudents;
    }

    public int getNumberOfActiveTeachers() {
        return numberOfActiveTeachers;
    }

    public void setNumberOfActiveTeachers(int numberOfActiveTeachers) {
        this.numberOfActiveTeachers = numberOfActiveTeachers;
    }

    public int getNumberOfActiveStaff() {
        return numberOfActiveStaff;
    }

    public void setNumberOfActiveStaff(int numberOfActiveStaff) {
        this.numberOfActiveStaff = numberOfActiveStaff;
    }

    public int getNumberOfActivePrincipals() {
        return numberOfActivePrincipals;
    }

    public void setNumberOfActivePrincipals(int numberOfActivePrincipals) {
        this.numberOfActivePrincipals = numberOfActivePrincipals;
    }

    public int getNumberOfActiveTrustees() {
        return numberOfActiveTrustees;
    }

    public void setNumberOfActiveTrustees(int numberOfActiveTrustees) {
        this.numberOfActiveTrustees = numberOfActiveTrustees;
    }

    public int getNumberOfActiveSchoolAdmins() {
        return numberOfActiveSchoolAdmins;
    }

    public void setNumberOfActiveSchoolAdmins(int numberOfActiveSchoolAdmins) {
        this.numberOfActiveSchoolAdmins = numberOfActiveSchoolAdmins;
    }

    public int getNumberOfActiveGuardians() {
        return numberOfActiveGuardians;
    }

    public void setNumberOfActiveGuardians(int numberOfActiveGuardians) {
        this.numberOfActiveGuardians = numberOfActiveGuardians;
    }

    public int getNumberOfStudents() {
        return numberOfStudents;
    }

    public void setNumberOfStudents(int numberOfStudents) {
        this.numberOfStudents = numberOfStudents;
    }

    public int getNumberOfExStudents() {
        return numberOfExStudents;
    }

    public void setNumberOfExStudents(int numberOfExStudents) {
        this.numberOfExStudents = numberOfExStudents;
    }

    public int getNumberOfTeachers() {
        return numberOfTeachers;
    }

    public void setNumberOfTeachers(int numberOfTeachers) {
        this.numberOfTeachers = numberOfTeachers;
    }

    public int getNumberOfStaff() {
        return numberOfStaff;
    }

    public void setNumberOfStaff(int numberOfStaff) {
        this.numberOfStaff = numberOfStaff;
    }

    public int getNumberOfPrincipals() {
        return numberOfPrincipals;
    }

    public void setNumberOfPrincipals(int numberOfPrincipals) {
        this.numberOfPrincipals = numberOfPrincipals;
    }

    public int getNumberOfTrustees() {
        return numberOfTrustees;
    }

    public void setNumberOfTrustees(int numberOfTrustees) {
        this.numberOfTrustees = numberOfTrustees;
    }

    public int getNumberOfSchoolAdmins() {
        return numberOfSchoolAdmins;
    }

    public void setNumberOfSchoolAdmins(int numberOfSchoolAdmins) {
        this.numberOfSchoolAdmins = numberOfSchoolAdmins;
    }

    public int getNumberOfGuardians() {
        return numberOfGuardians;
    }

    public void setNumberOfGuardians(int numberOfGuardians) {
        this.numberOfGuardians = numberOfGuardians;
    }

    public int getNumberOfUsers() {
        return numberOfUsers;
    }

    public void setNumberOfUsers(int numberOfUsers) {
        this.numberOfUsers = numberOfUsers;
    }

    public int getNumberOfSmsStudents() {
        return numberOfSmsStudents;
    }

    public void setNumberOfSmsStudents(int numberOfSmsStudents) {
        this.numberOfSmsStudents = numberOfSmsStudents;
    }

    public int getNumberOfSmsExStudents() {
        return numberOfSmsExStudents;
    }

    public void setNumberOfSmsExStudents(int numberOfSmsExStudents) {
        this.numberOfSmsExStudents = numberOfSmsExStudents;
    }

    public int getNumberOfSmsTeachers() {
        return numberOfSmsTeachers;
    }

    public void setNumberOfSmsTeachers(int numberOfSmsTeachers) {
        this.numberOfSmsTeachers = numberOfSmsTeachers;
    }

    public int getNumberOfSmsStaff() {
        return numberOfSmsStaff;
    }

    public void setNumberOfSmsStaff(int numberOfSmsStaff) {
        this.numberOfSmsStaff = numberOfSmsStaff;
    }

    public int getNumberOfSmsPrincipals() {
        return numberOfSmsPrincipals;
    }

    public void setNumberOfSmsPrincipals(int numberOfSmsPrincipals) {
        this.numberOfSmsPrincipals = numberOfSmsPrincipals;
    }

    public int getNumberOfSmsTrustees() {
        return numberOfSmsTrustees;
    }

    public void setNumberOfSmsTrustees(int numberOfSmsTrustees) {
        this.numberOfSmsTrustees = numberOfSmsTrustees;
    }

    public int getNumberOfSmsSchoolAdmins() {
        return numberOfSmsSchoolAdmins;
    }

    public void setNumberOfSmsSchoolAdmins(int numberOfSmsSchoolAdmins) {
        this.numberOfSmsSchoolAdmins = numberOfSmsSchoolAdmins;
    }

    public int getNumberOfSmsGuardians() {
        return numberOfSmsGuardians;
    }

    public void setNumberOfSmsGuardians(int numberOfSmsGuardians) {
        this.numberOfSmsGuardians = numberOfSmsGuardians;
    }

    public int getNumberOfSmsUsers() {
        return numberOfSmsUsers;
    }

    public void setNumberOfSmsUsers(int numberOfSmsUsers) {
        this.numberOfSmsUsers = numberOfSmsUsers;
    }

    public int getNumberOfOnlineStudents() {
        return numberOfOnlineStudents;
    }

    public void setNumberOfOnlineStudents(int numberOfOnlineStudents) {
        this.numberOfOnlineStudents = numberOfOnlineStudents;
    }

    public int getNumberOfOnlineExStudents() {
        return numberOfOnlineExStudents;
    }

    public void setNumberOfOnlineExStudents(int numberOfOnlineExStudents) {
        this.numberOfOnlineExStudents = numberOfOnlineExStudents;
    }

    public int getNumberOfOnlineTeachers() {
        return numberOfOnlineTeachers;
    }

    public void setNumberOfOnlineTeachers(int numberOfOnlineTeachers) {
        this.numberOfOnlineTeachers = numberOfOnlineTeachers;
    }

    public int getNumberOfOnlineStaff() {
        return numberOfOnlineStaff;
    }

    public void setNumberOfOnlineStaff(int numberOfOnlineStaff) {
        this.numberOfOnlineStaff = numberOfOnlineStaff;
    }

    public int getNumberOfOnlinePrincipals() {
        return numberOfOnlinePrincipals;
    }

    public void setNumberOfOnlinePrincipals(int numberOfOnlinePrincipals) {
        this.numberOfOnlinePrincipals = numberOfOnlinePrincipals;
    }

    public int getNumberOfOnlineTrustees() {
        return numberOfOnlineTrustees;
    }

    public void setNumberOfOnlineTrustees(int numberOfOnlineTrustees) {
        this.numberOfOnlineTrustees = numberOfOnlineTrustees;
    }

    public int getNumberOfOnlineSchoolAdmins() {
        return numberOfOnlineSchoolAdmins;
    }

    public void setNumberOfOnlineSchoolAdmins(int numberOfOnlineSchoolAdmins) {
        this.numberOfOnlineSchoolAdmins = numberOfOnlineSchoolAdmins;
    }

    public int getNumberOfOnlineGuardians() {
        return numberOfOnlineGuardians;
    }

    public void setNumberOfOnlineGuardians(int numberOfOnlineGuardians) {
        this.numberOfOnlineGuardians = numberOfOnlineGuardians;
    }

    public int getNumberOfOnlineUsers() {
        return numberOfOnlineUsers;
    }

    public void setNumberOfOnlineUsers(int numberOfOnlineUsers) {
        this.numberOfOnlineUsers = numberOfOnlineUsers;
    }

    public int getNumberOfActiveStudents() {
        return numberOfActiveStudents;
    }

    public void setNumberOfActiveStudents(int numberOfActiveStudents) {
        this.numberOfActiveStudents = numberOfActiveStudents;
    }
}