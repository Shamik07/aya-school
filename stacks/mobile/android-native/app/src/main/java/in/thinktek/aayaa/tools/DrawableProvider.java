package in.thinktek.aayaa.tools;

import in.thinktek.aayaa.R;

/**
 * Created by shamik on 06-07-2016.
 */

public class DrawableProvider {

    public static int ChatSendSelected(String userAccountType) {
        switch (userAccountType) {
            case "Student":
            case "MaleStudent":
            case "MaleStudentSr":
                return R.drawable.ic_send_selected_male_student_24dp;
            case "FemaleStudent":
            case "FemaleStudentSr":
                return R.drawable.ic_send_selected_female_student_24dp;
            case "Teacher":
            case "TeacherTypeA":
            case "TeacherTypeB":
                return R.drawable.ic_send_selected_teacher_24dp;
            case "Guardian":
            case "GuardianTypeA":
            case "GuardianTypeB":
                return R.drawable.ic_send_selected_guardian_24dp;
            case "Staff":
            case "StaffTypeA":
            case "StaffTypeB":
            case "StaffTypeC":
            case "StaffTypeD":
                return R.drawable.ic_send_selected_staff_24dp;
            case "Principal":
                return R.drawable.ic_send_selected_principal_24dp;
            case "ExStudent":
            case "ExStudentMale":
                return R.drawable.ic_send_selected_ex_student_male_24dp;
            case "ExStudentFemale":
                return R.drawable.ic_send_selected_ex_student_female_24dp;
            case "Guest":
                return R.drawable.ic_send_selected_guest_24dp;
            case "SchoolAdmin":
                return R.drawable.ic_send_selected_school_admin_24dp;
            case "Main":
                return R.drawable.ic_send_selected_main_24dp;
            default:
                return R.drawable.ic_send_selected_main_24dp;
        }
    }

    public static int AppLogo(String userAccountType) {
        switch (userAccountType) {
            case "Student":
            case "MaleStudent":
            case "MaleStudentSr":
                return R.mipmap.ic_app_male_student;
            case "FemaleStudent":
            case "FemaleStudentSr":
                return R.mipmap.ic_app_female_student;
            case "Teacher":
            case "TeacherTypeA":
            case "TeacherTypeB":
                return R.mipmap.ic_app_teacher;
            case "Guardian":
            case "GuardianTypeA":
            case "GuardianTypeB":
                return R.mipmap.ic_app_parent;
            case "Staff":
            case "StaffTypeA":
            case "StaffTypeB":
            case "StaffTypeC":
            case "StaffTypeD":
                return R.mipmap.ic_app_staff;
            case "Principal":
                return R.mipmap.ic_app_principal;
            case "ExStudent":
            case "ExStudentMale":
            case "ExStudentFemale":
                return R.mipmap.ic_app_ex_student;
            case "Guest":
                return R.mipmap.ic_app_guest;
            case "SchoolAdmin":
                return R.mipmap.ic_app_school_admin;
            case "Main":
                return R.mipmap.ic_app_main;
            default:
                return R.mipmap.ic_app_main;
        }
    }

    public static int ChatSendUnSelected(String userAccountType) {
        switch (userAccountType) {
            case "Student":
            case "MaleStudent":
            case "MaleStudentSr":
                return R.drawable.ic_send_un_selected_male_student_24dp;
            case "FemaleStudent":
            case "FemaleStudentSr":
                return R.drawable.ic_send_un_selected_female_student_24dp;
            case "Teacher":
            case "TeacherTypeA":
            case "TeacherTypeB":
                return R.drawable.ic_send_un_selected_teacher_24dp;
            case "Guardian":
            case "GuardianTypeA":
            case "GuardianTypeB":
                return R.drawable.ic_send_un_selected_guardian_24dp;
            case "Staff":
            case "StaffTypeA":
            case "StaffTypeB":
            case "StaffTypeC":
            case "StaffTypeD":
                return R.drawable.ic_send_un_selected_staff_24dp;
            case "Principal":
                return R.drawable.ic_send_un_selected_principal_24dp;
            case "ExStudent":
            case "ExStudentMale":
                return R.drawable.ic_send_un_selected_ex_student_male_24dp;
            case "ExStudentFemale":
                return R.drawable.ic_send_un_selected_ex_student_female_24dp;
            case "Guest":
                return R.drawable.ic_send_un_selected_guest_24dp;
            case "SchoolAdmin":
                return R.drawable.ic_send_un_selected_school_admin_24dp;
            case "Main":
                return R.drawable.ic_send_un_selected_main_24dp;
            default:
                return R.drawable.ic_send_un_selected_main_24dp;
        }
    }

    public static int AttachFileSelected(String userAccountType) {
        switch (userAccountType) {
            case "Student":
            case "MaleStudent":
            case "MaleStudentSr":
                return R.drawable.ic_attach_file_selected_male_student_24dp;
            case "FemaleStudent":
            case "FemaleStudentSr":
                return R.drawable.ic_attach_file_selected_female_student_24dp;
            case "Teacher":
            case "TeacherTypeA":
            case "TeacherTypeB":
                return R.drawable.ic_attach_file_selected_teacher_24dp;
            case "Guardian":
            case "GuardianTypeA":
            case "GuardianTypeB":
                return R.drawable.ic_attach_file_selected_guardian_24dp;
            case "Staff":
            case "StaffTypeA":
            case "StaffTypeB":
            case "StaffTypeC":
            case "StaffTypeD":
                return R.drawable.ic_attach_file_selected_staff_24dp;
            case "Principal":
                return R.drawable.ic_attach_file_selected_principal_24dp;
            case "ExStudent":
            case "ExStudentMale":
                return R.drawable.ic_attach_file_selected_ex_student_male_24dp;
            case "ExStudentFemale":
                return R.drawable.ic_attach_file_selected_ex_student_female_24dp;
            case "Guest":
                return R.drawable.ic_attach_file_selected_guest_24dp;
            case "SchoolAdmin":
                return R.drawable.ic_attach_file_selected_school_admin_24dp;
            case "Main":
                return R.drawable.ic_attach_file_selected_main_24dp;
            default:
                return R.drawable.ic_attach_file_selected_main_24dp;
        }
    }

    public static int AttachFileUnSelected(String userAccountType) {
        switch (userAccountType) {
            case "Student":
            case "MaleStudent":
            case "MaleStudentSr":
                return R.drawable.ic_attach_file_un_selected_male_student_24dp;
            case "FemaleStudent":
            case "FemaleStudentSr":
                return R.drawable.ic_attach_file_un_selected_female_student_24dp;
            case "Teacher":
            case "TeacherTypeA":
            case "TeacherTypeB":
                return R.drawable.ic_attach_file_un_selected_teacher_24dp;
            case "Guardian":
            case "GuardianTypeA":
            case "GuardianTypeB":
                return R.drawable.ic_attach_file_un_selected_guardian_24dp;
            case "Staff":
            case "StaffTypeA":
            case "StaffTypeB":
            case "StaffTypeC":
            case "StaffTypeD":
                return R.drawable.ic_attach_file_un_selected_staff_24dp;
            case "Principal":
                return R.drawable.ic_attach_file_un_selected_principal_24dp;
            case "ExStudent":
            case "ExStudentMale":
                return R.drawable.ic_attach_file_un_selected_ex_student_male_24dp;
            case "ExStudentFemale":
                return R.drawable.ic_attach_file_un_selected_ex_student_female_24dp;
            case "Guest":
                return R.drawable.ic_attach_file_un_selected_guest_24dp;
            case "SchoolAdmin":
                return R.drawable.ic_attach_file_un_selected_school_admin_24dp;
            case "Main":
                return R.drawable.ic_attach_file_un_selected_main_24dp;
            default:
                return R.drawable.ic_attach_file_un_selected_main_24dp;
        }
    }

    public static int EmojiSelected(String userAccountType) {
        switch (userAccountType) {
            case "Student":
            case "MaleStudent":
            case "MaleStudentSr":
                return R.drawable.ic_emoji_selected_male_student_24dp;
            case "FemaleStudent":
            case "FemaleStudentSr":
                return R.drawable.ic_emoji_selected_female_student_24dp;
            case "Teacher":
            case "TeacherTypeA":
            case "TeacherTypeB":
                return R.drawable.ic_emoji_selected_teacher_24dp;
            case "Guardian":
            case "GuardianTypeA":
            case "GuardianTypeB":
                return R.drawable.ic_emoji_selected_guardian_24dp;
            case "Staff":
            case "StaffTypeA":
            case "StaffTypeB":
            case "StaffTypeC":
            case "StaffTypeD":
                return R.drawable.ic_emoji_selected_staff_24dp;
            case "Principal":
                return R.drawable.ic_emoji_selected_principal_24dp;
            case "ExStudent":
            case "ExStudentMale":
                return R.drawable.ic_emoji_selected_ex_student_male_24dp;
            case "ExStudentFemale":
                return R.drawable.ic_emoji_selected_ex_student_female_24dp;
            case "Guest":
                return R.drawable.ic_emoji_selected_guest_24dp;
            case "SchoolAdmin":
                return R.drawable.ic_emoji_selected_school_admin_24dp;
            case "Main":
                return R.drawable.ic_emoji_selected_main_24dp;
            default:
                return R.drawable.ic_emoji_selected_main_24dp;
        }
    }

    public static int EmojiUnSelected(String userAccountType) {
        switch (userAccountType) {
            case "Student":
            case "MaleStudent":
            case "MaleStudentSr":
                return R.drawable.ic_emoji_un_selected_male_student_24dp;
            case "FemaleStudent":
            case "FemaleStudentSr":
                return R.drawable.ic_emoji_un_selected_female_student_24dp;
            case "Teacher":
            case "TeacherTypeA":
            case "TeacherTypeB":
                return R.drawable.ic_emoji_un_selected_teacher_24dp;
            case "Guardian":
            case "GuardianTypeA":
            case "GuardianTypeB":
                return R.drawable.ic_emoji_un_selected_guardian_24dp;
            case "Staff":
            case "StaffTypeA":
            case "StaffTypeB":
            case "StaffTypeC":
            case "StaffTypeD":
                return R.drawable.ic_emoji_un_selected_staff_24dp;
            case "Principal":
                return R.drawable.ic_emoji_un_selected_principal_24dp;
            case "ExStudent":
            case "ExStudentMale":
                return R.drawable.ic_emoji_un_selected_ex_student_male_24dp;
            case "ExStudentFemale":
                return R.drawable.ic_emoji_un_selected_ex_student_female_24dp;
            case "Guest":
                return R.drawable.ic_emoji_un_selected_guest_24dp;
            case "SchoolAdmin":
                return R.drawable.ic_emoji_un_selected_school_admin_24dp;
            case "Main":
                return R.drawable.ic_emoji_un_selected_main_24dp;
            default:
                return R.drawable.ic_emoji_un_selected_main_24dp;
        }
    }

    public static int GifSelected(String userAccountType) {
        switch (userAccountType) {
            case "Student":
            case "MaleStudent":
            case "MaleStudentSr":
                return R.drawable.ic_gif_selected_male_student_24dp;
            case "FemaleStudent":
            case "FemaleStudentSr":
                return R.drawable.ic_gif_selected_female_student_24dp;
            case "Teacher":
            case "TeacherTypeA":
            case "TeacherTypeB":
                return R.drawable.ic_gif_selected_teacher_24dp;
            case "Guardian":
            case "GuardianTypeA":
            case "GuardianTypeB":
                return R.drawable.ic_gif_selected_guardian_24dp;
            case "Staff":
            case "StaffTypeA":
            case "StaffTypeB":
            case "StaffTypeC":
            case "StaffTypeD":
                return R.drawable.ic_gif_selected_staff_24dp;
            case "Principal":
                return R.drawable.ic_gif_selected_principal_24dp;
            case "ExStudent":
            case "ExStudentMale":
                return R.drawable.ic_gif_selected_ex_student_male_24dp;
            case "ExStudentFemale":
                return R.drawable.ic_gif_selected_ex_student_female_24dp;
            case "Guest":
                return R.drawable.ic_gif_selected_guest_24dp;
            case "SchoolAdmin":
                return R.drawable.ic_gif_selected_school_admin_24dp;
            case "Main":
                return R.drawable.ic_gif_selected_main_24dp;
            default:
                return R.drawable.ic_gif_selected_main_24dp;
        }
    }

    public static int GifUnSelected(String userAccountType) {
        switch (userAccountType) {
            case "Student":
            case "MaleStudent":
            case "MaleStudentSr":
                return R.drawable.ic_gif_un_selected_male_student_24dp;
            case "FemaleStudent":
            case "FemaleStudentSr":
                return R.drawable.ic_gif_un_selected_female_student_24dp;
            case "Teacher":
            case "TeacherTypeA":
            case "TeacherTypeB":
                return R.drawable.ic_gif_un_selected_teacher_24dp;
            case "Guardian":
            case "GuardianTypeA":
            case "GuardianTypeB":
                return R.drawable.ic_gif_un_selected_guardian_24dp;
            case "Staff":
            case "StaffTypeA":
            case "StaffTypeB":
            case "StaffTypeC":
            case "StaffTypeD":
                return R.drawable.ic_gif_un_selected_staff_24dp;
            case "Principal":
                return R.drawable.ic_gif_un_selected_principal_24dp;
            case "ExStudent":
            case "ExStudentMale":
                return R.drawable.ic_gif_un_selected_ex_student_male_24dp;
            case "ExStudentFemale":
                return R.drawable.ic_gif_un_selected_ex_student_female_24dp;
            case "Guest":
                return R.drawable.ic_gif_un_selected_guest_24dp;
            case "SchoolAdmin":
                return R.drawable.ic_gif_un_selected_school_admin_24dp;
            case "Main":
                return R.drawable.ic_gif_un_selected_main_24dp;
            default:
                return R.drawable.ic_gif_un_selected_main_24dp;
        }
    }

    public static int Pin(String userAccountType) {
        switch (userAccountType) {
            case "Student":
            case "MaleStudent":
            case "MaleStudentSr":
                return R.drawable.ic_pin_male_student_24dp;
            case "FemaleStudent":
            case "FemaleStudentSr":
                return R.drawable.ic_pin_female_student_24dp;
            case "Teacher":
            case "TeacherTypeA":
            case "TeacherTypeB":
                return R.drawable.ic_pin_teacher_24dp;
            case "Guardian":
            case "GuardianTypeA":
            case "GuardianTypeB":
                return R.drawable.ic_pin_guardian_24dp;
            case "Staff":
            case "StaffTypeA":
            case "StaffTypeB":
            case "StaffTypeC":
            case "StaffTypeD":
                return R.drawable.ic_pin_staff_24dp;
            case "Principal":
                return R.drawable.ic_pin_principal_24dp;
            case "ExStudent":
            case "ExStudentMale":
                return R.drawable.ic_pin_ex_student_24dp;
            case "ExStudentFemale":
                return R.drawable.ic_pin_ex_student_24dp;
            case "Guest":
                return R.drawable.ic_pin_guest_24dp;
            case "SchoolAdmin":
                return R.drawable.ic_pin_school_admin_24dp;
            case "Main":
                return R.drawable.ic_pin_main_24dp;
            default:
                return R.drawable.ic_pin_main_24dp;
        }
    }

    public static int Checked(String userAccountType) {
        switch (userAccountType) {
            case "Student":
            case "MaleStudent":
            case "MaleStudentSr":
                return R.drawable.ic_checked_circle_male_student_24dp;
            case "FemaleStudent":
            case "FemaleStudentSr":
                return R.drawable.ic_checked_circle_female_student_24dp;
            case "Teacher":
            case "TeacherTypeA":
            case "TeacherTypeB":
                return R.drawable.ic_checked_circle_teacher_24dp;
            case "Guardian":
            case "GuardianTypeA":
            case "GuardianTypeB":
                return R.drawable.ic_checked_circle_guardian_24dp;
            case "Staff":
            case "StaffTypeA":
            case "StaffTypeB":
            case "StaffTypeC":
            case "StaffTypeD":
                return R.drawable.ic_checked_circle_staff_24dp;
            case "Principal":
                return R.drawable.ic_checked_circle_principal_24dp;
            case "ExStudent":
            case "ExStudentMale":
                return R.drawable.ic_checked_circle_ex_student_male_24dp;
            case "ExStudentFemale":
                return R.drawable.ic_checked_circle_ex_student_female_24dp;
            case "Guest":
                return R.drawable.ic_checked_circle_guest_24dp;
            case "SchoolAdmin":
                return R.drawable.ic_checked_circle_school_admin_24dp;
            case "Main":
                return R.drawable.ic_checked_circle_male_student_24dp;
            default:
                return R.drawable.ic_checked_circle_male_student_24dp;
        }
    }

    public static int UnChecked(String userAccountType) {
        switch (userAccountType) {
            case "Student":
            case "MaleStudent":
            case "MaleStudentSr":
                return R.drawable.ic_un_checked_circle_male_student_24dp;
            case "FemaleStudent":
            case "FemaleStudentSr":
                return R.drawable.ic_un_checked_circle_female_student_24dp;
            case "Teacher":
            case "TeacherTypeA":
            case "TeacherTypeB":
                return R.drawable.ic_un_checked_circle_teacher_24dp;
            case "Guardian":
            case "GuardianTypeA":
            case "GuardianTypeB":
                return R.drawable.ic_un_checked_circle_guardian_24dp;
            case "Staff":
            case "StaffTypeA":
            case "StaffTypeB":
            case "StaffTypeC":
            case "StaffTypeD":
                return R.drawable.ic_un_checked_circle_staff_24dp;
            case "Principal":
                return R.drawable.ic_un_checked_circle_principal_24dp;
            case "ExStudent":
            case "ExStudentMale":
                return R.drawable.ic_un_checked_circle_ex_student_male_24dp;
            case "ExStudentFemale":
                return R.drawable.ic_un_checked_circle_ex_student_female_24dp;
            case "Guest":
                return R.drawable.ic_un_checked_circle_guest_24dp;
            case "SchoolAdmin":
                return R.drawable.ic_un_checked_circle_school_admin_24dp;
            case "Main":
                return R.drawable.ic_un_checked_circle_male_student_24dp;
            default:
                return R.drawable.ic_un_checked_circle_male_student_24dp;
        }
    }
}
