package in.thinktek.aayaa.tools;

import in.thinktek.aayaa.R;

/**
 * Created by shamik on 06-07-2016.
 */

public class CircleProvider {

    public static int ColorPrimary(String userAccountType) {
        switch (userAccountType) {
            case "Student":
            case "MaleStudent":
            case "MaleStudentSr":
                return R.drawable.circle_primary_color_male_student;
            case "FemaleStudent":
            case "FemaleStudentSr":
                return R.drawable.circle_primary_color_female_student;
            case "Teacher":
            case "TeacherTypeA":
            case "TeacherTypeB":
                return R.drawable.circle_primary_color_teacher;
            case "Guardian":
            case "GuardianTypeA":
            case "GuardianTypeB":
                return R.drawable.circle_primary_color_guardian;
            case "Staff":
            case "StaffTypeA":
            case "StaffTypeB":
            case "StaffTypeC":
            case "StaffTypeD":
                return R.drawable.circle_primary_color_staff;
            case "Principal":
                return R.drawable.circle_primary_color_principal;
            case "ExStudent":
            case "ExStudentMale":
            case "ExStudentFemale":
                return R.drawable.circle_primary_color_ex_student;
            case "Guest":
                return R.drawable.circle_primary_color_guest;
            case "SchoolAdmin":
                return R.drawable.circle_primary_color_school_admin;
            case "Main":
                return R.drawable.circle_primary_color_main;
            case "Trustee":
                return R.drawable.circle_primary_color_trustee;
            default:
                return R.drawable.circle_primary_color_male_student;
        }
    }

    public static int ColorDark(String userAccountType) {
        switch (userAccountType) {
            case "Student":
            case "MaleStudent":
            case "MaleStudentSr":
                return R.drawable.circle_primary_dark_color_male_student;
            case "FemaleStudent":
            case "FemaleStudentSr":
                return R.drawable.circle_primary_dark_color_female_student;
            case "Teacher":
            case "TeacherTypeA":
            case "TeacherTypeB":
                return R.drawable.circle_primary_dark_color_teacher;
            case "Guardian":
            case "GuardianTypeA":
            case "GuardianTypeB":
                return R.drawable.circle_primary_dark_color_guardian;
            case "Staff":
            case "StaffTypeA":
            case "StaffTypeB":
            case "StaffTypeC":
            case "StaffTypeD":
                return R.drawable.circle_primary_dark_color_staff;
            case "Principal":
                return R.drawable.circle_primary_dark_color_principal;
            case "ExStudent":
            case "ExStudentMale":
            case "ExStudentFemale":
                return R.drawable.circle_primary_dark_color_ex_student;
            case "Guest":
                return R.drawable.circle_primary_dark_color_guest;
            case "SchoolAdmin":
                return R.drawable.circle_primary_dark_color_school_admin;
            case "Main":
                return R.drawable.circle_primary_dark_color_main;
            case "Trustee":
                return R.drawable.circle_primary_dark_color_trustee;
            default:
                return R.drawable.circle_primary_dark_color_male_student;
        }
    }

    public static int BubbleChat(String userAccountType) {
        switch (userAccountType) {
            case "Student":
            case "MaleStudent":
            case "MaleStudentSr":
                return R.drawable.bg_bubble_chat_male_student;
            case "FemaleStudent":
            case "FemaleStudentSr":
                return R.drawable.bg_bubble_chat_female_student;
            case "Teacher":
            case "TeacherTypeA":
            case "TeacherTypeB":
                return R.drawable.bg_bubble_chat_teacher;
            case "Guardian":
            case "GuardianTypeA":
            case "GuardianTypeB":
                return R.drawable.bg_bubble_chat_guardian;
            case "Staff":
            case "StaffTypeA":
            case "StaffTypeB":
            case "StaffTypeC":
            case "StaffTypeD":
                return R.drawable.bg_bubble_chat_staff;
            case "Principal":
                return R.drawable.bg_bubble_chat_principal;
            case "ExStudent":
            case "ExStudentMale":
                return R.drawable.bg_bubble_chat_male_ex_student;
            case "ExStudentFemale":
                return R.drawable.bg_bubble_chat_female_ex_student;
            case "Guest":
                return R.drawable.bg_bubble_chat_guest;
            case "SchoolAdmin":
                return R.drawable.bg_bubble_chat_school_admin;
            case "Main":
                return R.drawable.bg_bubble_chat_main;
            case "Trustee":
                return R.drawable.bg_bubble_chat_trustee;
            default:
                return R.drawable.bg_bubble_chat_male_student;
        }
    }

    public static int BubbleTyping(String userAccountType) {
        switch (userAccountType) {
            case "Student":
            case "MaleStudent":
            case "MaleStudentSr":
                return R.drawable.bg_bubble_is_typing_male_student;
            case "FemaleStudent":
            case "FemaleStudentSr":
                return R.drawable.bg_bubble_is_typing_female_student;
            case "Teacher":
            case "TeacherTypeA":
            case "TeacherTypeB":
                return R.drawable.bg_bubble_is_typing_teacher;
            case "Guardian":
            case "GuardianTypeA":
            case "GuardianTypeB":
                return R.drawable.bg_bubble_is_typing_guardian;
            case "Staff":
            case "StaffTypeA":
            case "StaffTypeB":
            case "StaffTypeC":
            case "StaffTypeD":
                return R.drawable.bg_bubble_is_typing_staff;
            case "Principal":
                return R.drawable.bg_bubble_is_typing_principal;
            case "ExStudent":
            case "ExStudentMale":
                return R.drawable.bg_bubble_is_typing_male_ex_student;
            case "ExStudentFemale":
                return R.drawable.bg_bubble_is_typing_female_ex_student;
            case "Guest":
                return R.drawable.bg_bubble_is_typing_guest;
            case "SchoolAdmin":
                return R.drawable.bg_bubble_is_typing_school_admin;
            case "Main":
                return R.drawable.bg_bubble_is_typing_main;
            case "Trustee":
                return R.drawable.bg_bubble_is_typing_trustee;
            default:
                return R.drawable.bg_bubble_is_typing_male_student;
        }
    }
}
