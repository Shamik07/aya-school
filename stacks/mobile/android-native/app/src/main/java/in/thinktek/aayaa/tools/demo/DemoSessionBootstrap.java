package in.thinktek.aayaa.tools.demo;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;

import androidx.appcompat.app.AlertDialog;

import com.google.gson.JsonObject;

import in.thinktek.aayaa.BuildConfig;
import in.thinktek.aayaa.MainActivity;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.ui.activity.MainKidsActivity;
import in.thinktek.aayaa.ui.activity.start.AccountSelectionActivity;
import timber.log.Timber;

// AIDEV-NOTE: Debug-only 11-role demo session bootstrapper; every entry point guards on BuildConfig.DEBUG.
public final class DemoSessionBootstrap {

    private static final String TAG = "DemoSessionBootstrap";

    public static final String EXTRA_DEMO_ROLE = "demo_role";
    public static final String EXTRA_DEMO_TARGET_ACTIVITY = "demo_target_activity";
    public static final String EXTRA_DEMO_TARGET_TYPE = "demo_target_type";
    public static final String EXTRA_DEMO_TITLE = "demo_activity_title";
    public static final String EXTRA_OPEN_DRAWER = "open_drawer";
    public static final String TILE_SCHEME = "aya-tile://";

    private static final String[][] ROLE_OPTIONS = new String[][]{
            {"AccountSelector", "0. 10-Role Account Picker Grid"},
            {"JuniorKids", "1. Junior Kids Mode (12-Tile Visual OS)"},
            {"Student", "2. Senior Student (5 Tabs + 26 Drawer Items)"},
            {"Teacher", "3. Class Teacher Type A (7 Tabs + Classroom Ops)"},
            {"Guardian", "4. Parent / Guardian Type A (Child-Linked)"},
            {"Staff", "5. Admin Staff Type D (8 Tabs: HR, Payroll, Eval)"},
            {"Principal", "6. Principal (Executive Oversight)"},
            {"SchoolAdmin", "7. School Admin (Full 31-Module ERP)"},
            {"Trustee", "8. Trustee (Board & Multi-School Oversight)"},
            {"ExStudent", "9. Alumni / Ex-Student"},
            {"Guest", "10. Public Guest Explorer (Map, Schools, Jobs)"},
            {"Main", "11. Aya Platform Super-Admin (Main Console)"}
    };

    private DemoSessionBootstrap() {
    }

    public static boolean handleDebugIntentIfPresent(Activity activity, Intent intent) {
        if (!BuildConfig.DEBUG || activity == null || intent == null) {
            return false;
        }
        String demoRole = intent.getStringExtra(EXTRA_DEMO_ROLE);
        if (demoRole == null || demoRole.trim().isEmpty()) {
            return false;
        }
        launchRole(activity, demoRole.trim(), intent.getExtras());
        return true;
    }

    public static void showRolePickerDialog(final Activity activity) {
        if (!BuildConfig.DEBUG || activity == null) {
            return;
        }
        CharSequence[] labels = new CharSequence[ROLE_OPTIONS.length];
        for (int i = 0; i < ROLE_OPTIONS.length; i++) {
            labels[i] = ROLE_OPTIONS[i][1];
        }
        new AlertDialog.Builder(activity)
                .setTitle("Aya Demo Persona Switcher")
                .setItems(labels, (dialog, which) -> {
                    if (which >= 0 && which < ROLE_OPTIONS.length) {
                        launchRole(activity, ROLE_OPTIONS[which][0], null);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    public static void launchRole(Activity activity, String roleKey, Bundle passthroughExtras) {
        if (!BuildConfig.DEBUG || activity == null) {
            return;
        }
        boolean isJunior = "JuniorKids".equalsIgnoreCase(roleKey);
        boolean isGuest = "Guest".equalsIgnoreCase(roleKey);
        String subAccountType = resolveSubAccountType(roleKey);
        String userName = resolveDisplayName(roleKey);

        seedAllRolePreferences(activity, subAccountType, userName, isJunior, isGuest);

        Intent launchIntent;
        String targetClassName = passthroughExtras != null
                ? passthroughExtras.getString(EXTRA_DEMO_TARGET_ACTIVITY)
                : null;

        if ("AccountSelector".equalsIgnoreCase(roleKey)) {
            launchIntent = buildAccountSelectionIntent(activity);
        } else if (targetClassName != null && !targetClassName.trim().isEmpty()) {
            try {
                Class<?> targetClass = Class.forName(targetClassName.trim());
                launchIntent = new Intent(activity, targetClass);
            } catch (ClassNotFoundException e) {
                Timber.tag(TAG).e(e, "Unknown demo target activity: %s", targetClassName);
                launchIntent = new Intent(activity, isJunior ? MainKidsActivity.class : MainActivity.class);
            }
        } else if (isJunior) {
            launchIntent = new Intent(activity, MainKidsActivity.class);
        } else {
            launchIntent = new Intent(activity, MainActivity.class);
        }

        if (passthroughExtras != null) {
            if (passthroughExtras.containsKey("pager_position")) {
                launchIntent.putExtra("pager_position", passthroughExtras.getInt("pager_position", 0));
            }
            if (passthroughExtras.containsKey(EXTRA_OPEN_DRAWER)) {
                launchIntent.putExtra(EXTRA_OPEN_DRAWER, passthroughExtras.getBoolean(EXTRA_OPEN_DRAWER, false));
            }
            if (passthroughExtras.containsKey(EXTRA_DEMO_TARGET_TYPE)) {
                launchIntent.putExtra("type", passthroughExtras.getString(EXTRA_DEMO_TARGET_TYPE));
                launchIntent.putExtra("request_type", passthroughExtras.getString(EXTRA_DEMO_TARGET_TYPE));
            }
            if (passthroughExtras.containsKey(EXTRA_DEMO_TITLE)) {
                launchIntent.putExtra("activity_title", passthroughExtras.getString(EXTRA_DEMO_TITLE));
            }
            if (passthroughExtras.containsKey("select_id")) {
                launchIntent.putExtra("select_id", passthroughExtras.getInt("select_id", 101));
            }
        }

        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(launchIntent);
        activity.finish();
    }

    private static String resolveSubAccountType(String roleKey) {
        if ("JuniorKids".equalsIgnoreCase(roleKey)) return "MaleStudentJr";
        if ("Student".equalsIgnoreCase(roleKey)) return "MaleStudentSr";
        if ("Teacher".equalsIgnoreCase(roleKey)) return "TeacherTypeA";
        if ("Guardian".equalsIgnoreCase(roleKey)) return "GuardianTypeA";
        if ("Staff".equalsIgnoreCase(roleKey)) return "StaffTypeD";
        if ("Principal".equalsIgnoreCase(roleKey)) return "Principal";
        if ("SchoolAdmin".equalsIgnoreCase(roleKey)) return "SchoolAdmin";
        if ("Trustee".equalsIgnoreCase(roleKey)) return "Trustee";
        if ("ExStudent".equalsIgnoreCase(roleKey)) return "ExStudentMale";
        if ("Guest".equalsIgnoreCase(roleKey)) return "Guest";
        return "Main";
    }

    private static String resolveDisplayName(String roleKey) {
        if ("JuniorKids".equalsIgnoreCase(roleKey)) return "Aarav Verma (Jr)";
        if ("Student".equalsIgnoreCase(roleKey)) return "Rohan Deshmukh";
        if ("Teacher".equalsIgnoreCase(roleKey)) return "Meera Kulkarni";
        if ("Guardian".equalsIgnoreCase(roleKey)) return "Vikram Deshmukh";
        if ("Staff".equalsIgnoreCase(roleKey)) return "Suresh Nair";
        if ("Principal".equalsIgnoreCase(roleKey)) return "Dr. Ananya Rao";
        if ("SchoolAdmin".equalsIgnoreCase(roleKey)) return "Priya Menon";
        if ("Trustee".equalsIgnoreCase(roleKey)) return "Rajeshwar Joshi";
        if ("ExStudent".equalsIgnoreCase(roleKey)) return "Kabir Sawant";
        if ("Guest".equalsIgnoreCase(roleKey)) return "Aya Guest Explorer";
        return "Aya Platform Operator";
    }

    private static void seedAllRolePreferences(
            Context context,
            String subAccountType,
            String userName,
            boolean isJunior,
            boolean isGuest
    ) {
        AppConstants.SCHOOL_ID = 1;
        AppConstants.GUEST_SCHOOL_ID = 1;
        AppConstants.SCHOOL_NAME = "Aya Demo Academy";
        AppConstants.GUEST_SCHOOL_NAME = "Aya Demo Academy";
        AppConstants.USER_ID = "101";
        AppConstants.USER_PRIME_ID = 101;
        AppConstants.USER_ACCOUNT_ID = 101;
        AppConstants.IS_PRIME = !isGuest;
        AppConstants.IS_PRIME_STRING = isGuest ? "false" : "true";
        AppConstants.OTP_VERIFIED = true;
        AppConstants.IS_CLASS_TEACHER = true;
        AppConstants.CLASS_TEACHER_ID = 1;
        AppConstants.STUDENT_CAN_REVIEW_NEWS = 1;
        AppConstants.GUARDIAN_TRACK_CHILD_LOCATION = false;
        AppConstants.PUBLIC_API_TOKEN = "demo-local-session";
        AppConstants.USER_NAME = userName;
        AppConstants.USER_PROFILE_IMAGE = "";
        AppConstants.USER_SUB_ACCOUNT_TYPE = subAccountType;
        AppConstants.LAST_USER_ACCOUNT_SUB_TYPE = subAccountType;
        AppConstants.USER_ACCOUNT_TYPE = General.getUserAccountTypeFromUserSubAccountType(subAccountType);

        String studentJson = buildStudentJson(isJunior).toString();
        String teacherJson = buildTeacherJson().toString();
        String guardianJson = buildGuardianJson().toString();
        String staffJson = buildStaffJson().toString();
        String principalJson = buildPrincipalJson().toString();
        String schoolAdminJson = buildSchoolAdminJson().toString();
        String trusteeJson = buildTrusteeJson().toString();
        String exStudentJson = buildExStudentJson().toString();
        String mainJson = buildMainJson().toString();

        SharedPreferences prefs = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        long now = System.currentTimeMillis();
        String loginTimeKey = "account_login_time_" + AppConstants.USER_ID + "_"
                + AppConstants.USER_PRIME_ID + "_" + AppConstants.USER_ACCOUNT_ID + "_" + subAccountType;

        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean("first_run", false);
        editor.putBoolean("gps_record", false);
        editor.putString("user_id", AppConstants.USER_ID);
        editor.putString(AppConstants.USER_ID + "_public_api_token", AppConstants.PUBLIC_API_TOKEN);
        editor.putBoolean(AppConstants.USER_ID + "_otp", true);
        editor.putInt("user_school_id", AppConstants.SCHOOL_ID);
        editor.putInt("user_guest_school_id", AppConstants.GUEST_SCHOOL_ID);
        editor.putString("user_school_name", AppConstants.SCHOOL_NAME);
        editor.putInt("user_has_school_bus_service", 1);
        editor.putInt("user_has_chat", 1);
        editor.putInt("user_has_contact", 1);
        editor.putInt("user_has_news", 1);
        editor.putString("google_profile_name", userName);
        editor.putString("google_profile_email", "demo@aya.shamik.app");
        editor.putString("google_profile_image", "");
        editor.putString("google_profile_id", "demo_101");
        editor.putString("user_first_name", userName.split(" ")[0]);
        editor.putString("user_middle_name", "");
        editor.putString("user_last_name", "Demo");
        editor.putInt("user_profile_pic_set", 0);
        editor.putString("user_home_square_image", "");
        editor.putInt("user_home_rectangle_image_set", 0);
        editor.putString("user_home_rectangle_image", "");
        editor.putString("user_status", "Active");
        editor.putString("user_sub_account_type", subAccountType);
        editor.putString("last_login_type", subAccountType);
        editor.putLong(loginTimeKey, now);

        editor.putString("registration_account_student", studentJson);
        editor.putString("registration_account_teacher", teacherJson);
        editor.putString("registration_account_guardian", guardianJson);
        editor.putString("registration_account_staff", staffJson);
        editor.putString("registration_account_principal", principalJson);
        editor.putString("registration_account_school_admin", schoolAdminJson);
        editor.putString("registration_account_trustee", trusteeJson);
        editor.putString("registration_account_ex_student", exStudentJson);
        editor.putString("registration_account_main", mainJson);
        editor.apply();
    }

    private static Intent buildAccountSelectionIntent(Context context) {
        Intent intent = new Intent(context, AccountSelectionActivity.class);
        intent.putExtra("app_update", "unavailable");
        intent.putExtra("app_update_image_link", "");
        intent.putExtra("otp_verified", true);
        intent.putExtra("switch_accounts", true);

        intent.putExtra("guest_account_valid", true);
        intent.putExtra("guest_account_pic", tileUrl("263238", "Guest", "Public Explorer"));
        intent.putExtra("guest_user_sub_account_type", "Guest");
        intent.putExtra("guest_move_to", "one");

        intent.putExtra("student_account_valid", true);
        intent.putExtra("student_account_pic", tileUrl("1565C0", "Student", "Grade 10-A"));
        intent.putExtra("student_move_to", "one");
        intent.putExtra("registration_account_student", buildStudentJson(false).toString());

        intent.putExtra("teacher_account_valid", true);
        intent.putExtra("teacher_account_pic", tileUrl("00838F", "Teacher", "Class Teacher"));
        intent.putExtra("teacher_move_to", "one");
        intent.putExtra("registration_account_teacher", buildTeacherJson().toString());

        intent.putExtra("guardian_account_valid", true);
        intent.putExtra("guardian_account_pic", tileUrl("2E7D32", "Guardian", "Parent Portal"));
        intent.putExtra("guardian_move_to", "one");
        intent.putExtra("registration_account_guardian", buildGuardianJson().toString());

        intent.putExtra("ex_student_account_valid", true);
        intent.putExtra("ex_student_account_pic", tileUrl("6A1B9A", "Alumni", "Batch 2024"));
        intent.putExtra("ex_student_move_to", "one");
        intent.putExtra("registration_account_ex_student", buildExStudentJson().toString());

        intent.putExtra("staff_account_valid", true);
        intent.putExtra("staff_account_pic", tileUrl("EF6C00", "Staff", "HR & Finance"));
        intent.putExtra("staff_move_to", "one");
        intent.putExtra("registration_account_staff", buildStaffJson().toString());

        intent.putExtra("principal_account_valid", true);
        intent.putExtra("principal_account_pic", tileUrl("283593", "Principal", "Campus Head"));
        intent.putExtra("principal_move_to", "one");
        intent.putExtra("registration_account_principal", buildPrincipalJson().toString());

        intent.putExtra("school_admin_account_valid", true);
        intent.putExtra("school_admin_account_pic", tileUrl("AD1457", "School Admin", "Full ERP"));
        intent.putExtra("school_admin_move_to", "one");
        intent.putExtra("registration_account_school_admin", buildSchoolAdminJson().toString());

        intent.putExtra("trustee_account_valid", true);
        intent.putExtra("trustee_account_pic", tileUrl("4527A0", "Trustee", "Board View"));
        intent.putExtra("trustee_move_to", "one");
        intent.putExtra("registration_account_trustee", buildTrusteeJson().toString());

        intent.putExtra("main_account_valid", true);
        intent.putExtra("main_account_pic", tileUrl("C62828", "Aya Super-Admin", "Platform Ops"));
        intent.putExtra("main_move_to", "one");
        intent.putExtra("registration_account_main", buildMainJson().toString());

        return intent;
    }

    public static String tileUrl(String hexColor, String title, String subtitle) {
        return TILE_SCHEME + hexColor + "/" + Uri.encode(title) + "/" + Uri.encode(subtitle);
    }

    public static Bitmap renderSyntheticTile(String spec) {
        String hex = "1565C0";
        String title = "Aya";
        String subtitle = "";
        if (spec != null && spec.startsWith(TILE_SCHEME)) {
            String[] parts = spec.substring(TILE_SCHEME.length()).split("/", 3);
            if (parts.length >= 1 && !parts[0].isEmpty()) hex = parts[0];
            if (parts.length >= 2) title = Uri.decode(parts[1]);
            if (parts.length >= 3) subtitle = Uri.decode(parts[2]);
        }
        int baseColor;
        try {
            baseColor = Color.parseColor("#" + hex);
        } catch (IllegalArgumentException e) {
            baseColor = Color.parseColor("#1565C0");
        }
        int darkColor = Color.rgb(
                Math.max(0, (int) (Color.red(baseColor) * 0.68f)),
                Math.max(0, (int) (Color.green(baseColor) * 0.68f)),
                Math.max(0, (int) (Color.blue(baseColor) * 0.68f))
        );

        int size = 540;
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);

        Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bgPaint.setShader(new LinearGradient(0, 0, size, size, baseColor, darkColor, Shader.TileMode.CLAMP));
        canvas.drawRoundRect(new RectF(16, 16, size - 16, size - 16), 44f, 44f, bgPaint);

        Paint circlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        circlePaint.setColor(Color.argb(42, 255, 255, 255));
        canvas.drawCircle(size / 2f, size * 0.36f, 96f, circlePaint);

        Paint monogramPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        monogramPaint.setColor(Color.WHITE);
        monogramPaint.setTextAlign(Paint.Align.CENTER);
        monogramPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        monogramPaint.setTextSize(88f);
        String monogram = title != null && !title.isEmpty() ? title.substring(0, 1).toUpperCase() : "A";
        canvas.drawText(monogram, size / 2f, size * 0.36f + 30f, monogramPaint);

        Paint titlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        titlePaint.setColor(Color.WHITE);
        titlePaint.setTextAlign(Paint.Align.CENTER);
        titlePaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        titlePaint.setTextSize(46f);
        canvas.drawText(title != null ? title : "", size / 2f, size * 0.68f, titlePaint);

        if (subtitle != null && !subtitle.isEmpty()) {
            Paint subPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            subPaint.setColor(Color.argb(215, 255, 255, 255));
            subPaint.setTextAlign(Paint.Align.CENTER);
            subPaint.setTextSize(30f);
            canvas.drawText(subtitle, size / 2f, size * 0.79f, subPaint);
        }
        return bmp;
    }

    private static JsonObject buildStudentJson(boolean isJunior) {
        JsonObject o = new JsonObject();
        o.addProperty("account_pic", "");
        o.addProperty("account_valid", true);
        o.addProperty("user_prime_id", 101);
        o.addProperty("student_id", 101);
        o.addProperty("user_sub_account_type", isJunior ? "MaleStudentJr" : "MaleStudentSr");
        o.addProperty("school_student_reg_id", "AYA-2026-101");
        o.addProperty("school_id", 1);
        o.addProperty("school_div_id", 1);
        o.addProperty("school_div_name", "A");
        o.addProperty("school_class_id", 10);
        o.addProperty("school_class_name", isJunior ? "KG-2" : "Grade 10");
        o.addProperty("student_receive_sms_notification", 0);
        o.addProperty("move_to", "one");
        o.addProperty("student_can_review_news", 1);
        o.addProperty("roll_number", "14");
        o.addProperty("student_first_name", isJunior ? "Aarav" : "Rohan");
        o.addProperty("student_last_name", isJunior ? "Verma" : "Deshmukh");
        o.addProperty("student_has_image", 0);
        o.addProperty("student_image_link", "");
        o.addProperty("student_abb", isJunior ? "AV" : "RD");
        o.addProperty("has_class_teacher", 1);
        o.addProperty("class_teacher_name", "Meera Kulkarni");
        o.addProperty("track_location", false);
        o.addProperty("is_junior", isJunior ? 1 : 0);
        o.addProperty("has_guardian_one", 1);
        o.addProperty("has_guardian_two", 1);
        o.addProperty("guardian_one_relationship", "Mom");
        o.addProperty("guardian_two_relationship", "Dad");
        o.addProperty("guardian_one_skype_id", "");
        o.addProperty("guardian_two_skype_id", "");
        o.addProperty("guardian_one_phone_number", "9000000001");
        o.addProperty("guardian_two_phone_number", "9000000002");
        o.addProperty("guardian_one_has_image", 0);
        o.addProperty("guardian_two_has_image", 0);
        o.addProperty("guardian_one_image_link", "");
        o.addProperty("guardian_two_image_link", "");
        o.addProperty("chat_active", 1);
        return o;
    }

    private static JsonObject buildTeacherJson() {
        JsonObject o = new JsonObject();
        o.addProperty("account_pic", "");
        o.addProperty("account_valid", true);
        o.addProperty("user_prime_id", 101);
        o.addProperty("teacher_id", 101);
        o.addProperty("user_sub_account_type", "TeacherTypeA");
        o.addProperty("employee_id", 101);
        o.addProperty("school_id", 1);
        o.addProperty("teacher_job_title", "Senior Mathematics Teacher");
        o.addProperty("teacher_receive_sms_notification", 0);
        o.addProperty("teacher_first_name", "Meera");
        o.addProperty("teacher_middle_name", "");
        o.addProperty("teacher_last_name", "Kulkarni");
        o.addProperty("teacher_abb", "MK");
        o.addProperty("teacher_phone_number", "9000000010");
        o.addProperty("teacher_email_address", "teacher@aya.shamik.app");
        o.addProperty("teacher_has_image", 0);
        o.addProperty("teacher_image_link", "");
        o.addProperty("is_class_teacher", 1);
        o.addProperty("class_teacher_division_name", "Grade 10 - A");
        o.addProperty("move_to", "one");
        o.addProperty("class_teacher_id", 1);
        o.addProperty("has_supervisor", 1);
        o.addProperty("can_upload_videos", 1);
        o.addProperty("track_location", false);
        return o;
    }

    private static JsonObject buildGuardianJson() {
        JsonObject o = new JsonObject();
        o.addProperty("account_pic", "");
        o.addProperty("account_valid", true);
        o.addProperty("guardian_id", 101);
        o.addProperty("user_sub_account_type", "GuardianTypeA");
        o.addProperty("user_prime_id", 101);
        o.addProperty("school_id", 1);
        o.addProperty("guardian_first_name", "Vikram");
        o.addProperty("guardian_middle_name", "");
        o.addProperty("guardian_last_name", "Deshmukh");
        o.addProperty("guardian_abb", "VD");
        o.addProperty("guardian_has_image", 0);
        o.addProperty("guardian_image_link", "");
        o.addProperty("guardian_phone_number", "9000000020");
        o.addProperty("guardian_email_address", "guardian@aya.shamik.app");
        o.addProperty("guardian_receive_sms_notification", 0);
        o.addProperty("student_name", "Rohan Deshmukh");
        o.addProperty("roll_number", "14");
        o.addProperty("school_div_name", "A");
        o.addProperty("school_class_name", "Grade 10");
        o.addProperty("has_class_teacher", 1);
        o.addProperty("class_teacher_name", "Meera Kulkarni");
        o.addProperty("student_has_image", 0);
        o.addProperty("student_image_link", "");
        o.addProperty("student_abb", "RD");
        o.addProperty("student_user_sub_account_type", "MaleStudentSr");
        o.addProperty("student_phone_number", "9000000021");
        o.addProperty("student_email_id", "student@aya.shamik.app");
        o.addProperty("student_skype_id", "");
        o.addProperty("move_to", "one");
        o.addProperty("student_one_guardian_id", 101);
        o.addProperty("student_one_has_image", 0);
        o.addProperty("student_one_image_link", "");
        o.addProperty("student_one_abb", "RD");
        o.addProperty("student_one_user_sub_account_type", "MaleStudentSr");
        o.addProperty("student_two_guardian_id", 102);
        o.addProperty("student_two_has_image", 0);
        o.addProperty("student_two_image_link", "");
        o.addProperty("student_two_abb", "AD");
        o.addProperty("student_two_user_sub_account_type", "FemaleStudentSr");
        o.addProperty("student_three_guardian_id", 0);
        o.addProperty("student_three_has_image", 0);
        o.addProperty("student_three_image_link", "");
        o.addProperty("student_three_abb", "");
        o.addProperty("student_three_user_sub_account_type", "");
        o.addProperty("student_four_guardian_id", 0);
        o.addProperty("student_four_has_image", 0);
        o.addProperty("student_four_image_link", "");
        o.addProperty("student_four_abb", "");
        o.addProperty("student_four_user_sub_account_type", "");
        o.addProperty("student_five_guardian_id", 0);
        o.addProperty("student_five_has_image", 0);
        o.addProperty("student_five_image_link", "");
        o.addProperty("student_five_abb", "");
        o.addProperty("student_five_user_sub_account_type", "");
        o.addProperty("number_of_guardian_accounts", 2);
        o.addProperty("track_student_location", 0);
        return o;
    }

    private static JsonObject buildStaffJson() {
        JsonObject o = new JsonObject();
        o.addProperty("account_pic", "");
        o.addProperty("account_valid", true);
        o.addProperty("user_prime_id", 101);
        o.addProperty("staff_id", 101);
        o.addProperty("user_sub_account_type", "StaffTypeD");
        o.addProperty("employee_id", 201);
        o.addProperty("school_id", 1);
        o.addProperty("staff_job_title", "HR & Operations Manager");
        o.addProperty("staff_receive_sms_notification", 0);
        o.addProperty("staff_first_name", "Suresh");
        o.addProperty("staff_middle_name", "");
        o.addProperty("staff_last_name", "Nair");
        o.addProperty("staff_abb", "SN");
        o.addProperty("staff_phone_number", "9000000030");
        o.addProperty("staff_email_address", "staff@aya.shamik.app");
        o.addProperty("staff_has_image", 0);
        o.addProperty("staff_image_link", "");
        o.addProperty("move_to", "one");
        o.addProperty("has_supervisor", 1);
        o.addProperty("is_bus_driver", 0);
        o.addProperty("school_bus_id", 0);
        o.addProperty("school_bus_driver_id", 0);
        o.addProperty("track_location", false);
        return o;
    }

    private static JsonObject buildPrincipalJson() {
        JsonObject o = new JsonObject();
        o.addProperty("account_pic", "");
        o.addProperty("account_valid", true);
        o.addProperty("user_prime_id", 101);
        o.addProperty("principal_id", 101);
        o.addProperty("user_sub_account_type", "Principal");
        o.addProperty("employee_id", 301);
        o.addProperty("school_id", 1);
        o.addProperty("principal_job_title", "Principal");
        o.addProperty("principal_receive_sms_notification", 0);
        o.addProperty("principal_first_name", "Dr. Ananya");
        o.addProperty("principal_middle_name", "");
        o.addProperty("principal_last_name", "Rao");
        o.addProperty("principal_abb", "AR");
        o.addProperty("principal_phone_number", "9000000040");
        o.addProperty("principal_email_address", "principal@aya.shamik.app");
        o.addProperty("principal_has_image", 0);
        o.addProperty("principal_image_link", "");
        o.addProperty("move_to", "one");
        o.addProperty("has_supervisor", 0);
        o.addProperty("track_location", false);
        return o;
    }

    private static JsonObject buildSchoolAdminJson() {
        JsonObject o = new JsonObject();
        o.addProperty("account_pic", "");
        o.addProperty("account_valid", true);
        o.addProperty("user_prime_id", 101);
        o.addProperty("school_admin_id", 101);
        o.addProperty("user_sub_account_type", "SchoolAdmin");
        o.addProperty("school_id", 1);
        o.addProperty("school_admin_first_name", "Priya");
        o.addProperty("school_admin_middle_name", "");
        o.addProperty("school_admin_last_name", "Menon");
        o.addProperty("school_admin_abb", "PM");
        o.addProperty("school_admin_has_image", 0);
        o.addProperty("school_admin_image_link", "");
        o.addProperty("school_admin_phone_number", "9000000050");
        o.addProperty("school_admin_email_address", "admin@aya.shamik.app");
        o.addProperty("school_admin_receive_sms_notification", 0);
        o.addProperty("move_to", "one");
        o.addProperty("school_admin_job_title", "Campus Administrator");
        return o;
    }

    private static JsonObject buildTrusteeJson() {
        JsonObject o = new JsonObject();
        o.addProperty("account_pic", "");
        o.addProperty("account_valid", true);
        o.addProperty("user_prime_id", 101);
        o.addProperty("trustee_id", 101);
        o.addProperty("user_sub_account_type", "Trustee");
        o.addProperty("school_id", 1);
        o.addProperty("trustee_first_name", "Rajeshwar");
        o.addProperty("trustee_middle_name", "");
        o.addProperty("trustee_last_name", "Joshi");
        o.addProperty("trustee_abb", "RJ");
        o.addProperty("trustee_has_image", 0);
        o.addProperty("trustee_image_link", "");
        o.addProperty("trustee_phone_number", "9000000060");
        o.addProperty("trustee_email_address", "trustee@aya.shamik.app");
        o.addProperty("trustee_receive_sms_notification", 0);
        o.addProperty("move_to", "one");
        o.addProperty("trustee_job_title", "Managing Trustee");
        return o;
    }

    private static JsonObject buildExStudentJson() {
        JsonObject o = new JsonObject();
        o.addProperty("account_pic", "");
        o.addProperty("account_valid", true);
        o.addProperty("user_prime_id", 101);
        o.addProperty("ex_student_id", 101);
        o.addProperty("user_sub_account_type", "ExStudentMale");
        o.addProperty("school_id", 1);
        o.addProperty("ex_student_division_id", 1);
        o.addProperty("ex_student_school_div_name", "A");
        o.addProperty("ex_student_class_id", 12);
        o.addProperty("ex_student_school_class_name", "Class of 2024");
        o.addProperty("ex_student_first_name", "Kabir");
        o.addProperty("ex_student_middle_name", "");
        o.addProperty("ex_student_last_name", "Sawant");
        o.addProperty("ex_student_abb", "KS");
        o.addProperty("ex_student_has_image", 0);
        o.addProperty("ex_student_image_link", "");
        o.addProperty("ex_student_phone_number", "9000000070");
        o.addProperty("ex_student_email_address", "alumni@aya.shamik.app");
        o.addProperty("ex_student_receive_sms_notification", 0);
        o.addProperty("move_to", "one");
        return o;
    }

    private static JsonObject buildMainJson() {
        JsonObject o = new JsonObject();
        o.addProperty("account_pic", "");
        o.addProperty("account_valid", true);
        o.addProperty("user_prime_id", 101);
        o.addProperty("main_id", 101);
        o.addProperty("user_sub_account_type", "Main");
        o.addProperty("main_first_name", "Aya");
        o.addProperty("main_middle_name", "");
        o.addProperty("main_last_name", "Operator");
        o.addProperty("main_abb", "AO");
        o.addProperty("main_has_image", 0);
        o.addProperty("main_image_link", "");
        o.addProperty("main_phone_number", "9000000099");
        o.addProperty("main_email_address", "ops@aya.shamik.app");
        o.addProperty("move_to", "one");
        o.addProperty("main_job_title", "Platform Super-Admin");
        return o;
    }
}
