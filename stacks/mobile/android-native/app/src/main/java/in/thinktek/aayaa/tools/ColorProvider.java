package in.thinktek.aayaa.tools;

import android.content.SharedPreferences;
import android.util.Log;

import in.thinktek.aayaa.R;

/**
 * Created by shamik on 06-07-2016.
 */

public class ColorProvider {
    public static SharedPreferences sharedPreferences;
    private static final String TAG = ColorProvider.class.getSimpleName();

    public static int ColorPrimary(String userAccountType) {
        sharedPreferences = MyApplication.getAppContext().getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        int settingTheme = sharedPreferences.getInt("settings_theme", 1);

        int returnColorPrimary;
        switch(settingTheme) {
            case 0: {
                /* Light Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.StudentMaleColorPrimary;
                    }
                        break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.StudentFemaleColorPrimary;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.TeacherColorPrimary;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.GuardianColorPrimary;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.StaffColorPrimary;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.PrincipalColorPrimary;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ExStudentFemaleColorPrimary;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.GuestColorPrimary;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.SchoolAdminColorPrimary;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.MainColorPrimary;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.TrusteeColorPrimary;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.MainColorPrimary;
                    }
                    break;
                }
            }return returnColorPrimary;

            case 1: {
                /* Normal Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.StudentMaleColorPrimary;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.StudentFemaleColorPrimary;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.TeacherColorPrimary;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.GuardianColorPrimary;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.StaffColorPrimary;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.PrincipalColorPrimary;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ExStudentFemaleColorPrimary;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.GuestColorPrimary;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.SchoolAdminColorPrimary;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.MainColorPrimary;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.TrusteeColorPrimary;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.MainColorPrimary;
                    }
                    break;
                }
            }return returnColorPrimary;

            case 2: {
                /* Dark Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr":{
                        returnColorPrimary = R.color.StudentMaleColorPrimary;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.StudentFemaleColorPrimary;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.TeacherColorPrimary;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.GuardianColorPrimary;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.StaffColorPrimary;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.PrincipalColorPrimary;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ExStudentFemaleColorPrimary;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.GuestColorPrimary;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.SchoolAdminColorPrimary;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.MainColorPrimary;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.TrusteeColorPrimary;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.MainColorPrimary;
                    }
                    break;
                }
            }return returnColorPrimary;

            default: {
                /* Light Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr":{
                        returnColorPrimary = R.color.StudentMaleColorPrimary;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.StudentFemaleColorPrimary;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.TeacherColorPrimary;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.GuardianColorPrimary;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.StaffColorPrimary;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.PrincipalColorPrimary;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ExStudentFemaleColorPrimary;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.GuestColorPrimary;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.SchoolAdminColorPrimary;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.MainColorPrimary;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.TrusteeColorPrimary;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.MainColorPrimary;
                    }
                    break;
                }
            }return returnColorPrimary;
        }
    }

    public static int ColorAccent(String userAccountType) {
        switch (userAccountType.toLowerCase()) {
            case "student":
            case "malestudent":
            case "malestudentsr":
            case "malestudentjr":
                return R.color.StudentMaleColorAccent;
            case "femalestudent":
            case "femalestudentsr":
            case "femalestudentjr":
                return R.color.StudentFemaleColorAccent;
            case "teacher":
            case "teachertypea":
            case "teachertypeb":
                return R.color.TeacherColorAccent;
            case "guardian":
            case "guardiantypea":
            case "guardiantypeb":
                return R.color.GuardianColorAccent;
            case "staff":
            case "stafftypea":
            case "stafftypeb":
            case "stafftypec":
            case "stafftyped":
                return R.color.StaffColorAccent;
            case "principal":
                return R.color.PrincipalColorAccent;
            case "exstudent":
            case "exstudentmale":
                return R.color.ExStudentMaleColorAccent;
            case "exstudentfemale":
                return R.color.ExStudentFemaleColorAccent;
            case "guest":
                return R.color.GuestColorAccent;
            case "schooladmin":
                return R.color.SchoolAdminColorAccent;
            case "main":
                return R.color.MainColorAccent;
            case "trustee":
                return R.color.TrusteeColorAccent;
            default:
                return R.color.MainColorAccent;
        }
    }

    public static int ColorLight(String userAccountType) {
        switch (userAccountType.toLowerCase()) {
            case "student":
            case "malestudent":
            case "malestudentsr":
            case "malestudentjr":
                return R.color.StudentMaleColorPrimaryLight;
            case "femalestudent":
            case "femalestudentsr":
            case "femalestudentjr":
                return R.color.StudentFemaleColorPrimaryLight;
            case "teacher":
            case "teachertypea":
            case "teachertypeb":
                return R.color.TeacherColorPrimaryLight;
            case "guardian":
            case "guardiantypea":
            case "guardiantypeb":
                return R.color.GuardianColorPrimaryLight;
            case "staff":
            case "stafftypea":
            case "stafftypeb":
            case "stafftypec":
            case "stafftyped":
                return R.color.StaffColorPrimaryLight;
            case "principal":
                return R.color.PrincipalColorPrimaryLight;
            case "exstudent":
            case "exstudentmale":
                return R.color.ExStudentMaleColorPrimaryLight;
            case "exstudentfemale":
                return R.color.ExStudentFemaleColorPrimaryLight;
            case "guest":
                return R.color.GuestColorPrimaryLight;
            case "schooladmin":
                return R.color.SchoolAdminColorPrimaryLight;
            case "main":
                return R.color.MainColorPrimaryLight;
            case "trustee":
                return R.color.TrusteeColorPrimaryLight;
            default:
                return R.color.MainColorPrimaryLight;
        }
    }

    public static int ColorDark(String userAccountType) {
        switch (userAccountType.toLowerCase()) {
            case "student":
            case "malestudent":
            case "malestudentsr":
            case "malestudentjr":
                return R.color.StudentMaleColorPrimaryDark;
            case "femalestudent":
            case "femalestudentsr":
            case "femalestudentjr":
                return R.color.StudentFemaleColorPrimaryDark;
            case "teacher":
            case "teachertypea":
            case "teachertypeb":
                return R.color.TeacherColorPrimaryDark;
            case "guardian":
            case "guardiantypea":
            case "guardiantypeb":
                return R.color.GuardianColorPrimaryDark;
            case "staff":
            case "stafftypea":
            case "stafftypeb":
            case "stafftypec":
            case "stafftyped":
                return R.color.StaffColorPrimaryDark;
            case "principal":
                return R.color.PrincipalColorPrimaryDark;
            case "exstudent":
            case "exstudentmale":
            case "exstudentfemale":
                return R.color.ExStudentFemaleColorPrimaryDark;
            case "guest":
                return R.color.GuestColorPrimaryDark;
            case "schooladmin":
                return R.color.SchoolAdminColorPrimaryDark;
            case "main":
                return R.color.MainColorPrimaryDark;
            case "trustee":
                return R.color.TrusteeColorPrimaryDark;
            default:
                return R.color.MainColorPrimaryDark;
        }
    }

    public static int ColorPrimaryTransparent(String userAccountType) {
        switch (userAccountType.toLowerCase()) {
            case "student":
            case "malestudent":
            case "malestudentsr":
            case "malestudentjr":
                return R.color.StudentMaleColorPrimaryTransparent;
            case "femalestudent":
            case "femalestudentsr":
            case "femalestudentjr":
                return R.color.StudentFemaleColorPrimaryTransparent;
            case "teacher":
            case "teachertypea":
            case "teachertypeb":
                return R.color.TeacherColorPrimaryTransparent;
            case "guardian":
            case "guardiantypea":
            case "guardiantypeb":
                return R.color.GuardianColorPrimaryTransparent;
            case "staff":
            case "stafftypea":
            case "stafftypeb":
            case "stafftypec":
            case "stafftyped":
                return R.color.StaffColorPrimaryTransparent;
            case "principal":
                return R.color.PrincipalColorPrimaryTransparent;
            case "exstudent":
            case "exstudentmale":
            case "exstudentfemale":
                return R.color.ExStudentFemaleColorPrimaryTransparent;
            case "guest":
                return R.color.GuestColorPrimaryTransparent;
            case "schooladmin":
                return R.color.SchoolAdminColorPrimaryTransparent;
            case "main":
                return R.color.MainColorPrimaryTransparent;
            case "trustee":
                return R.color.TrusteeColorPrimaryTransparent;
            default:
                return R.color.MainColorPrimaryTransparent;
        }
    }

    public static int ColorPrimaryTransparentRectangleProfile(String userAccountType) {
        switch (userAccountType.toLowerCase()) {
            case "student":
            case "malestudent":
            case "malestudentsr":
            case "malestudentjr":
                return R.color.StudentMaleColorPrimaryTransparentRectangleProfile;
            case "femalestudent":
            case "femalestudentsr":
            case "femalestudentjr":
                return R.color.StudentFemaleColorPrimaryTransparentRectangleProfile;
            case "teacher":
            case "teachertypea":
            case "teachertypeb":
                return R.color.TeacherColorPrimaryTransparentRectangleProfile;
            case "guardian":
            case "guardiantypea":
            case "guardiantypeb":
                return R.color.GuardianColorPrimaryTransparentRectangleProfile;
            case "staff":
            case "stafftypea":
            case "stafftypeb":
            case "stafftypec":
            case "stafftyped":
                return R.color.StaffColorPrimaryTransparentRectangleProfile;
            case "principal":
                return R.color.PrincipalColorPrimaryTransparentRectangleProfile;
            case "exstudent":
            case "exstudentmale":
                return R.color.ExStudentMaleColorPrimaryTransparentRectangleProfile;
            case "exstudentfemale":
                return R.color.ExStudentFemaleColorPrimaryTransparentRectangleProfile;
            case "guest":
                return R.color.GuestColorPrimaryTransparentRectangleProfile;
            case "schooladmin":
                return R.color.SchoolAdminColorPrimaryTransparentRectangleProfile;
            case "main":
                return R.color.MainColorPrimaryTransparentRectangleProfile;
            case "trustee":
                return R.color.TrusteeColorPrimaryTransparentRectangleProfile;
            default:
                return R.color.MainColorPrimaryTransparentRectangleProfile;
        }
    }

    public static int ColorFloatingHeader(String userAccountType) {
        sharedPreferences = MyApplication.getAppContext().getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        int settingTheme = sharedPreferences.getInt("settings_theme", 1);

        int returnColorPrimary;
        switch(settingTheme) {
            case 0: {
                /* Light Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.ColorFloatingHeaderLight;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.ColorFloatingHeaderLight;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.ColorFloatingHeaderLight;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.ColorFloatingHeaderLight;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.ColorFloatingHeaderLight;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.ColorFloatingHeaderLight;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ColorFloatingHeaderLight;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.ColorFloatingHeaderLight;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.ColorFloatingHeaderLight;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.ColorFloatingHeaderLight;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.ColorFloatingHeaderLight;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.ColorFloatingHeaderLight;
                    }
                    break;
                }
            }return returnColorPrimary;

            case 1: {
                /* Normal Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.StudentMaleColorPrimaryTransparent;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.StudentFemaleColorPrimaryTransparent;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.TeacherColorPrimaryTransparent;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.GuardianColorPrimaryTransparent;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.StaffColorPrimaryTransparent;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.PrincipalColorPrimaryTransparent;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ExStudentFemaleColorPrimaryTransparent;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.GuestColorPrimaryTransparent;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.SchoolAdminColorPrimaryTransparent;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.MainColorPrimaryTransparent;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.TrusteeColorPrimaryTransparent;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.MainColorPrimaryTransparent;
                    }
                    break;
                }
            }return returnColorPrimary;

            case 2: {
                /* Dark Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.ColorFloatingHeaderDark;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.ColorFloatingHeaderDark;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.ColorFloatingHeaderDark;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.ColorFloatingHeaderDark;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.ColorFloatingHeaderDark;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.ColorFloatingHeaderDark;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ColorFloatingHeaderDark;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.ColorFloatingHeaderDark;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.ColorFloatingHeaderDark;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.ColorFloatingHeaderDark;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.ColorFloatingHeaderDark;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.ColorFloatingHeaderDark;
                    }
                    break;
                }
            }return returnColorPrimary;

            default: {
                /* Normal Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.StudentMaleColorPrimaryTransparent;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.StudentFemaleColorPrimaryTransparent;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.TeacherColorPrimaryTransparent;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.GuardianColorPrimaryTransparent;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.StaffColorPrimaryTransparent;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.PrincipalColorPrimaryTransparent;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ExStudentFemaleColorPrimaryTransparent;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.GuestColorPrimaryTransparent;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.SchoolAdminColorPrimaryTransparent;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.MainColorPrimaryTransparent;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.TrusteeColorPrimaryTransparent;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.MainColorPrimaryTransparent;
                    }
                    break;
                }
            }return returnColorPrimary;
        }
    }

    public static int ColorFloatingDarkHeader(String userAccountType) {
        sharedPreferences = MyApplication.getAppContext().getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        int settingTheme = sharedPreferences.getInt("settings_theme", 1);

        int returnColorPrimary;
        switch(settingTheme) {
            case 0: {
                /* Light Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr":{
                        returnColorPrimary = R.color.ColorFloatingHeaderLightAlt;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.ColorFloatingHeaderLightAlt;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.ColorFloatingHeaderLightAlt;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.ColorFloatingHeaderLightAlt;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.ColorFloatingHeaderLightAlt;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.ColorFloatingHeaderLightAlt;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ColorFloatingHeaderLightAlt;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.ColorFloatingHeaderLightAlt;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.ColorFloatingHeaderLightAlt;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.ColorFloatingHeaderLightAlt;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.ColorFloatingHeaderLightAlt;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.ColorFloatingHeaderLightAlt;
                    }
                    break;
                }
            }return returnColorPrimary;

            case 1: {
                /* Normal Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr":{
                        returnColorPrimary = R.color.StudentMaleColorPrimaryTransparentAlt;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.StudentFemaleColorPrimaryTransparentAlt;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.TeacherColorPrimaryTransparentAlt;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.GuardianColorPrimaryTransparentAlt;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.StaffColorPrimaryTransparentAlt;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.PrincipalColorPrimaryTransparentAlt;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ExStudentFemaleColorPrimaryTransparentAlt;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.GuestColorPrimaryTransparentAlt;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.SchoolAdminColorPrimaryTransparentAlt;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.MainColorPrimaryTransparentAlt;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.TrusteeColorPrimaryTransparentAlt;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.MainColorPrimaryTransparentAlt;
                    }
                    break;
                }
            }return returnColorPrimary;

            case 2: {
                /* Dark Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.ColorFloatingHeaderDarkAlt;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.ColorFloatingHeaderDarkAlt;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.ColorFloatingHeaderDarkAlt;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.ColorFloatingHeaderDarkAlt;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.ColorFloatingHeaderDarkAlt;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.ColorFloatingHeaderDarkAlt;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ColorFloatingHeaderDarkAlt;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.ColorFloatingHeaderDarkAlt;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.ColorFloatingHeaderDarkAlt;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.ColorFloatingHeaderDarkAlt;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.ColorFloatingHeaderDark;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.ColorFloatingHeaderDarkAlt;
                    }
                    break;
                }
            }return returnColorPrimary;

            default: {
                /* Normal Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr":{
                        returnColorPrimary = R.color.StudentMaleColorPrimaryTransparentAlt;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.StudentFemaleColorPrimaryTransparentAlt;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.TeacherColorPrimaryTransparentAlt;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.GuardianColorPrimaryTransparentAlt;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.StaffColorPrimaryTransparentAlt;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.PrincipalColorPrimaryTransparentAlt;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ExStudentFemaleColorPrimaryTransparentAlt;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.GuestColorPrimaryTransparentAlt;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.SchoolAdminColorPrimaryTransparentAlt;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.MainColorPrimaryTransparentAlt;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.TrusteeColorPrimaryTransparentAlt;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.MainColorPrimaryTransparentAlt;
                    }
                    break;
                }
            }return returnColorPrimary;
        }
    }

    public static int ColorFloatingHeaderText(String userAccountType) {
        sharedPreferences = MyApplication.getAppContext().getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        int settingTheme = sharedPreferences.getInt("settings_theme", 1);

        int returnColorPrimary;
        switch(settingTheme) {
            case 0: {
                /* Light Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.StudentMaleColorPrimary;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.StudentFemaleColorPrimary;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.TeacherColorPrimary;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.GuardianColorPrimary;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.StaffColorPrimary;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.PrincipalColorPrimary;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale": {
                        returnColorPrimary = R.color.ExStudentMaleColorPrimary;
                    }
                    break;
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ExStudentFemaleColorPrimary;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.GuestColorPrimary;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.SchoolAdminColorPrimary;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.MainColorPrimary;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.TrusteeColorPrimary;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.MainColorPrimary;
                    }
                    break;
                }
            }return returnColorPrimary;

            case 1: {
                /* Normal Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.ColorWhite;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.ColorWhite;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.ColorWhite;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.ColorWhite;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.ColorWhite;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.ColorWhite;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ColorWhite;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.ColorWhite;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.ColorWhite;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.ColorWhite;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.ColorWhite;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.ColorWhite;
                    }
                    break;
                }
            }return returnColorPrimary;

            case 2: {
                /* Dark Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.StudentMaleColorPrimary;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.StudentFemaleColorPrimary;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.TeacherColorPrimary;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.GuardianColorPrimary;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.StaffColorPrimary;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.PrincipalColorPrimary;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale": {
                        returnColorPrimary = R.color.ExStudentMaleColorPrimary;
                    }
                    break;
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ExStudentFemaleColorPrimary;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.GuestColorPrimary;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.ColorWhite;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.MainColorPrimary;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.TrusteeColorPrimary;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.MainColorPrimary;
                    }
                    break;
                }
            }return returnColorPrimary;

            default: {
                /* Normal Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.StudentMaleColorPrimaryTransparent;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.StudentFemaleColorPrimaryTransparent;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.TeacherColorPrimaryTransparent;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.GuardianColorPrimaryTransparent;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.StaffColorPrimaryTransparent;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.PrincipalColorPrimaryTransparent;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ExStudentFemaleColorPrimaryTransparent;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.GuestColorPrimaryTransparent;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.SchoolAdminColorPrimaryTransparent;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.MainColorPrimaryTransparent;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.TrusteeColorPrimaryTransparent;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.MainColorPrimaryTransparent;
                    }
                    break;
                }
            }return returnColorPrimary;
        }
    }

    public static int ColorTabScroller(String userAccountType) {
        sharedPreferences = MyApplication.getAppContext().getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        int settingTheme = sharedPreferences.getInt("settings_theme", 1);
        int returnColorPrimary;
        switch(settingTheme) {
            case 0: {
                /* Light Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.StudentMaleColorAccent;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.StudentFemaleColorAccent;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.TeacherColorAccent;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.GuardianColorAccent;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.StaffColorAccent;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.PrincipalColorAccent;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ExStudentFemaleColorAccent;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.GuestColorAccent;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.SchoolAdminColorAccent;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.MainColorAccent;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.TrusteeColorAccent;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.MainColorAccent;
                    }
                    break;
                }
            }return returnColorPrimary;

            case 1: {
                /* Normal Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.StudentMaleColorTabsScroll;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.StudentFemaleColorTabsScroll;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.TeacherColorTabsScroll;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.GuardianColorTabsScroll;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.StaffColorTabsScroll;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.PrincipalColorTabsScroll;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale": {
                        returnColorPrimary = R.color.ExStudentMaleColorTabsScroll;
                    }
                    break;
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ExStudentFemaleColorTabsScroll;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.GuestColorTabsScroll;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.SchoolAdminColorTabsScroll;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.MainColorTabsScroll;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.TrusteeColorTabsScroll;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.MainColorTabsScroll;
                    }
                    break;
                }
            }return returnColorPrimary;

            case 2: {
                /* Dark Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.StudentMaleColorAccent;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.StudentFemaleColorAccent;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.TeacherColorAccent;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.GuardianColorAccent;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.StaffColorAccent;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.PrincipalColorAccent;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":{
                        returnColorPrimary = R.color.ExStudentMaleColorAccent;
                    }
                    break;

                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ExStudentFemaleColorAccent;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.GuestColorAccent;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.SchoolAdminColorAccent;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.MainColorAccent;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.TrusteeColorPrimary;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.MainColorAccent;
                    }
                    break;
                }
            }return returnColorPrimary;

            default: {
                /* Light Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.StudentMaleColorPrimary;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.StudentFemaleColorPrimary;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.TeacherColorPrimary;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.GuardianColorPrimary;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.StaffColorPrimary;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.PrincipalColorPrimary;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ExStudentFemaleColorPrimary;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.GuestColorPrimary;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.SchoolAdminColorPrimary;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.MainColorPrimary;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.TrusteeColorPrimary;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.MainColorPrimary;
                    }
                    break;
                }
            }return returnColorPrimary;
        }
    }

    public static int ColorTabScrollerTextUnSelected(String userAccountType) {
        sharedPreferences = MyApplication.getAppContext().getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        int settingTheme = sharedPreferences.getInt("settings_theme", 1);
        int returnColorPrimary;
        switch(settingTheme) {
            case 0: {
                /* Light Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.ColorSecondaryText;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.ColorSecondaryText;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.ColorSecondaryText;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.ColorSecondaryText;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.ColorSecondaryText;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.ColorSecondaryText;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ColorSecondaryText;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.ColorSecondaryText;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.ColorSecondaryText;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.ColorSecondaryText;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.ColorSecondaryText;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.ColorSecondaryText;
                    }
                    break;
                }
            }return returnColorPrimary;

            case 1: {
                /* Normal Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.ColorTextUnSelected;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.ColorTextUnSelected;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.ColorTextUnSelected;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.ColorTextUnSelected;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.ColorTextUnSelected;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.ColorTextUnSelected;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale": {
                        returnColorPrimary = R.color.ColorTextUnSelected;
                    }
                    break;
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ColorTextUnSelected;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.ColorTextUnSelected;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.ColorTextUnSelected;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.ColorTextUnSelected;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.ColorTextUnSelected;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.ColorTextUnSelected;
                    }
                    break;
                }
            }return returnColorPrimary;

            case 2: {
                /* Dark Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.ColorSecondaryText;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.ColorSecondaryText;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.ColorSecondaryText;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.ColorSecondaryText;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.ColorSecondaryText;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.ColorSecondaryText;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ColorSecondaryText;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.ColorSecondaryText;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.ColorSecondaryText;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.ColorSecondaryText;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.ColorSecondaryText;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.ColorSecondaryText;
                    }
                    break;
                }
            }return returnColorPrimary;

            default: {
                /* Light Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.ColorSecondaryText;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.ColorSecondaryText;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.ColorSecondaryText;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.ColorSecondaryText;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.ColorSecondaryText;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.ColorSecondaryText;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ColorSecondaryText;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.ColorSecondaryText;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.ColorSecondaryText;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.ColorSecondaryText;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.ColorSecondaryText;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.ColorSecondaryText;
                    }
                    break;
                }
            }return returnColorPrimary;
        }
    }

    public static int ColorToolbarTextColor(String userAccountType) {
        sharedPreferences = MyApplication.getAppContext().getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        int settingTheme = sharedPreferences.getInt("settings_theme", 1);
        int returnColorPrimary;
        switch(settingTheme) {
            case 0: {
                /* Light Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.ColorAltText;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.ColorAltText;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.ColorAltText;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.ColorAltText;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.ColorAltText;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.ColorAltText;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ColorAltText;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.ColorAltText;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.ColorAltText;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.ColorAltText;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.ColorAltText;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.ColorAltText;
                    }
                    break;
                }
            }return returnColorPrimary;

            case 1: {
                /* Normal Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.ColorText;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.ColorText;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.ColorText;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.ColorText;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.ColorText;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.ColorText;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale": {
                        returnColorPrimary = R.color.ColorText;
                    }
                    break;
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ColorText;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.ColorText;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.ColorText;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.ColorText;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.ColorText;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.ColorText;
                    }
                    break;
                }
            }return returnColorPrimary;

            case 2: {
                /* Dark Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.ColorText;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.ColorText;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.ColorText;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.ColorText;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.ColorText;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.ColorText;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ColorText;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.ColorText;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.ColorText;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.ColorText;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.ColorText;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.ColorText;
                    }
                    break;
                }
            }return returnColorPrimary;

            default: {
                /* Light Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.ColorPrimaryText;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.ColorPrimaryText;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.ColorPrimaryText;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.ColorPrimaryText;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.ColorPrimaryText;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.ColorPrimaryText;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ColorPrimaryText;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.ColorPrimaryText;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.ColorPrimaryText;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.ColorPrimaryText;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.ColorPrimaryText;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.ColorPrimaryText;
                    }
                    break;
                }
            }return returnColorPrimary;
        }
    }

    public static int ColorToolbar(String userAccountType) {
        sharedPreferences = MyApplication.getAppContext().getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        int settingTheme = sharedPreferences.getInt("settings_theme", 1);
        Log.d(TAG, "settingTheme "+String.valueOf(settingTheme));
        int returnColorPrimary;
        switch(settingTheme) {
            case 0: {
                /* Light Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                }
            }return returnColorPrimary;

            case 1: {
                /* Normal Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.StudentMaleColorPrimary;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.StudentFemaleColorPrimary;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.TeacherColorPrimary;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.GuardianColorPrimary;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.StaffColorPrimary;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.PrincipalColorPrimary;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ExStudentFemaleColorPrimary;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.GuestColorPrimary;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.SchoolAdminColorPrimary;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.MainColorPrimary;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.TrusteeColorPrimary;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.MainColorPrimary;
                    }
                    break;
                }
            }return returnColorPrimary;

            case 2: {
                /* Dark Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.ColorToolBarDark;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.ColorToolBarDark;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.ColorToolBarDark;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.ColorToolBarDark;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.ColorToolBarDark;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.ColorToolBarDark;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ColorToolBarDark;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.ColorToolBarDark;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.ColorToolBarDark;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.ColorToolBarDark;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.ColorToolBarDark;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.ColorToolBarDark;
                    }
                    break;
                }
            }return returnColorPrimary;

            default: {
                /* Light Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                }
            }return returnColorPrimary;
        }
    }

    public static int ColorAppbarGradients(String userAccountType) {
        sharedPreferences = MyApplication.getAppContext().getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        int settingTheme = sharedPreferences.getInt("settings_theme", 1);
        Log.d(TAG, "settingTheme "+String.valueOf(settingTheme));
        int returnColorPrimary;
        switch(settingTheme) {
            case 0: {
                /* Light Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                }
            }return returnColorPrimary;

            case 1: {
                /* Normal Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.drawable.gradient_app_bar_male_student;;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.drawable.gradient_app_bar_female_student;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.drawable.gradient_app_bar_teacher;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.drawable.gradient_app_bar_guardian;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.drawable.gradient_app_bar_staff;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.drawable.gradient_app_bar_principal;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.drawable.gradient_app_bar_ex_student;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.drawable.gradient_app_bar_guest;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.drawable.gradient_app_bar_school_admin;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.drawable.gradient_app_bar_main;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.drawable.gradient_app_bar_trustee;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.drawable.gradient_app_bar_main;
                    }
                    break;
                }
            }return returnColorPrimary;

            case 2: {
                /* Dark Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.ColorToolBarDark;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.ColorToolBarDark;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.ColorToolBarDark;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.ColorToolBarDark;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.ColorToolBarDark;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.ColorToolBarDark;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ColorToolBarDark;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.ColorToolBarDark;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.ColorToolBarDark;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.ColorToolBarDark;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.ColorToolBarDark;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.ColorToolBarDark;
                    }
                    break;
                }
            }return returnColorPrimary;

            default: {
                /* Light Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.ColorToolBarLight;
                    }
                    break;
                }
            }return returnColorPrimary;
        }
    }

    public static int DialogTheme(String userAccountType) {
        switch (userAccountType.toLowerCase()) {
            case "student":
            case "malestudent":
            case "malestudentsr":
                    case "malestudentjr":
                return R.style.MaleStudentThemeDialogTheme;
            case "femalestudent":
            case "femalestudentsr":
                    case "femalestudentjr":
                return R.style.FemaleStudentThemeDialogTheme;
            case "teacher":
            case "teachertypea":
            case "teachertypeb":
                return R.style.TeacherThemeDialogTheme;
            case "guardian":
            case "guardiantypea":
            case "guardiantypeb":
                return R.style.GuardianThemeDialogTheme;
            case "staff":
            case "stafftypea":
            case "stafftypeb":
            case "stafftypec":
            case "stafftyped":
                return R.style.StaffThemeDialogTheme;
            case "principal":
                return R.style.PrincipalThemeDialogTheme;
            case "exstudent":
            case "exstudentmale":
                return R.style.ExStudentMaleThemeDialogTheme;
            case "exstudentfemale":
                return R.style.ExStudentFemaleThemeDialogTheme;
            case "guest":
                return R.style.GuestThemeDialogTheme;
            case "schooladmin":
                return R.style.SchoolAdminDialogTheme;
            case "main":
                return R.style.MainThemeDialogTheme;
            case "trustee":
                return R.style.TrusteeThemeDialogTheme;
            default:
                return R.style.MainThemeDialogTheme;
        }
    }

    public static int ColorStatusBar(String userAccountType) {
        sharedPreferences = MyApplication.getAppContext().getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        int settingTheme = sharedPreferences.getInt("settings_theme", 1);

        int returnColorPrimary;
        switch(settingTheme) {
            case 0: {
                /* Light Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.StudentMaleColorPrimaryTransparent;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.StudentFemaleColorPrimaryTransparent;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.TeacherColorPrimaryTransparent;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.GuardianColorPrimaryTransparent;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.StaffColorPrimaryTransparent;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.PrincipalColorPrimaryTransparent;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ColorAltText;  // ExStudentFemaleColorPrimaryTransparent
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.GuestColorPrimaryTransparent;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.SchoolAdminColorPrimaryTransparent;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.MainColorPrimaryTransparent;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.TrusteeColorPrimaryTransparent;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.MainColorPrimaryTransparent;
                    }
                    break;
                }
            }return returnColorPrimary;

            case 1: {
                /* Normal Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.StudentMaleColorPrimaryTransparent;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.StudentFemaleColorPrimaryTransparent;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.TeacherColorPrimaryTransparent;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.GuardianColorPrimaryTransparent;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.StaffColorPrimaryTransparent;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.PrincipalColorPrimaryTransparent;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ExStudentFemaleColorPrimaryTransparent;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.GuestColorPrimaryTransparent;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.SchoolAdminColorPrimary;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.MainColorPrimaryTransparent;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.TrusteeColorPrimaryTransparent;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.MainColorPrimaryTransparent;
                    }
                    break;
                }
            }return returnColorPrimary;

            case 2: {
                /* Dark Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.ColorBlack;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.ColorBlack;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.ColorBlack;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.ColorBlack;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.ColorBlack;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.ColorBlack;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ColorBlack;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.ColorBlack;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.ColorBlack;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.ColorBlack;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.ColorBlack;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.ColorBlack;
                    }
                    break;
                }
            }return returnColorPrimary;

            default: {
                /* Light Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.StudentMaleColorPrimary;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.StudentFemaleColorPrimary;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.TeacherColorPrimary;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.GuardianColorPrimary;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.StaffColorPrimary;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.PrincipalColorPrimary;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ExStudentFemaleColorPrimary;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.GuestColorPrimary;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.SchoolAdminColorPrimary;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.MainColorPrimary;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.TrusteeColorPrimary;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.MainColorPrimary;
                    }
                    break;
                }
            }return returnColorPrimary;
        }
    }

    public static int ColorBackground() {
        sharedPreferences = MyApplication.getAppContext().getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        int settingTheme = sharedPreferences.getInt("settings_theme", 1);

        int returnColor;
        switch(settingTheme) {
            case 0: {
                /* Light Theme*/
                returnColor = R.color.ColorLightBackground;
            }return returnColor;

            case 1: {
                /* Normal Theme*/
                returnColor = R.color.ColorBackground;
            }return returnColor;

            case 2: {
                /* Dark Theme*/
                returnColor = R.color.ColorDarkBackground;
            }return returnColor;

            default: {
                /* Light Theme*/
                returnColor = R.color.ColorBackground;
            }return returnColor;
        }
    }

    public static int ColorCardBackground() {
        sharedPreferences = MyApplication.getAppContext().getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        int settingTheme = sharedPreferences.getInt("settings_theme", 1);

        int returnColor;
        switch(settingTheme) {
            case 0: {
                /* Light Theme*/
                returnColor = R.color.ColorLightCardBackground;
            }return returnColor;

            case 1: {
                /* Normal Theme*/
                returnColor = R.color.ColorCardBackground;
            }return returnColor;

            case 2: {
                /* Dark Theme*/
                returnColor = R.color.ColorDarkCardBackground;
            }return returnColor;

            default: {
                /* Light Theme*/
                returnColor = R.color.ColorCardBackground;
            }return returnColor;
        }
    }

    public static int ColorSwipeRefreshBackground() {
        sharedPreferences = MyApplication.getAppContext().getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        int settingTheme = sharedPreferences.getInt("settings_theme", 1);

        int returnColor;
        switch(settingTheme) {
            case 0: {
                /* Light Theme*/
                returnColor = R.color.ColorLightCardBackground;
            }return returnColor;

            case 1: {
                /* Normal Theme*/
                returnColor = R.color.ColorCardBackground;
            }return returnColor;

            case 2: {
                /* Dark Theme*/
                returnColor = R.color.ColorDarkCardBackground;
            }return returnColor;

            default: {
                /* Light Theme*/
                returnColor = R.color.ColorCardBackground;
            }return returnColor;
        }
    }

    public static int ColorPrimaryText() {
        sharedPreferences = MyApplication.getAppContext().getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        int settingTheme = sharedPreferences.getInt("settings_theme", 1);

        int returnColor;
        switch(settingTheme) {
            case 0: {
                /* Light Theme*/
                returnColor = R.color.ColorLightPrimaryText;
            }return returnColor;

            case 1: {
                /* Normal Theme*/
                returnColor = R.color.ColorPrimaryText;
            }return returnColor;

            case 2: {
                /* Dark Theme*/
                returnColor = R.color.ColorDarkPrimaryText;
            }return returnColor;

            default: {
                /* Light Theme*/
                returnColor = R.color.ColorLightPrimaryText;
            }return returnColor;
        }
    }

    public static int ColorSecondaryText() {
        sharedPreferences = MyApplication.getAppContext().getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        int settingTheme = sharedPreferences.getInt("settings_theme", 1);

        int returnColor;
        switch(settingTheme) {
            case 0: {
                /* Light Theme*/
                returnColor = R.color.ColorLightSecondaryText;
            }return returnColor;

            case 1: {
                /* Normal Theme*/
                returnColor = R.color.ColorSecondaryText;
            }return returnColor;

            case 2: {
                /* Dark Theme*/
                returnColor = R.color.ColorDarkSecondaryText;
            }return returnColor;

            default: {
                /* Light Theme*/
                returnColor = R.color.ColorLightSecondaryText;
            }return returnColor;
        }
    }

    public static int ColorUserPrimaryText(String userAccountType) {
        if(userAccountType == null){
            userAccountType = "Guest";
        }

        sharedPreferences = MyApplication.getAppContext().getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        int settingTheme = sharedPreferences.getInt("settings_theme", 1);

        int returnColorPrimary;
        switch(settingTheme) {
            case 0: {
                /* Light Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.StudentMaleColorPrimary;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.StudentFemaleColorPrimary;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.TeacherColorPrimary;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.GuardianColorPrimary;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.StaffColorPrimary;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.PrincipalColorPrimary;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ExStudentFemaleColorPrimary;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.GuestColorPrimary;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.SchoolAdminColorPrimary;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.MainColorPrimary;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.TrusteeColorPrimary;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.MainColorPrimary;
                    }
                    break;
                }
            }return returnColorPrimary;

            case 1: {
                /* Normal Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.StudentMaleColorPrimary;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.StudentFemaleColorPrimary;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.TeacherColorPrimary;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.GuardianColorPrimary;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.StaffColorPrimary;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.PrincipalColorPrimary;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ExStudentFemaleColorPrimary;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.GuestColorPrimary;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.SchoolAdminColorPrimary;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.MainColorPrimary;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.TrusteeColorPrimary;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.MainColorPrimary;
                    }
                    break;
                }
            }return returnColorPrimary;

            case 2: {
                /* Dark Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.StudentMaleColorPrimary;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.StudentFemaleColorPrimary;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.TeacherColorPrimary;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.GuardianColorPrimary;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.StaffColorPrimary;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.PrincipalColorPrimary;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ExStudentFemaleColorPrimary;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.GuestColorPrimary;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.ColorWhite;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.MainColorPrimary;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.TrusteeColorPrimary;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.MainColorPrimary;
                    }
                    break;
                }
            }return returnColorPrimary;

            default: {
                /* Light Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.StudentMaleColorPrimary;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.StudentFemaleColorPrimary;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.TeacherColorPrimary;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.GuardianColorPrimary;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.StaffColorPrimary;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.PrincipalColorPrimary;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ExStudentFemaleColorPrimary;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.GuestColorPrimary;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.SchoolAdminColorPrimary;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.MainColorPrimary;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.TrusteeColorPrimary;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.MainColorPrimary;
                    }
                    break;
                }
            }return returnColorPrimary;
        }
    }

    public static int ColorNavigationDrawerHeaderBackground(String userAccountType) {
        sharedPreferences = MyApplication.getAppContext().getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        int settingTheme = sharedPreferences.getInt("settings_theme", 1);

        int returnColorPrimary;
        switch(settingTheme) {
            case 0: {
                /* Light Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.ColorLightBackground;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.ColorLightBackground;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.ColorLightBackground;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.ColorLightBackground;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.ColorLightBackground;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.ColorLightBackground;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ColorLightBackground;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.ColorLightBackground;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.ColorLightBackground;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.ColorLightBackground;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.ColorLightBackground;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.ColorLightBackground;
                    }
                    break;
                }
            }return returnColorPrimary;

            case 1: {
                /* Normal Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.StudentMaleColorPrimaryDark;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.StudentFemaleColorPrimaryDark;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.TeacherColorPrimaryDark;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.GuardianColorPrimaryDark;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.StaffColorPrimaryDark;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.PrincipalColorPrimaryDark;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ExStudentFemaleColorPrimaryDark;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.GuestColorPrimaryDark;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.SchoolAdminColorPrimaryDark;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.MainColorPrimaryDark;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.TrusteeColorPrimaryDark;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.MainColorPrimaryDark;
                    }
                    break;
                }
            }return returnColorPrimary;

            case 2: {
                /* Dark Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.ColorDarkBackground;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.ColorDarkBackground;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.ColorDarkBackground;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.ColorDarkBackground;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.ColorDarkBackground;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.ColorDarkBackground;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ColorDarkBackground;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.ColorDarkBackground;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.ColorDarkBackground;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.ColorDarkBackground;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.ColorDarkBackground;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.ColorDarkBackground;
                    }
                    break;
                }
            }return returnColorPrimary;

            default: {
                /* Normal Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.StudentMaleColorPrimaryDark;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.StudentFemaleColorPrimaryDark;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.TeacherColorPrimaryDark;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.GuardianColorPrimaryDark;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.StaffColorPrimaryDark;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.PrincipalColorPrimaryDark;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ExStudentFemaleColorPrimaryDark;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.GuestColorPrimaryDark;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.SchoolAdminColorPrimaryDark;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.MainColorPrimaryDark;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.TrusteeColorPrimaryDark;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.MainColorPrimaryDark;
                    }
                    break;
                }
            }return returnColorPrimary;
        }
    }

    public static int ColorNavigationDrawerHeaderText(String userAccountType) {
        sharedPreferences = MyApplication.getAppContext().getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        int settingTheme = sharedPreferences.getInt("settings_theme", 1);

        int returnColorPrimary;
        switch(settingTheme) {
            case 0: {
                /* Light Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.StudentMaleColorPrimary;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.StudentFemaleColorPrimary;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.TeacherColorPrimary;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.GuardianColorPrimary;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.StaffColorPrimary;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.PrincipalColorPrimary;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ExStudentFemaleColorPrimary;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.GuestColorPrimary;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.SchoolAdminColorPrimary;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.MainColorPrimary;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.TrusteeColorPrimary;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.MainColorPrimary;
                    }
                    break;
                }
            }return returnColorPrimary;

            case 1: {
                /* Normal Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.ColorWhite;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.ColorWhite;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.ColorWhite;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.ColorWhite;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.ColorWhite;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.ColorWhite;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ColorWhite;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.ColorWhite;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.ColorWhite;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.ColorWhite;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.ColorWhite;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.ColorWhite;
                    }
                    break;
                }
            }return returnColorPrimary;

            case 2: {
                /* Dark Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.StudentMaleColorPrimary;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.StudentFemaleColorPrimary;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.TeacherColorPrimary;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.GuardianColorPrimary;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.StaffColorPrimary;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.PrincipalColorPrimary;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ExStudentFemaleColorPrimary;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.GuestColorPrimary;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.SchoolAdminColorAccent;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.MainColorPrimary;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.TrusteeColorPrimary;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.MainColorPrimary;
                    }
                    break;
                }
            }return returnColorPrimary;

            default: {
                /* Normal Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.StudentMaleColorPrimary;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.StudentFemaleColorPrimary;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.TeacherColorPrimary;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.GuardianColorPrimary;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.StaffColorPrimary;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.PrincipalColorPrimary;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ExStudentFemaleColorPrimary;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.GuestColorPrimary;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.SchoolAdminColorPrimary;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.MainColorPrimary;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.TrusteeColorPrimary;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.MainColorPrimary;
                    }
                    break;
                }
            }return returnColorPrimary;
        }
    }

    public static int ColorNavigationDrawerBackground(String userAccountType) {
        sharedPreferences = MyApplication.getAppContext().getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        int settingTheme = sharedPreferences.getInt("settings_theme", 1);

        int returnColorPrimary;
        switch(settingTheme) {
            case 0: {
                /* Light Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.ColorLightCardBackground;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.ColorLightCardBackground;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.ColorLightCardBackground;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.ColorLightCardBackground;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.ColorLightCardBackground;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.ColorLightCardBackground;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ColorLightCardBackground;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.ColorLightCardBackground;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.ColorLightCardBackground;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.ColorLightCardBackground;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.ColorLightCardBackground;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.ColorLightCardBackground;
                    }
                    break;
                }
            }return returnColorPrimary;

            case 1: {
                /* Normal Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.ColorLightCardBackground;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.ColorLightCardBackground;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.ColorLightCardBackground;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.ColorLightCardBackground;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.ColorLightCardBackground;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.ColorLightCardBackground;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ColorLightCardBackground;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.ColorLightCardBackground;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.ColorLightCardBackground;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.ColorLightCardBackground;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.ColorLightCardBackground;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.ColorLightCardBackground;
                    }
                    break;
                }
            }return returnColorPrimary;

            case 2: {
                /* Dark Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.ColorDarkCardBackground;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.ColorDarkCardBackground;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.ColorDarkCardBackground;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.ColorDarkCardBackground;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.ColorDarkCardBackground;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.ColorDarkCardBackground;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ColorDarkCardBackground;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.ColorDarkCardBackground;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.ColorDarkCardBackground;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.ColorDarkCardBackground;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.ColorDarkCardBackground;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.ColorDarkCardBackground;
                    }
                    break;
                }
            }return returnColorPrimary;

            default: {
                /* Normal Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.color.StudentMaleColorPrimaryDark;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr":{
                        returnColorPrimary = R.color.StudentFemaleColorPrimaryDark;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb":{
                        returnColorPrimary = R.color.TeacherColorPrimaryDark;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb":{
                        returnColorPrimary = R.color.GuardianColorPrimaryDark;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped":{
                        returnColorPrimary = R.color.StaffColorPrimaryDark;
                    }
                    break;
                    case "principal":{
                        returnColorPrimary = R.color.PrincipalColorPrimaryDark;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale":{
                        returnColorPrimary = R.color.ExStudentFemaleColorPrimaryDark;
                    }
                    break;
                    case "guest":{
                        returnColorPrimary = R.color.GuestColorPrimaryDark;
                    }
                    break;
                    case "schooladmin":{
                        returnColorPrimary = R.color.SchoolAdminColorPrimaryDark;
                    }
                    break;
                    case "main":{
                        returnColorPrimary = R.color.MainColorPrimaryDark;
                    }
                    break;
                    case "trustee":{
                        returnColorPrimary = R.color.TrusteeColorPrimaryDark;
                    }
                    break;
                    default:{
                        returnColorPrimary = R.color.MainColorPrimaryDark;
                    }
                    break;
                }
            }return returnColorPrimary;
        }
    }

    public static int DrawableRootLayoutBackground(String userAccountType) {
        sharedPreferences = MyApplication.getAppContext().getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        int settingTheme = sharedPreferences.getInt("settings_theme", 1);

        int returnColorPrimary;
        switch (settingTheme) {
            case 0: {
                /* Light Theme*/
                returnColorPrimary = R.drawable.background_light;
            }
            return returnColorPrimary;

            case 1: {
                /* Normal Theme*/
                switch (userAccountType.toLowerCase()) {
                    case "student":
                    case "malestudent":
                    case "malestudentsr":
                    case "malestudentjr": {
                        returnColorPrimary = R.drawable.gradient_background_male_student_color;
                    }
                    break;
                    case "femalestudent":
                    case "femalestudentsr":
                    case "femalestudentjr": {
                        returnColorPrimary = R.drawable.gradient_background_female_student_color;
                    }
                    break;
                    case "teacher":
                    case "teachertypea":
                    case "teachertypeb": {
                        returnColorPrimary = R.drawable.gradient_background_teacher_color;
                    }
                    break;
                    case "guardian":
                    case "guardiantypea":
                    case "guardiantypeb": {
                        returnColorPrimary = R.drawable.gradient_background_guardian_color;
                    }
                    break;
                    case "staff":
                    case "stafftypea":
                    case "stafftypeb":
                    case "stafftypec":
                    case "stafftyped": {
                        returnColorPrimary = R.drawable.gradient_background_staff_color;
                    }
                    break;
                    case "principal": {
                        returnColorPrimary = R.drawable.gradient_background_principal_color;
                    }
                    break;
                    case "exstudent":
                    case "exstudentmale":
                    case "exstudentfemale": {
                        returnColorPrimary = R.drawable.gradient_background_ex_student_color;
                    }
                    break;
                    case "guest": {
                        returnColorPrimary = R.drawable.gradient_background_guest_color;
                    }
                    break;
                    case "schooladmin": {
                        returnColorPrimary = R.drawable.gradient_background_school_admin_color;
                    }
                    break;
                    case "main": {
                        returnColorPrimary = R.drawable.gradient_background_main_color;
                    }
                    break;
                    case "trustee": {
                        returnColorPrimary = R.drawable.gradient_background_trustee_color;
                    }
                    break;
                    default: {
                        returnColorPrimary = R.drawable.background_light;
                    }
                    break;
                }
            }
            return returnColorPrimary;

            case 2: {
                /* Dark Theme*/
                returnColorPrimary = R.drawable.background_dark;
            }
            return returnColorPrimary;

            default: {
                /* Light Theme*/
                returnColorPrimary = R.drawable.background_light;
            }return returnColorPrimary;
        }
    }

    public static int DrawableChatRootLayoutBackground(String userAccountType) {
        sharedPreferences = MyApplication.getAppContext().getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        int settingTheme = sharedPreferences.getInt("settings_theme", 1);

        int returnColorPrimary;
        switch (settingTheme) {
            case 0: {
                /* Light Theme*/
                returnColorPrimary = R.drawable.background_light;
            }
            return returnColorPrimary;

            case 1: {
                /* Light Theme*/
                returnColorPrimary = R.drawable.background_light;
            }
            return returnColorPrimary;

            case 2: {
                /* Dark Theme*/
                returnColorPrimary = R.drawable.background_dark;
            }
            return returnColorPrimary;

            default: {
                /* Light Theme*/
                returnColorPrimary = R.drawable.background_light;
            }return returnColorPrimary;
        }
    }

    public static int DrawableChevronDownProvider() {
        sharedPreferences = MyApplication.getAppContext().getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        int settingTheme = sharedPreferences.getInt("settings_theme", 1);
        int returnColorPrimary;
        switch (settingTheme) {
            case 0: {
                /* Light Theme*/
                returnColorPrimary = R.drawable.chevron_double_down_black;
            }
            return returnColorPrimary;

            case 1: {
                returnColorPrimary = R.drawable.chevron_double_down;
            }
            return returnColorPrimary;

            case 2: {
                /* Dark Theme*/
                returnColorPrimary = R.drawable.chevron_double_down;
            }
            return returnColorPrimary;

            default: {
                /* Dark Theme*/
                returnColorPrimary = R.drawable.chevron_double_down;
            }return returnColorPrimary;
        }
    }

    public static int DrawableChevronUpProvider() {
        sharedPreferences = MyApplication.getAppContext().getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        int settingTheme = sharedPreferences.getInt("settings_theme", 1);
        int returnColorPrimary;
        switch (settingTheme) {
            case 0: {
                /* Light Theme*/
                returnColorPrimary = R.drawable.chevron_double_up_black;
            }
            return returnColorPrimary;

            case 1: {
                returnColorPrimary = R.drawable.chevron_double_up;
            }
            return returnColorPrimary;

            case 2: {
                /* Dark Theme*/
                returnColorPrimary = R.drawable.chevron_double_up;
            }
            return returnColorPrimary;

            default: {
                /* Dark Theme*/
                returnColorPrimary = R.drawable.chevron_double_up;
            }return returnColorPrimary;
        }
    }
}
