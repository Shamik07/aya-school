package in.thinktek.aayaa.tools;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.location.Location;

import androidx.appcompat.app.AppCompatDelegate;

/**
 * Created by shamik on 10-07-2016.
 */

public class AppConstants {

    // Check for app update
    public static boolean APP_UPDATE_AVAILABLE = false;

    public static int APP_VERSION = 42;
    public static final int TAG = 32;

    public static final String SERVER_BASE = resolveServerBase(
            in.thinktek.aayaa.BuildConfig.AYA_API_BASE_URL,
            in.thinktek.aayaa.BuildConfig.DEBUG
    );
    private static final String SERVER = SERVER_BASE.isEmpty() ? "" : SERVER_BASE + "/";
    public static final String WEB_HOME_URL = "https://aya.shamik.app";
    public static final String VIDEO_SERVER = "https://meet.aya.shamik.app/";

    private static final String FOLDER_MAIN = ""; // public/

    private static final String FOLDER_API  = "api/";

    public static final String GOOGLE_DOCS_URL_PATH  = "https://docs.google.com/gview?embedded=true&url=";

    // Shared Preferences
    public static String PREFERENCE_FILE = "aayaa_data";

    private static final Context APP_CONTEXT = MyApplication.getAppContext();
    private static final SharedPreferences sharedPreferencesTemp = APP_CONTEXT != null
            ? APP_CONTEXT.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0)
            : null;
    public static final String THEME = sharedPreferencesTemp != null
            ? sharedPreferencesTemp.getString("theme", "normal")
            : "normal";  // light dark

    public static int ACCOUNT_UPDATE_FREQUENCY = 86400000; // 86400000 = 24 hours

    public static int LIBRARY_SUBJECT_ID  = 0;
    public static String SCHOOL_NAME = "Winchester High School";
    public static int COURSE_ID = 0;
    public static String COURSE_NAME = "";

    public static int STREAM_ID = 0;
    public static String STREAM_NAME = "";

    public static boolean IS_PRIME = false;
    public static int HAS_JOB_PROFILE = 0;
    public static int JOB_PROFILE_ID = 0;
    public static int HAS_RESUME = 0;
    public static String RESUME_LINK = "";
    public static String USER_ID = "0";
    public static int USER_PRIME_ID = 0;
    public static String IS_PRIME_STRING = "false";
    public static int USER_ACCOUNT_ID = 0;
    public static int STUDENT_CAN_REVIEW_NEWS = 0;
    public static int CLASS_TEACHER_ID = 0;
    public static boolean IS_CLASS_TEACHER = false;
    public static String USER_NAME = "Restart";
    public static String USER_PROFILE_IMAGE = "Restart";
    public static String USER_SUB_ACCOUNT_TYPE = "Restart";
    public static String PUBLIC_API_TOKEN = "None";
    public static int COURSE_YEAR_ID = 0;
    public static int IS_COMPRESSED = 0; // gzcompress retired; standard JSON responses
    public static int SCHOOL_ID = 0;

    public static int GUEST_SCHOOL_ID = 0; //
    public static String GUEST_SCHOOL_NAME = "Here"; //

    public static String MAP_OF_SCHOOLS_DATABASE_TYPE = "map_all_nearest";
    public static String LOADING_INDICATOR_TYPE = "LineScaleIndicator";
    public static int FIVE_MINUTES = 1000 * 60 * 5; // 1000 * 60 * 5 = 5 mins;

    public static int CANDIDATE_JOB_PROFILE_ID = 0;
    public static int CANDIDATE_HAS_RESUME = 0; //
    public static int CANDIDATE_HAS_JOB_PROFILE = 0;
    public static String CANDIDATE_RESUME_LINK = "";
    public static int CANDIDATE_USER_ID = 0;
    public static Boolean IS_VIEWING_CANDIDATE = false;

    public static Location MY_CURRENT_LOCATION;

    public static double USER_LAT = 0;
    public static double USER_LON = 0;

    public static String USER_ACCOUNT_TYPE = "restart";
    public static String LAST_USER_ACCOUNT_SUB_TYPE = "Main";

    public static String ACTIVITY_TAG = "Restart";  /*Set this in onCreate of every activity*/
    public static int USER_IS_ONLINE = 0;
    public static Boolean OTP_VERIFIED = false;
    public static boolean GUARDIAN_TRACK_CHILD_LOCATION = false;

    // Admin and API URL
    private static final String URL_ADMIN = SERVER+FOLDER_MAIN;
    public static final String URL_API   = buildApiUrl(SERVER_BASE);
    public static final String URL_API_V1 = buildApiV1Url(SERVER_BASE);

    public static String normalizeServerBase(String rawBaseUrl) {
        if (rawBaseUrl == null) {
            return "";
        }
        String trimmed = rawBaseUrl.trim();
        while (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed;
    }

    public static String resolveServerBase(String rawBaseUrl, boolean isDebug) {
        String normalized = normalizeServerBase(rawBaseUrl);
        if (normalized.isEmpty() && !isDebug) {
            throw new IllegalStateException("AYA_API_BASE_URL must be configured for release builds.");
        }
        return normalized;
    }

    public static String buildApiUrl(String rawBaseUrl) {
        String normalized = normalizeServerBase(rawBaseUrl);
        return normalized.isEmpty() ? "" : normalized + "/" + FOLDER_API;
    }

    public static String buildApiV1Url(String rawBaseUrl) {
        String normalized = normalizeServerBase(rawBaseUrl);
        return normalized.isEmpty() ? "" : normalized + "/api/v1/";
    }

    public static int DAY_NIGHT_MODE = AppCompatDelegate.MODE_NIGHT_NO;  // MODE_NIGHT_AUTO   MODE_NIGHT_YES  MODE_NIGHT_NO

    public static final int ANIM_DURATION_TOOLBAR = 300;

    public static int CIRCLE_STROKE_SMALL = 6;
    public static int CIRCLE_STROKE_MEDIUM = 12;
    public static int CIRCLE_STROKE_LARGE = 32;

    public static boolean USE_NEW_APP_BAR_GRADIENTS = false;
    public static float APPBAR_ELEVATION = 50f;
    public static int STICKY_HEADER_ELEVATION = 8;

    public static float TIMETABLE_VIEW_LECTURE_AMPLITUDE_RATIO = 0.16f;
    public static int TIMETABLE_VIEW_LECTURE_PROGRESS = 60;

    public static Typeface mTypefaceHeading = APP_CONTEXT != null
            ? Typeface.createFromAsset(APP_CONTEXT.getAssets(), "fonts/Montserrat-Regular.otf")
            : Typeface.DEFAULT_BOLD;
    public static Typeface mTypefaceSubHeading = APP_CONTEXT != null
            ? Typeface.createFromAsset(APP_CONTEXT.getAssets(), "fonts/VarelaRound-Regular.ttf")
            : Typeface.DEFAULT; ///  Lato-Regular

    // id to handle the notification in the notification try
    public static final int NOTIFICATION_ID = 100;
    public static final int NOTIFICATION_ID_BIG_IMAGE = 101;

    public static final String YOUTUBE_API_KEY = in.thinktek.aayaa.BuildConfig.AYA_YOUTUBE_API_KEY;

    public static int CHAT_IMAGE_COMPRESSION_QUALITY = 50;
    public static int PROFILE_SQUARE_IMAGE_COMPRESSION_QUALITY = 50;
    public static int PROFILE_RECTANGLE_IMAGE_COMPRESSION_QUALITY = 50;

    public static String APP_NAME = "Aya";
    public static String SAMPLE_CHAT_CROPPED_IMAGE_NAME = APP_NAME + "ChatImageCrop";
    public static String SAMPLE_SQUARE_CROPPED_IMAGE_NAME = APP_NAME + "SquareImageCrop";
    public static String SAMPLE_RECTANGLE_CROPPED_IMAGE_NAME = APP_NAME + "RectangleImageCrop";

    public static long FILE_SIZE_LIMIT = 1024*1024*100; // 100 mb
    public static long IMAGE_SIZE_LIMIT = 1024*1024*5; // 5 mb

    public static int VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
    public static int VOLLEY_MAX_ATTEMPTS = 5;
    public static int VOLLEY_TIME_OUT_120_SECONDS = 120000;
    public static int VOLLEY_TIME_OUT_60_SECONDS = 60000;
    public static int VOLLEY_TIME_OUT_30_SECONDS = 30000;
    public static int VOLLEY_TIME_OUT_25_SECONDS = 25000;
    public static int VOLLEY_TIME_OUT_20_SECONDS = 20000;
    public static int VOLLEY_TIME_OUT_15_SECONDS = 15000; // 10000 = 10 seconds
    public static int VOLLEY_TIME_OUT_10_SECONDS = 10000;
    public static int VOLLEY_TIME_OUT_5_SECONDS = 5000;


    public static final String AYA_UI_DEFAULT_ACCOUNT_PIC_STUDENT = SERVER_BASE + "/files/images/app_elements/accounts_available/img_account_available_male_student_0.jpg";
    public static final String AYA_UI_DEFAULT_ACCOUNT_PIC_TEACHER = SERVER_BASE + "/files/images/app_elements/accounts_available/img_account_available_teacher_0.jpg";
    public static final String AYA_UI_DEFAULT_ACCOUNT_PIC_GUARDIAN = SERVER_BASE + "/files/images/app_elements/accounts_available/img_account_available_guardian_0.jpg";
    public static final String AYA_UI_DEFAULT_ACCOUNT_PIC_STAFF = SERVER_BASE + "/files/images/app_elements/accounts_available/img_account_available_staff_0.jpg";
    public static final String AYA_UI_DEFAULT_ACCOUNT_PIC_PRINCIPAL = SERVER_BASE + "/files/images/app_elements/accounts_available/img_account_available_principal_0.jpg";
    public static final String AYA_UI_DEFAULT_ACCOUNT_PIC_EX_STUDENT = SERVER_BASE + "/files/images/app_elements/accounts_available/img_account_available_ex_student_0.jpg";
    public static final String AYA_UI_DEFAULT_ACCOUNT_PIC_SCHOOL_ADMIN = SERVER_BASE + "/files/images/app_elements/accounts_available/img_account_available_school_admin_0.jpg";
    public static final String AYA_UI_DEFAULT_ACCOUNT_PIC_GUEST = SERVER_BASE + "/files/images/app_elements/accounts_available/img_account_available_guest_1.jpg";
    public static final String AYA_UI_DEFAULT_ACCOUNT_PIC_MAIN = SERVER_BASE + "/files/images/app_elements/accounts_available/img_account_available_main_0.jpg";
    public static final String AYA_UI_DEFAULT_ACCOUNT_PIC_TRUSTEE = SERVER_BASE + "/files/images/app_elements/accounts_available/img_account_available_trustee_0.jpg";




    // Achievement
    public static final String ACHIEVEMENT_CREATE_UPDATE_ACHIEVEMENT  = "achievement/createUpdateAchievement";
    public static final String ACHIEVEMENT_LIST_OF_DELETED_ACHIEVEMENTS  = "achievement/listOfDeletedAchievements";
    public static final String ACHIEVEMENT_LIST_OF_ACHIEVEMENTS  = "achievement/listOfAchievements";
    public static final String ACHIEVEMENT_MY_ACHIEVEMENT_POINTS  = "achievement/myAchievementPoints";
    public static final String ACHIEVEMENT_AWARD_ACHIEVEMENT  = "achievement/awardAchievement";
    public static final String ACHIEVEMENT_GET_INDIVIDUAL_ACHIEVEMENT = "achievement/getIndividualAchievement";

    // Assign
    public static final String ASSIGN_CREATE_UPDATE_ASSIGN  = "assign/createUpdateAssign";
    public static final String ASSIGN_CREATE_UPDATE_STEP_ASSIGN  = "assign/createUpdateStepAssign";
    public static final String ASSIGN_CHAT_MESSAGE_ASSIGN  = "assign/chatMessageAssign";
    public static final String ASSIGN_MUTE_CHAT_ASSIGN  = "assign/muteChatAssign";
    public static final String ASSIGN_LIST_OF_DELETED_ASSIGN  = "assign/listOfDeletedAssign";
    public static final String ASSIGN_LIST_OF_ASSIGN  = "assign/listOfAssign";
    public static final String ASSIGN_LIST_OF_UNASSIGNED_EMPLOYEES  = "assign/listOfUnAssignedEmployees";
    public static final String ASSIGN_LIST_OF_STEPS_ASSIGN  = "assign/listOfStepsAssign";
    public static final String ASSIGN_SELECT_SUBORDINATES_TO_ADD_TO_ASSIGN = "assign/selectSubordinatesToAddToAssign";
    public static final String ASSIGN_SELECT_SUBORDINATES_TO_ADD_TO_EMPLOYEE = "assign/selectSubordinatesToAddToEmployee";
    public static final String ASSIGN_LIST_OF_SUBORDINATES  = "assign/listOfSubordinates";
    public static final String ASSIGN_LIST_OF_PEOPLE_OF_ASSIGN  = "assign/listOfPeopleOfAssign";
    public static final String ASSIGN_ADD_SUBORDINATE_TO_ASSIGN  = "assign/addSubordinateToAssign";
    public static final String ASSIGN_REMOVE_SUBORDINATE_OF_ASSIGN  = "assign/removeSubordinateOfAssign";
    public static final String ASSIGN_ADD_SUBORDINATE  = "assign/addSubordinate";
    public static final String ASSIGN_DELETE_SUBORDINATE  = "assign/deleteSubordinate";
    public static final String ASSIGN_CLOSE_ASSIGN  = "assign/closeAssign";
    public static final String ASSIGN_COMPLETE_ASSIGN_STEP_ID  = "assign/completeAssignStepId";
    public static final String ASSIGN_UNDO_COMPLETE_ASSIGN_STEP_ID  = "assign/undoCompleteAssignStepId";
    public static final String ASSIGN_SET_MESSAGE_READ_COUNT_CHAT_ASSIGN  = "assign/setMessageReadCountChatAssign";
    public static final String ASSIGN_GET_INDIVIDUAL_ASSIGN_TASK  = "assign/getIndividualAssign";

    // Assignment
    public static final String ASSIGNMENT_CREATE_UPDATE_ASSIGNMENT  = "assignment/createUpdateAssignment";
    public static final String ASSIGNMENT_STUDENT_COMPLETED_ASSIGNMENT  = "assignment/studentCompletedAssignment";
    public static final String ASSIGNMENT_ADD_STUDENT_TO_ASSIGNMENT  = "assignment/addStudentToAssignment";
    public static final String ASSIGNMENT_REMOVE_STUDENT_TO_ASSIGNMENT  = "assignment/removeStudentToAssignment";
    public static final String ASSIGNMENT_NOTIFY_ASSIGNMENT  = "assignment/notifyAssignment";
    public static final String ASSIGNMENT_TEACHER_STUDENT_SUBMITTED_ASSIGNMENT  = "assignment/teacherStudentSubmittedAssignment";
    public static final String ASSIGNMENT_TEACHER_STUDENT_COMPLETED_ASSIGNMENT  = "assignment/teacherStudentCompletedAssignment";
    public static final String ASSIGNMENT_STUDENT_LIST_ASSIGNMENT  = "assignment/studentListAssignment";
    public static final String ASSIGNMENT_LIST_OF_ASSIGNMENTS  = "assignment/listOfAssignments";
    public static final String ASSIGNMENT_GET_INDIVIDUAL_ASSIGNMENT  = "assignment/getIndividualAssignment";
    public static final String ASSIGNMENT_SELECT_TO_ADD_STUDENTS  = "assignment/selectAssignmentToAddStudents";
    public static final String ASSIGNMENT_GET_INDIVIDUAL_STUDENT_ASSIGNMENT  = "assignment/getIndividualStudentAssignment";

    // Attendance
    public static final String ATTENDANCE_LIST_OF_DAILY_ATTENDANCE  = "attendance/listOfDailyAttendance";
    public static final String ATTENDANCE_LIST_OF_PERIOD_HOURLY_ATTENDANCE = "attendance/listOfPeriodHourlyAttendance";
    public static final String ATTENDANCE_LIST_OF_STUDENTS_DAILY_ATTENDANCE = "attendance/listOfStudentsDailyAttendance";
    public static final String ATTENDANCE_LIST_OF_STUDENTS_PERIOD_ATTENDANCE = "attendance/listOfStudentsPeriodAttendance";
    public static final String ATTENDANCE_LIST_OF_EMPLOYEES_DAILY_ATTENDANCE  = "attendance/listOfEmployeesDailyAttendance";
    public static final String ATTENDANCE_LIST_OF_EMPLOYEES_HOURLY_ATTENDANCE  = "attendance/listOfEmployeesHourlyAttendance";
    public static final String ATTENDANCE_LIST_OF_ABSENTEES  = "attendance/listOfAbsentees";
    public static final String ATTENDANCE_TAKE_STUDENT_DAILY_ATTENDANCE  = "attendance/takeStudentDailyAttendance";
    public static final String ATTENDANCE_TAKE_STUDENT_PERIOD_ATTENDANCE  = "attendance/takeStudentPeriodAttendance";
    public static final String ATTENDANCE_COMPLETE_STUDENT_DAILY_ATTENDANCE  = "attendance/completeStudentDailyAttendance";
    public static final String ATTENDANCE_COMPLETE_STUDENT_PERIOD_ATTENDANCE  = "attendance/completeStudentPeriodAttendance";
    public static final String ATTENDANCE_TAKE_EMPLOYEE_DAILY_ATTENDANCE  = "attendance/takeEmployeeDailyAttendance";
    public static final String ATTENDANCE_TAKE_EMPLOYEE_HOURLY_ATTENDANCE  = "attendance/takeEmployeeHourlyAttendance";
    public static final String ATTENDANCE_COMPLETE_EMPLOYEE_DAILY_ATTENDANCE  = "attendance/completeEmployeeDailyAttendance";
    public static final String ATTENDANCE_COMPLETE_EMPLOYEE_HOURLY_ATTENDANCE  = "attendance/completeEmployeeHourlyAttendance";
    public static final String ATTENDANCE_NOTIFICATION_STUDENT_DAILY_ATTENDANCE  = "attendance/notificationStudentDailyAttendance";
    public static final String ATTENDANCE_NOTIFICATION_STUDENT_PERIOD_ATTENDANCE  = "attendance/notificationStudentPeriodAttendance";
    public static final String ATTENDANCE_NOTIFICATION_EMPLOYEE_DAILY_ATTENDANCE  = "attendance/notificationEmployeeDailyAttendance";
    public static final String ATTENDANCE_NOTIFICATION_EMPLOYEE_HOURLY_ATTENDANCE  = "attendance/notificationEmployeeHourlyAttendance";
    public static final String ATTENDANCE_TODAY_ATTENDANCE  = "attendance/todayAttendance";
    public static final String ATTENDANCE_WEEKS_ATTENDANCE  = "attendance/weeksAttendance";
    public static final String ATTENDANCE_VS_DIVISION_ATTENDANCE  = "attendance/vsDivisionAttendance";
    public static final String ATTENDANCE_VS_DIVISION_SUBJECT_ATTENDANCE  = "attendance/vsDivisionSubjectAttendance";
    public static final String ATTENDANCE_VS_CLASS_ATTENDANCE  = "attendance/vsClassAttendance";
    public static final String ATTENDANCE_VS_CLASS_SUBJECT_ATTENDANCE  = "attendance/vsClassSubjectAttendance";
    public static final String ATTENDANCE_SCHOOL_ATTENDANCE  = "attendance/vsSchoolAttendance";
    public static final String ATTENDANCE_VS_SCHOOL_EMPLOYEES_ATTENDANCE  = "attendance/vsSchoolEmployeesAttendance";
    public static final String ATTENDANCE_VERIFY_CHECK_IN_ACTIVE  = "attendance/verifyCheckInActive";
    public static final String ATTENDANCE_SUBMIT_CHECK_IN  = "attendance/submitCheckIn";
    public static final String ATTENDANCE_STUDENT_ATTENDANCE = "attendance/studentAttendance";
    public static final String ATTENDANCE_EMPLOYEE_ATTENDANCE = "attendance/employeeAttendance";
    public static final String ATTENDANCE_DEFAULTERS_LIST = "attendance/defaultersList";
    public static final String ATTENDANCE_DEFAULTERS_LIST_STUDENTS = "attendance/defaultersListStudents";
    public static final String ATTENDANCE_DOWNLOAD_DEFAULTER_STUDENTS_LIST = "attendance/downloadDefaulterStudentsList";

    public static final String ATTENDANCE_EVALUATE_STUDENT_ATTENDANCE = "attendance/evaluateStudentAttendance";
    public static final String ATTENDANCE_EVALUATE_EMPLOYEE_ATTENDANCE = "attendance/evaluateEmployeeAttendance";


    // CashFlow
    public static final String CASH_FLOW_CREATE_UPDATE_CASH_FLOW  = "cashFlow/createUpdateCashFlow";
    public static final String CASH_FLOW_LIST_OF_CASH_FLOW  = "cashFlow/listOfCashFlow";
    public static final String CASH_FLOW_SELECT_CASH_FLOW_MONTH  = "cashFlow/selectCashFlowMonth";


    // Chapter
    public static final String CHAPTER_CREATE_UPDATE_CHAPTER  = "chapter/createUpdateChapter";
    public static final String CHAPTER_LIST_OF_CHAPTERS  = "chapter/listOfChapters";
    public static final String CHAPTER_LIST_OF_DELETED_CHAPTERS  = "chapter/listOfDeletedChapters";
    public static final String CHAPTER_APP_STRUCTURE_LIST_OF_CHAPTERS  = "chapter/appStructureListOfChapters";
    public static final String CHAPTER_APP_STRUCTURE_LIST_OF_DELETED_CHAPTERS  = "chapter/appStructureListOfDeletedChapters";
    public static final String CHAPTER_GET_INDIVIDUAL_CHAPTER  = "chapter/getIndividualChapter";
    public static final String CHAPTER_SELECT_CHAPTER  = "chapter/selectChapter";


    // Chat
    public static final String CHAT_CREATE_UPDATE_CHAT  = "chat/createUpdateChat";
    public static final String CHAT_LIST_OF_CHATS  = "chat/listOfChats";
    public static final String CHAT_LIST_OF_CHAT_USERS  = "chat/listOfChatUsers";
    public static final String CHAT_CHAT_MESSAGE  = "chat/chatMessage";
    public static final String CHAT_ADD_CHAT_USER  = "chat/addChatUser";
    public static final String CHAT_REMOVE_CHAT_USER  = "chat/removeChatUser";
    public static final String CHAT_LEAVE_CHAT  = "chat/leaveChat";
    public static final String CHAT_BLOCK_CHAT  = "chat/blockChat";
    public static final String CHAT_MUTE_CHAT  = "chat/muteChat";
    public static final String CHAT_MAKE_CHAT_USER_ADMIN  = "chat/makeChatUserAdmin";
    public static final String CHAT_REMOVE_CHAT_USER_ADMIN  = "chat/removeChatUserAdmin";
    public static final String CHAT_I_AM_IN_THIS_CHAT  = "chat/iAmInThisChat";
    public static final String CHAT_INDIVIDUAL_CHAT  = "chat/individualChat";
    public static final String CHAT_CREATE_CONTACT_CHAT  = "chat/createContactChat";

    // Class
    public static final String CLASS_CREATE_UPDATE_CLASS  = "class/createUpdateClass";
    public static final String CLASS_LIST_OF_CLASS  = "class/listOfClass";
    public static final String CLASS_LIST_OF_DELETED_CLASS  = "class/listOfDeletedClass";
    public static final String CLASS_GET_INDIVIDUAL_CLASS  = "class/getIndividualClass";
    public static final String CLASS_SELECT_CLASS  = "class/selectClass";

    // Classroom
    public static final String CLASSROOM_CREATE_UPDATE_CLASSROOM  = "classroom/createUpdateClassroom";
    public static final String CLASSROOM_LIST_OF_DELETED_CLASSROOM  = "classroom/listOfDeletedClassroom";
    public static final String CLASSROOM_LIST_OF_CLASSROOMS  = "classroom/listOfClassrooms";
    public static final String CLASSROOM_GET_INDIVIDUAL_CLASSROOM  = "classroom/getIndividualClassroom";
    public static final String CLASSROOM_SELECT_CLASSROOM  = "classroom/selectClassroom";

    // Class teacher
    public static final String CLASS_TEACHER_LIST_OF_CLASS_TEACHERS  = "classTeacher/listOfClassTeachers";
    public static final String CLASS_TEACHER_LIST_OF_DELETED_CLASS_TEACHERS  = "classTeacher/listOfDeletedClassTeachers";
    public static final String CLASS_TEACHER_ASSIGN_CLASS_TEACHER  = "classTeacher/assignClassTeacher";

    // Client support
    public static final String CLIENT_SUPPORT_CREATE_SUPPORT_REQUEST  = "clientSupport/createSupportRequest";
    public static final String CLIENT_SUPPORT_CLOSE_SUPPORT_REQUEST  = "clientSupport/closeSupportRequest";
    public static final String CLIENT_SUPPORT_CHAT_MESSAGE_SUPPORT_REQUEST  = "clientSupport/chatMessageSupportRequest";
    public static final String CLIENT_SUPPORT_LIST_OF_CLIENT_SUPPORT_REQUEST  = "clientSupport/listOfClientSupportRequest";
    public static final String CLIENT_SUPPORT_I_AM_IN_THIS_CLIENT_SUPPORT_CHAT  = "clientSupport/iAmInThisClientSupportChat";

    // Club
    public static final String CLUB_CREATE_UPDATE_CLUB  = "club/createUpdateClub";
    public static final String CLUB_GET_INDIVIDUAL_CLUB  = "club/getIndividualClub";
    public static final String CLUB_DELETE_CLUB  = "club/deleteClub";
    public static final String CLUB_LIST_OF_CLUBS  = "club/listOfClubs";
    public static final String CLUB_LIST_OF_DELETED_CLUBS  = "club/listOfDeletedClubs";
    public static final String CLUB_LIST_OF_MEMBERS_CLUB  = "club/listOfMembersClub";
    public static final String CLUB_ADD_MEMBER_CLUB  = "club/addMemberClub";
    public static final String CLUB_REJECT_MEMBER_CLUB  = "club/rejectMemberClub";
    public static final String CLUB_REMOVE_MEMBER_CLUB  = "club/removeMemberClub";
    public static final String CLUB_ADD_ADMIN_MEMBER_CLUB  = "club/addAdminMemberClub";
    public static final String CLUB_REMOVE_ADMIN_MEMBER_CLUB  = "club/removeAdminMemberClub";
    public static final String CLUB_APPLY_TO_JOIN_MEMBER_CLUB  = "club/applyToJoinMemberClub";
    public static final String CLUB_LEAVE_MEMBER_CLUB  = "club/leaveMemberClub";
    public static final String CLUB_CHAT_MESSAGE_CLUB  = "club/chatMessageClub";
    public static final String CLUB_MUTE_COMMENT_CLUB  = "club/muteCommentClub";
    public static final String CLUB_LIST_OF_IMAGES_CLUB  = "club/listOfImagesClub";
    public static final String CLUB_REMOVE_IMAGE_CLUB  = "club/removeImageClub";
    public static final String CLUB_ADD_IMAGE_CLUB  = "club/addImageClub";
    public static final String CLUB_I_AM_IN_THIS_CLUB  = "club/iAmInThisClub";
    public static final String CLUB_SELECT_CLUB  = "club/selectClub";
    public static final String CLUB_LIST_OF_CHATS_CLUB  = "club/listOfChatsClub";

    // Contacts
    public static final String CONTACTS_LIST_OF_MY_CONTACTS  = "contacts/listOfMyContacts";
    public static final String CONTACTS_LIST_OF_CONTACTS_FOR_PRINCIPAL  = "contacts/listOfContactsForPrincipal";
    public static final String CONTACTS_ADD_CONTACT  = "contacts/addContact";
    public static final String CONTACTS_GET_INDIVIDUAL_CONTACT  = "contacts/getIndividualContact";
    public static final String CONTACTS_CONNECTION_REQUEST  = "contacts/connectionRequest";
    public static final String CONTACTS_BLOCK_CONTACT  = "contacts/blockContact";
    public static final String CONTACTS_SELECT_CONTACT  = "contacts/selectContact";
    public static final String CONTACTS_VIEW_CONTACT  = "contacts/viewContact";

    // Contribute
    public static final String CONTRIBUTE_CREATE_UPDATE_CONTRIBUTE  = "contribute/createUpdateContribute";
    public static final String CONTRIBUTE_LIST_OF_CONTRIBUTES  = "contribute/listOfContributes";
    public static final String CONTRIBUTE_LIST_OF_DELETED_CONTRIBUTES  = "contribute/listOfDeletedContributes";
    public static final String CONTRIBUTE_LIST_OF_PLEDGES_CONTRIBUTE  = "contribute/listOfPledgesContribute";
    public static final String CONTRIBUTE_LIST_OF_COMPLETED_CONTRIBUTE  = "contribute/listOfCompletedContribute";
    public static final String CONTRIBUTE_ADD_COMPLETED_PLEDGE_CONTRIBUTE  = "contribute/addCompletedPledgeContribute";
    public static final String CONTRIBUTE_REMOVE_COMPLETED_PLEDGE_CONTRIBUTE  = "contribute/removeCompletedPledgeContribute";
    public static final String CONTRIBUTE_PLEDGE_CONTRIBUTE  = "contribute/pledgeContribute";
    public static final String CONTRIBUTE_MESSAGE_CHAT_CONTRIBUTE  = "contribute/messageChatContribute";
    public static final String CONTRIBUTE_MUTE_CHAT_CONTRIBUTE  = "contribute/muteChatContribute";

    // Conversations
    public static final String CONVERSATIONS_CREATE_CONVERSATION  = "conversations/createConversation";
    public static final String CONVERSATIONS_LIST_OF_MY_GAMES  = "conversations/listOfMyGames";
    public static final String CONVERSATIONS_CLOSE_CONVERSATION  = "conversations/closeConversation";
    public static final String CONVERSATIONS_CREATE_UPDATE_QUESTION_CONVERSATION  = "conversations/createUpdateConversationQuestion";
    public static final String CONVERSATIONS_LIST_OF_ALL_QUESTIONS  = "conversations/listOfAllQuestions";
    public static final String CONVERSATIONS_LIST_OF_LEADERBOARD  = "conversations/listOfLeaderboard";
    public static final String CONVERSATIONS_ADD_CONVERSATION_USER  = "conversations/addConversationUser";
    public static final String CONVERSATIONS_REMOVE_CONVERSATION_USER  = "conversations/removeConversationUser";
    public static final String CONVERSATIONS_WORD_CAUGHT  = "conversations/wordCaught";
    public static final String CONVERSATIONS_WORD_CAUGHT_APPROVED  = "conversations/wordCaughtApproved";
    public static final String CONVERSATIONS_WORD_CAUGHT_REJECTED  = "conversations/wordCaughtRejected";
    public static final String CONVERSATIONS_LIST_OF_OTHER_PLAYERS  = "conversations/listOfOtherPlayers";
    public static final String CONVERSATIONS_LIST_OF_MY_GAME_QUESTIONS  = "conversations/listOfMyGameQuestions";
    public static final String CONVERSATIONS_LIST_OF_PLAYER_GAME_QUESTIONS  = "conversations/listOfPlayerGameQuestions";

    // Course
    public static final String COURSE_CREATE_UPDATE_COURSE  = "course/createUpdateCourse";
    public static final String COURSE_GET_INDIVIDUAL_COURSE  = "course/getIndividualCourse";
    public static final String COURSE_APP_STRUCTURE_LIST_OF_COURSE  = "course/appStructureListOfCourses";
    public static final String COURSE_APP_STRUCTURE_LIST_OF_DELETED_COURSE  = "course/appStructureListOfDeletedCourses";
    public static final String COURSE_CREATE_UPDATE_COURSE_SEM  = "course/createUpdateCourseSem";
    public static final String COURSE_GET_INDIVIDUAL_COURSE_SEM  = "course/getIndividualCourseSem";
    public static final String COURSE_SET_CURRENT_COURSE_SEM_COURSE_UNIT  = "course/setCurrentCourseSemCourseUnit";
    public static final String COURSE_APP_STRUCTURE_LIST_OF_COURSE_SEMS  = "course/appStructureListOfCourseSems";
    public static final String COURSE_APP_STRUCTURE_LIST_OF_DELETED_COURSE_SEMS  = "course/appStructureListOfDeletedCourseSems";
    public static final String COURSE_CREATE_UPDATE_COURSE_UNIT  = "course/createUpdateCourseUnit";
    public static final String COURSE_GET_INDIVIDUAL_COURSE_UNIT  = "course/getIndividualCourseUnit";
    public static final String COURSE_APP_STRUCTURE_LIST_OF_COURSE_UNITS  = "course/appStructureListOfCourseUnits";
    public static final String COURSE_APP_STRUCTURE_LIST_OF_DELETED_COURSE_UNITS  = "course/appStructureListOfDeletedCourseUnits";
    public static final String COURSE_CREATE_UPDATE_COURSE_YEAR  = "course/createUpdateCourseYear";
    public static final String COURSE_GET_INDIVIDUAL_COURSE_YEAR  = "course/getIndividualCourseYear";
    public static final String COURSE_SET_CURRENT_COURSE_SEM_COURSE_SEM  = "course/setCurrentCourseYearCourseSem";
    public static final String COURSE_APP_STRUCTURE_LIST_OF_COURSE_YEARS  = "course/appStructureListOfCourseYears";
    public static final String COURSE_APP_STRUCTURE_LIST_OF_DELETED_COURSE_YEARS  = "course/appStructureListOfDeletedCourseYears";
    public static final String COURSE_SELECT_COURSE  = "course/selectCourse";
    public static final String COURSE_SELECT_COURSE_YEAR  = "course/selectCourseYear";
    public static final String COURSE_SELECT_COURSE_SEM  = "course/selectCourseSem";
    public static final String COURSE_SELECT_COURSE_UNIT  = "course/selectCourseUnit";

    // Document
    public static final String DOCUMENT_CREATE_UPDATE_DOCUMENT  = "document/createUpdateDocument";
    public static final String DOCUMENT_STUDENT_LIST_DOCUMENT  = "document/studentListDocument";
    public static final String DOCUMENT_LIST_OF_DOCUMENTS  = "document/listOfDocuments";
    public static final String DOCUMENT_GET_INDIVIDUAL_DOCUMENT  = "document/getIndividualDocument";

    // Discuss
    public static final String DISCUSS_CREATE_DISCUSS  = "discuss/createDiscuss";
    public static final String DISCUSS_DELETE_DISCUSS  = "discuss/deleteDiscuss";
    public static final String DISCUSS_LIST_OF_DISCUSS  = "discuss/listOfDiscuss";
    public static final String DISCUSS_LIST_OF_DELETED_DISCUSS  = "discuss/listOfDeletedDiscuss";
    public static final String DISCUSS_LIST_OF_MY_DISCUSS  = "discuss/listOfMyDiscuss";
    public static final String DISCUSS_LIST_OF_FAV_DISCUSS  = "discuss/listOfFavDiscuss";
    public static final String DISCUSS_LIST_OF_FLAGGED_DISCUSS  = "discuss/listOfFlaggedDiscuss";
    public static final String DISCUSS_LIST_OF_CATEGORIES_DISCUSS  = "discuss/listOfCategoriesDiscuss";
    public static final String DISCUSS_SUBMIT_POLL_ANSWER_DISCUSS  = "discuss/submitPollAnswerDiscuss";
    public static final String DISCUSS_POLL_RESULT_DISCUSS  = "discuss/pollResultDiscuss";
    public static final String DISCUSS_FAVORITE_DISCUSS  = "discuss/favoriteDiscuss";
    public static final String DISCUSS_FLAG_DISCUSS  = "discuss/flagDiscuss";
    public static final String DISCUSS_FLAG_REVIEWED_DISCUSS  = "discuss/flagReviewedDiscuss";
    public static final String DISCUSS_LIKE_DISCUSS  = "discuss/likeDiscuss";
    public static final String DISCUSS_CHAT_MESSAGE_DISCUSS  = "discuss/chatMessageDiscuss";
    public static final String DISCUSS_MUTE_COMMENTS_DISCUSS  = "discuss/muteCommentsDiscuss";
    public static final String DISCUSS_I_AM_IN_THIS_DISCUSSION  = "discuss/iAmInThisDiscussion";
    public static final String DISCUSS_GET_INDIVIDUAL_DISCUSS  = "discuss/getIndividualDiscuss";
    public static final String DISCUSS_REVIEW_DISCUSS_LIST_OF_DISCUSSES  = "discuss/reviewDiscussListOfDiscusses";
    public static final String DISCUSS_REVIEW_DISCUSS_LIST_OF_DELETED_DISCUSSES  = "discuss/reviewDiscussListOfDeletedDiscusses";

    // Division
    public static final String DIVISION_CREATE_UPDATE_DIVISION  = "division/createUpdateDivision";
    public static final String DIVISION_LIST_OF_DIVISIONS  = "division/listOfDivisions";
    public static final String DIVISION_LIST_OF_DELETED_DIVISIONS  = "division/listOfDeletedDivisions";
    public static final String DIVISION_INDIVIDUAL_DIVISION  = "division/getIndividualDivision";
    public static final String DIVISION_ADD_REMOVE_DIVISION_MONITOR  = "division/addRemoveDivisionMonitor";
    public static final String DIVISION_LIST_OF_DIVISION_MONITORS  = "division/listOfDivisionMonitors";
    public static final String DIVISION_GET_LIST_OF_DIVISIONS  = "division/getListOfDivisions";
    public static final String DIVISION_GET_TEMPLATE_BULK_UPLOAD_DIVISIONS  = "division/getTemplateBulkUploadDivisions";
    public static final String DIVISION_SELECT_DIVISION  = "division/selectDivision";
    public static final String DIVISION_CREATE_UPDATE_DIVISION_IMAGE  = "division/createUpdateDivisionImage";
    public static final String DIVISION_LIST_OF_DIVISION_IMAGES  = "division/listOfDivisionImages";

    // Employee
    public static final String EMPLOYEE_LIST_OF_EMPLOYEES  = "employee/listOfEmployees";
    public static final String EMPLOYEE_SELECT_EMPLOYEE  = "employee/selectEmployee";
    public static final String EMPLOYEE_LIST_OF_DELETED_EMPLOYEES  = "employee/listOfDeletedEmployees";
    public static final String EMPLOYEE_LIST_OF_MONTHLY_PERFORMANCE_REVIEWS  = "employee/listOfMonthlyPerformanceReviews";
    public static final String EMPLOYEE_LIST_OF_EMPLOYEES_PERFORMANCE_REVIEWS  = "employee/listOfEmployeesPerformanceReviews";
    public static final String EMPLOYEE_LIST_OF_INDIVIDUAL_EMPLOYEE_PERFORMANCE_REVIEWS  = "employee/listOfIndividualEmployeePerformanceReviews";
    public static final String EMPLOYEE_LIST_OF_SUPERVISOR_PERFORMANCE_REVIEWS  = "employee/listOfSupervisorPerformanceReviews";
    public static final String EMPLOYEE_SUBMIT_PERFORMANCE_REVIEW  = "employee/submitPerformanceReview";

    //Enquiries
    public static final String ENQUIRIES_CREATE_ENQUIRY  = "enquiries/createEnquiry";
    public static final String ENQUIRIES_CLOSE_SUPPORT_REQUEST  = "enquiries/closeEnquiry";
    public static final String ENQUIRIES_LIST_OF_ENQUIRIES  = "enquiries/listOfEnquiries";
    public static final String ENQUIRIES_CHAT_MESSAGE_ENQUIRY  = "enquiries/chatMessageEnquiry";
    public static final String ENQUIRIES_MUTE_CHAT_ENQUIRY  = "enquiries/muteChatEnquiry";
    public static final String ENQUIRIES_SET_MESSAGE_READ_COUNT_CHAT_ENQUIRY  = "enquiries/setMessageReadCountChatEnquiry";
    public static final String ENQUIRIES_CHECK_FOR_ACTIVE_ENQUIRY  = "enquiries/checkForActiveEnquiry";
    public static final String ENQUIRIES_LIST_OF_DELETED_ENQUIRIES  = "enquiries/listOfDeletedEnquiries";

    // Events
    public static final String EVENTS_CREATE_UPDATE_EVENT  = "events/createUpdateEvent";
    public static final String EVENTS_DELETE_EVENT  = "events/deleteEvent";
    public static final String EVENTS_LIST_OF_EVENTS  = "events/listOfEvents";
    public static final String EVENTS_LIST_OF_CLUB_EVENTS  = "events/listOfClubEvents";
    public static final String EVENTS_NOTIFY_EVENT  = "events/notifyEvent";
    public static final String EVENTS_LIST_OF_IMAGES_EVENT  = "events/listOfImagesEvent";
    public static final String EVENTS_UPLOAD_EVENT_IMAGE  = "events/uploadEventImage";
    public static final String EVENTS_DELETED_EVENT_IMAGE  = "events/deletedEventImage";
    public static final String EVENTS_RSVP_EVENT  = "events/rsvpEvent";
    public static final String EVENTS_CANCEL_RSVP_EVENT  = "events/cancelRsvpEvent";
    public static final String EVENTS_ADD_EVENT_COORDINATOR  = "events/addEventCoordinator";
    public static final String EVENTS_REMOVE_EVENT_COORDINATOR  = "events/removeEventCoordinator";
    public static final String EVENTS_LIST_OF_EVENT_COORDINATORS_AND_ATTENDEES  = "events/listOfEventCoordinatorsAndAttendees";
    public static final String EVENTS_INDIVIDUAL_EVENT_DETAILS  = "events/individualEventDetails";
    public static final String EVENTS_LIST_OF_ITINERARY_EVENT  = "events/listOfItineraryEvent";
    public static final String EVENTS_NOTIFY_ITINERARY_EVENT  = "events/notifyItineraryEvent";
    public static final String EVENTS_CREATE_UPDATE_ITINERARY_EVENT  = "events/createUpdateItineraryEvent";
    public static final String EVENTS_LIST_OF_SCHOOL_EVENTS  = "events/listOfSchoolEvents";
    public static final String EVENTS_LIST_OF_ALL_EVENTS  = "events/listOfAllEvents";
    public static final String EVENTS_LIST_OF_DELETED_EVENTS  = "events/listOfDeletedEvents";
    public static final String EVENTS_DELETE_ITINERARY_EVENT  = "events/deleteItineraryEvent";

    // Exam coach
    public static final String EXAM_COACH_CREATE_UPDATE_NOTIFICATION_EXAM_COACH  = "examCoach/createUpdateNotificationExamCoach";
    public static final String EXAM_COACH_LIST_OF_NOTIFICATIONS_EXAM_COACH  = "examCoach/listOfNotificationsExamCoach";
    public static final String EXAM_COACH_LIST_OF_STUDENT_LIST_EXAM_COACH  = "examCoach/listOfStudentListExamCoach";
    public static final String EXAM_COACH_EVALUATE_STUDENT_EXAM_COACH  = "examCoach/evaluateStudentExamCoach";
    public static final String EXAM_COACH_GET_INDIVIDUAL_EXAM_COACH_NOTIFICATION  = "examCoach/individualExamCoachNotification";
    public static final String EXAM_COACH_STUDENT_SUBJECTS_EVALUATION  = "examCoach/studentSubjectsEvaluation";
    public static final String EXAM_COACH_TEACHER_SUBJECTS_EVALUATION  = "examCoach/teacherSubjectsEvaluation";
    public static final String EXAM_COACH_LIST_OF_DELETED_NOTIFICATIONS_EXAM_COACH  = "examCoach/listOfDeletedNotificationsExamCoach";
    public static final String EXAM_COACH_LIST_OF_TEACHER_STUDENTS_AND_THEIR_EVALUATIONS  = "examCoach/listOfTeacherStudentsAndTheirEvaluations";

    // Exams
    public static final String EXAMS_CREATE_UPDATE_EXAM  = "exams/createUpdateExam";
    public static final String EXAMS_GET_INDIVIDUAL_EXAM  = "exams/getIndividualExam";
    public static final String EXAMS_CREATE_UPDATE_MAIN_EXAM  = "exams/createUpdateMainExam";
    public static final String EXAMS_GET_INDIVIDUAL_MAIN_EXAM  = "exams/getIndividualMainExam";
    public static final String EXAMS_LIST_OF_MY_EXAMS  = "exams/listOfMyExams";
    public static final String EXAMS_LIST_OF_EXAMS  = "exams/listOfExams";
    public static final String EXAMS_LIST_OF_MAIN_EXAMS  = "exams/listOfMainExams";
    public static final String EXAMS_LIST_OF_DELETED_EXAMS  = "exams/listOfDeletedExams";
    public static final String EXAMS_NOTIFY_MAIN_EXAM  = "exams/notifyMainExam";
    public static final String EXAMS_NOTIFY_EXAM  = "exams/notifyExam";
    public static final String EXAMS_NOTIFY_CLASS_TEACHER_MAIN_EXAM  = "exams/notifyClassTeacherMainExam";
    public static final String EXAMS_LIST_OF_DELETED_MAIN_EXAMS  = "exams/listOfDeletedMainExams";
    public static final String EXAMS_LIST_OF_EXAMS_IN_MAIN_EXAM  = "exams/listOfExamsInMainExam";
    public static final String EXAMS_SELECT_MAIN_EXAM  = "exams/selectMainExam";
    public static final String EXAMS_SELECT_EXAM  = "exams/selectExam";
    public static final String EXAMS_CREATE_PRACTICE_EXAM  = "exams/createPracticeExam";
    public static final String EXAMS_UPDATE_PRACTICE_EXAM  = "exams/updatePracticeExam";
    public static final String EXAMS_GET_INDIVIDUAL_PRACTICE_EXAM  = "exams/getIndividualPracticeExam";
    public static final String EXAMS_JOIN_PRACTICE_EXAM  = "exams/joinPracticeExam";
    public static final String EXAMS_LEAVE_PRACTICE_EXAM  = "exams/leavePracticeExam";
    public static final String EXAMS_ADD_CHAPTER_PRACTICE_EXAM  = "exams/addChapterPracticeExam";
    public static final String EXAMS_REMOVE_CHAPTER_PRACTICE_EXAM  = "exams/removeChapterPracticeExam";
    public static final String EXAMS_CHAPTERS_FINALISED_FOR_PRACTICE_EXAM  = "exams/chaptersFinalisedForPracticeExam";
    public static final String EXAMS_LIST_OF_CHAPTERS_PRACTICE_EXAM  = "exams/listOfChaptersPracticeExam";
    public static final String EXAMS_LIST_OF_STUDENTS_PRACTICE_EXAM  = "exams/listOfStudentsPracticeExam";
    public static final String EXAMS_LIST_OF_AVAILABLE_PRACTICE_EXAMS  = "exams/listOfAvailablePracticeExams";
    public static final String EXAMS_LIST_OF_MY_CREATED_PRACTICE_EXAMS  = "exams/listOfMyCreatedPracticeExams";
    public static final String EXAMS_LIST_OF_STUDENT_ANSWER_IMAGES_PRACTICE_EXAM  = "exams/listOfStudentAnswerImagesPracticeExam";
    public static final String EXAMS_LIST_OF_STUDENT_RESULT_IMAGES_PRACTICE_EXAM  = "exams/listOfStudentResultImagesPracticeExam";
    public static final String EXAMS_ADD_STUDENT_ANSWER_IMAGE_PRACTICE_EXAM  = "exams/addStudentAnswerImagePracticeExam";
    public static final String EXAMS_REMOVE_STUDENT_ANSWER_IMAGE_PRACTICE_EXAM  = "exams/removeStudentAnswerImagePracticeExam";
    public static final String EXAMS_LIST_OF_TEACHER_STUDENT_LIST_PRACTICE_EXAM  = "exams/listOfTeacherStudentListPracticeExam";
    public static final String EXAMS_LIST_OF_TEACHER_STUDENT_ANSWER_IMAGES_PRACTICE_EXAM  = "exams/listOfTeacherStudentAnswerImagesPracticeExam";
    public static final String EXAMS_ADD_TEACHER_STUDENT_ANSWER_IMAGE_PRACTICE_EXAM  = "exams/addTeacherStudentAnswerImagePracticeExam";
    public static final String EXAMS_REMOVE_TEACHER_STUDENT_ANSWER_IMAGE_PRACTICE_EXAM  = "exams/removeTeacherStudentAnswerImagePracticeExam";
    public static final String EXAMS_TEACHER_UPLOAD_RESULT_PRACTICE_EXAM  = "exams/teacherUploadResultPracticeExam";
    public static final String EXAMS_EXAMS_AND_RESULTS = "exams/examsAndResults";

    public static final String EXAMS_CREATE_UPDATE_QUESTION_BANK_QUESTION = "exams/createUpdateQuestionBankQuestion";
    public static final String EXAMS_LIST_OF_QUESTION_BANKS = "exams/listOfQuestionBanks";
    public static final String EXAMS_GENERATE_EXAM_QUESTIONS = "exams/generateExamQuestions";
    public static final String EXAMS_CREATE_REMOVE_QUESTION_PAPER_SECTION = "exams/createRemoveQuestionPaperSection";
    public static final String EXAMS_REMOVE_QUESTION_PAPER_QUESTION = "exams/removeQuestionPaperQuestion";
    public static final String EXAMS_MAKE_QUESTION_PAPER = "exams/makeQuestionPaper";

    public static final String EXAMS_GET_INDIVIDUAL_QUESTION_BANK_QUESTION  = "exams/getIndividualQuestionBankQuestion";
    public static final String EXAMS_LIST_OF_QUESTION_PAPER_SECTIONS  = "exams/listOfQuestionPaperSections";
    public static final String EXAMS_LIST_OF_QUESTIONS_OF_QUESTION_PAPER  = "exams/listOfQuestionsOfQuestionPaper";

    public static final String EXAMS_QUESTION_PAPER_QUESTION_SHEET_DOWNLOAD = "exams/questionPaperQuestionSheetDownload";
    public static final String EXAMS_QUESTION_PAPER_ANSWER_SHEET_DOWNLOAD = "exams/questionPaperAnswerSheetDownload";

    public static final String EXAMS_ACCEPT_AND_SET_QUESTION_PAPER = "exams/acceptAndSetQuestionPaper";


    // Ex Student
    public static final String EX_STUDENT_CREATE_UPDATE_EX_STUDENT  = "exStudent/createUpdateExStudent";
    public static final String EX_STUDENT_GET_INDIVIDUAL_EX_STUDENT  = "exStudent/getIndividualExStudent";
    public static final String EX_STUDENT_LIST_OF_EX_STUDENTS  = "exStudent/listOfExStudents";
    public static final String EX_STUDENT_LIST_OF_DELETED_EX_STUDENTS  = "exStudent/listOfDeletedExStudents";
    public static final String EX_STUDENT_CREATE_EX_STUDENT_APPLICATION  = "exStudent/createExStudentApplication";
    public static final String EX_STUDENT_LIST_OF_EX_STUDENT_APPLICATIONS  = "exStudent/listOfExStudentApplications";
    public static final String EX_STUDENT_APPROVE_REJECT_EX_STUDENT_APPLICATION  = "exStudent/approveRejectExStudentApplication";
    public static final String EX_STUDENT_STATUS_OF_EX_STUDENT_APPLICATION  = "exStudent/statusOfExStudentApplication";
    public static final String EX_STUDENT_APPLICATION_REQUIREMENTS  = "exStudent/exStudentApplicationRequirements";
    public static final String EX_STUDENT_CREATE_UPDATE_EX_STUDENT_CLASS  = "exStudent/createUpdateExStudentClass";
    public static final String EX_STUDENT_CREATE_UPDATE_EX_STUDENT_DIVISION  = "exStudent/createUpdateExStudentDivision";
    public static final String EX_STUDENT_LIST_OF_EX_STUDENT_DIVISION  = "exStudent/listOfExStudentDivision";
    public static final String EX_STUDENT_LIST_OF_EX_STUDENT_DIVISION_STUDENTS  = "exStudent/listOfExStudentDivisionStudents";
    public static final String EX_STUDENT_LIST_OF_EX_STUDENT_CLASS  = "exStudent/listOfExStudentClass";
    public static final String EX_STUDENT_LIST_OF_EX_STUDENT_CLASS_STUDENTS  = "exStudent/listOfExStudentClassStudents";
    public static final String EX_STUDENT_GET_INDIVIDUAL_EX_STUDENT_CLASS = "exStudent/getIndividualExStudentClass";
    public static final String EX_STUDENT_GET_INDIVIDUAL_EX_STUDENT_DIVISION = "exStudent/getIndividualExStudentDivision";
    public static final String EX_STUDENT_SELECT_CLASS = "exStudent/selectClass";
    public static final String EX_STUDENT_SELECT_DIVISION = "exStudent/selectDivision";

    // Feedback
    public static final String FEEDBACK_LIST_OF_FEEDBACK = "feedback/listOfFeedback";
    public static final String FEEDBACK_LIST_OF_FEEDBACK_DOUBTS = "feedback/listOfFeedbackDoubts";
    public static final String FEEDBACK_GIVE_FEEDBACK  = "feedback/giveFeedback";
    public static final String FEEDBACK_GIVE_FEEDBACK_FORM  = "feedback/giveFeedbackForm";
    public static final String FEEDBACK_RECEIVE_DOUBTS_FEEDBACK  = "feedback/receiveDoubtsFeedback";
    public static final String FEEDBACK_EVALUATE_FEEDBACK  = "feedback/evaluateFeedback";
    public static final String FEEDBACK_MESSAGE_CHAT_FEEDBACK  = "feedback/messageChatFeedback";
    public static final String FEEDBACK_MUTE_CHAT_FEEDBACK  = "feedback/muteChatFeedback";
    public static final String FEEDBACK_CLOSE_CHAT_FEEDBACK  = "feedback/closeChatFeedback";
    public static final String FEEDBACK_SET_MESSAGE_READ_COUNT_CHAT_FEEDBACK  = "feedback/setMessageReadCountChatFeedback";
    public static final String FEEDBACK_GET_INDIVIDUAL_CHAT_FEEDBACK  = "feedback/getIndividualFeedbackChat";

    // Fees
    public static final String FEES_CREATE_UPDATE_FEE_PLAN  = "fees/createUpdateFeePlan";
    public static final String FEES_CREATE_UPDATE_FEE  = "fees/createUpdateFee";
    public static final String FEES_COLLECT_PAYMENT_OF_FEE  = "fees/collectPaymentOfFee";
    public static final String FEES_CLOSE_FEE  = "fees/closeFee";
    public static final String FEES_NOTIFY_OF_FEE_PAYMENT  = "fees/notifyOfFeePayment";
    public static final String FEES_LIST_OF_MY_PAID_FEES  = "fees/listOfMyPaidFees";
    public static final String FEES_LIST_OF_MY_PENDING_FEES  = "fees/listOfMyPendingFees";
    public static final String FEES_LIST_OF_FEES  = "fees/listOfFees";
    public static final String FEES_ADD_STUDENT_TO_FEE_PLAN  = "fees/addStudentToFeePlan";
    public static final String FEES_LIST_OF_PAYMENTS_OF_FEES  = "fees/listOfPaymentsOfFees";
    public static final String FEES_LIST_OF_STUDENTS_FEE_PLANS  = "fees/listOfStudentsFeesPlans";
    public static final String FEES_LIST_OF_COURSE_YEAR_FEES  = "fees/listOfCourseYearFees";
    public static final String FEES_LIST_OF_STUDENTS_OF_FEE  = "fees/listOfStudentsOfFee";
    public static final String FEES_GET_INDIVIDUAL_FEE  = "fees/getIndividualFee";
    public static final String FEES_GET_INDIVIDUAL_FEE_PLAN  = "fees/getIndividualFeePlan";
    public static final String FEES_REMOVE_STUDENT_FROM_FEE  = "fees/removeStudentFromFee";

    // Gif
    public static final String GIF_CREATE_UPDATE_GIF  = "gif/createUpdateGif";
    public static final String GIF_CREATE_UPDATE_GIF_CATEGORY  = "gif/createUpdateGifCategory";
    public static final String GIF_GET_INDIVIDUAL_GIF_CATEGORY  = "gif/getIndividualGifCategory";
    public static final String GIF_GET_INDIVIDUAL_GIF  = "gif/getIndividualGif";
    public static final String GIF_LIST_OF_GIFS  = "gif/listOfGifs";
    public static final String GIF_LIST_OF_CATEGORIES_GIFS  = "gif/listOfCategoriesGifs";
    public static final String GIF_LIST_OF_DELETED_GIFS  = "gif/listOfDeletedGifs";
    public static final String GIF_LIST_OF_DELETED_CATEGORIES_GIFS  = "gif/listOfDeletedCategoriesGifs";
    public static final String GIF_MANAGE_CONTENT_LIST_OF_GIFS  = "gif/manageContentListOfGif";
    public static final String GIF_MANAGE_CONTENT_LIST_OF_GIF_CATEGORIES  = "gif/manageContentListOfGifCategories";
    public static final String GIF_MANAGE_CONTENT_LIST_OF_DELETED_GIFS  = "gif/manageContentListOfDeletedGif";
    public static final String GIF_MANAGE_CONTENT_LIST_OF_DELETED_GIF_CATEGORIES  = "gif/manageContentListOfDeletedGifCategories";
    public static final String GIF_SELECT_GIF_CATEGORY  = "gif/selectGifCategory";

    // Guardian
    public static final String GUARDIAN_CREATE_UPDATE_GUARDIAN  = "guardian/createUpdateGuardian";
    public static final String GUARDIAN_LIST_OF_PRIME_GUARDIANS  = "guardian/listOfPrimeGuardians";
    public static final String GUARDIAN_LIST_OF_DELETED_GUARDIANS  = "guardian/listOfDeletedGuardians";
    public static final String GUARDIAN_GET_INDIVIDUAL_GUARDIAN  = "guardian/getIndividualGuardian";

    // Help
    public static final String HELP_LIST_OF_HELP  = "help/listOfHelp";
    public static final String HELP_CREATE_UPDATE_HELP  = "help/createUpdateHelp";
    public static final String HELP_CLICK_COUNT  = "help/helpClickCount";

    // Holiday
    public static final String HOLIDAY_CREATE_UPDATE_HOLIDAY  = "holiday/createUpdateHoliday";
    public static final String HOLIDAY_LIST_OF_HOLIDAYS  = "holiday/listOfHolidays";
    public static final String HOLIDAY_LIST_OF_DELETED_HOLIDAYS  = "holiday/listOfDeletedHolidays";
    public static final String HOLIDAY_DOWNLOAD_TEMPLATE_HOLIDAYS  = "holiday/downloadTemplateHolidays";
    public static final String HOLIDAY_UPLOAD_TEMPLATE_HOLIDAYS  = "holiday/uploadTemplateHolidays";
    public static final String HOLIDAY_GET_INDIVIDUAL_HOLIDAY  = "holiday/getIndividualHoliday";

    // HR
    public static final String HR_CREATE_UPDATE_HR_REQUEST  = "hr/createUpdateHrRequest";
    public static final String HR_REPLY_HR_REQUEST  = "hr/replyHrRequest";
    public static final String HR_GET_INDIVIDUAL_HR_REQUEST  = "hr/getIndividualHrRequest";
    public static final String HR_LIST_OF_HR_REQUESTS  = "hr/listOfHrRequests";
    public static final String HR_LIST_OF_DELETED_HR_REQUESTS  = "hr/listOfDeletedHrRequests";

    // Leaves
    public static final String LEAVES_CREATE_UPDATE_HR_LEAVE_APPLICATION_REQUEST  = "leaves/createUpdateHrLeaveApplicationRequest";
    public static final String LEAVES_REPLY_HR_LEAVE_APPLICATION_REQUEST  = "leaves/replyHrLeaveApplicationRequest";
    public static final String LEAVES_GET_INDIVIDUAL_HR_LEAVE_APPLICATION_REQUEST  = "leaves/getIndividualHrLeaveApplicationRequest";
    public static final String LEAVES_LIST_OF_HR_LEAVE_APPLICATION_REQUESTS  = "leaves/listOfHrLeaveApplicationRequests";
    public static final String LEAVES_LIST_OF_DELETED_HR_LEAVE_APPLICATION_REQUESTS  = "leaves/listOfDeletedHrLeaveApplicationRequests";

    // Lesson Plan
    public static final String LESSON_PLAN_CREATE_UPDATE_LESSON_PLAN  = "lessonPlan/createUpdateLessonPlan";
    public static final String LESSON_PLAN_GET_INDIVIDUAL_LESSON_PLAN  = "lessonPlan/getIndividualLessonPlan";
    public static final String LESSON_PLAN_LIST_OF_LESSON_PLAN  = "lessonPlan/listOfLessonPlans";
    public static final String LESSON_PLAN_LIST_OF_DELETED_LESSON_PLAN  = "lessonPlan/listOfDeletedLessonPlan";
    public static final String LESSON_PLAN_CREATE_UPDATE_LESSON_PLAN_PAGE  = "lessonPlan/createUpdateLessonPlanPage";
    public static final String LESSON_PLAN_LIST_OF_LESSON_PLAN_PAGES  = "lessonPlan/listOfLessonPlanPages";

    // Library
    public static final String LIBRARY_LIST_OF_SUBJECTS_LIBRARY  = "library/listOfSubjectsLibrary";
    public static final String LIBRARY_LIST_OF_VIDEOS_LIBRARY  = "library/listOfVideosLibrary";
    public static final String LIBRARY_LIST_OF_APPS_LIBRARY  = "library/listOfAppsLibrary";
    public static final String LIBRARY_LIST_OF_BOOKS_LIBRARY  = "library/listOfBooksLibrary";
    public static final String LIBRARY_LIST_OF_GAMES_LIBRARY  = "library/listOfGamesLibrary";
    public static final String LIBRARY_CREATE_UPDATE_VIDEO_LIBRARY  = "library/createUpdateVideoLibrary";
    public static final String LIBRARY_CREATE_UPDATE_APP_LIBRARY  = "library/createUpdateAppLibrary";
    public static final String LIBRARY_CREATE_UPDATE_BOOK_LIBRARY  = "library/createUpdateBookLibrary";
    public static final String LIBRARY_CREATE_UPDATE_GAME_LIBRARY  = "library/createUpdateGameLibrary";
    public static final String LIBRARY_LIST_OF_DELETED_VIDEOS_LIBRARY  = "library/listOfDeletedVideosLibrary";
    public static final String LIBRARY_LIST_OF_DELETED_APPS_LIBRARY  = "library/listOfDeletedAppsLibrary";
    public static final String LIBRARY_LIST_OF_DELETED_BOOKS_LIBRARY  = "library/listOfDeletedBooksLibrary";
    public static final String LIBRARY_LIST_OF_DELETED_GAMES_LIBRARY  = "library/listOfDeletedGamesLibrary";
    public static final String LIBRARY_MANAGE_CONTENT_LIST_OF_VIDEOS  = "library/manageContentListOfVideos";
    public static final String LIBRARY_MANAGE_CONTENT_LIST_OF_APPS  = "library/manageContentListOfApps";
    public static final String LIBRARY_MANAGE_CONTENT_LIST_OF_BOOKS  = "library/manageContentListOfBooks";
    public static final String LIBRARY_MANAGE_CONTENT_LIST_OF_GAMES  = "library/manageContentListOfGames";
    public static final String ITEM_CLICK_COUNT_LIBRARY  = "library/itemClickCountLibrary";
    public static final String LIBRARY_GET_INDIVIDUAL_APP  = "library/getIndividualApp";
    public static final String LIBRARY_GET_INDIVIDUAL_GAME  = "library/getIndividualGame";
    public static final String LIBRARY_GET_INDIVIDUAL_BOOK  = "library/getIndividualBook";
    public static final String LIBRARY_GET_INDIVIDUAL_VIDEO  = "library/getIndividualVideo";

    // Location
    public static final String LOCATION_STUDENT_LOCATION  = "location/studentLocation";
    public static final String LOCATION_GET_STUDENT_LOCATION  = "location/getStudentLocation";
    public static final String LOCATION_GPS_COORDINATES = "location/gpsCoordinates";
    public static final String LOCATION_LIST_OF_SCHOOL_USERS_LOCATION  = "location/listOfSchoolUsersLocation";
    public static final String LOCATION_LIST_OF_STUDENTS_LOCATION  = "location/listOfStudentsLocation";
    public static final String LOCATION_LIST_OF_EMPLOYEES_LOCATION  = "location/listOfEmployeesLocation";
    public static final String LOCATION_GUARDIAN_TRACK_LOCATION_SETTING  = "location/guardianTrackLocationSetting";

    // Medical Emergency
    public static final String MEDICAL_EMERGENCY_LIST_OF_MEDICAL_EMERGENCY  = "medicalEmergency/listOfMedicalEmergency";
    public static final String MEDICAL_EMERGENCY_DETAILS_MEDICAL_EMERGENCY  = "medicalEmergency/detailsMedicalEmergency";

    // News
    public static final String NEWS_CREATE_UPDATE_NEWS_ARTICLE  = "news/createUpdateNewsArticle";
    public static final String NEWS_SUBMIT_NEWS_ARTICLE  = "news/submitNewsArticle";
    public static final String NEWS_LIST_OF_NEWS_ARTICLES  = "news/listOfNewsArticles";
    public static final String NEWS_LIST_OF_DELETED_NEWS_ARTICLES  = "news/listOfDeletedNewsArticles";
    public static final String NEWS_LIST_OF_MY_NEWS_ARTICLES  = "news/listOfMyNewsArticles";
    public static final String NEWS_LIST_OF_FAV_NEWS_ARTICLES  = "news/listOfFavNewsArticles";
    public static final String NEWS_LIST_OF_REVIEW_NEWS_ARTICLES  = "news/listOfReviewNewsArticles";
    public static final String NEWS_IS_NEWS_AUTHORISER  = "news/isNewsAuthoriser";
    public static final String NEWS_LIKE_NEWS_ARTICLE  = "news/likeNewsArticle";
    public static final String NEWS_LIST_OF_IMAGES_NEWS_ARTICLE  = "news/listOfImagesNewsArticle";
    public static final String NEWS_ADD_IMAGE_NEWS_ARTICLE  = "news/addImageNewsArticle";
    public static final String NEWS_DELETE_IMAGE_NEWS_ARTICLE  = "news/deleteImageNewsArticle";
    public static final String NEWS_REVIEW_NEWS_ARTICLE  = "news/reviewNewsArticle";
    public static final String NEWS_CHAT_MESSAGE_NEWS_ARTICLE  = "news/chatMessageNewsArticle";
    public static final String NEWS_MUTE_COMMENT_NEWS_ARTICLE  = "news/muteCommentNewsArticle";
    public static final String NEWS_I_AM_IN_THIS_NEWS_ARTICLE  = "news/iAmInThisNewsArticle";
    public static final String NEWS_GET_INDIVIDUAL_NEWS_ARTICLE  = "news/getIndividualNewsArticle";
    public static final String NEWS_FAV_NEWS_ARTICLE  = "news/favNewsArticle";
    public static final String NEWS_CREATE_UPDATE_NEWS_PAGE  = "news/createUpdateNewsPage";
    public static final String NEWS_LIST_OF_NEWS_PAGES  = "news/listOfNewsPages";
    public static final String NEWS_FLAG_PAGE  = "news/flagNewsPage";
    public static final String NEWS_HAS_VIEWED_NEWS  = "news/hasViewedNews";

    // Notifications
    public static final String NOTIFICATIONS_LIST_OF_NOTIFICATIONS  = "notification/listOfNotifications";
    public static final String NOTIFICATIONS_LIST_OF_DELETED_NOTIFICATIONS  = "notification/listOfDeletedNotifications";
    public static final String NOTIFICATIONS_DELETE_NOTIFICATION  = "notification/deleteNotification";
    public static final String NOTIFICATIONS_DELETE_ALL_DISMISSIBLE_NOTIFICATIONS  = "notification/deleteAllDismissibleNotifications";

    // Notify
    public static final String NOTIFY_CREATE_UPDATE_NOTICE  = "notify/createUpdateNotice";
    public static final String NOTIFY_LIST_OF_NOTICES  = "notify/listOfNotices";
    public static final String NOTIFY_LIST_OF_MY_NOTICES  = "notify/listOfMyNotices";
    public static final String NOTIFY_LIST_OF_DELETED_NOTICES  = "notify/listOfDeletedNotices";
    public static final String NOTIFY_GET_INDIVIDUAL_NOTICE  = "notify/getIndividualNotice";

    // Plan
    public static final String PLAN_CREATE_UPDATE_PLAN  = "plan/createUpdatePlan";
    public static final String PLAN_CREATE_UPDATE_STEP_PLAN  = "plan/createUpdateStepPlan";
    public static final String PLAN_CHAT_MESSAGE_PLAN  = "plan/chatMessagePlan";
    public static final String PLAN_MUTE_CHAT_PLAN  = "plan/muteChatPlan";
    public static final String PLAN_LIST_OF_DELETED_PLANS  = "plan/listOfDeletedPlans";
    public static final String PLAN_LIST_OF_PLANS  = "plan/listOfPlans";
    public static final String PLAN_LIST_OF_STEPS_PLAN  = "plan/listOfStepsPlan";
    public static final String PLAN_LIST_OF_PLAN_PEOPLE  = "plan/listOfPlanPeople";
    public static final String PLAN_LIST_OF_EMPLOYEES_TO_ADD_TO_PLAN  = "plan/listOfEmployeesToAddToPlan";
    public static final String PLAN_COMPLETE_STEP_PLAN  = "plan/completeStepPlan";
    public static final String PLAN_UNDO_COMPLETE_STEP_PLAN  = "plan/undoCompleteStepPlan";
    public static final String PLAN_CLOSE_PLAN  = "plan/closePlan";
    public static final String PLAN_ADD_TO_PLAN  = "plan/addToPlan";
    public static final String PLAN_REMOVE_FROM_PLAN  = "plan/removeFromPlan";
    public static final String PLAN_SET_MESSAGE_READ_COUNT_CHAT_PLAN  = "plan/setMessageReadCountChatPlan";
    public static final String PLAN_GET_INDIVIDUAL_PLAN  = "plan/getIndividualPlan";

    // Principal
    public static final String PRINCIPAL_CREATE_UPDATE_PRINCIPAL_EMPLOYEE_MEDICAL_INFORMATION  = "principal/createUpdatePrincipalEmployeeMedicalInformation";
    public static final String PRINCIPAL_GET_INDIVIDUAL_PRINCIPAL  = "principal/getIndividualPrincipal";
    public static final String PRINCIPAL_LIST_OF_PRINCIPALS  = "principal/listOfPrincipals";
    public static final String PRINCIPAL_SELECT_PRINCIPAL  = "principal/selectPrincipal";
    public static final String PRINCIPAL_LIST_OF_DELETED_PRINCIPALS  = "principal/listOfDeletedPrincipals";

    // Quiz
    public static final String QUIZ_CREATE_UPDATE_QUIZ  = "quiz/createUpdateQuiz";
    public static final String QUIZ_LIST_OF_QUIZ_CATEGORY  = "quiz/listOfQuizCategory";
    public static final String QUIZ_LIST_OF_QUIZ_SUBJECT_CATEGORY  = "quiz/listOfQuizSubjectCategory";
    public static final String QUIZ_LIST_OF_QUIZ_LEADERBOARD  = "quiz/listOfQuizLeaderboard";
    public static final String QUIZ_LIST_OF_DELETED_QUIZZES  = "quiz/listOfDeletedQuizzes";
    public static final String QUIZ_LIST_OF_QUIZ_OVERALL_LEADERBOARD  = "quiz/listOfQuizOverallLeaderboard";
    public static final String QUIZ_LIST_OF_QUIZ_SUBJECT_LEADERBOARD  = "quiz/listOfQuizSubjectLeaderboard";
    public static final String QUIZ_SUBMIT_QUESTION_USED  = "quiz/submitQuestionUsed";
    public static final String QUIZ_SUBMIT_CORRECT_ANSWER  = "quiz/submitCorrectAnswer";
    public static final String QUIZ_SUBMIT_FINAL_SCORE  = "quiz/submitFinalScore";
    public static final String QUIZ_GET_SUBJECT_QUIZ  = "quiz/getSubjectQuiz";
    public static final String QUIZ_GET_CHAPTER_QUIZ  = "quiz/getChapterQuiz";
    public static final String QUIZ_MANAGE_CONTENT_LIST_OF_QUIZZES  = "quiz/manageContentListOfQuizzes";
    public static final String QUIZ_MANAGE_CONTENT_LIST_OF_DELETED_QUIZZES  = "quiz/manageContentListOfDeletedQuizzes";
    public static final String QUIZ_GET_INDIVIDUAL_QUIZ  = "quiz/getIndividualQuiz";
    public static final String QUIZ_LIST_OF_POP_QUIZ_STUDENTS  = "quiz/listOfPopQuizStudents";

    // Request
    public static final String REQUEST_CREATE_UPDATE_PRINCIPAL_REQUEST  = "request/createUpdatePrincipalRequest";
    public static final String REQUEST_REPLY_PRINCIPAL_REQUEST  = "request/replyPrincipalRequest";
    public static final String REQUEST_GET_INDIVIDUAL_PRINCIPAL_REQUEST  = "request/getIndividualPrincipalRequest";
    public static final String REQUEST_LIST_OF_PRINCIPAL_REQUESTS  = "request/listOfPrincipalRequests";
    public static final String REQUEST_CREATE_UPDATE_CLASS_TEACHER_REQUEST  = "request/createUpdateClassTeacherRequest";
    public static final String REQUEST_REPLY_CLASS_TEACHER_REQUEST  = "request/replyClassTeacherRequest";
    public static final String REQUEST_GET_INDIVIDUAL_CLASS_TEACHER_REQUEST  = "request/getIndividualClassTeacherRequest";
    public static final String REQUEST_LIST_OF_CLASS_TEACHER_REQUESTS  = "request/listOfClassTeacherRequests";
    public static final String REQUEST_CREATE_UPDATE_SUPERVISOR_REQUEST  = "request/createUpdateSupervisorRequest";
    public static final String REQUEST_REPLY_SUPERVISOR_REQUEST  = "request/replySupervisorRequest";
    public static final String REQUEST_GET_INDIVIDUAL_SUPERVISOR_REQUEST  = "request/getIndividualSupervisorRequest";
    public static final String REQUEST_LIST_OF_SUPERVISOR_REQUESTS  = "request/listOfSupervisorRequests";
    public static final String REQUEST_LIST_OF_DELETED_PRINCIPAL_REQUESTS  = "request/listOfDeletedPrincipalRequests";
    public static final String REQUEST_LIST_OF_DELETED_CLASS_TEACHER_REQUESTS  = "request/listOfDeletedClassTeacherRequests";

    // Result
    public static final String RESULT_EDIT_EXAM_RESULT  = "result/editExamResult";
    public static final String RESULT_TEACHER_EXAM_COMMENT  = "result/teacherExamComment";
    public static final String RESULT_LIST_OF_RESULTS  = "result/listOfResults";
    public static final String RESULT_LIST_OF_MAIN_EXAM_RESULTS  = "result/listOfMainExamResults";
    public static final String RESULT_LIST_OF_PRACTICE_RESULTS  = "result/listOfPracticeResults";
    public static final String RESULT_LIST_OF_STUDENTS_RESULTS  = "result/listOfStudentsResults";
    public static final String RESULT_LIST_OF_GUEST_SCHOOL_RESULTS  = "result/listOfGuestSchoolResults";
    public static final String RESULT_NOTIFY_RESULT  = "result/notifyResult";
    public static final String RESULT_GET_INDIVIDUAL_PRACTICE_EXAM_RESULT  = "result/getIndividualPracticeExamResult";
    public static final String RESULT_GET_INDIVIDUAL_EXAM_RESULT  = "result/getIndividualExamResult";
    public static final String RESULT_GET_INDIVIDUAL_MAIN_EXAM_RESULT  = "result/getIndividualMainExamResult";
    public static final String RESULT_DOWNLOAD_TEMPLATE_STUDENT_LIST_RESULT  = "result/downloadTemplateStudentListResult";
    public static final String RESULT_UPLOAD_TEMPLATE_STUDENT_LIST_RESULT  = "result/uploadTemplateStudentListResult";
    public static final String RESULT_STUDENT_DOWNLOAD_LIST_OF_RESULTS  = "result/studentDownloadListOfResults";
    public static final String RESULT_DOWNLOAD_LIST_RESULTS  = "result/downloadListResults";

    // Review
    public static final String REVIEW_CREATE_UPDATE_REVIEW  = "review/createUpdateReview";
    public static final String REVIEW_FAV_REVIEW  = "review/favReview";
    public static final String REVIEW_GET_REVIEW  = "review/getReview";
    public static final String REVIEW_LIST_OF_REVIEW_SUBJECTS  = "review/listOfReviewSubjects";
    public static final String REVIEW_LIST_OF_REVIEW_CHAPTERS  = "review/listOfReviewChapters";
    public static final String REVIEW_MANAGE_CONTENT_LIST_OF_REVIEWS  = "review/manageContentListOfReviews";
    public static final String REVIEW_MANAGE_CONTENT_LIST_OF_DELETED_REVIEWS  = "review/manageContentListOfDeletedReviews";
    public static final String REVIEW_GET_INDIVIDUAL_REVIEW  = "review/getIndividualReview";

    // Salary
    public static final String SALARY_CREATE_UPDATE_SALARY  = "salary/createUpdateSalary";
    public static final String SALARY_LIST_OF_SALARIES  = "salary/listOfSalaries";
    public static final String SALARY_LIST_OF_MONTHS_OF_SALARY  = "salary/listOfMonthsOfSalary";
    public static final String SALARY_DOWNLOAD_SALARIES_TEMPLATE  = "salary/downloadSalariesTemplate";
    public static final String SALARY_UPLOAD_SALARIES_TEMPLATE  = "salary/uploadSalariesTemplate";
    public static final String SALARY_NOTIFY_SALARY_SENT  = "salary/notifySalarySent";
    public static final String SALARY_DOWNLOAD_SALARIES  = "salary/downloadSalaries";
    public static final String SALARY_EMPLOYEE_PACKAGE  = "salary/employeePackage";

    // School
    public static final String SCHOOL_CREATE_UPDATE_GUEST_SCHOOL  = "school/createUpdateGuestSchool";
    public static final String SCHOOL_CREATE_UPDATE_PRIME_SCHOOL  = "school/createUpdatePrimeSchool";
    public static final String SCHOOL_LIST_OF_SCHOOLS  = "school/listOfSchools";
    public static final String SCHOOL_CREATE_UPDATE_GUEST_SCHOOL_FOUNDER  = "school/createUpdateGuestSchoolFounder";
    public static final String SCHOOL_FOUNDERS_OF_SCHOOL  = "school/foundersOfSchool";
    public static final String SCHOOL_CREATE_UPDATE_GUEST_SCHOOL_PRINCIPAL  = "school/createUpdateGuestSchoolPrincipal";
    public static final String SCHOOL_PRINCIPALS_OF_SCHOOL  = "school/principalsOfSchool";
    public static final String SCHOOL_CREATE_UPDATE_GUEST_SCHOOL_TEACHER  = "school/createUpdateGuestSchoolTeacher";
    public static final String SCHOOL_TEACHERS_OF_SCHOOL  = "school/teachersOfSchool";
    public static final String SCHOOL_CREATE_UPDATE_GUEST_SCHOOL_STAFF  = "school/createUpdateGuestSchoolStaff";
    public static final String SCHOOL_STAFF_OF_SCHOOL  = "school/staffOfSchool";
    public static final String SCHOOL_CREATE_UPDATE_GUEST_SCHOOL_ALUMNI  = "school/createUpdateGuestSchoolAlumni";
    public static final String SCHOOL_ALUMNI_OF_SCHOOL  = "school/alumniOfSchool";
    public static final String SCHOOL_CREATE_UPDATE_GUEST_SCHOOL_COURSE  = "school/createUpdateGuestSchoolCourse";
    public static final String SCHOOL_COURSE_AND_FEES_OF_SCHOOL  = "school/courseAndFeesOfSchool";
    public static final String SCHOOL_CREATE_UPDATE_GUEST_SCHOOL_CONTACT  = "school/createUpdateGuestSchoolContact";
    public static final String SCHOOL_CONTACTS_OF_SCHOOL  = "school/contactsOfSchool";
    public static final String SCHOOL_LOCATION_OF_SCHOOL  = "school/locationOfSchool";
    public static final String SCHOOL_CREATE_UPDATE_GUEST_SCHOOL_REVIEW  = "school/createUpdateGuestSchoolReview";
    public static final String SCHOOL_DELETE_GUEST_SCHOOL_REVIEW  = "school/deleteGuestSchoolReview";
    public static final String SCHOOL_CAN_LEAVE_GUEST_SCHOOL_REVIEW  = "school/canLeaveGuestSchoolReview";
    public static final String SCHOOL_REVIEWS_OF_SCHOOL  = "school/reviewsOfSchool";
    public static final String SCHOOL_CREATE_UPDATE_GUEST_SCHOOL_GALLERY  = "school/createUpdateGuestSchoolGallery";
    public static final String SCHOOL_GALLERY_OF_SCHOOL  = "school/galleryOfSchool";
    public static final String SCHOOL_CREATE_UPDATE_GUEST_SCHOOL_HOME  = "school/createUpdateGuestSchoolHome";
    public static final String SCHOOL_HOME_OF_SCHOOL  = "school/homeOfSchool";
    public static final String SCHOOL_MANAGE_SCHOOLS_LIST_OF_GUEST_SCHOOLS  = "school/manageSchoolsListOfGuestSchools";
    public static final String SCHOOL_MANAGE_SCHOOLS_LIST_OF_PRIME_SCHOOLS  = "school/manageSchoolsListOfPrimeSchools";
    public static final String SCHOOL_GET_INDIVIDUAL_GUEST_SCHOOL  = "school/getIndividualGuestSchool";
    public static final String SCHOOL_GET_INDIVIDUAL_PRIME_SCHOOL  = "school/getIndividualPrimeSchool";
    public static final String SCHOOL_GET_INDIVIDUAL_GUEST_SCHOOL_COURSE  = "school/getIndividualGuestSchoolCourse";
    public static final String SCHOOL_GET_INDIVIDUAL_GUEST_SCHOOL_FOUNDER  = "school/getIndividualGuestSchoolFounder";
    public static final String SCHOOL_GET_INDIVIDUAL_GUEST_SCHOOL_HOME  = "school/getIndividualGuestSchoolHome";
    public static final String SCHOOL_GET_INDIVIDUAL_GUEST_SCHOOL_IMAGE  = "school/getIndividualGuestSchoolImage";
    public static final String SCHOOL_GET_INDIVIDUAL_GUEST_SCHOOL_REVIEW  = "school/getIndividualGuestSchoolReview";
    public static final String SCHOOL_GET_INDIVIDUAL_GUEST_SCHOOL_CONTACT  = "school/getIndividualGuestSchoolContact";
    public static final String SCHOOL_SELECT_GUEST_SCHOOL  = "school/selectGuestSchool";
    public static final String SCHOOL_SELECT_PRIME_SCHOOL  = "school/selectPrimeSchool";
    public static final String SCHOOL_SELECT_PRIME_SCHOOL_OFFERED_COURSES  = "school/selectPrimeSchoolOfferedCourses";

    // School Admin
    public static final String SCHOOL_ADMIN_CREATE_UPDATE_SCHOOL_ADMIN  = "schoolAdmin/createUpdateSchoolAdmin";
    public static final String SCHOOL_ADMIN_GET_INDIVIDUAL_SCHOOL_ADMIN  = "schoolAdmin/getIndividualSchoolAdmin";
    public static final String SCHOOL_ADMIN_LIST_OF_DELETED_SCHOOL_ADMINS  = "schoolAdmin/listOfDeletedSchoolAdmins";
    public static final String SCHOOL_ADMIN_LIST_OF_SCHOOL_ADMINS  = "schoolAdmin/listOfSchoolAdmins";

    // School Bus
    public static final String SCHOOL_BUS_LIST_OF_SCHOOL_BUSES  = "schoolBus/listOfSchoolBuses";
    public static final String SCHOOL_BUS_LIST_OF_SCHOOL_BUS_DRIVERS  = "schoolBus/listOfSchoolBusDrivers";
    public static final String SCHOOL_BUS_LIST_OF_SCHOOL_BUS_STUDENTS  = "schoolBus/listOfSchoolBusStudents";
    public static final String SCHOOL_BUS_CREATE_UPDATE_SCHOOL_BUS  = "schoolBus/createUpdateSchoolBus";
    public static final String SCHOOL_BUS_ADD_REMOVE_SCHOOL_BUS_SCHOOL_DRIVER  = "schoolBus/addRemoveSchoolBusSchoolDriver";
    public static final String SCHOOL_BUS_ADD_REMOVE_SCHOOL_BUS_STUDENT  = "schoolBus/addRemoveSchoolBusStudent";
    public static final String SCHOOL_BUS_MY_SCHOOL_BUS  = "schoolBus/mySchoolBus";
    public static final String SCHOOL_BUS_GET_INDIVIDUAL_SCHOOL_BUS  = "schoolBus/getIndividualSchoolBus";
    public static final String SCHOOL_BUS_SELECT_SCHOOL_BUS  = "schoolBus/selectSchoolBus";

    // Session
    public static final String SESSION_UPDATE_SESSION  = "session/updateSession";
    public static final String SESSION_GET_INDIVIDUAL_SESSION  = "session/getIndividualSession";
    public static final String SESSION_LIST_OF_SESSIONS  = "session/listOfSessions"; // Lecture
    public static final String SESSION_LIST_OF_PREVIOUS_SESSIONS  = "session/listOfPreviousSessions"; // Sessions
    public static final String SESSION_LIST_OF_DELETED_PREVIOUS_SESSIONS  = "session/listOfDeletedPreviousSessions";
    public static final String SESSION_LIST_OF_DELETED_SESSIONS  = "session/listOfDeletedSessions";
    public static final String SESSION_MESSAGE_CHAT_SESSION  = "session/messageChatSession";
    public static final String SESSION_MUTE_CHAT_SESSION  = "session/muteChatSession";
    public static final String SESSION_I_AM_IN_THIS_SESSION_CHAT  = "session/iAmInThisSessionChat";
    public static final String SESSION_SELECT_SESSION  = "session/selectSession";
    public static final String SESSION_PLANNER_SESSION  = "session/sessionPlanner";
    public static final String SESSION_START_VIDEO_LECTURE  = "session/sessionStartStopVideoLecture";
    public static final String SESSION_START_VIDEO_LECTURE_QUIZ  = "session/sessionStartStopVideoLectureQuiz"; /*TODO Pending*/

    // Settings
    public static final String SETTINGS_LIST_OF_SETTINGS  = "settings/listOfSettings";
    public static final String SETTINGS_CHANGE_SETTING  = "settings/changeSetting";

    // Staff
    public static final String STAFF_CREATE_UPDATE_STAFF_EMPLOYEE_MEDICAL_INFORMATION  = "staff/createUpdateStaffEmployeeMedicalInformation";
    public static final String STAFF_GET_INDIVIDUAL_STAFF  = "staff/getIndividualStaff";
    public static final String STAFF_LIST_OF_STAFF  = "staff/listOfStaff";
    public static final String STAFF_SELECT_STAFF  = "staff/selectStaff";
    public static final String STAFF_LIST_OF_DELETED_STAFF  = "staff/listOfDeletedStaff";

    // Stream
    public static final String STREAM_CREATE_UPDATE_STREAM  = "stream/createUpdateStream";
    public static final String STREAM_APP_STRUCTURE_LIST_OF_STREAMS  = "stream/appStructureListOfStreams";
    public static final String STREAM_APP_STRUCTURE_LIST_OF_DELETED_STREAMS  = "stream/appStructureListOfDeletedStreams";
    public static final String STREAM_GET_INDIVIDUAL_STREAM  = "stream/getIndividualStream";// STREAM_SELECT_STREAM
    public static final String STREAM_SELECT_STREAM  = "stream/selectStream";

    // Student
    public static final String STUDENT_CREATE_UPDATE_STUDENT  = "student/createUpdateStudent";
    public static final String STUDENT_CREATE_UPDATE_STUDENT_GUARDIAN_MEDICAL_INFORMATION  = "student/createUpdateStudentGuardianMedicalInformation";
    public static final String STUDENT_LIST_OF_PRIME_STUDENTS  = "student/listOfPrimeStudents";
    public static final String STUDENT_LIST_OF_STUDENTS  = "student/listOfStudents";
    public static final String STUDENT_LIST_OF_DELETED_STUDENTS  = "student/listOfDeletedStudents";
    public static final String STUDENT_GET_INDIVIDUAL_STUDENT  = "student/getIndividualStudent";
    public static final String STUDENT_TIMETABLE_AND_ATTENDANCE_STUDENT  = "student/timetableAndAttendanceStudent";
    public static final String STUDENT_EXAMS_AND_RESULTS_STUDENT  = "student/examsAndResultsStudent";
    public static final String STUDENT_SELECT_STUDENT  = "student/selectStudent";
    public static final String STUDENT_MY_PARENTS  = "student/myParents";
    public static final String STUDENT_DOWNLOAD_LIST_OF_SCHOOL_STUDENTS  = "student/downloadListOfStudents";
    public static final String STUDENT_LIST_OF_MY_FRIENDS_AND_TEACHERS  = "student/listOfMyFriendsAndTeachers";

    // Subjects
    public static final String SUBJECTS_CREATE_UPDATE_SUBJECT  = "subjects/createUpdateSubject";
    public static final String SUBJECTS_GET_INDIVIDUAL_SUBJECT  = "subjects/getIndividualSubject";
    public static final String SUBJECTS_LIST_OF_SUBJECTS  = "subjects/listOfSubjects";
    public static final String SUBJECTS_LIST_OF_DELETED_SUBJECTS  = "subjects/listOfDeletedSubjects";
    public static final String SUBJECTS_APP_STRUCTURE_LIST_OF_SUBJECTS  = "subjects/appStructureListOfSubjects";
    public static final String SUBJECTS_APP_STRUCTURE_LIST_OF_DELETED_SUBJECTS  = "subjects/appStructureListOfDeletedSubjects";
    public static final String SUBJECTS_SELECT_SUBJECT  = "subjects/selectSubject";
    public static final String SUBJECTS_LIST_OF_STUDENT_SUBJECTS  = "subjects/listOfStudentSubjects";
    public static final String SUBJECTS_ADD_REMOVE_STUDENT_SUBJECT  = "subjects/addRemoveStudentSubject";
    public static final String SUBJECTS_LIST_OF_SUBJECTS_DIVISIONS  = "subjects/listOfSubjectsDivisions";

    // Subscription
    public static final String SUBSCRIPTION_CREATE_UPDATE_SUBSCRIPTION_PLAN  = "subscription/createUpdateSubscriptionPlan";
    public static final String SUBSCRIPTION_CREATE_UPDATE_SUBSCRIPTION_CLIENT  = "subscription/createUpdateSubscriptionClient";
    public static final String SUBSCRIPTION_CREATE_UPDATE_SUBSCRIPTION_BILL  = "subscription/createUpdateSubscriptionBill";
    public static final String SUBSCRIPTION_LIST_OF_SUBSCRIPTION_CLIENTS  = "subscription/listOfSubscriptionClients";
    public static final String SUBSCRIPTION_LIST_OF_SUBSCRIPTION_BILLS  = "subscription/listOfSubscriptionBills";
    public static final String SUBSCRIPTION_LIST_OF_SUBSCRIPTION_PLANS  = "subscription/listOfSubscriptionPlans";
    public static final String SUBSCRIPTION_COLLECT_MAKE_PAYMENT_BILL_SUBSCRIPTION  = "subscription/collectMakePaymentBillSubscription";
    public static final String SUBSCRIPTION_ACTIVATE_DEACTIVATE_CLIENT_SCHOOL  = "subscription/activateDeactivateClientSchool";
    public static final String SUBSCRIPTION_GET_INDIVIDUAL_SUBSCRIPTION_BILL  = "subscription/getIndividualSubscriptionBill";
    public static final String SUBSCRIPTION_GET_INDIVIDUAL_SUBSCRIPTION_PLAN  = "subscription/getIndividualSubscriptionPlan";
    public static final String SUBSCRIPTION_GET_INDIVIDUAL_SUBSCRIPTION_CLIENT  = "subscription/getIndividualSubscriptionClient";
    public static final String SUBSCRIPTION_SELECT_SUBSCRIPTION_PLAN  = "subscription/selectSubscriptionPlan";
    public static final String SUBSCRIPTION_SELECT_SUBSCRIPTION_CLIENT  = "subscription/selectSubscriptionClient";
    public static final String SUBSCRIPTION_CURRENT_PLAN_BILL  = "subscription/currentPlanBill";
    public static final String SUBSCRIPTION_DASHBOARD  = "subscription/dashboard";
    public static final String SUBSCRIPTION_OVERVIEW  = "subscription/overview";
    public static final String SUBSCRIPTION_ADD_TO_SIZE_OF_FIREBASE_STORAGE  = "subscription/addToSizeOfFirebaseStorage";
    public static final String SUBSCRIPTION_PULL_NOTIFICATION_HAND_BREAK  = "subscription/pullNotificationHandBreak";
    public static final String SUBSCRIPTION_CREATE_UPDATE_CLIENT_NOTE  = "subscription/createUpdateClientNote";
    public static final String SUBSCRIPTION_LIST_OF_CLIENT_NOTES  = "subscription/listOfClientNotes";
    public static final String SUBSCRIPTION_LIST_OF_CLIENT_REMINDER_NOTES  = "subscription/listOfClientReminderNotes";

    // Teacher
    public static final String TEACHER_CREATE_UPDATE_TEACHER_EMPLOYEE_MEDICAL_INFORMATION  = "teacher/createUpdateTeacherEmployeeMedicalInformation";
    public static final String TEACHER_GET_INDIVIDUAL_TEACHER  = "teacher/getIndividualTeacher";
    public static final String TEACHER_LIST_OF_TEACHERS  = "teacher/listOfTeachers";
    public static final String TEACHER_LIST_OF_DELETED_TEACHERS  = "teacher/listOfDeletedTeachers";
    public static final String TEACHER_ADD_REMOVE_SUBJECT_TEACHER  = "teacher/addRemoveSubjectTeacher";
    public static final String TEACHER_ADD_REMOVE_SCHOOL_DIV_SUBJECT_TEACHER  = "teacher/addRemoveSchoolDivSubjectTeacher";
    public static final String TEACHER_ADD_REMOVE_SCHOOL_CLASS_TEACHER  = "teacher/addRemoveSchoolClassTeacher";
    public static final String TEACHER_SELECT_TEACHER  = "teacher/selectTeacher";
    public static final String TEACHER_LIST_OF_TEACHER_SUBJECTS  = "teacher/listOfTeacherSubjects";
    public static final String TEACHER_LIST_OF_TEACHER_CLASSES  = "teacher/listOfTeacherClasses";
    public static final String TEACHER_LIST_OF_TEACHER_SCHOOL_DIV_SUBJECTS  = "teacher/listOfTeacherSchoolDivSubjects";
    public static final String TEACHER_TIMETABLE_AND_ATTENDANCE_TEACHER  = "teacher/timetableAndAttendanceTeacher";
    public static final String TEACHER_MY_CLASS = "teacher/myClass";

    // Timetable
    public static final String TIMETABLE_CREATE_UPDATE_DAILY_TIMETABLE  = "timetable/createUpdateDailyTimetable";
    public static final String TIMETABLE_CREATE_UPDATE_TEMPLATE_TIMETABLE  = "timetable/createUpdateTemplateTimetable";
    public static final String TIMETABLE_TODAY_TIMETABLE  = "timetable/todayTimetable";
    public static final String TIMETABLE_LIST_OF_UPCOMING_TIMETABLE  = "timetable/listOfUpcomingTimetable";
    public static final String TIMETABLE_LIST_OF_TEMPLATE_TIMETABLE  = "timetable/listOfTemplateTimetable";
    public static final String TIMETABLE_LIST_OF_DAY_TIMETABLE  = "timetable/listOfDayTimetable";
    public static final String TIMETABLE_GET_INDIVIDUAL_TIMETABLE_TEMPLATE = "timetable/getIndividualTimetableTemplate";
    public static final String TIMETABLE_GET_INDIVIDUAL_TIMETABLE_DAILY = "timetable/getIndividualTimetableDaily";

    // Trustee
    public static final String TRUSTEE_CREATE_UPDATE_TRUSTEE  = "trustee/createUpdateTrustee";
    public static final String TRUSTEE_GET_INDIVIDUAL_TRUSTEE  = "trustee/getIndividualTrustee";
    public static final String TRUSTEE_LIST_OF_TRUSTEES  = "trustee/listOfTrustees";
    public static final String TRUSTEE_LIST_OF_DELETED_TRUSTEES  = "trustee/listOfDeletedTrustees";

    // Users
    public static final String USERS_CREATE_UPDATE_USER  = "users/createUpdateUser";
    public static final String USERS_CREATE_UPDATE_MAIN_USER  = "users/createUpdateMainUser";
    public static final String USERS_LIST_OF_USERS  = "users/listOfUsers";
    public static final String USERS_LIST_OF_BLOCKED_USERS  = "users/listOfBlockedUsers";
    public static final String USERS_LIST_OF_PRIME_USERS  = "users/listOfPrimeUsers";
    public static final String USERS_LIST_OF_PRIME_MAIN_USERS  = "users/listOfPrimeMainUsers";
    public static final String USERS_API_LOG_LIST  = "users/apiLogList";
    public static final String USERS_SET_RESET_USER_ONLINE  = "users/setResetUserOnline";
    public static final String USERS_UPDATE_USER_PHONE_NUMBER  = "users/updateUserPhoneNumber";
    public static final String USERS_SELECT_PRIME_MAIN  = "users/selectPrimeMainUser";

    public static final String USERS_API_PERFORMANCE  = "users/apiPerformance";
    public static final String USERS_API_HEALTH  = "users/apiHealth";
    public static final String USERS_API_STATS  = "users/apiStats";
    public static final String USERS_UPDATE_USER_STATUS_AND_IMAGES  = "users/updateUserStatusAndImages";

    // Vacancy
    public static final String VACANCY_CREATE_UPDATE_VACANCY  = "vacancy/createUpdateVacancy";
    public static final String VACANCY_GET_INDIVIDUAL_VACANCY  = "vacancy/getIndividualVacancy";
    public static final String VACANCY_CLOSE_VACANCY  = "vacancy/closeVacancy";
    public static final String VACANCY_LIST_OF_DELETED_VACANCIES  = "vacancy/listOfDeletedVacancies";
    public static final String VACANCY_LIST_OF_VACANCIES  = "vacancy/listOfVacancies";
    public static final String VACANCY_LIST_OF_POST_VACANCIES  = "vacancy/listOfPostVacancies";
    public static final String VACANCY_LIST_OF_REPLIES_VACANCIES  = "vacancy/listOfRepliesVacancies";
    public static final String VACANCY_LIST_OF_SHORTLISTED_VACANCIES  = "vacancy/listOfShortlistedVacancies";
    public static final String VACANCY_LIST_OF_MESSAGES_VACANCIES  = "vacancy/listOfMessagesVacancies";
    public static final String VACANCY_MESSAGE_CHAT_VACANCY  = "vacancy/messageChatVacancy";
    public static final String VACANCY_MUTE_CHAT_VACANCY  = "vacancy/muteChatVacancy";
    public static final String VACANCY_LIST_OF_MY_VACANCY_APPLICATIONS  = "vacancy/listOfMyVacancyApplications";
    public static final String VACANCY_LIST_OF_MY_VACANCY_MESSAGES  = "vacancy/listOfMyVacancyMessages";
    public static final String VACANCY_REJECT_CANDIDATE  = "vacancy/rejectCandidate";
    public static final String VACANCY_SHORTLIST_CANDIDATE  = "vacancy/shortlistCandidate";
    public static final String VACANCY_VIEW_CANDIDATE_REVIEW  = "vacancy/viewCandidateReviews";
    public static final String VACANCY_LIST_OF_CANDIDATE_REVIEWS_LEFT_BY_YOU  = "vacancy/listOfCandidateReviewsLeftByYou";
    public static final String VACANCY_APPROVE_CANDIDATE  = "vacancy/approveCandidate";
    public static final String VACANCY_DECLINE_CANDIDATE  = "vacancy/declineCandidate";
    public static final String VACANCY_INTERVIEW_CANDIDATE  = "vacancy/interviewCandidate";
    public static final String VACANCY_LEAVE_GUEST_TEACHER_REVIEW  = "vacancy/leaveGuestTeacherReview";
    public static final String VACANCY_APPLY_VACANCY  = "vacancy/applyVacancy";
    public static final String VACANCY_CANCEL_APPLICATION  = "vacancy/cancelApplication";
    public static final String VACANCY_APPLY_VACANCY_AFTER_SUBJECT_CREATION  = "vacancy/applyVacancyAfterSubjectCreation";

    public static final String VACANCY_ADD_SUBJECT_GUEST_TEACHER  = "vacancy/addSubjectGuestTeacher";
    public static final String VACANCY_REMOVE_SUBJECT_GUEST_TEACHER  = "vacancy/removeSubjectGuestTeacher";
    public static final String VACANCY_LIST_OF_SUBJECTS_GUEST_TEACHER  = "vacancy/listOfSubjectsGuestTeacher";
    public static final String VACANCY_MANAGE_VACANCIES_LIST_OF_GUEST_PARENT  = "vacancy/manageVacanciesListOfGuestParent";
    public static final String VACANCY_MANAGE_VACANCIES_LIST_OF_GUEST_SCHOOL  = "vacancy/manageVacanciesListOfGuestSchool";
    public static final String VACANCY_MANAGE_VACANCIES_LIST_OF_PRIME_SCHOOL  = "vacancy/manageVacanciesListOfPrimeSchool";
    public static final String VACANCY_MANAGE_VACANCIES_LIST_OF_PRIME_STUDENT  = "vacancy/manageVacanciesListOfPrimeStudent";
    public static final String VACANCY_MANAGE_VACANCIES_LIST_OF_PRIME_GUARDIAN  = "vacancy/manageVacanciesListOfPrimeGuardian";
    public static final String VACANCY_I_AM_IN_THIS_VACANCY_MESSAGE  = "vacancy/iAmInThisVacancyMessage";

    public static final String VACANCY_LIST_OF_GUEST_TEACHER_REVIEWS  = "vacancy/listOfGuestTeacherReviews";

    public static final String VACANCY_GET_INDIVIDUAL_GUEST_TEACHER_SUBJECT  = "vacancy/getIndividualGuestTeacherSubject";
    public static final String VACANCY_GET_INDIVIDUAL_GUEST_TEACHER_REVIEW  = "vacancy/getIndividualGuestTeacherReview";

    public static final String VACANCY_CREATE_UPDATE_VACANCY_JOB_PROFILE  = "vacancy/createUpdateJobProfile";
    public static final String VACANCY_GET_INDIVIDUAL_JOB_PROFILE  = "vacancy/getIndividualJobProfile";
    public static final String VACANCY_HAS_RESUME  = "vacancy/hasResume";
    public static final String VACANCY_RESUME_LINK  = "vacancy/resumeLink";

    // Registration
    public static final String REGISTRATION_STAGE_1 = "registration/stage1";
    public static final String REGISTRATION_STAGE_2 = "registration/stage2";
    public static final String REGISTRATION_STAGE_3  = "registration/stage3";
    public static final String REGISTRATION_STAGE_4  = "registration/stage4";


    public static final String REGISTRATION_OTP_IS_VERIFIED = "registration/otpIsVerified";

    public static final String REGISTRATION_GENERATE_TEST_API_TOKEN  = "registration/generateTestApiToken";
    public static final String REGISTRATION_VERIFY_TEST_API_TOKEN  = "registration/verifyTestApiToken";
    public static final String REGISTRATION_BLOCK_UN_BLOCK_USER  = "registration/blockUnBlockUser";

    // Update Token
    public static final String UPDATE_TOKEN  = "updateToken";

}
