package in.thinktek.aayaa.model.individual.manageSubscription;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualSubscriptionClientModel {
    @SerializedName("1")
    private final int subscriptionClientId;

    @SerializedName("2")
    private final int guestSchoolId;
    @SerializedName("3")
    private final String guestSchoolTitle;
    @SerializedName("4")
    private final String guestSchoolAbb;
    @SerializedName("5")
    private final int guestSchoolHasImage;
    @SerializedName("6")
    private final String guestSchoolImageLink;

    @SerializedName("7")
    private final int schoolId;
    @SerializedName("8")
    private final String schoolTitle;
    @SerializedName("9")
    private final String schoolAbb;
    @SerializedName("a")
    private final int schoolHasImage;
    @SerializedName("b")
    private final String schoolImageLink;
    @SerializedName("c")
    private final int schoolIsActive;

    @SerializedName("d")
    private final String streamTitle;
    @SerializedName("e")
    private final String streamAbb;
    @SerializedName("f")
    private final int streamHasImage;
    @SerializedName("g")
    private final String streamImageLink;

    @SerializedName("h")
    private final int manageSubscriptionPlanId;
    @SerializedName("i")
    private final String manageSubscriptionPlanTitle;
    @SerializedName("j")
    private final String manageSubscriptionPlanAbb;
    @SerializedName("k")
    private final int manageSubscriptionPlanHasImage;
    @SerializedName("l")
    private final String manageSubscriptionPlanImageLink;

    @SerializedName("m")
    private final int billId;
    @SerializedName("n")
    private final String billTitle;
    @SerializedName("o")
    private final int billIsActive;
    @SerializedName("p")
    private final int billIsOnGrace;
    @SerializedName("q")
    private final int billIsOverDue;
    @SerializedName("r")
    private final String billNumberOfGraceDaysLeft;
    @SerializedName("s")
    private final String billNumberOfActiveStudents;
    @SerializedName("t")
    private final String billChargePerActiveStudent;
    @SerializedName("u")
    private final String billChargeForActiveStudents;
    @SerializedName("v")
    private final String billNumberOfSmsSent;
    @SerializedName("w")
    private final String billChargePerSmsSent;
    @SerializedName("x")
    private final String billChargeForSmsSent;
    @SerializedName("y")
    private final String billNumberOfApiCalls;
    @SerializedName("z")
    private final String billTotalSizeOfApiCalls;

    @SerializedName("a1")
    private final String dateOfExpiry;
    @SerializedName("a2")
    private final String dateOfGraceExpiry;

    @SerializedName("a3")
    private final String billTotalBillPreTax;
    @SerializedName("a4")
    private final String billTaxRate;
    @SerializedName("a5")
    private final String billTaxTitle;
    @SerializedName("a6")
    private final String billTaxedAmount;
    @SerializedName("a7")
    private final String billTotalBillPostTax;
    @SerializedName("a8")
    private final String clientNumberOfPlanDaysLeft;

    @SerializedName("a9")
    private final String clientTotalNumberOfSmsSent;
    @SerializedName("b1")
    private final String clientTotalNumberOfFirebaseNotificationsSent;
    @SerializedName("b2")
    private final String clientTotalSizeOfFirebaseStorage;
    @SerializedName("b3")
    private final String clientTotalNumberOfApiCalls;
    @SerializedName("b4")
    private final String clientTotalSizeOfApiCalls;

    @SerializedName("b5")
    private final String clientTotalBilledAmount;
    @SerializedName("b6")
    private final String clientTotalPaidAmount;
    @SerializedName("b7")
    private final String clientTotalTaxedAmount;

    @SerializedName("b8")
    private final int clientEmployeeReviewShowScores;
    @SerializedName("b9")
    private final int clientEmployeeReviewInterval;

    @SerializedName("c1")
    private final double totalNumberOfStudents;
    @SerializedName("c2")
    private final double totalNumberOfGuardians;
    @SerializedName("c3")
    private final double totalNumberOfTeachers;
    @SerializedName("c4")
    private final double totalNumberOfExStudents;
    @SerializedName("c5")
    private final double totalNumberOfStaff;
    @SerializedName("c6")
    private final double totalNumberOfPrincipals;
    @SerializedName("c7")
    private final double totalNumberOfSchoolAdmins;
    @SerializedName("c8")
    private final double totalNumberOfTrustees;

    @SerializedName("c9")
    private final double totalNumberOfAppActivatedStudents;
    @SerializedName("d1")
    private final double totalNumberOfAppActivatedGuardians;
    @SerializedName("d2")
    private final double totalNumberOfAppActivatedTeachers;
    @SerializedName("d3")
    private final double totalNumberOfAppActivatedExStudents;
    @SerializedName("d4")
    private final double totalNumberOfAppActivatedStaff;
    @SerializedName("d5")
    private final double totalNumberOfAppActivatedPrincipals;
    @SerializedName("d6")
    private final double totalNumberOfAppActivatedSchoolAdmins;
    @SerializedName("d7")
    private final double totalNumberOfAppActivatedTrustees;

    @SerializedName("d8")
    private final double totalNumberOfOnlineStudents;
    @SerializedName("d9")
    private final double totalNumberOfOnlineGuardians;
    @SerializedName("e1")
    private final double totalNumberOfOnlineTeachers;
    @SerializedName("e2")
    private final double totalNumberOfOnlineExStudents;
    @SerializedName("e3")
    private final double totalNumberOfOnlineStaff;
    @SerializedName("e4")
    private final double totalNumberOfOnlinePrincipals;
    @SerializedName("e5")
    private final double totalNumberOfOnlineSchoolAdmins;
    @SerializedName("e6")
    private final double totalNumberOfOnlineTrustees;

    @SerializedName("e7")
    private final double totalNumberOfSmsActivatedStudents;
    @SerializedName("e8")
    private final double totalNumberOfSmsActivatedGuardians;
    @SerializedName("e9")
    private final double totalNumberOfSmsActivatedTeachers;
    @SerializedName("f1")
    private final double totalNumberOfSmsActivatedExStudents;
    @SerializedName("f2")
    private final double totalNumberOfSmsActivatedStaff;
    @SerializedName("f3")
    private final double totalNumberOfSmsActivatedPrincipals;
    @SerializedName("f4")
    private final double totalNumberOfSmsActivatedSchoolAdmins;
    @SerializedName("f5")
    private final double totalNumberOfSmsActivatedTrustees;

    @SerializedName("f6")
    private final int mainSchoolAdminUserAccountId;
    @SerializedName("f7")
    private final String mainSchoolAdminName;
    @SerializedName("f8")
    private final String mainSchoolAdminPhoneNumber;
    @SerializedName("f9")
    private final String mainSchoolAdminEmail;
    @SerializedName("g1")
    private final String mainSchoolAdminAbb;
    @SerializedName("g2")
    private final int mainSchoolAdminHasImage;
    @SerializedName("g3")
    private final String mainSchoolAdminImageLink;

    @SerializedName("g4")
    private final int handlerMainUserAccountId;
    @SerializedName("g5")
    private final String handlerMainName;
    @SerializedName("g6")
    private final String handlerMainPhoneNumber;
    @SerializedName("g7")
    private final String handlerMainEmail;
    @SerializedName("g8")
    private final String handlerMainAbb;
    @SerializedName("g9")
    private final int handlerMainHasImage;
    @SerializedName("h1")
    private final String handlerMainImageLink;

    @SerializedName("h2")
    private final int createdByMainUserAccountId;
    @SerializedName("h3")
    private final String createdByMainName;
    @SerializedName("h4")
    private final String createdByMainPhoneNumber;
    @SerializedName("h5")
    private final String createdByMainEmail;
    @SerializedName("h6")
    private final String createdByMainAbb;
    @SerializedName("h7")
    private final int createdByMainHasImage;
    @SerializedName("h8")
    private final String createdByMainImageLink;

    @SerializedName("h9")
    private final String dateCreated;
    @SerializedName("i1")
    private final String reasonForDeactivation;
    @SerializedName("i2")
    private final int hasSchoolBusService;

    @SerializedName("i3")
    private final String workingHoursStartTime;
    @SerializedName("i4")
    private final String workingHoursEndTime;
    @SerializedName("i5")
    private final String numberOfWorkingHours;
    @SerializedName("i6")
    private final String schoolDoctorName;
    @SerializedName("i7")
    private final String schoolDoctorPhoneNumber;

    @SerializedName("i8")
    private final int hasEmployeeChatRoom;
    @SerializedName("i9")
    private final int hasTeacherChatRoom;
    @SerializedName("j1")
    private final int hasStaffChatRoom;
    @SerializedName("j2")
    private final int hasExStudentChatRoom;

    @SerializedName("j3")
    private final String exStudentProofTitle;
    @SerializedName("j4")
    private final String exStudentProofDescription;
    @SerializedName("j5")
    private final String guestSchoolAddress;
    @SerializedName("j6")
    private final String manageSubscriptionPlanDescription;
    @SerializedName("j7")
    private final int clientEmployeeReviewShow;
    @SerializedName("j8")
    private final int clientHasEmployeePerformanceReviews;

    @SerializedName("j9")
    private final int hasPrivateServer;
    @SerializedName("k1")
    private final String privateServerIp;
    @SerializedName("k2")
    private final String privateServerUserName;
    @SerializedName("k3")
    private final String privateServerPass;
    @SerializedName("k4")
    private final int hasAlumniManagement;

    @SerializedName("k5")
    private final String upiId;
    @SerializedName("k6")
    private final String gstin;
    @SerializedName("k7")
    private final int hasChat;
    @SerializedName("k8")
    private final int hasContacts;
    @SerializedName("k9")
    private final int hasNews;

    @SerializedName("l1")
    private final String referenceContactName;
    @SerializedName("l2")
    private final String referenceContactPhoneNumber;
    @SerializedName("l3")
    private final String referenceContactEmail;

    public IndividualSubscriptionClientModel(int subscriptionClientId, int guestSchoolId, String guestSchoolTitle,
                                             String guestSchoolAbb, int guestSchoolHasImage, String guestSchoolImageLink,
                                             int schoolId, String schoolTitle, String schoolAbb, int schoolHasImage,
                                             String schoolImageLink, int schoolIsActive, String streamTitle,
                                             String streamAbb, int streamHasImage, String streamImageLink,
                                             int manageSubscriptionPlanId, String manageSubscriptionPlanTitle,
                                             String manageSubscriptionPlanAbb, int manageSubscriptionPlanHasImage,
                                             String manageSubscriptionPlanImageLink, int billId, String billTitle,
                                             int billIsActive, int billIsOnGrace, int billIsOverDue, String billNumberOfGraceDaysLeft,
                                             String billNumberOfActiveStudents, String billChargePerActiveStudent,
                                             String billChargeForActiveStudents, String billNumberOfSmsSent, String billChargePerSmsSent,
                                             String billChargeForSmsSent, String billNumberOfApiCalls, String billTotalSizeOfApiCalls,
                                             String dateOfExpiry, String dateOfGraceExpiry, String billTotalBillPreTax,
                                             String billTaxRate, String billTaxTitle, String billTaxedAmount,
                                             String billTotalBillPostTax, String clientNumberOfPlanDaysLeft, String clientTotalNumberOfSmsSent,
                                             String clientTotalNumberOfFirebaseNotificationsSent, String clientTotalSizeOfFirebaseStorage,
                                             String clientTotalNumberOfApiCalls, String clientTotalSizeOfApiCalls, String clientTotalBilledAmount,
                                             String clientTotalPaidAmount, String clientTotalTaxedAmount, int clientEmployeeReviewShowScores,
                                             int clientEmployeeReviewInterval, double totalNumberOfStudents, double totalNumberOfGuardians,
                                             double totalNumberOfTeachers, double totalNumberOfExStudents, double totalNumberOfStaff,
                                             double totalNumberOfPrincipals, double totalNumberOfSchoolAdmins, double totalNumberOfTrustees,
                                             double totalNumberOfAppActivatedStudents, double totalNumberOfAppActivatedGuardians,
                                             double totalNumberOfAppActivatedTeachers, double totalNumberOfAppActivatedExStudents,
                                             double totalNumberOfAppActivatedStaff, double totalNumberOfAppActivatedPrincipals,
                                             double totalNumberOfAppActivatedSchoolAdmins, double totalNumberOfAppActivatedTrustees,
                                             double totalNumberOfOnlineStudents, double totalNumberOfOnlineGuardians, double totalNumberOfOnlineTeachers,
                                             double totalNumberOfOnlineExStudents, double totalNumberOfOnlineStaff, double totalNumberOfOnlinePrincipals,
                                             double totalNumberOfOnlineSchoolAdmins, double totalNumberOfOnlineTrustees,
                                             double totalNumberOfSmsActivatedStudents, double totalNumberOfSmsActivatedGuardians,
                                             double totalNumberOfSmsActivatedTeachers, double totalNumberOfSmsActivatedExStudents,
                                             double totalNumberOfSmsActivatedStaff, double totalNumberOfSmsActivatedPrincipals,
                                             double totalNumberOfSmsActivatedSchoolAdmins, double totalNumberOfSmsActivatedTrustees,
                                             int mainSchoolAdminUserAccountId, String mainSchoolAdminName, String mainSchoolAdminPhoneNumber,
                                             String mainSchoolAdminEmail, String mainSchoolAdminAbb, int mainSchoolAdminHasImage,
                                             String mainSchoolAdminImageLink, int handlerMainUserAccountId, String handlerMainName,
                                             String handlerMainPhoneNumber, String handlerMainEmail, String handlerMainAbb,
                                             int handlerMainHasImage, String handlerMainImageLink, int createdByMainUserAccountId,
                                             String createdByMainName, String createdByMainPhoneNumber, String createdByMainEmail,
                                             String createdByMainAbb, int createdByMainHasImage, String createdByMainImageLink,
                                             String dateCreated, String reasonForDeactivation, int hasSchoolBusService,
                                             String workingHoursStartTime, String workingHoursEndTime, String numberOfWorkingHours,
                                             String schoolDoctorName, String schoolDoctorPhoneNumber, int hasEmployeeChatRoom,
                                             int hasTeacherChatRoom, int hasStaffChatRoom, int hasExStudentChatRoom,
                                             String exStudentProofTitle, String exStudentProofDescription, String guestSchoolAddress,
                                             String manageSubscriptionPlanDescription, int clientEmployeeReviewShow,
                                             int clientHasEmployeePerformanceReviews, int hasPrivateServer, String privateServerIp,
                                             String privateServerUserName, String privateServerPass, int hasAlumniManagement,
                                             String upiId, String gstin,int hasChat, int hasContacts,int hasNews,
                                             String referenceContactName, String referenceContactPhoneNumber, String referenceContactEmail) {
        this.subscriptionClientId = subscriptionClientId;
        this.guestSchoolId = guestSchoolId;
        this.guestSchoolTitle = guestSchoolTitle;
        this.guestSchoolAbb = guestSchoolAbb;
        this.guestSchoolHasImage = guestSchoolHasImage;
        this.guestSchoolImageLink = guestSchoolImageLink;
        this.schoolId = schoolId;
        this.schoolTitle = schoolTitle;
        this.schoolAbb = schoolAbb;
        this.schoolHasImage = schoolHasImage;
        this.schoolImageLink = schoolImageLink;
        this.schoolIsActive = schoolIsActive;
        this.streamTitle = streamTitle;
        this.streamAbb = streamAbb;
        this.streamHasImage = streamHasImage;
        this.streamImageLink = streamImageLink;
        this.manageSubscriptionPlanId = manageSubscriptionPlanId;
        this.manageSubscriptionPlanTitle = manageSubscriptionPlanTitle;
        this.manageSubscriptionPlanAbb = manageSubscriptionPlanAbb;
        this.manageSubscriptionPlanHasImage = manageSubscriptionPlanHasImage;
        this.manageSubscriptionPlanImageLink = manageSubscriptionPlanImageLink;
        this.billId = billId;
        this.billTitle = billTitle;
        this.billIsActive = billIsActive;
        this.billIsOnGrace = billIsOnGrace;
        this.billIsOverDue = billIsOverDue;
        this.billNumberOfGraceDaysLeft = billNumberOfGraceDaysLeft;
        this.billNumberOfActiveStudents = billNumberOfActiveStudents;
        this.billChargePerActiveStudent = billChargePerActiveStudent;
        this.billChargeForActiveStudents = billChargeForActiveStudents;
        this.billNumberOfSmsSent = billNumberOfSmsSent;
        this.billChargePerSmsSent = billChargePerSmsSent;
        this.billChargeForSmsSent = billChargeForSmsSent;
        this.billNumberOfApiCalls = billNumberOfApiCalls;
        this.billTotalSizeOfApiCalls = billTotalSizeOfApiCalls;
        this.dateOfExpiry = dateOfExpiry;
        this.dateOfGraceExpiry = dateOfGraceExpiry;
        this.billTotalBillPreTax = billTotalBillPreTax;
        this.billTaxRate = billTaxRate;
        this.billTaxTitle = billTaxTitle;
        this.billTaxedAmount = billTaxedAmount;
        this.billTotalBillPostTax = billTotalBillPostTax;
        this.clientNumberOfPlanDaysLeft = clientNumberOfPlanDaysLeft;
        this.clientTotalNumberOfSmsSent = clientTotalNumberOfSmsSent;
        this.clientTotalNumberOfFirebaseNotificationsSent = clientTotalNumberOfFirebaseNotificationsSent;
        this.clientTotalSizeOfFirebaseStorage = clientTotalSizeOfFirebaseStorage;
        this.clientTotalNumberOfApiCalls = clientTotalNumberOfApiCalls;
        this.clientTotalSizeOfApiCalls = clientTotalSizeOfApiCalls;
        this.clientTotalBilledAmount = clientTotalBilledAmount;
        this.clientTotalPaidAmount = clientTotalPaidAmount;
        this.clientTotalTaxedAmount = clientTotalTaxedAmount;
        this.clientEmployeeReviewShowScores = clientEmployeeReviewShowScores;
        this.clientEmployeeReviewInterval = clientEmployeeReviewInterval;
        this.totalNumberOfStudents = totalNumberOfStudents;
        this.totalNumberOfGuardians = totalNumberOfGuardians;
        this.totalNumberOfTeachers = totalNumberOfTeachers;
        this.totalNumberOfExStudents = totalNumberOfExStudents;
        this.totalNumberOfStaff = totalNumberOfStaff;
        this.totalNumberOfPrincipals = totalNumberOfPrincipals;
        this.totalNumberOfSchoolAdmins = totalNumberOfSchoolAdmins;
        this.totalNumberOfTrustees = totalNumberOfTrustees;
        this.totalNumberOfAppActivatedStudents = totalNumberOfAppActivatedStudents;
        this.totalNumberOfAppActivatedGuardians = totalNumberOfAppActivatedGuardians;
        this.totalNumberOfAppActivatedTeachers = totalNumberOfAppActivatedTeachers;
        this.totalNumberOfAppActivatedExStudents = totalNumberOfAppActivatedExStudents;
        this.totalNumberOfAppActivatedStaff = totalNumberOfAppActivatedStaff;
        this.totalNumberOfAppActivatedPrincipals = totalNumberOfAppActivatedPrincipals;
        this.totalNumberOfAppActivatedSchoolAdmins = totalNumberOfAppActivatedSchoolAdmins;
        this.totalNumberOfAppActivatedTrustees = totalNumberOfAppActivatedTrustees;
        this.totalNumberOfOnlineStudents = totalNumberOfOnlineStudents;
        this.totalNumberOfOnlineGuardians = totalNumberOfOnlineGuardians;
        this.totalNumberOfOnlineTeachers = totalNumberOfOnlineTeachers;
        this.totalNumberOfOnlineExStudents = totalNumberOfOnlineExStudents;
        this.totalNumberOfOnlineStaff = totalNumberOfOnlineStaff;
        this.totalNumberOfOnlinePrincipals = totalNumberOfOnlinePrincipals;
        this.totalNumberOfOnlineSchoolAdmins = totalNumberOfOnlineSchoolAdmins;
        this.totalNumberOfOnlineTrustees = totalNumberOfOnlineTrustees;
        this.totalNumberOfSmsActivatedStudents = totalNumberOfSmsActivatedStudents;
        this.totalNumberOfSmsActivatedGuardians = totalNumberOfSmsActivatedGuardians;
        this.totalNumberOfSmsActivatedTeachers = totalNumberOfSmsActivatedTeachers;
        this.totalNumberOfSmsActivatedExStudents = totalNumberOfSmsActivatedExStudents;
        this.totalNumberOfSmsActivatedStaff = totalNumberOfSmsActivatedStaff;
        this.totalNumberOfSmsActivatedPrincipals = totalNumberOfSmsActivatedPrincipals;
        this.totalNumberOfSmsActivatedSchoolAdmins = totalNumberOfSmsActivatedSchoolAdmins;
        this.totalNumberOfSmsActivatedTrustees = totalNumberOfSmsActivatedTrustees;
        this.mainSchoolAdminUserAccountId = mainSchoolAdminUserAccountId;
        this.mainSchoolAdminName = mainSchoolAdminName;
        this.mainSchoolAdminPhoneNumber = mainSchoolAdminPhoneNumber;
        this.mainSchoolAdminEmail = mainSchoolAdminEmail;
        this.mainSchoolAdminAbb = mainSchoolAdminAbb;
        this.mainSchoolAdminHasImage = mainSchoolAdminHasImage;
        this.mainSchoolAdminImageLink = mainSchoolAdminImageLink;
        this.handlerMainUserAccountId = handlerMainUserAccountId;
        this.handlerMainName = handlerMainName;
        this.handlerMainPhoneNumber = handlerMainPhoneNumber;
        this.handlerMainEmail = handlerMainEmail;
        this.handlerMainAbb = handlerMainAbb;
        this.handlerMainHasImage = handlerMainHasImage;
        this.handlerMainImageLink = handlerMainImageLink;
        this.createdByMainUserAccountId = createdByMainUserAccountId;
        this.createdByMainName = createdByMainName;
        this.createdByMainPhoneNumber = createdByMainPhoneNumber;
        this.createdByMainEmail = createdByMainEmail;
        this.createdByMainAbb = createdByMainAbb;
        this.createdByMainHasImage = createdByMainHasImage;
        this.createdByMainImageLink = createdByMainImageLink;
        this.dateCreated = dateCreated;
        this.reasonForDeactivation = reasonForDeactivation;
        this.hasSchoolBusService = hasSchoolBusService;
        this.workingHoursStartTime = workingHoursStartTime;
        this.workingHoursEndTime = workingHoursEndTime;
        this.numberOfWorkingHours = numberOfWorkingHours;
        this.schoolDoctorName = schoolDoctorName;
        this.schoolDoctorPhoneNumber = schoolDoctorPhoneNumber;
        this.hasEmployeeChatRoom = hasEmployeeChatRoom;
        this.hasTeacherChatRoom = hasTeacherChatRoom;
        this.hasStaffChatRoom = hasStaffChatRoom;
        this.hasExStudentChatRoom = hasExStudentChatRoom;
        this.exStudentProofTitle = exStudentProofTitle;
        this.exStudentProofDescription = exStudentProofDescription;
        this.guestSchoolAddress = guestSchoolAddress;
        this.manageSubscriptionPlanDescription = manageSubscriptionPlanDescription;
        this.clientEmployeeReviewShow = clientEmployeeReviewShow;
        this.clientHasEmployeePerformanceReviews = clientHasEmployeePerformanceReviews;
        this.hasPrivateServer = hasPrivateServer;
        this.privateServerIp = privateServerIp;
        this.privateServerUserName = privateServerUserName;
        this.privateServerPass = privateServerPass;
        this.hasAlumniManagement = hasAlumniManagement;
        this.upiId = upiId;
        this.gstin = gstin;
        this.hasChat = hasChat;
        this.hasContacts = hasContacts;
        this.hasNews = hasNews;
        this.referenceContactName = referenceContactName;
        this.referenceContactEmail = referenceContactEmail;
        this.referenceContactPhoneNumber = referenceContactPhoneNumber;
    }

    public int getSubscriptionClientId() {
        return subscriptionClientId;
    }

    public int getGuestSchoolId() {
        return guestSchoolId;
    }

    public String getGuestSchoolTitle() {
        return guestSchoolTitle;
    }

    public String getGuestSchoolAbb() {
        return guestSchoolAbb;
    }

    public int getGuestSchoolHasImage() {
        return guestSchoolHasImage;
    }

    public String getGuestSchoolImageLink() {
        return guestSchoolImageLink;
    }

    public int getSchoolId() {
        return schoolId;
    }

    public String getSchoolTitle() {
        return schoolTitle;
    }

    public String getSchoolAbb() {
        return schoolAbb;
    }

    public int getSchoolHasImage() {
        return schoolHasImage;
    }

    public String getSchoolImageLink() {
        return schoolImageLink;
    }

    public int getSchoolIsActive() {
        return schoolIsActive;
    }

    public String getStreamTitle() {
        return streamTitle;
    }

    public String getStreamAbb() {
        return streamAbb;
    }

    public int getStreamHasImage() {
        return streamHasImage;
    }

    public String getStreamImageLink() {
        return streamImageLink;
    }

    public int getManageSubscriptionPlanId() {
        return manageSubscriptionPlanId;
    }

    public String getManageSubscriptionPlanTitle() {
        return manageSubscriptionPlanTitle;
    }

    public String getManageSubscriptionPlanAbb() {
        return manageSubscriptionPlanAbb;
    }

    public int getManageSubscriptionPlanHasImage() {
        return manageSubscriptionPlanHasImage;
    }

    public String getManageSubscriptionPlanImageLink() {
        return manageSubscriptionPlanImageLink;
    }

    public int getBillId() {
        return billId;
    }

    public String getBillTitle() {
        return billTitle;
    }

    public int getBillIsActive() {
        return billIsActive;
    }

    public int getBillIsOnGrace() {
        return billIsOnGrace;
    }

    public int getBillIsOverDue() {
        return billIsOverDue;
    }

    public String getBillNumberOfGraceDaysLeft() {
        return billNumberOfGraceDaysLeft;
    }

    public String getBillNumberOfActiveStudents() {
        return billNumberOfActiveStudents;
    }

    public String getBillChargePerActiveStudent() {
        return billChargePerActiveStudent;
    }

    public String getBillChargeForActiveStudents() {
        return billChargeForActiveStudents;
    }

    public String getBillNumberOfSmsSent() {
        return billNumberOfSmsSent;
    }

    public String getBillChargePerSmsSent() {
        return billChargePerSmsSent;
    }

    public String getBillChargeForSmsSent() {
        return billChargeForSmsSent;
    }

    public String getBillNumberOfApiCalls() {
        return billNumberOfApiCalls;
    }

    public String getBillTotalSizeOfApiCalls() {
        return billTotalSizeOfApiCalls;
    }

    public String getDateOfExpiry() {
        return dateOfExpiry;
    }

    public String getDateOfGraceExpiry() {
        return dateOfGraceExpiry;
    }

    public String getBillTotalBillPreTax() {
        return billTotalBillPreTax;
    }

    public String getBillTaxRate() {
        return billTaxRate;
    }

    public String getBillTaxTitle() {
        return billTaxTitle;
    }

    public String getBillTaxedAmount() {
        return billTaxedAmount;
    }

    public String getBillTotalBillPostTax() {
        return billTotalBillPostTax;
    }

    public String getClientNumberOfPlanDaysLeft() {
        return clientNumberOfPlanDaysLeft;
    }

    public String getClientTotalNumberOfSmsSent() {
        return clientTotalNumberOfSmsSent;
    }

    public String getClientTotalNumberOfFirebaseNotificationsSent() {
        return clientTotalNumberOfFirebaseNotificationsSent;
    }

    public String getClientTotalSizeOfFirebaseStorage() {
        return clientTotalSizeOfFirebaseStorage;
    }

    public String getClientTotalNumberOfApiCalls() {
        return clientTotalNumberOfApiCalls;
    }

    public String getClientTotalSizeOfApiCalls() {
        return clientTotalSizeOfApiCalls;
    }

    public String getClientTotalBilledAmount() {
        return clientTotalBilledAmount;
    }

    public String getClientTotalPaidAmount() {
        return clientTotalPaidAmount;
    }

    public String getClientTotalTaxedAmount() {
        return clientTotalTaxedAmount;
    }

    public int getClientEmployeeReviewShowScores() {
        return clientEmployeeReviewShowScores;
    }

    public int getClientEmployeeReviewInterval() {
        return clientEmployeeReviewInterval;
    }

    public double getTotalNumberOfStudents() {
        return totalNumberOfStudents;
    }

    public double getTotalNumberOfGuardians() {
        return totalNumberOfGuardians;
    }

    public double getTotalNumberOfTeachers() {
        return totalNumberOfTeachers;
    }

    public double getTotalNumberOfExStudents() {
        return totalNumberOfExStudents;
    }

    public double getTotalNumberOfStaff() {
        return totalNumberOfStaff;
    }

    public double getTotalNumberOfPrincipals() {
        return totalNumberOfPrincipals;
    }

    public double getTotalNumberOfSchoolAdmins() {
        return totalNumberOfSchoolAdmins;
    }

    public double getTotalNumberOfTrustees() {
        return totalNumberOfTrustees;
    }

    public double getTotalNumberOfAppActivatedStudents() {
        return totalNumberOfAppActivatedStudents;
    }

    public double getTotalNumberOfAppActivatedGuardians() {
        return totalNumberOfAppActivatedGuardians;
    }

    public double getTotalNumberOfAppActivatedTeachers() {
        return totalNumberOfAppActivatedTeachers;
    }

    public double getTotalNumberOfAppActivatedExStudents() {
        return totalNumberOfAppActivatedExStudents;
    }

    public double getTotalNumberOfAppActivatedStaff() {
        return totalNumberOfAppActivatedStaff;
    }

    public double getTotalNumberOfAppActivatedPrincipals() {
        return totalNumberOfAppActivatedPrincipals;
    }

    public double getTotalNumberOfAppActivatedSchoolAdmins() {
        return totalNumberOfAppActivatedSchoolAdmins;
    }

    public double getTotalNumberOfAppActivatedTrustees() {
        return totalNumberOfAppActivatedTrustees;
    }

    public double getTotalNumberOfOnlineStudents() {
        return totalNumberOfOnlineStudents;
    }

    public double getTotalNumberOfOnlineGuardians() {
        return totalNumberOfOnlineGuardians;
    }

    public double getTotalNumberOfOnlineTeachers() {
        return totalNumberOfOnlineTeachers;
    }

    public double getTotalNumberOfOnlineExStudents() {
        return totalNumberOfOnlineExStudents;
    }

    public double getTotalNumberOfOnlineStaff() {
        return totalNumberOfOnlineStaff;
    }

    public double getTotalNumberOfOnlinePrincipals() {
        return totalNumberOfOnlinePrincipals;
    }

    public double getTotalNumberOfOnlineSchoolAdmins() {
        return totalNumberOfOnlineSchoolAdmins;
    }

    public double getTotalNumberOfOnlineTrustees() {
        return totalNumberOfOnlineTrustees;
    }

    public double getTotalNumberOfSmsActivatedStudents() {
        return totalNumberOfSmsActivatedStudents;
    }

    public double getTotalNumberOfSmsActivatedGuardians() {
        return totalNumberOfSmsActivatedGuardians;
    }

    public double getTotalNumberOfSmsActivatedTeachers() {
        return totalNumberOfSmsActivatedTeachers;
    }

    public double getTotalNumberOfSmsActivatedExStudents() {
        return totalNumberOfSmsActivatedExStudents;
    }

    public double getTotalNumberOfSmsActivatedStaff() {
        return totalNumberOfSmsActivatedStaff;
    }

    public double getTotalNumberOfSmsActivatedPrincipals() {
        return totalNumberOfSmsActivatedPrincipals;
    }

    public double getTotalNumberOfSmsActivatedSchoolAdmins() {
        return totalNumberOfSmsActivatedSchoolAdmins;
    }

    public double getTotalNumberOfSmsActivatedTrustees() {
        return totalNumberOfSmsActivatedTrustees;
    }

    public int getMainSchoolAdminUserAccountId() {
        return mainSchoolAdminUserAccountId;
    }

    public String getMainSchoolAdminName() {
        return mainSchoolAdminName;
    }

    public String getMainSchoolAdminPhoneNumber() {
        return mainSchoolAdminPhoneNumber;
    }

    public String getMainSchoolAdminEmail() {
        return mainSchoolAdminEmail;
    }

    public String getMainSchoolAdminAbb() {
        return mainSchoolAdminAbb;
    }

    public int getMainSchoolAdminHasImage() {
        return mainSchoolAdminHasImage;
    }

    public String getMainSchoolAdminImageLink() {
        return mainSchoolAdminImageLink;
    }

    public int getHandlerMainUserAccountId() {
        return handlerMainUserAccountId;
    }

    public String getHandlerMainName() {
        return handlerMainName;
    }

    public String getHandlerMainPhoneNumber() {
        return handlerMainPhoneNumber;
    }

    public String getHandlerMainEmail() {
        return handlerMainEmail;
    }

    public String getHandlerMainAbb() {
        return handlerMainAbb;
    }

    public int getHandlerMainHasImage() {
        return handlerMainHasImage;
    }

    public String getHandlerMainImageLink() {
        return handlerMainImageLink;
    }

    public int getCreatedByMainUserAccountId() {
        return createdByMainUserAccountId;
    }

    public String getCreatedByMainName() {
        return createdByMainName;
    }

    public String getCreatedByMainPhoneNumber() {
        return createdByMainPhoneNumber;
    }

    public String getCreatedByMainEmail() {
        return createdByMainEmail;
    }

    public String getCreatedByMainAbb() {
        return createdByMainAbb;
    }

    public int getCreatedByMainHasImage() {
        return createdByMainHasImage;
    }

    public String getCreatedByMainImageLink() {
        return createdByMainImageLink;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public String getReasonForDeactivation() {
        return reasonForDeactivation;
    }

    public int getHasSchoolBusService() {
        return hasSchoolBusService;
    }

    public String getWorkingHoursStartTime() {
        return workingHoursStartTime;
    }

    public String getWorkingHoursEndTime() {
        return workingHoursEndTime;
    }

    public String getNumberOfWorkingHours() {
        return numberOfWorkingHours;
    }

    public String getSchoolDoctorName() {
        return schoolDoctorName;
    }

    public String getSchoolDoctorPhoneNumber() {
        return schoolDoctorPhoneNumber;
    }

    public int getHasEmployeeChatRoom() {
        return hasEmployeeChatRoom;
    }

    public int getHasTeacherChatRoom() {
        return hasTeacherChatRoom;
    }

    public int getHasStaffChatRoom() {
        return hasStaffChatRoom;
    }

    public int getHasExStudentChatRoom() {
        return hasExStudentChatRoom;
    }

    public String getExStudentProofTitle() {
        return exStudentProofTitle;
    }

    public String getExStudentProofDescription() {
        return exStudentProofDescription;
    }

    public String getGuestSchoolAddress() {
        return guestSchoolAddress;
    }

    public String getManageSubscriptionPlanDescription() {
        return manageSubscriptionPlanDescription;
    }

    public int getClientEmployeeReviewShow() {
        return clientEmployeeReviewShow;
    }

    public int getClientHasEmployeePerformanceReviews() {
        return clientHasEmployeePerformanceReviews;
    }

    public int getHasPrivateServer() {
        return hasPrivateServer;
    }

    public String getPrivateServerIp() {
        return privateServerIp;
    }

    public String getPrivateServerUserName() {
        return privateServerUserName;
    }

    public String getPrivateServerPass() {
        return privateServerPass;
    }

    public int getHasAlumniManagement() {
        return hasAlumniManagement;
    }

    public String getUpiId() {
        return upiId;
    }

    public String getGstin() {
        return gstin;
    }

    public int getHasChat() {
        return hasChat;
    }

    public int getHasContacts() {
        return hasContacts;
    }

    public int getHasNews() {
        return hasNews;
    }

    public String getReferenceContactName() {
        return referenceContactName;
    }

    public String getReferenceContactPhoneNumber() {
        return referenceContactPhoneNumber;
    }

    public String getReferenceContactEmail() {
        return referenceContactEmail;
    }
}
