package in.thinktek.aayaa.model;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class LocateStudentListOutsideModel {
    @SerializedName("locate_student_list_id")
    private final int locateStudentListId;
    @SerializedName("locate_student_name")
    private final String locateStudentName;
    @SerializedName("locate_student_distance")
    private final String locateStudentDistance;
    @SerializedName("locate_student_latitude")
    private final double locateStudentLatitude;
    @SerializedName("locate_student_longitude")
    private final double locateStudentLongitude;
    @SerializedName("locate_student_in_school")
    private final int locateStudentInSchool;
    @SerializedName("locate_student_account_type")
    private final String locateStudentAccountType;
    @SerializedName("locate_student_division_abb")
    private final String locateStudentDivisionAbb;
    @SerializedName("locate_student_expected")
    private final int locateStudentExpected;
    @SerializedName("locate_student_number_of_lectures")
    private final int locateStudentNumberOfLectures;
    @SerializedName("locate_student_profile_pic")
    private final String locateStudentProfilePic;
    @SerializedName("locate_student_lecture_attendance_1")
    private final String locateStudentLectureAttendance1;
    @SerializedName("locate_student_lecture_attendance_2")
    private final String locateStudentLectureAttendance2;
    @SerializedName("locate_student_lecture_attendance_3")
    private final String locateStudentLectureAttendance3;
    @SerializedName("locate_student_lecture_attendance_4")
    private final String locateStudentLectureAttendance4;
    @SerializedName("locate_student_lecture_attendance_5")
    private final String locateStudentLectureAttendance5;
    @SerializedName("locate_student_lecture_attendance_6")
    private final String locateStudentLectureAttendance6;
    @SerializedName("locate_student_lecture_attendance_7")
    private final String locateStudentLectureAttendance7;
    @SerializedName("locate_student_lecture_attendance_8")
    private final String locateStudentLectureAttendance8;
    @SerializedName("locate_student_lecture_attendance_9")
    private final String locateStudentLectureAttendance9;
    @SerializedName("locate_student_lecture_attendance_10")
    private final String locateStudentLectureAttendance10;
    @SerializedName("locate_student_number_of_guardians")
    private final int locateStudentNumberOfGuardians;
    @SerializedName("locate_student_guardian_id_1")
    private final int locateStudentGuardianId1;
    @SerializedName("locate_student_guardian_id_2")
    private final int locateStudentGuardianId2;
    @SerializedName("locate_student_guardian_id_3")
    private final int locateStudentGuardianId3;
    @SerializedName("locate_student_guardian_id_4")
    private final int locateStudentGuardianId4;
    @SerializedName("locate_student_guardian_name_1")
    private final String locateStudentGuardianName1;
    @SerializedName("locate_student_guardian_profile_pic_1")
    private final String locateStudentGuardianProfilePic1;
    @SerializedName("locate_student_guardian_name_2")
    private final String locateStudentGuardianName2;
    @SerializedName("locate_student_guardian_profile_pic_2")
    private final String locateStudentGuardianProfilePic2;
    @SerializedName("locate_student_guardian_name_3")
    private final String locateStudentGuardianName3;
    @SerializedName("locate_student_guardian_profile_pic_3")
    private final String locateStudentGuardianProfilePic3;
    @SerializedName("locate_student_guardian_name_4")
    private final String locateStudentGuardianName4;
    @SerializedName("locate_student_guardian_profile_pic_4")
    private final String locateStudentGuardianProfilePic4;
    @SerializedName("locate_student_header_type")
    private final String locateStudentHeaderType;

    public LocateStudentListOutsideModel(int locate_student_list_id, String locate_student_name, String locate_student_distance, double locate_student_latitude, double locate_student_longitude, int locate_student_in_school, String locate_student_account_type,
                                         String locate_student_division_abb, int locate_student_expected, String locate_student_profile_pic, int locate_student_number_of_lectures,
                                         String locate_student_lecture_attendance_1, String locate_student_lecture_attendance_2, String locate_student_lecture_attendance_3,
                                         String locate_student_lecture_attendance_4, String locate_student_lecture_attendance_5, String locate_student_lecture_attendance_6,
                                         String locate_student_lecture_attendance_7, String locate_student_lecture_attendance_8, String locate_student_lecture_attendance_9,
                                         String locate_student_lecture_attendance_10, int locate_student_number_of_guardians, int locate_student_guardian_id_1, int locate_student_guardian_id_2,
                                         int locate_student_guardian_id_3, int locate_student_guardian_id_4, String locate_student_guardian_name_1, String locate_student_guardian_profile_pic_1,
                                         String locate_student_guardian_name_2, String locate_student_guardian_profile_pic_2, String locate_student_guardian_name_3,
                                         String locate_student_guardian_profile_pic_3, String locate_student_guardian_name_4, String locate_student_guardian_profile_pic_4,
                                         String locate_student_header_type) {

        locateStudentListId = locate_student_list_id;
        locateStudentName = locate_student_name;
        locateStudentDistance = locate_student_distance;
        locateStudentLatitude = locate_student_latitude;
        locateStudentLongitude = locate_student_longitude;
        locateStudentInSchool = locate_student_in_school;
        locateStudentAccountType = locate_student_account_type;
        locateStudentExpected = locate_student_expected;
        locateStudentDivisionAbb = locate_student_division_abb;
        locateStudentNumberOfLectures = locate_student_number_of_lectures;
        locateStudentProfilePic = locate_student_profile_pic;
        locateStudentLectureAttendance1 = locate_student_lecture_attendance_1;
        locateStudentLectureAttendance2 = locate_student_lecture_attendance_2;
        locateStudentLectureAttendance3 = locate_student_lecture_attendance_3;
        locateStudentLectureAttendance4 = locate_student_lecture_attendance_4;
        locateStudentLectureAttendance5 = locate_student_lecture_attendance_5;
        locateStudentLectureAttendance6 = locate_student_lecture_attendance_6;
        locateStudentLectureAttendance7 = locate_student_lecture_attendance_7;
        locateStudentLectureAttendance8 = locate_student_lecture_attendance_8;
        locateStudentLectureAttendance9 = locate_student_lecture_attendance_9;
        locateStudentLectureAttendance10 = locate_student_lecture_attendance_10;
        locateStudentNumberOfGuardians = locate_student_number_of_guardians;
        locateStudentGuardianId1 = locate_student_guardian_id_1;
        locateStudentGuardianId2 = locate_student_guardian_id_2;
        locateStudentGuardianId3 = locate_student_guardian_id_3;
        locateStudentGuardianId4 = locate_student_guardian_id_4;
        locateStudentGuardianName1 = locate_student_guardian_name_1;
        locateStudentGuardianProfilePic1 = locate_student_guardian_profile_pic_1;
        locateStudentGuardianName2 = locate_student_guardian_name_2;
        locateStudentGuardianProfilePic2 = locate_student_guardian_profile_pic_2;
        locateStudentGuardianName3 = locate_student_guardian_name_3;
        locateStudentGuardianProfilePic3 = locate_student_guardian_profile_pic_3;
        locateStudentGuardianName4 = locate_student_guardian_name_4;
        locateStudentGuardianProfilePic4 = locate_student_guardian_profile_pic_4;
        locateStudentHeaderType = locate_student_header_type;
    }

    public int getLocateStudentListId() {
        return locateStudentListId;
    }

    public String getLocateStudentName() {
        return locateStudentName;
    }

    public String getLocateStudentDistance() {
        return locateStudentDistance;
    }

    public double getLocateStudentLatitude() {
        return locateStudentLatitude;
    }

    public double getLocateStudentLongitude() {
        return locateStudentLongitude;
    }

    public int getLocateStudentInSchool() {
        return locateStudentInSchool;
    }

    public String getLocateStudentAccountType() {
        return locateStudentAccountType;
    }

    public String getLocateStudentDivisionAbb() {
        return locateStudentDivisionAbb;
    }

    public int getLocateStudentExpected() {
        return locateStudentExpected;
    }

    public int getLocateStudentNumberOfLectures() {
        return locateStudentNumberOfLectures;
    }

    public String getLocateStudentProfilePic() {
        return locateStudentProfilePic;
    }

    public String getLocateStudentLectureAttendance1() {
        return locateStudentLectureAttendance1;
    }

    public String getLocateStudentLectureAttendance2() {
        return locateStudentLectureAttendance2;
    }

    public String getLocateStudentLectureAttendance3() {
        return locateStudentLectureAttendance3;
    }

    public String getLocateStudentLectureAttendance4() {
        return locateStudentLectureAttendance4;
    }

    public String getLocateStudentLectureAttendance5() {
        return locateStudentLectureAttendance5;
    }

    public String getLocateStudentLectureAttendance6() {
        return locateStudentLectureAttendance6;
    }

    public String getLocateStudentLectureAttendance7() {
        return locateStudentLectureAttendance7;
    }

    public String getLocateStudentLectureAttendance8() {
        return locateStudentLectureAttendance8;
    }

    public String getLocateStudentLectureAttendance9() {
        return locateStudentLectureAttendance9;
    }

    public String getLocateStudentLectureAttendance10() {
        return locateStudentLectureAttendance10;
    }

    public int getLocateStudentNumberOfGuardians() {
        return locateStudentNumberOfGuardians;
    }

    public int getLocateStudentGuardianId1() {
        return locateStudentGuardianId1;
    }

    public int getLocateStudentGuardianId2() {
        return locateStudentGuardianId2;
    }

    public int getLocateStudentGuardianId3() {
        return locateStudentGuardianId3;
    }

    public int getLocateStudentGuardianId4() {
        return locateStudentGuardianId4;
    }

    public String getLocateStudentGuardianName1() {
        return locateStudentGuardianName1;
    }

    public String getLocateStudentGuardianProfilePic1() {
        return locateStudentGuardianProfilePic1;
    }

    public String getLocateStudentGuardianName2() {
        return locateStudentGuardianName2;
    }

    public String getLocateStudentGuardianProfilePic2() {
        return locateStudentGuardianProfilePic2;
    }

    public String getLocateStudentGuardianName3() {
        return locateStudentGuardianName3;
    }

    public String getLocateStudentGuardianProfilePic3() {
        return locateStudentGuardianProfilePic3;
    }

    public String getLocateStudentGuardianName4() {
        return locateStudentGuardianName4;
    }

    public String getLocateStudentGuardianProfilePic4() {
        return locateStudentGuardianProfilePic4;
    }

    public String getLocateStudentHeaderType() {
        return locateStudentHeaderType;
    }
}
