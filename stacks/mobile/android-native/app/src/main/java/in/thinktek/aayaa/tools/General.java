package in.thinktek.aayaa.tools;

import static com.google.android.material.snackbar.Snackbar.LENGTH_INDEFINITE;
import static in.thinktek.aayaa.tools.AppConstants.ACTIVITY_TAG;
import static in.thinktek.aayaa.tools.AppConstants.APP_NAME;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_SMALL;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.SUBSCRIPTION_ADD_TO_SIZE_OF_FIREBASE_STORAGE;
import static in.thinktek.aayaa.tools.AppConstants.UPDATE_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USERS_SET_RESET_USER_ONLINE;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_IS_ONLINE;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_MAX_ATTEMPTS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_15_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_5_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Build;
import android.util.AttributeSet;
import android.util.Patterns;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.appcompat.widget.AppCompatEditText;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.content.ContextCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.snackbar.Snackbar;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import de.hdodenhof.circleimageview.CircleImageView;
import in.thinktek.aayaa.MainActivity;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.GifEmotionsModel;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountExStudent;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountGuardian;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountMain;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountPrincipal;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountSchoolAdmin;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountStaff;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountStudent;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountTeacher;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountTrustee;
import in.thinktek.aayaa.model.response.ResponseObjectModel;
import in.thinktek.aayaa.ui.activity.SelfUserProfileActivity;
import in.thinktek.aayaa.ui.activity.list.RequestsMyListActivity;
import in.thinktek.aayaa.ui.activity.start.AccountStudentSelectionActivity;
import timber.log.Timber;

/**
 * Created by shamik on 10-07-2016.
 */

public class General {

    private static final String EMAIL_PATTERN = "^[a-zA-Z0-9#_~!$&'()*+,;=:.\"(),:;<>@\\[\\]\\\\]+@[a-zA-Z0-9-]+(\\.[a-zA-Z0-9-]+)*$";
    private static final Pattern pattern = Pattern.compile(EMAIL_PATTERN);
    public static final String TAG = General.class.getSimpleName();

    public static double round(double value, int precision) {
        int scale = (int) Math.pow(10, precision);
        return (double) Math.round(value * scale) / scale;
    }

    public static String unCompressGZip(String response) {
        return response;
    }

    public static boolean isNetworkAvailable(Context context) {
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
        if (activeNetwork != null) { // connected to the internet
            switch (activeNetwork.getType()) {
                case ConnectivityManager.TYPE_WIFI:
                    return true;
                case ConnectivityManager.TYPE_MOBILE:
                    return true;
                case ConnectivityManager.TYPE_MOBILE_DUN:
                    return true;
                case ConnectivityManager.TYPE_ETHERNET:
                    return true;
                case ConnectivityManager.TYPE_VPN:
                    return true;
                case ConnectivityManager.TYPE_DUMMY:
                    return true;
                case ConnectivityManager.TYPE_WIMAX:
                    return true;
                default:
                    return false;
            }
        } else {
            return false;
        }
    }

    public static void saveResponse(String savedResponse, String key, Context context) {
        SharedPreferences sharedPreferences;
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(key, savedResponse);
        editor.apply();
    }

    public static Boolean isOnline() {

        ConnectivityManager cm =
                (ConnectivityManager) MyApplication.getAppContext().getSystemService(Context.CONNECTIVITY_SERVICE);

        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();

        return activeNetwork != null &&
                activeNetwork.isConnectedOrConnecting();
    }

    public static String getAccountLoadingImage(String userSubAccountType, Context context) {
        Gson gson = new Gson();
        SharedPreferences sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        String userAccountType = General.getUserAccountTypeFromUserSubAccountType(userSubAccountType);
        switch(userAccountType){
            case "student":{
                String registrationAccountStudentString = sharedPreferences.getString("registration_account_student", "default");
                RegistrationAccountStudent registrationAccountStudent = gson.fromJson(registrationAccountStudentString, RegistrationAccountStudent.class);

                if(!registrationAccountStudentString.equalsIgnoreCase("default")){
                    if(registrationAccountStudent.getStudentHasImage() > 0){
                        return registrationAccountStudent.getStudentImageLink();
                    }else{
                        String userPicUrlGoogle = sharedPreferences.getString("google_profile_image", "");
                        int userPicUrlAayaaSet = sharedPreferences.getInt("user_profile_pic_set", 0);
                        String userPicUrlAayaa = sharedPreferences.getString("user_home_square_image", "");
                        String userPicUrl;

                        if (userPicUrlAayaaSet > 0) {
                            userPicUrl = userPicUrlAayaa;
                        } else {
                            userPicUrl = userPicUrlGoogle;
                        }
                        return userPicUrl;
                    }
                }else{
                    return "";
                }
            }

            case "teacher":{
                String registrationAccountTeacherString = sharedPreferences.getString("registration_account_teacher", "default");
                RegistrationAccountTeacher registrationAccountTeacher = gson.fromJson(registrationAccountTeacherString, RegistrationAccountTeacher.class);

                if(!registrationAccountTeacherString.equalsIgnoreCase("default")){
                    if(registrationAccountTeacher.getTeacherHasImage() > 0){
                        return registrationAccountTeacher.getTeacherImageLink();
                    }else{
                        String userPicUrlGoogle = sharedPreferences.getString("google_profile_image", "");
                        int userPicUrlAayaaSet = sharedPreferences.getInt("user_profile_pic_set", 0);
                        String userPicUrlAayaa = sharedPreferences.getString("user_home_square_image", "");
                        String userPicUrl;

                        if (userPicUrlAayaaSet > 0) {
                            userPicUrl = userPicUrlAayaa;
                        } else {
                            userPicUrl = userPicUrlGoogle;
                        }
                        return userPicUrl;
                    }
                }else{
                    return "";
                }
            }

            case "guardian":{
                String registrationAccountGuardianString = sharedPreferences.getString("registration_account_guardian", "default");
                RegistrationAccountGuardian registrationAccountGuardian = gson.fromJson(registrationAccountGuardianString, RegistrationAccountGuardian.class);

                if(!registrationAccountGuardianString.equalsIgnoreCase("default")){
                    if(registrationAccountGuardian.getGuardianHasImage() > 0){
                        return registrationAccountGuardian.getGuardianImageLink();
                    }else{
                        String userPicUrlGoogle = sharedPreferences.getString("google_profile_image", "");
                        int userPicUrlAayaaSet = sharedPreferences.getInt("user_profile_pic_set", 0);
                        String userPicUrlAayaa = sharedPreferences.getString("user_home_square_image", "");
                        String userPicUrl;

                        if (userPicUrlAayaaSet > 0) {
                            userPicUrl = userPicUrlAayaa;
                        } else {
                            userPicUrl = userPicUrlGoogle;
                        }
                        return userPicUrl;
                    }
                }else{
                    return "";
                }
            }

            case "staff":{
                String registrationAccountStaffString = sharedPreferences.getString("registration_account_staff", "default");
                RegistrationAccountStaff registrationAccountStaff = gson.fromJson(registrationAccountStaffString, RegistrationAccountStaff.class);

                if(!registrationAccountStaffString.equalsIgnoreCase("default")){
                    if(registrationAccountStaff.getStaffHasImage() > 0){
                        return registrationAccountStaff.getStaffImageLink();
                    }else{
                        String userPicUrlGoogle = sharedPreferences.getString("google_profile_image", "");
                        int userPicUrlAayaaSet = sharedPreferences.getInt("user_profile_pic_set", 0);
                        String userPicUrlAayaa = sharedPreferences.getString("user_home_square_image", "");
                        String userPicUrl;

                        if (userPicUrlAayaaSet > 0) {
                            userPicUrl = userPicUrlAayaa;
                        } else {
                            userPicUrl = userPicUrlGoogle;
                        }
                        return userPicUrl;
                    }
                }else{
                    return "";
                }
            }

            case "schooladmin":{
                String registrationAccountSchoolAdminString = sharedPreferences.getString("registration_account_school_admin", "default");
                RegistrationAccountSchoolAdmin registrationAccountSchoolAdmin = gson.fromJson(registrationAccountSchoolAdminString, RegistrationAccountSchoolAdmin.class);

                if(!registrationAccountSchoolAdminString.equalsIgnoreCase("default")){
                    if(registrationAccountSchoolAdmin.getSchoolAdminHasImage() > 0){
                        return registrationAccountSchoolAdmin.getSchoolAdminImageLink();
                    }else{
                        String userPicUrlGoogle = sharedPreferences.getString("google_profile_image", "");
                        int userPicUrlAayaaSet = sharedPreferences.getInt("user_profile_pic_set", 0);
                        String userPicUrlAayaa = sharedPreferences.getString("user_home_square_image", "");
                        String userPicUrl;

                        if (userPicUrlAayaaSet > 0) {
                            userPicUrl = userPicUrlAayaa;
                        } else {
                            userPicUrl = userPicUrlGoogle;
                        }
                        return userPicUrl;
                    }
                }else{
                    return "";
                }
            }

            case "principal":{
                String registrationAccountPrincipalString = sharedPreferences.getString("registration_account_principal", "default");
                RegistrationAccountPrincipal registrationAccountPrincipal = gson.fromJson(registrationAccountPrincipalString, RegistrationAccountPrincipal.class);

                if(!registrationAccountPrincipalString.equalsIgnoreCase("default")){
                    if(registrationAccountPrincipal.getPrincipalHasImage() > 0){
                        return registrationAccountPrincipal.getPrincipalImageLink();
                    }else{
                        String userPicUrlGoogle = sharedPreferences.getString("google_profile_image", "");
                        int userPicUrlAayaaSet = sharedPreferences.getInt("user_profile_pic_set", 0);
                        String userPicUrlAayaa = sharedPreferences.getString("user_home_square_image", "");
                        String userPicUrl;

                        if (userPicUrlAayaaSet > 0) {
                            userPicUrl = userPicUrlAayaa;
                        } else {
                            userPicUrl = userPicUrlGoogle;
                        }
                        return userPicUrl;
                    }
                }else{
                    return "";
                }
            }

            case "exstudent":{
                String registrationAccountExStudentString = sharedPreferences.getString("registration_account_ex_student", "default");
                RegistrationAccountExStudent registrationAccountExStudent = gson.fromJson(registrationAccountExStudentString, RegistrationAccountExStudent.class);

                if(!registrationAccountExStudentString.equalsIgnoreCase("default")){
                    if(registrationAccountExStudent.getExStudentHasImage() > 0){
                        return registrationAccountExStudent.getExStudentImageLink();
                    }else{
                        String userPicUrlGoogle = sharedPreferences.getString("google_profile_image", "");
                        int userPicUrlAayaaSet = sharedPreferences.getInt("user_profile_pic_set", 0);
                        String userPicUrlAayaa = sharedPreferences.getString("user_home_square_image", "");
                        String userPicUrl;

                        if (userPicUrlAayaaSet > 0) {
                            userPicUrl = userPicUrlAayaa;
                        } else {
                            userPicUrl = userPicUrlGoogle;
                        }
                        return userPicUrl;
                    }
                }else{
                    return "";
                }
            }

            case "guest":{
                String userPicUrlGoogle = sharedPreferences.getString("google_profile_image", "");
                int userPicUrlAayaaSet = sharedPreferences.getInt("user_profile_pic_set", 0);
                String userPicUrlAayaa = sharedPreferences.getString("user_home_square_image", "");
                String userPicUrl;

                if (userPicUrlAayaaSet > 0) {
                    userPicUrl = userPicUrlAayaa;
                } else {
                    userPicUrl = userPicUrlGoogle;
                }
                return userPicUrl;
            }

            case "trustee":{
                String registrationAccountTrusteeString = sharedPreferences.getString("registration_account_trustee", "default");
                RegistrationAccountTrustee registrationAccountTrustee = gson.fromJson(registrationAccountTrusteeString, RegistrationAccountTrustee.class);

                if(!registrationAccountTrusteeString.equalsIgnoreCase("default")){
                    if(registrationAccountTrustee.getTrusteeHasImage() > 0){
                        return registrationAccountTrustee.getTrusteeImageLink();
                    }else{
                        String userPicUrlGoogle = sharedPreferences.getString("google_profile_image", "");
                        int userPicUrlAayaaSet = sharedPreferences.getInt("user_profile_pic_set", 0);
                        String userPicUrlAayaa = sharedPreferences.getString("user_home_square_image", "");
                        String userPicUrl;

                        if (userPicUrlAayaaSet > 0) {
                            userPicUrl = userPicUrlAayaa;
                        } else {
                            userPicUrl = userPicUrlGoogle;
                        }
                        return userPicUrl;
                    }
                }else{
                    return "";
                }
            }

            case "main":{
                String registrationAccountMainString = sharedPreferences.getString("registration_account_main", "default");
                RegistrationAccountMain registrationAccountMain = gson.fromJson(registrationAccountMainString, RegistrationAccountMain.class);

                if(!registrationAccountMainString.equalsIgnoreCase("default")){
                    if(registrationAccountMain.getMainHasImage() > 0){
                        return registrationAccountMain.getMainImageLink();
                    }else{
                        String userPicUrlGoogle = sharedPreferences.getString("google_profile_image", "");
                        int userPicUrlAayaaSet = sharedPreferences.getInt("user_profile_pic_set", 0);
                        String userPicUrlAayaa = sharedPreferences.getString("user_home_square_image", "");
                        String userPicUrl;

                        if (userPicUrlAayaaSet > 0) {
                            userPicUrl = userPicUrlAayaa;
                        } else {
                            userPicUrl = userPicUrlGoogle;
                        }
                        return userPicUrl;
                    }
                }else{
                    return "";
                }
            }

            default:{
                String userPicUrlGoogle = sharedPreferences.getString("google_profile_image", "");
                int userPicUrlAayaaSet = sharedPreferences.getInt("user_profile_pic_set", 0);
                String userPicUrlAayaa = sharedPreferences.getString("user_home_square_image", "");
                String userPicUrl;

                if (userPicUrlAayaaSet > 0) {
                    userPicUrl = userPicUrlAayaa;
                } else {
                    userPicUrl = userPicUrlGoogle;
                }
                return userPicUrl;
            }
        }
    }

    public static String getAccountLoadingUserName(String userSubAccountType, Context context) {
        Gson gson = new Gson();
        SharedPreferences sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        String userAccountType = General.getUserAccountTypeFromUserSubAccountType(userSubAccountType);
        switch(userAccountType){
            case "student":{
                String registrationAccountStudentString = sharedPreferences.getString("registration_account_student", "default");
                RegistrationAccountStudent registrationAccountStudent = gson.fromJson(registrationAccountStudentString, RegistrationAccountStudent.class);

                if(!registrationAccountStudentString.equalsIgnoreCase("default")){
                    return registrationAccountStudent.getStudentFirstName()+" "+registrationAccountStudent.getStudentLastName();
                }else{
                    return sharedPreferences.getString("google_profile_name", "");
                }
            }

            case "teacher":{
                String registrationAccountTeacherString = sharedPreferences.getString("registration_account_teacher", "default");
                RegistrationAccountTeacher registrationAccountTeacher = gson.fromJson(registrationAccountTeacherString, RegistrationAccountTeacher.class);

                if(!registrationAccountTeacherString.equalsIgnoreCase("default")){
                    return registrationAccountTeacher.getTeacherFirstName()+" "+registrationAccountTeacher.getTeacherLastName();
                }else{
                    return sharedPreferences.getString("google_profile_name", "");
                }
            }

            case "guardian":{
                String registrationAccountGuardianString = sharedPreferences.getString("registration_account_guardian", "default");
                RegistrationAccountGuardian registrationAccountGuardian = gson.fromJson(registrationAccountGuardianString, RegistrationAccountGuardian.class);

                if(!registrationAccountGuardianString.equalsIgnoreCase("default")){
                    return registrationAccountGuardian.getGuardianFirstName()+" "+registrationAccountGuardian.getGuardianLastName();
                }else{
                    return sharedPreferences.getString("google_profile_name", "");
                }
            }

            case "staff":{
                String registrationAccountStaffString = sharedPreferences.getString("registration_account_staff", "default");
                RegistrationAccountStaff registrationAccountStaff = gson.fromJson(registrationAccountStaffString, RegistrationAccountStaff.class);

                if(!registrationAccountStaffString.equalsIgnoreCase("default")){
                    return registrationAccountStaff.getStaffFirstName()+" "+registrationAccountStaff.getStaffLastName();
                }else{
                    return sharedPreferences.getString("google_profile_name", "");
                }
            }

            case "schooladmin":{
                String registrationAccountSchoolAdminString = sharedPreferences.getString("registration_account_school_admin", "default");
                RegistrationAccountSchoolAdmin registrationAccountSchoolAdmin = gson.fromJson(registrationAccountSchoolAdminString, RegistrationAccountSchoolAdmin.class);

                if(!registrationAccountSchoolAdminString.equalsIgnoreCase("default")){
                    return registrationAccountSchoolAdmin.getSchoolAdminFirstName()+" "+registrationAccountSchoolAdmin.getSchoolAdminLastName();
                }else{
                    return sharedPreferences.getString("google_profile_name", "");
                }
            }

            case "principal":{
                String registrationAccountPrincipalString = sharedPreferences.getString("registration_account_principal", "default");
                RegistrationAccountPrincipal registrationAccountPrincipal = gson.fromJson(registrationAccountPrincipalString, RegistrationAccountPrincipal.class);

                if(!registrationAccountPrincipalString.equalsIgnoreCase("default")){
                    return registrationAccountPrincipal.getPrincipalFirstName()+" "+registrationAccountPrincipal.getPrincipalLastName();
                }else{
                    return sharedPreferences.getString("google_profile_name", "");
                }
            }

            case "exstudent":{
                String registrationAccountExStudentString = sharedPreferences.getString("registration_account_ex_student", "default");
                RegistrationAccountExStudent registrationAccountExStudent = gson.fromJson(registrationAccountExStudentString, RegistrationAccountExStudent.class);

                if(!registrationAccountExStudentString.equalsIgnoreCase("default")){
                    return registrationAccountExStudent.getExStudentFirstName()+" "+registrationAccountExStudent.getExStudentLastName();
                }else{
                    return sharedPreferences.getString("google_profile_name", "");
                }
            }

            case "guest":{
                return sharedPreferences.getString("google_profile_name", "");
            }

            case "trustee":{
                String registrationAccountTrusteeString = sharedPreferences.getString("registration_account_trustee", "default");
                RegistrationAccountTrustee registrationAccountTrustee = gson.fromJson(registrationAccountTrusteeString, RegistrationAccountTrustee.class);

                if(!registrationAccountTrusteeString.equalsIgnoreCase("default")){
                    return registrationAccountTrustee.getTrusteeFirstName()+" "+registrationAccountTrustee.getTrusteeLastName();
                }else{
                    return sharedPreferences.getString("google_profile_name", "");
                }
            }

            case "main":{
                String registrationAccountMainString = sharedPreferences.getString("registration_account_main", "default");
                RegistrationAccountMain registrationAccountMain = gson.fromJson(registrationAccountMainString, RegistrationAccountMain.class);

                if(!registrationAccountMainString.equalsIgnoreCase("default")){
                    return registrationAccountMain.getMainFirstName()+" "+registrationAccountMain.getMainLastName();
                }else{
                    return sharedPreferences.getString("google_profile_name", "");
                }
            }

            default:{
                return sharedPreferences.getString("google_profile_name", "");
            }
        }
    }

    public static class ColoredSnackbar {

        private static final int red = 0xfff44336;
        private static final int green = 0xff4caf50;
        private static final int blue = 0xff2195f3;
        private static final int orange = 0xffffc107;

        private static View getSnackBarLayout(Snackbar snackbar) {
            if (snackbar != null) {
                return snackbar.getView();
            }
            return null;
        }

        private static Snackbar colorSnackBar(Snackbar snackbar, int colorId) {
            View snackBarView = getSnackBarLayout(snackbar);
            if (snackBarView != null) {
                snackBarView.setBackgroundColor(colorId);
            }

            // Setting Snackbar font
            TextView tv = (TextView) (snackBarView.findViewById(com.google.android.material.R.id.snackbar_text));
            tv.setTypeface(mTypefaceHeading);
            //tv.setTextSize(R.dimen.list_item_heading_text_size);

            return snackbar;
        }

        public static Snackbar info(Snackbar snackbar) {
            return colorSnackBar(snackbar, blue);
        }

        @SuppressLint("WrongConstant")
        public static Snackbar connecting(Snackbar snackbar) {
            snackbar.setDuration(LENGTH_INDEFINITE);
            return colorSnackBar(snackbar, blue);
        }

        public static Snackbar accountLoading(Snackbar snackbar, Context context) {
            return colorSnackBar(snackbar, ContextCompat.getColor(context, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }

        public static Snackbar warning(Snackbar snackbar) {
            return colorSnackBar(snackbar, orange);
        }

        public static Snackbar alert(Snackbar snackbar) {
            return colorSnackBar(snackbar, red);
        }

        public static Snackbar confirm(Snackbar snackbar) {
            return colorSnackBar(snackbar, green);
        }
    }

    public static String schoolTitle(int schoolId) {
        switch (schoolId) {
            case 0:
                return "Winchester High School";
            case 1:
                return "Winchester High School";
            case 2:
                return "Bombay College of Engineering";   //
            case 3:
                return "Carmel Classes";
            case 4:
                return "Vidya Chaitanya Classes";
            default:
                return "Winchester High School";
        }
    }

    public static Class getSchoolJavaClass() {
        switch (SCHOOL_ID) {
            case 0:
                return MainActivity.class;
            case 1:
                return MainActivity.class;
            case 2:
                return MainActivity.class;   //
            case 3:
                return MainActivity.class;
            case 4:
                return MainActivity.class;
            case 5:
                return MainActivity.class;
            case 6:
                return MainActivity.class;
            default:
                return MainActivity.class;
        }
    }

    public static String getCurrentTimeStamp() {
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH);
        String date = sdf.format(calendar.getTime());
        return date;
    }

    public static boolean validateEmail(String email) {
        Matcher matcher = pattern.matcher(email);
        return matcher.matches();
    }

    public static String humanReadableByteCount(long bytes, boolean si) {
        int unit = si ? 1000 : 1024;
        if (bytes < unit) return bytes + " B";
        int exp = (int) (Math.log(bytes) / Math.log(unit));
        String pre = (si ? "kMGTPE" : "KMGTPE").charAt(exp - 1) + (si ? "" : "i");
        return String.format("%.1f %sB", bytes / Math.pow(unit, exp), pre);
    }

    public static String formatLongNumber(int number){
        long doublePayment = (long) number;
        NumberFormat n = NumberFormat.getCurrencyInstance(Locale.ENGLISH);
        String s = n.format(doublePayment / 100.0);
        return s;
    }

    public static String timeAgo(String date) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String returnDate = "";
        try {
            Date past = null;
            past = format.parse(date);
            Date now = new Date();
            long seconds = TimeUnit.MILLISECONDS.toSeconds(now.getTime() - past.getTime());
            long minutes = TimeUnit.MILLISECONDS.toMinutes(now.getTime() - past.getTime());
            long hours = TimeUnit.MILLISECONDS.toHours(now.getTime() - past.getTime());
            long days = TimeUnit.MILLISECONDS.toDays(now.getTime() - past.getTime());

            if (seconds < 60) {
                if (seconds < 2) {
                    returnDate = "now";
                } else {
                    returnDate = seconds + " secs ago";
                }
            } else if (minutes < 60) {
                if (minutes < 2) {
                    returnDate = minutes + " min ago";
                } else {
                    returnDate = minutes + " mins ago";
                }
            } else if (hours < 24) {
                if (hours < 2) {
                    returnDate = hours + " hr ago";
                } else {
                    returnDate = hours + " hrs ago";
                }
            } else {
                returnDate = days + " days ago";
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }

        return returnDate;
    }

    public static String humanReadableTime(double time){
        long seconds = Math.round(time);
        long sec = seconds % 60;
        long minutes = seconds % 3600 / 60;
        long hours = seconds % 86400 / 3600;
        long days = seconds / 86400;

        String returnDate = "";

        if(days > 0){
            returnDate = String.valueOf(days) +" day "
                    + String.valueOf(hours)+" hr "
                    + String.valueOf(minutes)+" min "
                    + String.valueOf(sec)+" sec";
        }else if (hours > 0){
            returnDate = String.valueOf(hours)+" hr "
                    + String.valueOf(minutes)+" min "
                    + String.valueOf(sec)+" sec";
        }else if (minutes > 0){
            returnDate = String.valueOf(minutes)+" min "
                    + String.valueOf(sec)+" sec";
        }else{
            returnDate = String.valueOf(sec)+" sec";
        }

        return returnDate;
    }

    public static String getUserAccountTypeFromUserSubAccountType(String userSubAccountType) {
        switch (userSubAccountType.toLowerCase()) {
            case "malestudentjr":
            case "femalestudentjr":
            case "malestudent":
            case "femalestudent":
            case "malestudentsr":
            case "femalestudentsr":
            case "student":
                return "student";

            case "teacher":
            case "teachertypea":
            case "teachertypeb":
                return "teacher";

            case "guardian":
            case "guardiantypea":
            case "guardiantypeb":
            case "guardiantypec":
            case "guardiantyped":
                return "guardian";

            case "staff":
            case "stafftypea":
            case "stafftypeb":
            case "stafftypec":
            case "stafftyped":
                return "staff";

            case "principal":
                return "principal";

            case "exstudent":
            case "exstudentmale":
            case "exstudentfemale":
                return "exstudent";

            case "guest":
                return "guest";

            case "schooladmin":
                return "schooladmin";

            case "trustee":
                return "trustee";

            case "main":
                return "main";

            default:
                return "guest";
        }
    }

    public static void setServerErrorImageAndText(ImageView imageViewInstruct, TextView textView, Context context) {
        textView.setText("There was a problem communicating with " + APP_NAME + "'s server. Please try again");
        textView.setTypeface(mTypefaceHeading);
        textView.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
        imageViewInstruct.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_warning_grey_600_24dp));
    }

    public static void setInternetErrorImageAndText(ImageView imageViewInstruct, TextView textView, Context context) {
        textView.setText("Please check your internet connection");
        textView.setTypeface(mTypefaceHeading);
        textView.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
        imageViewInstruct.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_warning_grey_600_24dp));
    }

    public static void setPullDownToRefreshImageAndText(ImageView imageViewInstruct, TextView textView, Context context) {
        textView.setText("Please pull down here to refresh\n or\n swipe left");
        textView.setTypeface(mTypefaceHeading);
        textView.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
        imageViewInstruct.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_gesture_swipe_right_grey_600_24dp));
    }

    public static void setRefreshingImageAndText(ImageView imageViewInstruct, TextView textView, Context context) {
        textView.setText("Refreshing");
        textView.setTypeface(mTypefaceHeading);
        textView.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
        imageViewInstruct.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_donut_large_grey_600_24dp));
    }

    private static String getErrorImageLink() {
        /* CANNED TO MUCH MEMORY USAGE */
        Random random = new Random();
        int randomNumber = random.nextInt(5 - 0 + 1) + 0;
        switch (randomNumber) {
            case 0:
                return "https://2.bp.blogspot.com/-2w5ogGS6c8g/WN5gC0jSGZI/AAAAAAAOTvE/FOI-YT0F1rY6-Q5-zjrbNLh605KFrLU2wCLcB/s1600/errorImage08.gif";

            case 1:
                return "https://3.bp.blogspot.com/-vo9nQUr_b-I/WN5gFkhiMvI/AAAAAAAOTv4/TtXtbDJTGAwdTn_KVhdyXbMFMaDJf3tOgCLcB/s1600/errorImage211.gif";

            case 2:
                return "https://1.bp.blogspot.com/-fixAjAehmtY/WN5gBjQx6sI/AAAAAAAOTuo/3vaKLvprdqUyj0wK-LJKNn9RN0eFwzSYgCLcB/s1600/errorImage01.giff";

            case 3:
                return "https://1.bp.blogspot.com/-h0b8i7ppboA/WN5gDTG0a3I/AAAAAAAOTvM/zOkUWoIEbfQpwlGcEkiAwOn0GVYXRNGEACLcB/s1600/errorImage100.gif";

            case 4:
                return "https://2.bp.blogspot.com/-ZAgJqpBqByM/WN5gE1Y8hfI/AAAAAAAOTvs/5Txfj9UbBZ4TPpf0UGH3ThIQ4II3JondwCLcB/s1600/AW400539_18.gif"; // skipped

            case 5:
                return "https://2.bp.blogspot.com/-xzAQHtN6orQ/WN5gEiVVsFI/AAAAAAAOTvo/j_XILLam0kw4-YX2pBCHKNICMK4WCX30QCLcB/s1600/AW400539_17.gif"; // skipped

            default:
                return "https://2.bp.blogspot.com/-xzAQHtN6orQ/WN5gEiVVsFI/AAAAAAAOTvo/j_XILLam0kw4-YX2pBCHKNICMK4WCX30QCLcB/s1600/AW400539_17.gif";
        }
    }

    private static String getRefreshImageLink() {
        /* CANNED TO MUCH MEMORY USAGE */
        Random random = new Random();
        int randomNumber = random.nextInt(4 - 0 + 1) + 0;
        switch (randomNumber) {
            case 0:
                return "https://4.bp.blogspot.com/-SlWcG-4ezqc/WN5gBsK27dI/AAAAAAAOTuw/0GTOmWEkdxc-lkgqVevYZAdlZEOqelgaQCLcB/s1600/errorImage02.gif";

            case 1:
                return "https://4.bp.blogspot.com/-fqF8wrC5x-8/WN5gB_jsu-I/AAAAAAAOTus/Acs4XPIwsZcYdYBb5oEO_8pJul08YW1AwCLcB/s1600/errorImage033.gif";

            case 2:
                return "https://2.bp.blogspot.com/-yShvXnT5NB4/WN5gClZ4__I/AAAAAAAOTvA/As6uO5AuuZIOp3vH4E8ZuMzefPx5frpOQCLcB/s1600/AW400539_07.gif"; // skipped

            case 3:
                return "https://1.bp.blogspot.com/-lKUjg7HP_C0/WN5gE7ej5EI/AAAAAAAOTvw/aGQh0BppS9w8BAIh5Cv29DSvhn6N-1wEwCLcB/s1600/AW400539_19.gif"; // skipped

            case 4:
                return "https://2.bp.blogspot.com/-ZAgJqpBqByM/WN5gE1Y8hfI/AAAAAAAOTvs/5Txfj9UbBZ4TPpf0UGH3ThIQ4II3JondwCLcB/s1600/AW400539_18.gif"; // skipped

            case 5:
                return "";

            case 6:
                return "";

            default:
                return "";
        }
    }

    public static void setResetUserOnline(Context context,String tag) {
        ACTIVITY_TAG = tag;
        String url = URL_API + USERS_SET_RESET_USER_ONLINE; // "http://52.29.164.171/Aayaa/public/api/plan";
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        if(IS_COMPRESSED > 0){
            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                    Timber.d(TAG, "Response " + response);
                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();
                    boolean error;
                    String errorMessage;
                    boolean result;

                    if (!response.isEmpty()) {
                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                        error = responseObjectModel.isError();
                        errorMessage = responseObjectModel.getErrorMessage();
                        result = responseObjectModel.getResponse();

                        if (error) {
                            Timber.d(TAG, "Failed to set online !");
                        } else {
                            if (result) {
                                Timber.d(TAG, "Set online !");
                            } else {
                                Timber.d(TAG, "Failed to set online !%s", errorMessage);
                            }
                        }
                    } else {
                        Timber.d(TAG, "Failed to set online !");
                        Timber.d(TAG, "Response is empty error");
                    }
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    Timber.d(TAG, "Failed to set online !");
                    // Toast.makeText(this,"Error...",Toast.LENGTH_SHORT).show();
                    error.printStackTrace();
                }
            }) {
                @Override
                public String getBodyContentType() {
                    return "application/x-www-form-urlencoded; charset=UTF-8";
                }

                @Override
                protected Map<String, String> getParams() throws AuthFailureError {
                    Map<String, String> params = new HashMap<String, String>();
                    params.put("user_id", USER_ID);
                    params.put("user_prime_id", String.valueOf(USER_PRIME_ID));
                    params.put("user_account_id", String.valueOf(USER_ACCOUNT_ID));
                    params.put("user_sub_account_type", USER_SUB_ACCOUNT_TYPE);
                    params.put("public_api_token", PUBLIC_API_TOKEN);
                    params.put("is_prime", IS_PRIME_STRING);
                    params.put("is_compressed", String.valueOf(IS_COMPRESSED));
                    params.put("school_id", String.valueOf(SCHOOL_ID));

                    Timber.d(TAG, "user_id " + USER_ID);
                    Timber.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                    Timber.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                    Timber.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                    Timber.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                    Timber.d(TAG, "is_prime " + IS_PRIME_STRING);
                    Timber.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                    Timber.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                    params.put("is_online", String.valueOf(USER_IS_ONLINE));
                    Timber.d(TAG, "is_online " + String.valueOf(USER_IS_ONLINE));

                    params.put("activity_tag", ACTIVITY_TAG);
                    Timber.d(TAG, "activity_tag " + ACTIVITY_TAG);
                    return params;
                }
            };

            gZipRequest.setRetryPolicy(new RetryPolicy() {
                @Override
                public int getCurrentTimeout() {
                    Timber.d(TAG, "getCurrentTimeout called");
                    return VOLLEY_TIME_OUT_5_SECONDS;
                }
                @Override
                public int getCurrentRetryCount() {
                    Timber.d(TAG, "getCurrentRetryCount called");
                    return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                }
                @Override
                public void retry(VolleyError error) throws VolleyError {
                    VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                    Timber.d(TAG, "retry called");
                    Timber.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                    if(VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS){
                        /* Restart app maybe */
                        Timber.d(TAG, "Failed to update token !");
                        throw error;
                    }
                }
            });
            // Add a request (in this example, called gZipRequest) to your RequestQueue.
            MySingleton.getInstance(context).addToRequestQueue(gZipRequest);
        }else{
            StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                    Timber.d(TAG, "Response " + response);
                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();
                    boolean error;
                    String errorMessage;
                    boolean result;

                    if (!response.isEmpty()) {
                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                        error = responseObjectModel.isError();
                        errorMessage = responseObjectModel.getErrorMessage();
                        result = responseObjectModel.getResponse();

                        if (error) {
                            Timber.d(TAG, "Failed to set online !");
                        } else {
                            if (result) {
                                Timber.d(TAG, "Set online !");
                            } else {
                                Timber.d(TAG, "Failed to set online !"+errorMessage);
                            }
                        }
                    } else {
                        Timber.d(TAG, "Failed to set online !");
                        Timber.d(TAG, "Response is empty error");
                    }
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    Timber.d(TAG, "Failed to set online !");
                    // Toast.makeText(this,"Error...",Toast.LENGTH_SHORT).show();
                    error.printStackTrace();
                }
            }) {
                @Override
                public String getBodyContentType() {
                    return "application/x-www-form-urlencoded; charset=UTF-8";
                }

                @Override
                protected Map<String, String> getParams() throws AuthFailureError {
                    Map<String, String> params = new HashMap<String, String>();
                    params.put("user_id", USER_ID);
                    params.put("user_prime_id", String.valueOf(USER_PRIME_ID));
                    params.put("user_account_id", String.valueOf(USER_ACCOUNT_ID));
                    params.put("user_sub_account_type", USER_SUB_ACCOUNT_TYPE);
                    params.put("public_api_token", PUBLIC_API_TOKEN);
                    params.put("is_prime", IS_PRIME_STRING);
                    params.put("is_compressed", String.valueOf(IS_COMPRESSED));
                    params.put("school_id", String.valueOf(SCHOOL_ID));

                    Timber.d(TAG, "user_id " + USER_ID);
                    Timber.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                    Timber.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                    Timber.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                    Timber.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                    Timber.d(TAG, "is_prime " + IS_PRIME_STRING);
                    Timber.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                    Timber.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                    params.put("is_online", String.valueOf(USER_IS_ONLINE));
                    Timber.d(TAG, "is_online " + String.valueOf(USER_IS_ONLINE));

                    params.put("activity_tag", ACTIVITY_TAG);
                    Timber.d(TAG, "activity_tag " + ACTIVITY_TAG);
                    return params;
                }
            };

            stringRequest.setRetryPolicy(new RetryPolicy() {
                @Override
                public int getCurrentTimeout() {
                    Timber.d(TAG, "getCurrentTimeout called");
                    return VOLLEY_TIME_OUT_5_SECONDS;
                }
                @Override
                public int getCurrentRetryCount() {
                    Timber.d(TAG, "getCurrentRetryCount called");
                    return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                }
                @Override
                public void retry(VolleyError error) throws VolleyError {
                    VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                    Timber.d(TAG, "retry called");
                    Timber.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                    if(VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS){
                        /* Restart app maybe */
                        Timber.d(TAG, "Failed to update token !");
                        throw error;
                    }
                }
            });
            // Add a request (in this example, called stringRequest) to your RequestQueue.
            MySingleton.getInstance(context).addToRequestQueue(stringRequest);
        }
    }

    public static void registerToken(final CoordinatorLayout coordinatorLayout,
                                     Context context) {
        SharedPreferences sharedPreferences;
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        //user_token = sharedPreferences.getString("user_token", "None");
        final String userId = sharedPreferences.getString("user_id", "1");
        final String userToken = sharedPreferences.getString("user_token", "None");

        Timber.d(TAG, "registerToken userId is " + userId);
        Timber.d(TAG, "registerToken userToken is " + userToken);

        String url = URL_API + UPDATE_TOKEN;
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        if(IS_COMPRESSED > 0){
            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                    Timber.d(TAG, "Response " + response);
                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();
                    boolean error;
                    String errorMessage;
                    boolean result;

                    if (!response.isEmpty()) {
                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                        error = responseObjectModel.isError();
                        errorMessage = responseObjectModel.getErrorMessage();

                        if (error) {
                            setSnackbar(coordinatorLayout,errorMessage, "alert");
                        } else {
                            result = responseObjectModel.getResponse();
                            if (result) {
                                setSnackbar(coordinatorLayout,"Token updated !", "confirm");
                            } else {
                                setSnackbar(coordinatorLayout,errorMessage, "alert");
                            }
                        }
                    } else {
                        setSnackbar(coordinatorLayout,"Failed to update token", "alert");
                        Timber.d(TAG, "Response is empty error");
                    }
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    setSnackbar(coordinatorLayout,"Failed to update token", "alert");
                    error.printStackTrace();
                }
            }) {
                @Override
                protected Map<String, String> getParams() throws AuthFailureError {
                    Map<String, String> params = new HashMap<String, String>();
                    params.put("user_id", userId);
                    params.put("user_prime_id", String.valueOf(USER_PRIME_ID));
                    params.put("user_account_id", String.valueOf(USER_ACCOUNT_ID));
                    params.put("user_sub_account_type", USER_SUB_ACCOUNT_TYPE);
                    params.put("public_api_token", PUBLIC_API_TOKEN);
                    params.put("is_prime", IS_PRIME_STRING);
                    params.put("is_compressed", String.valueOf(IS_COMPRESSED));
                    params.put("school_id", String.valueOf(SCHOOL_ID));

                    Timber.d(TAG, "user_id " + userId);
                    Timber.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                    Timber.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                    Timber.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                    Timber.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                    Timber.d(TAG, "is_prime " + IS_PRIME_STRING);
                    Timber.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                    Timber.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                    params.put("token",userToken);
                    Timber.d(TAG, "token " + userToken);
                    return params;
                }
            };

            gZipRequest.setRetryPolicy(new RetryPolicy() {
                @Override
                public int getCurrentTimeout() {
                    Timber.d(TAG, "getCurrentTimeout called");
                    return VOLLEY_TIME_OUT_5_SECONDS;
                }
                @Override
                public int getCurrentRetryCount() {
                    Timber.d(TAG, "getCurrentRetryCount called");
                    return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                }
                @Override
                public void retry(VolleyError error) throws VolleyError {
                    VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                    Timber.d(TAG, "retry called");
                    Timber.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                    if(VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS){
                        /* Restart app maybe */
                        setSnackbar(coordinatorLayout,"Something went wrong here ", "info");
                        throw error;
                    }
                }
            });
            // Add a request (in this example, called gZipRequest) to your RequestQueue.
            MySingleton.getInstance(context).addToRequestQueue(gZipRequest);
        }else{
            StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                    Timber.d(TAG, "Response " + response);
                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();
                    boolean error;
                    String errorMessage;
                    boolean result;

                    if (!response.isEmpty()) {
                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                        error = responseObjectModel.isError();
                        errorMessage = responseObjectModel.getErrorMessage();

                        if (error) {
                            setSnackbar(coordinatorLayout,errorMessage, "alert");
                        } else {
                            result = responseObjectModel.getResponse();
                            if (result) {
                                setSnackbar(coordinatorLayout,"Token updated !", "confirm");
                            } else {
                                setSnackbar(coordinatorLayout,errorMessage, "alert");
                            }
                        }
                    } else {
                        setSnackbar(coordinatorLayout,"Failed to update token", "alert");
                        Timber.d(TAG, "Response is empty error");
                    }
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    setSnackbar(coordinatorLayout,"Failed to update token", "alert");
                    error.printStackTrace();
                }
            }) {
                @Override
                protected Map<String, String> getParams() throws AuthFailureError {
                    Map<String, String> params = new HashMap<String, String>();
                    params.put("user_id", userId);
                    params.put("user_prime_id", String.valueOf(USER_PRIME_ID));
                    params.put("user_account_id", String.valueOf(USER_ACCOUNT_ID));
                    params.put("user_sub_account_type", USER_SUB_ACCOUNT_TYPE);
                    params.put("public_api_token", PUBLIC_API_TOKEN);
                    params.put("is_prime", IS_PRIME_STRING);
                    params.put("is_compressed", String.valueOf(IS_COMPRESSED));
                    params.put("school_id", String.valueOf(SCHOOL_ID));

                    Timber.d(TAG, "user_id " + userId);
                    Timber.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                    Timber.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                    Timber.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                    Timber.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                    Timber.d(TAG, "is_prime " + IS_PRIME_STRING);
                    Timber.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                    Timber.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                    params.put("token",userToken);
                    Timber.d(TAG, "token " + userToken);
                    return params;
                }
            };

            stringRequest.setRetryPolicy(new RetryPolicy() {
                @Override
                public int getCurrentTimeout() {
                    Timber.d(TAG, "getCurrentTimeout called");
                    return VOLLEY_TIME_OUT_5_SECONDS;
                }
                @Override
                public int getCurrentRetryCount() {
                    Timber.d(TAG, "getCurrentRetryCount called");
                    return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                }
                @Override
                public void retry(VolleyError error) throws VolleyError {
                    VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                    Timber.d(TAG, "retry called");
                    Timber.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                    if(VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS){
                        /* Restart app maybe */
                        setSnackbar(coordinatorLayout,"Something went wrong here ", "info");
                        throw error;
                    }
                }
            });
            // Add a request (in this example, called stringRequest) to your RequestQueue.
            MySingleton.getInstance(context).addToRequestQueue(stringRequest);
        }
    }

    public static void registerTokenWithoutSnackBar(Context context) {
        SharedPreferences sharedPreferences;
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        //user_token = sharedPreferences.getString("user_token", "None");
        final String userId = sharedPreferences.getString("user_id", "1");
        final String userToken = sharedPreferences.getString("user_token", "None");

        Timber.d(TAG, "registerToken userId is " + userId);
        Timber.d(TAG, "registerToken userToken is " + userToken);

        String url = URL_API + UPDATE_TOKEN;
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        if(IS_COMPRESSED > 0){
            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                    Timber.d(TAG, "Response " + response);
                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();
                    boolean error;
                    String errorMessage;
                    boolean result;

                    if (!response.isEmpty()) {
                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                        error = responseObjectModel.isError();
                        errorMessage = responseObjectModel.getErrorMessage();
                        result = responseObjectModel.getResponse();

                        if (error) {
                            Timber.d(TAG, "Failed to update token !");
                        } else {
                            if (result) {
                                Timber.d(TAG, "Token updated !");
                            } else {
                                Timber.d(TAG, "Failed to update token !"+errorMessage);
                            }
                        }
                    } else {
                        Timber.d(TAG, "Failed to update token !");
                        Timber.d(TAG, "Response is empty error");
                    }
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    Timber.d(TAG, "Failed to update token !");
                    error.printStackTrace();
                }
            }) {
                @Override
                protected Map<String, String> getParams() throws AuthFailureError {
                    Map<String, String> params = new HashMap<String, String>();
                    params.put("user_id", userId);
                    params.put("user_prime_id", String.valueOf(USER_PRIME_ID));
                    params.put("user_account_id", String.valueOf(USER_ACCOUNT_ID));
                    params.put("user_sub_account_type", USER_SUB_ACCOUNT_TYPE);
                    params.put("public_api_token", PUBLIC_API_TOKEN);
                    params.put("is_prime", IS_PRIME_STRING);
                    params.put("is_compressed", String.valueOf(IS_COMPRESSED));
                    params.put("school_id", String.valueOf(SCHOOL_ID));

                    Timber.d(TAG, "user_id " + userId);
                    Timber.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                    Timber.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                    Timber.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                    Timber.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                    Timber.d(TAG, "is_prime " + IS_PRIME_STRING);
                    Timber.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                    Timber.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                    params.put("token",userToken);
                    Timber.d(TAG, "token " + userToken);
                    return params;
                }
            };

            gZipRequest.setRetryPolicy(new RetryPolicy() {
                @Override
                public int getCurrentTimeout() {
                    Timber.d(TAG, "getCurrentTimeout called");
                    return VOLLEY_TIME_OUT_5_SECONDS;
                }
                @Override
                public int getCurrentRetryCount() {
                    Timber.d(TAG, "getCurrentRetryCount called");
                    return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                }
                @Override
                public void retry(VolleyError error) throws VolleyError {
                    VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                    Timber.d(TAG, "retry called");
                    Timber.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                    if(VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS){
                        /* Restart app maybe */
                        Timber.d(TAG, "Failed to update token !");
                        throw error;
                    }
                }
            });
            // Add a request (in this example, called gZipRequest) to your RequestQueue.
            MySingleton.getInstance(context).addToRequestQueue(gZipRequest);
        }else{
            StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                    Timber.d(TAG, "Response " + response);
                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();
                    boolean error;
                    String errorMessage;
                    boolean result;

                    if (!response.isEmpty()) {
                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                        error = responseObjectModel.isError();
                        errorMessage = responseObjectModel.getErrorMessage();
                        result = responseObjectModel.getResponse();

                        if (error) {
                            Timber.d(TAG, "Failed to update token !");
                        } else {
                            if (result) {
                                Timber.d(TAG, "Token updated !");
                            } else {
                                Timber.d(TAG, "Failed to update token !"+errorMessage);
                            }
                        }
                    } else {
                        Timber.d(TAG, "Failed to update token !");
                        Timber.d(TAG, "Response is empty error");
                    }
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    Timber.d(TAG, "Failed to update token !");
                    error.printStackTrace();
                }
            }) {
                @Override
                protected Map<String, String> getParams() throws AuthFailureError {
                    Map<String, String> params = new HashMap<String, String>();
                    params.put("user_id", userId);
                    params.put("user_prime_id", String.valueOf(USER_PRIME_ID));
                    params.put("user_account_id", String.valueOf(USER_ACCOUNT_ID));
                    params.put("user_sub_account_type", USER_SUB_ACCOUNT_TYPE);
                    params.put("public_api_token", PUBLIC_API_TOKEN);
                    params.put("is_prime", IS_PRIME_STRING);
                    params.put("is_compressed", String.valueOf(IS_COMPRESSED));
                    params.put("school_id", String.valueOf(SCHOOL_ID));

                    Timber.d(TAG, "user_id " + userId);
                    Timber.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                    Timber.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                    Timber.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                    Timber.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                    Timber.d(TAG, "is_prime " + IS_PRIME_STRING);
                    Timber.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                    Timber.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                    params.put("token",userToken);
                    Timber.d(TAG, "token " + userToken);
                    return params;
                }
            };

            stringRequest.setRetryPolicy(new RetryPolicy() {
                @Override
                public int getCurrentTimeout() {
                    Timber.d(TAG, "getCurrentTimeout called");
                    return VOLLEY_TIME_OUT_5_SECONDS;
                }
                @Override
                public int getCurrentRetryCount() {
                    Timber.d(TAG, "getCurrentRetryCount called");
                    return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                }
                @Override
                public void retry(VolleyError error) throws VolleyError {
                    VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                    Timber.d(TAG, "retry called");
                    Timber.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                    if(VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS){
                        /* Restart app maybe */
                        Timber.d(TAG, "Failed to update token !");
                        throw error;
                    }
                }
            });
            // Add a request (in this example, called stringRequest) to your RequestQueue.
            MySingleton.getInstance(context).addToRequestQueue(stringRequest);
        }
    }

    public static void setSnackbar(CoordinatorLayout coordinatorLayout, String message, String type) {
        Snackbar snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                .setAction("Action", null);
        switch (type) {
            case "alert":
                General.ColoredSnackbar.alert(snackbar).show();
                break;
            case "info":
                General.ColoredSnackbar.info(snackbar).show();
                break;
            case "warning":
                General.ColoredSnackbar.warning(snackbar).show();
                break;
            case "confirm":
                General.ColoredSnackbar.confirm(snackbar).show();
                break;
            default:
                General.ColoredSnackbar.info(snackbar).show();
                break;
        }
    }

    public static void setFirebaseStorageSize(Context context, final long size) {
        String url = URL_API + SUBSCRIPTION_ADD_TO_SIZE_OF_FIREBASE_STORAGE;
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        if(IS_COMPRESSED > 0){
            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                    Timber.d(TAG, "Response " + response);
                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();
                    boolean error;
                    String errorMessage;
                    boolean result;

                    if (!response.isEmpty()) {
                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                        error = responseObjectModel.isError();
                        errorMessage = responseObjectModel.getErrorMessage();
                        result = responseObjectModel.getResponse();

                        if (error) {
                            Timber.d(TAG, "Failed set storage !");
                        } else {
                            if (result) {
                                Timber.d(TAG, "Storage set !");
                            } else {
                                Timber.d(TAG, "Failed set storage !"+errorMessage);
                            }
                        }
                    } else {
                        Timber.d(TAG, "Failed set storage !");
                    }
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    Timber.d(TAG, "Failed set storage !");
                    // Toast.makeText(this,"Error...",Toast.LENGTH_SHORT).show();
                    error.printStackTrace();
                }
            }) {
                @Override
                public String getBodyContentType() {
                    return "application/x-www-form-urlencoded; charset=UTF-8";
                }

                @Override
                protected Map<String, String> getParams() throws AuthFailureError {
                    Map<String, String> params = new HashMap<String, String>();
                    params.put("user_id", USER_ID);
                    params.put("user_prime_id", String.valueOf(USER_PRIME_ID));
                    params.put("user_account_id", String.valueOf(USER_ACCOUNT_ID));
                    params.put("user_sub_account_type", USER_SUB_ACCOUNT_TYPE);
                    params.put("public_api_token", PUBLIC_API_TOKEN);
                    params.put("is_prime", IS_PRIME_STRING);
                    params.put("is_compressed", String.valueOf(IS_COMPRESSED));
                    params.put("school_id", String.valueOf(SCHOOL_ID));

                    Timber.d(TAG, "user_id " + USER_ID);
                    Timber.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                    Timber.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                    Timber.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                    Timber.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                    Timber.d(TAG, "is_prime " + IS_PRIME_STRING);
                    Timber.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                    Timber.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                    params.put("size", String.valueOf(size));
                    Timber.d(TAG, "size " + String.valueOf(size));
                    return params;
                }
            };

            gZipRequest.setRetryPolicy(new RetryPolicy() {
                @Override
                public int getCurrentTimeout() {
                    Timber.d(TAG, "getCurrentTimeout called");
                    return VOLLEY_TIME_OUT_15_SECONDS;
                }
                @Override
                public int getCurrentRetryCount() {
                    Timber.d(TAG, "getCurrentRetryCount called");
                    return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                }
                @Override
                public void retry(VolleyError error) throws VolleyError {
                    VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                    Timber.d(TAG, "retry called");
                    Timber.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                    if(VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS){
                        /* Restart app maybe */
                        Timber.d(TAG, "Failed to update token !");
                        throw error;
                    }
                }
            });
            // Add a request (in this example, called gZipRequest) to your RequestQueue.
            MySingleton.getInstance(context).addToRequestQueue(gZipRequest);
        }else{
            StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                    Timber.d(TAG, "Response " + response);
                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();
                    boolean error;
                    String errorMessage;
                    boolean result;

                    if (!response.isEmpty()) {
                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                        error = responseObjectModel.isError();
                        errorMessage = responseObjectModel.getErrorMessage();
                        result = responseObjectModel.getResponse();

                        if (error) {
                            Timber.d(TAG, "Failed set storage !");
                        } else {
                            if (result) {
                                Timber.d(TAG, "Storage set !");
                            } else {
                                Timber.d(TAG, "Failed set storage !"+errorMessage);
                            }
                        }
                    } else {
                        Timber.d(TAG, "Failed set storage !");
                    }
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    Timber.d(TAG, "Failed set storage !");
                    // Toast.makeText(this,"Error...",Toast.LENGTH_SHORT).show();
                    error.printStackTrace();
                }
            }) {
                @Override
                public String getBodyContentType() {
                    return "application/x-www-form-urlencoded; charset=UTF-8";
                }

                @Override
                protected Map<String, String> getParams() throws AuthFailureError {
                    Map<String, String> params = new HashMap<String, String>();
                    params.put("user_id", USER_ID);
                    params.put("user_prime_id", String.valueOf(USER_PRIME_ID));
                    params.put("user_account_id", String.valueOf(USER_ACCOUNT_ID));
                    params.put("user_sub_account_type", USER_SUB_ACCOUNT_TYPE);
                    params.put("public_api_token", PUBLIC_API_TOKEN);
                    params.put("is_prime", IS_PRIME_STRING);
                    params.put("is_compressed", String.valueOf(IS_COMPRESSED));
                    params.put("school_id", String.valueOf(SCHOOL_ID));

                    Timber.d(TAG, "user_id " + USER_ID);
                    Timber.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                    Timber.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                    Timber.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                    Timber.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                    Timber.d(TAG, "is_prime " + IS_PRIME_STRING);
                    Timber.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                    Timber.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                    params.put("size", String.valueOf(size));
                    Timber.d(TAG, "size " + String.valueOf(size));
                    return params;
                }
            };

            stringRequest.setRetryPolicy(new RetryPolicy() {
                @Override
                public int getCurrentTimeout() {
                    Timber.d(TAG, "getCurrentTimeout called");
                    return VOLLEY_TIME_OUT_15_SECONDS;
                }
                @Override
                public int getCurrentRetryCount() {
                    Timber.d(TAG, "getCurrentRetryCount called");
                    return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                }
                @Override
                public void retry(VolleyError error) throws VolleyError {
                    VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                    Timber.d(TAG, "retry called");
                    Timber.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                    if(VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS){
                        /* Restart app maybe */
                        Timber.d(TAG, "Failed to update token !");
                        throw error;
                    }
                }
            });
            // Add a request (in this example, called stringRequest) to your RequestQueue.
            MySingleton.getInstance(context).addToRequestQueue(stringRequest);
        }
    }

    public static Bitmap getCircularBitmap(Bitmap bitmap) {
        Bitmap output;

        if (bitmap.getWidth() > bitmap.getHeight()) {
            output = Bitmap.createBitmap(bitmap.getHeight(), bitmap.getHeight(), Bitmap.Config.ARGB_8888);
        } else {
            output = Bitmap.createBitmap(bitmap.getWidth(), bitmap.getWidth(), Bitmap.Config.ARGB_8888);
        }

        Canvas canvas = new Canvas(output);

        final int color = 0xff424242;
        final Paint paint = new Paint();
        final Rect rect = new Rect(0, 0, bitmap.getWidth(), bitmap.getHeight());

        float r = 0;

        if (bitmap.getWidth() > bitmap.getHeight()) {
            r = bitmap.getHeight() / 2;
        } else {
            r = bitmap.getWidth() / 2;
        }

        paint.setAntiAlias(true);
        canvas.drawARGB(0, 0, 0, 0);
        paint.setColor(color);
        canvas.drawCircle(r, r, r, paint);
        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
        canvas.drawBitmap(bitmap, rect, rect, paint);
        bitmap.recycle();
        return output;
    }

    public static ArrayList<GifEmotionsModel> addGifBarEmoji(ArrayList<GifEmotionsModel> gifEmotionsModelArrayList){
        GifEmotionsModel gifEmotionsModelArrayListTemp;
        for (int i = 0; i < 60; i++) {
            gifEmotionsModelArrayListTemp = new GifEmotionsModel();
            switch (i) {
                case 0: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f61c);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("1");
                }
                break;
                case 1: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_270a);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_270a");
                }
                break;
                case 2: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_261d);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_261d");
                }
                break;
                case 3: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_2614);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_2614");
                }
                break;
                case 4: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_2600);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_2600");
                }
                break;
                case 5: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f990);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f990");
                }
                break;
                case 6: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f988);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f988");
                }
                break;
                case 7: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f984);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f984");
                }
                break;
                case 8: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f980);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f980");
                }
                break;
                case 9: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f937);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f937");
                }
                break;
                case 10: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f935);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f935");
                }
                break;
                case 11: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f934);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f934");
                }
                break;
                case 12: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f933);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f933");
                }
                break;
                case 13: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f926);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f926");
                }
                break;
                case 14: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f925);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f925");
                }
                break;
                case 15: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f924);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f924");
                }
                break;
                case 16: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f923);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f923");
                }
                break;
                case 17: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f922);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f922");
                }
                break;
                case 18: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f921);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f921");
                }
                break;
                case 19: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f920);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f920");
                }
                break;
                case 20: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f91e);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f91e");
                }
                break;
                case 21: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f91d);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f91d");
                }
                break;
                case 22: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f918);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f918");
                }
                break;
                case 23: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f915);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f915");
                }
                break;
                case 24: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f914);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f914");
                }
                break;
                case 25: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f913);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f913");
                }
                break;
                case 26: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f911);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f911");
                }
                break;
                case 27: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f910);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f910");
                }
                break;
                case 28: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f64f);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f64f");
                }
                break;
                case 29: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f64c);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f64c");
                }
                break;
                case 30: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f645);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f645");
                }
                break;
                case 31: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f644);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f644");
                }
                break;
                case 32: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f643);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f643");
                }
                break;
                case 33: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f642);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f642");
                }
                break;
                case 34: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f637);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f637");
                }
                break;
                case 35: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f635);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f635");
                }
                break;
                case 36: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f634);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f634");
                }
                break;
                case 37: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f632);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f632");
                }
                break;
                case 38: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f631);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f631");
                }
                break;
                case 39: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f62b);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f62b");
                }
                break;
                case 40: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f625);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f625");
                }
                break;
                case 41: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f621);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f621");
                }
                break;
                case 42: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f61b);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f61b");
                }
                break;
                case 43: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f618);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f618");
                }
                break;
                case 44: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f611);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f611");
                }
                break;
                case 45: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f60e);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f60e");
                }
                break;
                case 46: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f60d);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f60d");
                }
                break;
                case 47: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f609);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f609");
                }
                break;
                case 48: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f607);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f607");
                }
                break;
                case 49: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f605);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f605");
                }
                break;
                case 50: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f602);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f602");
                }
                break;
                case 51: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f601);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f601");
                }
                break;
                case 52: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f600);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f600");
                }
                break;
                case 53: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f596);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f596");
                }
                break;
                case 54: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f595);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f595");
                }
                break;
                case 55: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f525);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f525");
                }
                break;
                case 56: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f487);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f487");
                }
                break;
                case 57: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f483);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f483");
                }
                break;
                case 58: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f481);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f481");
                }
                break;
                case 59: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f478);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f478");
                }
                break;
                /*case 60: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f475);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f475");
                }
                break;
                case 61: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f474);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f474");
                }
                break;
                case 62: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f470);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f470");
                }
                break;
                case 63: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f468_1f469_1f467_1f466);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f468_1f469_1f467_1f466");
                }
                break;
                case 64: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f422);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f422");
                }
                break;
                case 65: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f409);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f409");
                }
                break;
                case 66: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f393);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f393");
                }
                break;
                case 67: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f385);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f385");
                }
                break;
                case 68: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f344);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f344");
                }
                break;
                case 69: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f315);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f315");
                }
                break;
                case 70: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f60b);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f60b");
                }
                break;
                case 71: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f60a);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f60a");
                }
                break;
                case 72: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f57a);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f57a");
                }
                break;
                case 73: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f4aa);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f4aa");
                }
                break;
                case 74: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f4a9);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f4a9");
                }
                break;
                case 75: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f48b);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f48b");
                }
                break;
                case 76: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f47f);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f47f");
                }
                break;
                case 77: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f47d);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f47d");
                }
                break;
                case 78: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f47b);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f47b");
                }
                break;
                case 79: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f46f);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f46f");
                }
                break;
                case 80: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f46e);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f46e");
                }
                break;
                case 81: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f46d);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f46d");
                }
                break;
                case 82: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f46c);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f46c");
                }
                break;
                case 83: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f46b);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f46b");
                }
                break;
                case 84: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f44a);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f44a");
                }
                break;
                case 85: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f43c);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f43c");
                }
                break;
                case 86: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f42d);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f42d");
                }
                break;
                case 87: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f42c);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f42c");
                }
                break;
                case 88: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f41d);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f41d");
                }
                break;
                case 89: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f40d);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f40d");
                }
                break;
                case 90: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f40c);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f40c");
                }
                break;
                case 91: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f3c3);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f3c3");
                }
                break;
                case 92: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f30d);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f30d");
                }
                break;
                case 93: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f30a);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f30a");
                }
                break;
                case 94: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f1ee_1f1f3);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f1ee_1f1f3");
                }
                break;*/
                default: {
                    gifEmotionsModelArrayListTemp.setImage(R.drawable.emoji_1f30a);
                    gifEmotionsModelArrayListTemp.setGifEmotionId("emoji_1f30a");
                }
                break;
            }
            gifEmotionsModelArrayList.add(gifEmotionsModelArrayListTemp);
        }
        return gifEmotionsModelArrayList;
    }

    public class PrefixEditText extends AppCompatEditText {
        float mOriginalLeftPadding = -1;

        public PrefixEditText(Context context) {
            super(context);
        }

        public PrefixEditText(Context context, AttributeSet attrs) {
            super(context, attrs);
        }

        public PrefixEditText(Context context, AttributeSet attrs,
                              int defStyleAttr) {
            super(context, attrs, defStyleAttr);
        }

        @Override
        protected void onMeasure(int widthMeasureSpec,
                                 int heightMeasureSpec) {
            super.onMeasure(widthMeasureSpec, heightMeasureSpec);
            calculatePrefix();
        }

        private void calculatePrefix() {
            if (mOriginalLeftPadding == -1) {
                String prefix = (String) getTag();
                float[] widths = new float[prefix.length()];
                getPaint().getTextWidths(prefix, widths);
                float textWidth = 0;
                for (float w : widths) {
                    textWidth += w;
                }
                mOriginalLeftPadding = getCompoundPaddingLeft();
                setPadding((int) (textWidth + mOriginalLeftPadding),
                        getPaddingRight(), getPaddingTop(),
                        getPaddingBottom());
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            String prefix = (String) getTag();
            canvas.drawText(prefix, mOriginalLeftPadding,
                    getLineBounds(0, null), getPaint());
        }
    }

    public static boolean isEmailValid(String email){
        Pattern pattern = Patterns.EMAIL_ADDRESS;
        Matcher matcher = pattern.matcher(email);
        return matcher.matches();
    }

    public static  String getBloodGroupFromAdapterPosition(int position){
        switch (position){
            case 0:{
            }return "NA";
            
            case 1:{
                }return "O +";

            case 2:{
                }return "O -";

            case 3:{
                }return "A +";

            case 4:{
                }return "A -";

            case 5:{
                }return "B +";

            case 6:{
                }return "B -";

            case 7:{
                }return "AB +";

            case 8:{
                }return "AB -";

            default:{
                }return "AB -";
        }
    }

    public static  int getAdapterPositionFromBloodGroup(String bloodGroup){
        switch (bloodGroup){
            case "NA":{
            }return 0;

            case "O +":{
            }return 1;

            case "O -":{
            }return 2;

            case "A +":{
            }return 3;

            case "A -":{
            }return 4;

            case "B +":{
            }return 5;

            case "B -":{
            }return 6;

            case "AB +":{
            }return 7;

            case "AB -":{
            }return 8;

            default:{
            }return 0;
        }
    }

    public static  String getNoticeTypeFromAdapterPosition(int position){
        switch (position){
            case 0:{
            }return "school";

            case 1:{
            }return "class";

            case 2:{
            }return "division";

            case 3:{
            }return "students";

            case 4:{
            }return "teachers";

            case 5:{
            }return "staff";

            case 6:{
            }return "guardians";

            case 7:{
            }return "employees";

            case 8:{
            }return "ex_students";

            case 9:{
            }return "individual";

            case 10:{
            }return "all_class_teachers";

            case 11:{
            }return "all_subject_teachers";

            default:{
            }return "school";
        }
    }

    public static  int getAdapterPositionFromNoticeType(String noticeType,Context context){
        
        if(noticeType.equalsIgnoreCase(context.getResources().getString(R.string.notice_for_spinner_text_school))){
            return 0;
        }else if(noticeType.equalsIgnoreCase(context.getResources().getString(R.string.notice_for_spinner_text_class))){
            return 1;
        }else if(noticeType.equalsIgnoreCase(context.getResources().getString(R.string.notice_for_spinner_text_division))){
            return 2;
        }else if(noticeType.equalsIgnoreCase(context.getResources().getString(R.string.notice_for_spinner_text_students))){
            return 3;
        }else if(noticeType.equalsIgnoreCase(context.getResources().getString(R.string.notice_for_spinner_text_teachers))){
            return 4;
        }else if(noticeType.equalsIgnoreCase(context.getResources().getString(R.string.notice_for_spinner_text_staff))){
            return 5;
        }else if(noticeType.equalsIgnoreCase(context.getResources().getString(R.string.notice_for_spinner_text_guardians))){
            return 6;
        }else if(noticeType.equalsIgnoreCase(context.getResources().getString(R.string.notice_for_spinner_text_employees))){
            return 7;
        }else if(noticeType.equalsIgnoreCase(context.getResources().getString(R.string.notice_for_spinner_text_ex_students))){
            return 8;
        }else if(noticeType.equalsIgnoreCase(context.getResources().getString(R.string.notice_for_spinner_text_individual))){
            return 9;
        }else if(noticeType.equalsIgnoreCase(context.getResources().getString(R.string.notice_for_spinner_text_all_class_teachers))){
            return 10;
        }else if(noticeType.equalsIgnoreCase(context.getResources().getString(R.string.notice_for_spinner_text_all_subject_teachers))){
            return 11;
        }else{
            return 0;
        }
    }

    public static  String getHolidayForFromAdapterPosition(int position){
        switch (position){
            case 0:{
            }return "all";

            case 1:{
            }return "school";

            case 2:{
            }return "class";

            case 3:{
            }return "division";

            case 4:{
            }return "students";

            case 5:{
            }return "teachers";

            case 6:{
            }return "staff";

            case 7:{
            }return "individual";
            
            default:{
            }return "all";
        }
    }

    public static  int getAdapterPositionFromHolidayFor(String holidayFor,Context context){

        if(holidayFor.equalsIgnoreCase(context.getResources().getString(R.string.holiday_for_spinner_text_all))){
            return 0;
        }else if(holidayFor.equalsIgnoreCase(context.getResources().getString(R.string.holiday_for_spinner_text_school))){
            return 1;
        }else if(holidayFor.equalsIgnoreCase(context.getResources().getString(R.string.holiday_for_spinner_text_class))){
            return 2;
        }else if(holidayFor.equalsIgnoreCase(context.getResources().getString(R.string.holiday_for_spinner_text_division))){
            return 3;
        }else if(holidayFor.equalsIgnoreCase(context.getResources().getString(R.string.holiday_for_spinner_text_students))){
            return 4;
        }else if(holidayFor.equalsIgnoreCase(context.getResources().getString(R.string.holiday_for_spinner_text_teachers))){
            return 5;
        }else if(holidayFor.equalsIgnoreCase(context.getResources().getString(R.string.holiday_for_spinner_text_staff))){
            return 6;
        }else if(holidayFor.equalsIgnoreCase(context.getResources().getString(R.string.holiday_for_spinner_text_individual))){
            return 7;
        }else {
            return 0;
        }
    }

    public static  String getStaffUserSubAccountTypeFromAdapterPosition(int position){
        switch (position){
            case 0:{
            }return "Staff";

            case 1:{
            }return "StaffTypeA";

            case 2:{
            }return "StaffTypeB";

            case 3:{
            }return "StaffTypeC";

            case 4:{
            }return "StaffTypeD";

            default:{
            }return "Staff";
        }
    }

    public static  int getAdapterPositionFromStaffUserSubAccountType(String staffUserSubAccountType){
        switch (staffUserSubAccountType){
            case "Staff":{
            }return 0;

            case "StaffTypeA":{
            }return 1;

            case "StaffTypeB":{
            }return 2;

            case "StaffTypeC":{
            }return 3;

            case "StaffTypeD":{
            }return 4;

            default:{
            }return 0;
        }
    }

    public static String ordinal(int i) {
        String[] suffixes = new String[] { " th", " st", " nd", " rd", " th", " th", " th", " th", " th", " th" };
        switch (i % 100) {
            case 11:
            case 12:
            case 13:
                return i + " th";
            default:
                return i + suffixes[i % 10];

        }
    }

    public static String dayTextFromDayNumber(int i) {
        switch (i) {
            case 1: {
            }return "Mon";

            case 2: {
            }return "Tue";

            case 3: {
            }return "Wed";

            case 4: {
            }return "Thu";

            case 5: {
            }return "Fri";

            case 6: {
            }return "Sat";

            case 7: {
            }return "Sun";

            default: {
            }return "Mon";
        }
    }

    public static String monthTextFromMonthNumber(int i) {
        switch (i) {
            case 1: {
            }return "Jan";

            case 2: {
            }return "Feb";

            case 3: {
            }return "Mar";

            case 4: {
            }return "Apr";

            case 5: {
            }return "May";

            case 6: {
            }return "Jun";

            case 7: {
            }return "Jul";

            case 8: {
            }return "Aug";

            case 9: {
            }return "Sep";

            case 10: {
            }return "Oct";

            case 11: {
            }return "Nov";

            case 12: {
            }return "Dec";

            default: {
            }return "Dec";
        }
    }
    
    public class SuffixEditText extends AppCompatEditText {
        float mOriginalRightPadding = -1;

        public SuffixEditText(Context context) {
            super(context);
        }

        public SuffixEditText(Context context, AttributeSet attrs) {
            super(context, attrs);
        }

        public SuffixEditText(Context context, AttributeSet attrs,
                              int defStyleAttr) {
            super(context, attrs, defStyleAttr);
        }

        @Override
        protected void onMeasure(int widthMeasureSpec,
                                 int heightMeasureSpec) {
            super.onMeasure(widthMeasureSpec, heightMeasureSpec);
            calculateSuffix();
        }

        private void calculateSuffix() {
            if (mOriginalRightPadding == -1) {
                String suffix = (String) getTag();
                float[] widths = new float[suffix.length()];
                getPaint().getTextWidths(suffix, widths);
                float textWidth = 0;
                for (float w : widths) {
                    textWidth += w;
                }
                mOriginalRightPadding = getCompoundPaddingRight();
                setPadding((int) (textWidth + mOriginalRightPadding),
                        getPaddingLeft(), getPaddingTop(),
                        getPaddingBottom());
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            String prefix = (String) getTag();
            canvas.drawText(prefix, mOriginalRightPadding,
                    getLineBounds(0, null), getPaint());
        }
    }

    public static void supervisorCheckNavigateCode(DrawerLayout drawerLayout,
                                                   Context context,
                                                   CoordinatorLayout coordinatorLayout){
        Gson gson = new Gson();
        Intent intentSupervisor = new Intent(context, RequestsMyListActivity.class);
        intentSupervisor.putExtra("activity_title", "My supervisor requests");
        intentSupervisor.putExtra("request_type", "my_supervisor_requests");
        SharedPreferences sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        switch(USER_ACCOUNT_TYPE){
            case "teacher":{
                String registrationAccountTeacherString = sharedPreferences.getString("registration_account_teacher", "default");
                RegistrationAccountTeacher registrationAccountTeacher = gson.fromJson(registrationAccountTeacherString, RegistrationAccountTeacher.class);
                if(registrationAccountTeacher.getHasSupervisor() > 0){
                    drawerLayout.closeDrawers();
                    context.startActivity(intentSupervisor);
                }else{
                    drawerLayout.closeDrawers();
                    setSnackbar(coordinatorLayout,"Supervisor has'nt been assigned to you yet !","info");
                }
            }break;

            case "staff":{
                String registrationAccountStaffString = sharedPreferences.getString("registration_account_staff", "default");
                RegistrationAccountStaff registrationAccountStaff = gson.fromJson(registrationAccountStaffString, RegistrationAccountStaff.class);
                if(registrationAccountStaff.getHasSupervisor() > 0){
                    drawerLayout.closeDrawers();
                    context.startActivity(intentSupervisor);
                }else{
                    drawerLayout.closeDrawers();
                    setSnackbar(coordinatorLayout,"Supervisor has'nt been assigned to you yet !","info");
                }
            }break;

            case "principal":{
                String registrationAccountPrincipalString = sharedPreferences.getString("registration_account_principal", "default");
                RegistrationAccountPrincipal registrationAccountPrincipal = gson.fromJson(registrationAccountPrincipalString, RegistrationAccountPrincipal.class);
                if(registrationAccountPrincipal.getHasSupervisor() > 0){
                    drawerLayout.closeDrawers();
                    context.startActivity(intentSupervisor);
                }else{
                    drawerLayout.closeDrawers();
                    setSnackbar(coordinatorLayout,"Supervisor has'nt been assigned to you yet !","info");
                }
            }break;
        }
    }

    public static void setStudentNavigationHeader(NavigationView navigationViewMenu, final Context context){
        navigationViewMenu.getMenu().clear();
        navigationViewMenu.inflateMenu(R.menu.nav_menu_student_drawer);

        ColorDrawable colorDrawable = new ColorDrawable(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerBackground(USER_SUB_ACCOUNT_TYPE)));
        navigationViewMenu.setItemBackground(colorDrawable);

        if (String.valueOf(USER_SUB_ACCOUNT_TYPE).equals("Student") ||
                String.valueOf(USER_SUB_ACCOUNT_TYPE).equals("MaleStudent") ||
                String.valueOf(USER_SUB_ACCOUNT_TYPE).equals("MaleStudentSr")) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                navigationViewMenu.setItemTextColor(context.getResources().getColorStateList(R.color.drawer_item_male_student, context.getTheme()));
                navigationViewMenu.setItemIconTintList(context.getResources().getColorStateList(R.color.drawer_icon_male_student, context.getTheme()));
            } else {
                navigationViewMenu.setItemTextColor(context.getResources().getColorStateList(R.color.drawer_item_male_student));
                navigationViewMenu.setItemIconTintList(context.getResources().getColorStateList(R.color.drawer_icon_male_student));
            }
        } else if (String.valueOf(USER_SUB_ACCOUNT_TYPE).equals("FemaleStudent") ||
                String.valueOf(USER_SUB_ACCOUNT_TYPE).equals("FemaleStudentSr")) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                navigationViewMenu.setItemTextColor(context.getResources().getColorStateList(R.color.drawer_item_female_student, context.getTheme()));
                navigationViewMenu.setItemIconTintList(context.getResources().getColorStateList(R.color.drawer_icon_female_student, context.getTheme()));
            } else {
                navigationViewMenu.setItemTextColor(context.getResources().getColorStateList(R.color.drawer_item_female_student));
                navigationViewMenu.setItemIconTintList(context.getResources().getColorStateList(R.color.drawer_icon_female_student));
            }
        }

        View header = navigationViewMenu.inflateHeaderView(R.layout.nav_header_student);

        CircleImageView circleImageViewProfileImage = header.findViewById(R.id.circle_image_view_user_pic);
        RelativeLayout relativeLayoutInnerTextViewUserAbb = header.findViewById(R.id.relative_layout_inner_text_view_user_abb);
        TextView textViewUserAbb = header.findViewById(R.id.text_view_user_abb);
        textViewUserAbb.setTypeface(mTypefaceHeading);
        textViewUserAbb.setTextColor(ContextCompat.getColor(context, R.color.ColorWhite));

        TextView textViewUserName = header.findViewById(R.id.text_view_user_name);
        textViewUserName.setTypeface(mTypefaceHeading);
        textViewUserName.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderText(USER_SUB_ACCOUNT_TYPE)));

        TextView textViewRollNumber = header.findViewById(R.id.text_view_roll_number);
        textViewRollNumber.setTypeface(mTypefaceHeading);
        textViewRollNumber.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderText(USER_SUB_ACCOUNT_TYPE)));

        TextView textViewClassDivision = header.findViewById(R.id.text_view_class_division);
        textViewClassDivision.setTypeface(mTypefaceHeading);
        textViewClassDivision.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderText(USER_SUB_ACCOUNT_TYPE)));

        TextView textViewClassTeacher = header.findViewById(R.id.text_view_class_teacher);
        textViewClassTeacher.setTypeface(mTypefaceHeading);
        textViewClassTeacher.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderText(USER_SUB_ACCOUNT_TYPE)));

        TextView textViewEmail = header.findViewById(R.id.text_view_email);
        textViewEmail.setTypeface(mTypefaceHeading);
        textViewEmail.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderText(USER_SUB_ACCOUNT_TYPE)));

        SharedPreferences sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);

        String email = sharedPreferences.getString("google_profile_email", "default@gmail.com");
        Gson gson = new Gson();

        String registrationAccountStudentString = sharedPreferences.getString("registration_account_student", "default");
        RegistrationAccountStudent registrationAccountStudent = gson.fromJson(registrationAccountStudentString, RegistrationAccountStudent.class);
        
        if(!registrationAccountStudentString.equalsIgnoreCase("default")){
            textViewEmail.setText(email);
            textViewUserName.setText(registrationAccountStudent.getStudentFirstName() + " "+registrationAccountStudent.getStudentLastName());
            textViewRollNumber.setText("Roll number - "+registrationAccountStudent.getRollNumber());
            textViewClassDivision.setText("Division - "+registrationAccountStudent.getSchoolDivName()+
                    "\nClass - "+registrationAccountStudent.getSchoolClassName());

            if(registrationAccountStudent.getHasClassTeacher() > 0){
                textViewClassTeacher.setVisibility(View.VISIBLE);
                textViewClassTeacher.setText("Class teacher - "+registrationAccountStudent.getClassTeacherName());
            }else{
                textViewClassTeacher.setVisibility(View.GONE);
            }

            if(registrationAccountStudent.getStudentHasImage() > 0){
                circleImageViewProfileImage.setVisibility(View.VISIBLE);
                relativeLayoutInnerTextViewUserAbb.setVisibility(View.GONE);
                if (!registrationAccountStudent.getStudentImageLink().equalsIgnoreCase("Default")) {
                    if (registrationAccountStudent.getStudentImageLink().endsWith("gif")) {
                        Glide.with(context)
                                .load(registrationAccountStudent.getStudentImageLink())
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewProfileImage);
                    } else {
                        Glide.with(context)
                                .asBitmap()
                                .load(registrationAccountStudent.getStudentImageLink())
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewProfileImage);
                    }
                } else {
                    Glide.with(circleImageViewProfileImage.getContext()).clear(
                            circleImageViewProfileImage.getRootView());
                    circleImageViewProfileImage.setImageResource(R.mipmap.ic_launcher);
                }
            }else{
                circleImageViewProfileImage.setVisibility(View.GONE);
                relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                textViewUserAbb.setVisibility(View.VISIBLE);

                textViewUserAbb.setText(registrationAccountStudent.getStudentAbb());
                relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(
                        relativeLayoutInnerTextViewUserAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewUserAbb.setBackground(ContextCompat.getDrawable(
                        textViewUserAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            }

            header.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderBackground(USER_SUB_ACCOUNT_TYPE)));
            circleImageViewProfileImage.setBorderColor(ContextCompat.getColor(context, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            circleImageViewProfileImage.setBorderWidth(AppConstants.CIRCLE_STROKE_SMALL);
            navigationViewMenu.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerBackground(USER_SUB_ACCOUNT_TYPE)));

            circleImageViewProfileImage.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(v.getContext(), SelfUserProfileActivity.class);
                    Activity activity = (Activity) context;
                    activity.overridePendingTransition(R.anim.open_next, R.anim.close_main);
                    context.startActivity(intent);
                }
            });
        }
    }

    public static void setTeacherNavigationHeader(NavigationView navigationViewMenu, final Context context) {
        navigationViewMenu.getMenu().clear();
        navigationViewMenu.inflateMenu(R.menu.nav_menu_teacher_drawer);

        ColorDrawable colorDrawable = new ColorDrawable(ContextCompat.getColor(context,
                ColorProvider.ColorNavigationDrawerBackground(USER_SUB_ACCOUNT_TYPE)));
        navigationViewMenu.setItemBackground(colorDrawable);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            navigationViewMenu.setItemTextColor(context.getResources().getColorStateList(
                    R.color.drawer_item_teacher, context.getTheme()));
            navigationViewMenu.setItemIconTintList(context.getResources().getColorStateList(
                    R.color.drawer_icon_teacher, context.getTheme()));
        } else {
            navigationViewMenu.setItemTextColor(context.getResources().getColorStateList(
                    R.color.drawer_item_teacher));
            navigationViewMenu.setItemIconTintList(context.getResources().getColorStateList(
                    R.color.drawer_icon_teacher));
        }

        View header = navigationViewMenu.inflateHeaderView(R.layout.nav_header_teacher);

        CircleImageView circleImageViewProfileImage = header.findViewById(R.id.circle_image_view_user_pic);
        RelativeLayout relativeLayoutInnerTextViewUserAbb = header.findViewById(R.id.relative_layout_inner_text_view_user_abb);
        TextView textViewUserAbb = header.findViewById(R.id.text_view_user_abb);
        textViewUserAbb.setTypeface(mTypefaceHeading);
        textViewUserAbb.setTextColor(ContextCompat.getColor(context, R.color.ColorWhite));

        TextView textViewUserName = header.findViewById(R.id.text_view_user_name);
        textViewUserName.setTypeface(mTypefaceHeading);
        textViewUserName.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderText(USER_SUB_ACCOUNT_TYPE)));

        TextView textViewJobTitle = header.findViewById(R.id.text_view_job_title);
        textViewJobTitle.setTypeface(mTypefaceHeading);
        textViewJobTitle.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderText(USER_SUB_ACCOUNT_TYPE)));

        TextView textViewClassTeacher = header.findViewById(R.id.text_view_class_teacher);
        textViewClassTeacher.setTypeface(mTypefaceHeading);
        textViewClassTeacher.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderText(USER_SUB_ACCOUNT_TYPE)));

        TextView textViewEmail = header.findViewById(R.id.text_view_email);
        textViewEmail.setTypeface(mTypefaceHeading);
        textViewEmail.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderText(USER_SUB_ACCOUNT_TYPE)));

        SharedPreferences sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);

        String email = sharedPreferences.getString("google_profile_email", "default@gmail.com");
        Gson gson = new Gson();

        String registrationAccountTeacherString = sharedPreferences.getString("registration_account_teacher", "default");
        RegistrationAccountTeacher registrationAccountTeacher = gson.fromJson(registrationAccountTeacherString, RegistrationAccountTeacher.class);

        if(!registrationAccountTeacherString.equalsIgnoreCase("default")){
            textViewEmail.setText(email);
            textViewUserName.setText(registrationAccountTeacher.getTeacherFirstName() + " "+registrationAccountTeacher.getTeacherLastName());
            textViewJobTitle.setText("Job title - "+registrationAccountTeacher.getTeacherJobTitle());

            if(registrationAccountTeacher.getIsClassTeacher() > 0){
                textViewClassTeacher.setVisibility(View.VISIBLE);
                textViewClassTeacher.setText("Class teacher of division - "+registrationAccountTeacher.getClassTeacherDivisionName());
            }else{
                textViewClassTeacher.setVisibility(View.GONE);
            }

            if(registrationAccountTeacher.getTeacherHasImage() > 0){
                circleImageViewProfileImage.setVisibility(View.VISIBLE);
                relativeLayoutInnerTextViewUserAbb.setVisibility(View.GONE);
                if (!registrationAccountTeacher.getTeacherImageLink().equalsIgnoreCase("Default")) {
                    if (registrationAccountTeacher.getTeacherImageLink().endsWith("gif")) {
                        Glide.with(context)
                                .load(registrationAccountTeacher.getTeacherImageLink())
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewProfileImage);
                    } else {
                        Glide.with(context)
                                .asBitmap()
                                .load(registrationAccountTeacher.getTeacherImageLink())
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewProfileImage);
                    }
                } else {
                    Glide.with(circleImageViewProfileImage.getContext()).clear(
                            circleImageViewProfileImage.getRootView());
                    circleImageViewProfileImage.setImageResource(R.mipmap.ic_launcher);
                }
            }else{
                circleImageViewProfileImage.setVisibility(View.GONE);
                relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                textViewUserAbb.setVisibility(View.VISIBLE);

                textViewUserAbb.setText(registrationAccountTeacher.getTeacherAbb());
                relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(
                        relativeLayoutInnerTextViewUserAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewUserAbb.setBackground(ContextCompat.getDrawable(
                        textViewUserAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            }

            header.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderBackground(USER_SUB_ACCOUNT_TYPE)));
            circleImageViewProfileImage.setBorderColor(ContextCompat.getColor(context, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            circleImageViewProfileImage.setBorderWidth(AppConstants.CIRCLE_STROKE_SMALL);
            navigationViewMenu.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerBackground(USER_SUB_ACCOUNT_TYPE)));

            circleImageViewProfileImage.setOnClickListener(v -> {
                Intent intent = new Intent(v.getContext(), SelfUserProfileActivity.class);
                Activity activity = (Activity) context;
                activity.overridePendingTransition(R.anim.open_next, R.anim.close_main);
                context.startActivity(intent);
            });
        }
    }

    public static void setGuardianNavigationHeader(NavigationView navigationViewMenu, final Context context){
        if (USER_SUB_ACCOUNT_TYPE.equals("GuardianTypeA")) {
            navigationViewMenu.inflateMenu(R.menu.nav_menu_guardian_type_a_drawer);
        } else {
            if (USER_SUB_ACCOUNT_TYPE.equals("GuardianTypeB")) {
                navigationViewMenu.inflateMenu(R.menu.nav_menu_guardian_type_b_drawer);
            } else {
                navigationViewMenu.inflateMenu(R.menu.nav_menu_guardian_type_b_drawer);
            }
        }

        ColorDrawable colorDrawable = new ColorDrawable(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerBackground(USER_SUB_ACCOUNT_TYPE)));
        navigationViewMenu.setItemBackground(colorDrawable);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            navigationViewMenu.setItemTextColor(context.getResources().getColorStateList(R.color.drawer_item_guardian, context.getTheme()));
            navigationViewMenu.setItemIconTintList(context.getResources().getColorStateList(R.color.drawer_icon_guardian, context.getTheme()));
        } else {
            navigationViewMenu.setItemTextColor(context.getResources().getColorStateList(R.color.drawer_item_guardian));
            navigationViewMenu.setItemIconTintList(context.getResources().getColorStateList(R.color.drawer_icon_guardian));
        }

        View header = navigationViewMenu.inflateHeaderView(R.layout.nav_header_guardian);

        CircleImageView circleImageViewProfileImage = header.findViewById(R.id.circle_image_view_user_pic);
        RelativeLayout relativeLayoutInnerTextViewUserAbb = header.findViewById(R.id.relative_layout_inner_text_view_user_abb);
        TextView textViewUserAbb = header.findViewById(R.id.text_view_user_abb);
        textViewUserAbb.setTypeface(mTypefaceHeading);
        textViewUserAbb.setTextColor(ContextCompat.getColor(context, R.color.ColorWhite));

        TextView textViewUserName = header.findViewById(R.id.text_view_user_name);
        textViewUserName.setTypeface(mTypefaceHeading);
        textViewUserName.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderText(USER_SUB_ACCOUNT_TYPE)));

        TextView textViewEmail = header.findViewById(R.id.text_view_email);
        textViewEmail.setTypeface(mTypefaceHeading);
        textViewEmail.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderText(USER_SUB_ACCOUNT_TYPE)));

        TextView textViewUsingAccountFor = header.findViewById(R.id.text_view_using_account_for);
        textViewUsingAccountFor.setText("Using account for -");
        textViewUsingAccountFor.setTypeface(mTypefaceHeading);
        textViewUsingAccountFor.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderText(USER_SUB_ACCOUNT_TYPE)));

        RelativeLayout relativeLayoutImageMainUsingAccountFor = header.findViewById(R.id.relative_layout_image_main_using_account_for);
        CircleImageView circleImageViewUserPicUsingAccountFor = header.findViewById(R.id.circle_image_view_user_pic_using_account_for);
        RelativeLayout relativeLayoutInnerTextViewUserAbbUsingAccountFor = header.findViewById(R.id.relative_layout_inner_text_view_user_abb_using_account_for);
        TextView textViewUserAbbUsingAccountFor = header.findViewById(R.id.text_view_user_abb_using_account_for);
        textViewUserAbbUsingAccountFor.setTypeface(mTypefaceHeading);
        textViewUserAbbUsingAccountFor.setTextColor(ContextCompat.getColor(context, R.color.ColorWhite));

        RelativeLayout relativeLayoutImageMainStudentOne = header.findViewById(R.id.relative_layout_student_one_image_main);
        CircleImageView circleImageViewUserPicStudentOne = header.findViewById(R.id.circle_image_view_student_one_pic);
        RelativeLayout relativeLayoutInnerTextViewUserAbbStudentOne = header.findViewById(R.id.relative_layout_inner_text_view_student_one_abb);
        TextView textViewUserAbbStudentOne = header.findViewById(R.id.text_view_student_one_abb);
        textViewUserAbbStudentOne.setTypeface(mTypefaceHeading);
        textViewUserAbbStudentOne.setTextColor(ContextCompat.getColor(context, R.color.ColorWhite));

        RelativeLayout relativeLayoutImageMainStudentTwo = header.findViewById(R.id.relative_layout_student_two_image_main);
        CircleImageView circleImageViewUserPicStudentTwo = header.findViewById(R.id.circle_image_view_student_two_pic);
        RelativeLayout relativeLayoutInnerTextViewUserAbbStudentTwo = header.findViewById(R.id.relative_layout_inner_text_view_student_two_abb);
        TextView textViewUserAbbStudentTwo = header.findViewById(R.id.text_view_student_two_abb);
        textViewUserAbbStudentTwo.setTypeface(mTypefaceHeading);
        textViewUserAbbStudentTwo.setTextColor(ContextCompat.getColor(context, R.color.ColorWhite));

        RelativeLayout relativeLayoutImageMainStudentThree = header.findViewById(R.id.relative_layout_student_three_image_main);
        CircleImageView circleImageViewUserPicStudentThree = header.findViewById(R.id.circle_image_view_student_three_pic);
        RelativeLayout relativeLayoutInnerTextViewUserAbbStudentThree = header.findViewById(R.id.relative_layout_inner_text_view_student_three_abb);
        TextView textViewUserAbbStudentThree = header.findViewById(R.id.text_view_student_three_abb);
        textViewUserAbbStudentThree.setTypeface(mTypefaceHeading);
        textViewUserAbbStudentThree.setTextColor(ContextCompat.getColor(context, R.color.ColorWhite));

        RelativeLayout relativeLayoutImageMainStudentFour = header.findViewById(R.id.relative_layout_student_four_image_main);
        CircleImageView circleImageViewUserPicStudentFour = header.findViewById(R.id.circle_image_view_student_four_pic);
        RelativeLayout relativeLayoutInnerTextViewUserAbbStudentFour = header.findViewById(R.id.relative_layout_inner_text_view_student_four_abb);
        TextView textViewUserAbbStudentFour = header.findViewById(R.id.text_view_student_four_abb);
        textViewUserAbbStudentFour.setTypeface(mTypefaceHeading);
        textViewUserAbbStudentFour.setTextColor(ContextCompat.getColor(context, R.color.ColorWhite));

        RelativeLayout relativeLayoutImageMainStudentFive = header.findViewById(R.id.relative_layout_student_five_image_main);
        CircleImageView circleImageViewUserPicStudentFive = header.findViewById(R.id.circle_image_view_student_five_pic);
        RelativeLayout relativeLayoutInnerTextViewUserAbbStudentFive = header.findViewById(R.id.relative_layout_inner_text_view_student_five_abb);
        TextView textViewUserAbbStudentFive = header.findViewById(R.id.text_view_student_five_abb);
        textViewUserAbbStudentFive.setTypeface(mTypefaceHeading);
        textViewUserAbbStudentFive.setTextColor(ContextCompat.getColor(context, R.color.ColorWhite));

        TextView textViewStudentName = header.findViewById(R.id.text_view_student_name);
        textViewStudentName.setTypeface(mTypefaceHeading);
        textViewStudentName.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderText(USER_SUB_ACCOUNT_TYPE)));

        TextView textViewRollNumber = header.findViewById(R.id.text_view_roll_number);
        textViewRollNumber.setTypeface(mTypefaceHeading);
        textViewRollNumber.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderText(USER_SUB_ACCOUNT_TYPE)));

        TextView textViewClassDivision = header.findViewById(R.id.text_view_class_division);
        textViewClassDivision.setTypeface(mTypefaceHeading);
        textViewClassDivision.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderText(USER_SUB_ACCOUNT_TYPE)));

        TextView textViewClassTeacher = header.findViewById(R.id.text_view_class_teacher);
        textViewClassTeacher.setTypeface(mTypefaceHeading);
        textViewClassTeacher.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderText(USER_SUB_ACCOUNT_TYPE)));

        relativeLayoutImageMainUsingAccountFor.setVisibility(View.VISIBLE);

        SharedPreferences sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);

        Gson gson = new Gson();

        String registrationAccountGuardianString = sharedPreferences.getString("registration_account_guardian", "default");
        final RegistrationAccountGuardian registrationAccountGuardian = gson.fromJson(registrationAccountGuardianString, RegistrationAccountGuardian.class);

        if(!registrationAccountGuardianString.equalsIgnoreCase("default")){
            textViewEmail.setText(registrationAccountGuardian.getGuardianEmailAddress());
            textViewUserName.setText(registrationAccountGuardian.getGuardianFirstName() + " "+registrationAccountGuardian.getGuardianLastName());

            if(registrationAccountGuardian.getGuardianHasImage() > 0){
                circleImageViewProfileImage.setVisibility(View.VISIBLE);
                relativeLayoutInnerTextViewUserAbb.setVisibility(View.GONE);
                if (!registrationAccountGuardian.getGuardianImageLink().equalsIgnoreCase("Default")) {
                    if (registrationAccountGuardian.getGuardianImageLink().endsWith("gif")) {
                        Glide.with(context)
                                .load(registrationAccountGuardian.getGuardianImageLink())
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewProfileImage);
                    } else {
                        Glide.with(context)
                                .asBitmap()
                                .load(registrationAccountGuardian.getGuardianImageLink())
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewProfileImage);
                    }
                } else {
                    Glide.with(circleImageViewProfileImage.getContext()).clear(
                            circleImageViewProfileImage.getRootView());
                    circleImageViewProfileImage.setImageResource(R.mipmap.ic_launcher);
                }
            }else{
                circleImageViewProfileImage.setVisibility(View.GONE);
                relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                textViewUserAbb.setVisibility(View.VISIBLE);

                textViewUserAbb.setText(registrationAccountGuardian.getGuardianAbb());
                relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(
                        relativeLayoutInnerTextViewUserAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewUserAbb.setBackground(ContextCompat.getDrawable(
                        textViewUserAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            }

            header.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderBackground(USER_SUB_ACCOUNT_TYPE)));
            circleImageViewProfileImage.setBorderColor(ContextCompat.getColor(context, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            circleImageViewProfileImage.setBorderWidth(AppConstants.CIRCLE_STROKE_SMALL);
            navigationViewMenu.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerBackground(USER_SUB_ACCOUNT_TYPE)));

            circleImageViewProfileImage.setOnClickListener(v -> {
                Intent intent = new Intent(v.getContext(), SelfUserProfileActivity.class);
                Activity activity = (Activity) context;
                activity.overridePendingTransition(R.anim.open_next, R.anim.close_main);
                context.startActivity(intent);
            });

            textViewStudentName.setText(registrationAccountGuardian.getStudentName());
            textViewRollNumber.setText("Roll number - "+registrationAccountGuardian.getStudentRollNumber());
            textViewClassDivision.setText("Division - "+registrationAccountGuardian.getSchoolDivName()+
                    "\nClass - "+registrationAccountGuardian.getSchoolClassName());

            if(registrationAccountGuardian.getHasClassTeacher() > 0){
                textViewClassTeacher.setVisibility(View.VISIBLE);
                textViewClassTeacher.setText("Class teacher - "+registrationAccountGuardian.getClassTeacherName());
            }else{
                textViewClassTeacher.setVisibility(View.GONE);
            }

            if(registrationAccountGuardian.getStudentHasImage() > 0){
                circleImageViewUserPicUsingAccountFor.setVisibility(View.VISIBLE);
                relativeLayoutInnerTextViewUserAbbUsingAccountFor.setVisibility(View.GONE);
                textViewUserAbbUsingAccountFor.setVisibility(View.GONE);

                if (!registrationAccountGuardian.getStudentImageLink().equalsIgnoreCase("Default")) {
                    if (registrationAccountGuardian.getStudentImageLink().endsWith("gif")) {
                        Glide.with(context)
                                .load(registrationAccountGuardian.getStudentImageLink())
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewUserPicUsingAccountFor);
                    } else {
                        Glide.with(context)
                                .asBitmap()
                                .load(registrationAccountGuardian.getStudentImageLink())
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewUserPicUsingAccountFor);
                    }
                } else {
                    Glide.with(circleImageViewUserPicUsingAccountFor.getContext()).clear(
                            circleImageViewUserPicUsingAccountFor.getRootView());
                    circleImageViewUserPicUsingAccountFor.setImageResource(R.mipmap.ic_launcher);
                }
                circleImageViewUserPicUsingAccountFor.setBorderWidth(CIRCLE_STROKE_SMALL);
                circleImageViewUserPicUsingAccountFor.setBackground(ContextCompat.getDrawable(
                        relativeLayoutInnerTextViewUserAbbUsingAccountFor.getContext(),
                        CircleProvider.ColorDark(registrationAccountGuardian.getStudentUserAccountType())));
            }else{
                circleImageViewUserPicUsingAccountFor.setVisibility(View.GONE);
                relativeLayoutInnerTextViewUserAbbUsingAccountFor.setVisibility(View.VISIBLE);
                textViewUserAbbUsingAccountFor.setVisibility(View.VISIBLE);

                textViewUserAbbUsingAccountFor.setText(registrationAccountGuardian.getStudentAbb());
                relativeLayoutInnerTextViewUserAbbUsingAccountFor.setBackground(ContextCompat.getDrawable(
                        relativeLayoutInnerTextViewUserAbbUsingAccountFor.getContext(),
                        CircleProvider.ColorDark(registrationAccountGuardian.getStudentUserAccountType())));
                textViewUserAbbUsingAccountFor.setBackground(ContextCompat.getDrawable(
                        textViewUserAbbUsingAccountFor.getContext(),
                        CircleProvider.ColorDark(registrationAccountGuardian.getStudentUserAccountType())));
            }

            Timber.d(TAG, "Student usersubacccounttype register " + registrationAccountGuardian.getStudentUserAccountType());

            switch ((registrationAccountGuardian.getNumberOfGuardianAccounts())){
                case 1:{
                    relativeLayoutImageMainStudentOne.setVisibility(View.GONE);
                    relativeLayoutImageMainStudentTwo.setVisibility(View.GONE);
                    relativeLayoutImageMainStudentThree.setVisibility(View.GONE);
                    relativeLayoutImageMainStudentFour.setVisibility(View.GONE);
                    relativeLayoutImageMainStudentFive.setVisibility(View.GONE);
                }break;

                case 2:{
                    relativeLayoutImageMainStudentOne.setVisibility(View.VISIBLE);
                    relativeLayoutImageMainStudentTwo.setVisibility(View.GONE);
                    relativeLayoutImageMainStudentThree.setVisibility(View.GONE);
                    relativeLayoutImageMainStudentFour.setVisibility(View.GONE);
                    relativeLayoutImageMainStudentFive.setVisibility(View.GONE);

                    if(registrationAccountGuardian.getStudentOneHasImage() > 0){
                        circleImageViewUserPicStudentOne.setVisibility(View.VISIBLE);
                        relativeLayoutInnerTextViewUserAbbStudentOne.setVisibility(View.GONE);
                        if (!registrationAccountGuardian.getStudentOneImageLink().equalsIgnoreCase("Default")) {
                            if (registrationAccountGuardian.getStudentOneImageLink().endsWith("gif")) {
                                Glide.with(context)
                                        .load(registrationAccountGuardian.getStudentOneImageLink())
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(circleImageViewUserPicStudentOne);
                            } else {
                                Glide.with(context)
                                        .asBitmap()
                                        .load(registrationAccountGuardian.getStudentOneImageLink())
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(circleImageViewUserPicStudentOne);
                            }
                        } else {
                            Glide.with(circleImageViewUserPicStudentOne.getContext()).clear(
                                    circleImageViewUserPicStudentOne.getRootView());
                            circleImageViewUserPicStudentOne.setImageResource(R.mipmap.ic_launcher);
                        }
                        circleImageViewUserPicStudentOne.setBorderWidth(CIRCLE_STROKE_SMALL);
                        circleImageViewUserPicStudentOne.setBackground(ContextCompat.getDrawable(
                                relativeLayoutInnerTextViewUserAbbStudentOne.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentOneUserSubAccountType())));
                    }else{
                        circleImageViewUserPicStudentOne.setVisibility(View.GONE);
                        relativeLayoutInnerTextViewUserAbbStudentOne.setVisibility(View.VISIBLE);
                        textViewUserAbbStudentOne.setVisibility(View.VISIBLE);

                        textViewUserAbbStudentOne.setText(registrationAccountGuardian.getStudentOneAbb());
                        relativeLayoutInnerTextViewUserAbbStudentOne.setBackground(ContextCompat.getDrawable(
                                relativeLayoutInnerTextViewUserAbbStudentOne.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentOneUserSubAccountType())));
                        textViewUserAbbStudentOne.setBackground(ContextCompat.getDrawable(
                                textViewUserAbbStudentOne.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentOneUserSubAccountType())));
                    }

                    relativeLayoutImageMainStudentOne.setOnClickListener(view -> {
                        Intent intent = new Intent(view.getContext(), AccountStudentSelectionActivity.class);
                        intent.putExtra("account_pre_selected", true);
                        intent.putExtra("guardian_id", registrationAccountGuardian.getStudentOneGuardianId());
                        Activity activity = (Activity) context;
                        activity.overridePendingTransition(R.anim.open_next, R.anim.close_main);
                        context.startActivity(intent);
                        activity.finish();
                    });
                }break;

                case 3:{
                    relativeLayoutImageMainStudentOne.setVisibility(View.VISIBLE);
                    relativeLayoutImageMainStudentTwo.setVisibility(View.VISIBLE);
                    relativeLayoutImageMainStudentThree.setVisibility(View.GONE);
                    relativeLayoutImageMainStudentFour.setVisibility(View.GONE);
                    relativeLayoutImageMainStudentFive.setVisibility(View.GONE);

                    if(registrationAccountGuardian.getStudentOneHasImage() > 0){
                        circleImageViewUserPicStudentOne.setVisibility(View.VISIBLE);
                        relativeLayoutInnerTextViewUserAbbStudentOne.setVisibility(View.GONE);
                        if (!registrationAccountGuardian.getStudentOneImageLink().equalsIgnoreCase("Default")) {
                            if (registrationAccountGuardian.getStudentOneImageLink().endsWith("gif")) {
                                Glide.with(context)
                                        .load(registrationAccountGuardian.getStudentOneImageLink())
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(circleImageViewUserPicStudentOne);
                            } else {
                                Glide.with(context)
                                        .asBitmap()
                                        .load(registrationAccountGuardian.getStudentOneImageLink())
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(circleImageViewUserPicStudentOne);
                            }
                        } else {
                            Glide.with(circleImageViewUserPicStudentOne.getContext()).clear(
                                    circleImageViewUserPicStudentOne.getRootView());
                            circleImageViewUserPicStudentOne.setImageResource(R.mipmap.ic_launcher);
                        }
                        circleImageViewUserPicStudentOne.setBorderWidth(CIRCLE_STROKE_SMALL);
                        circleImageViewUserPicStudentOne.setBackground(ContextCompat.getDrawable(
                                relativeLayoutInnerTextViewUserAbbStudentOne.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentOneUserSubAccountType())));
                    }else{
                        circleImageViewUserPicStudentOne.setVisibility(View.GONE);
                        relativeLayoutInnerTextViewUserAbbStudentOne.setVisibility(View.VISIBLE);
                        textViewUserAbbStudentOne.setVisibility(View.VISIBLE);

                        textViewUserAbbStudentOne.setText(registrationAccountGuardian.getStudentOneAbb());
                        relativeLayoutInnerTextViewUserAbbStudentOne.setBackground(ContextCompat.getDrawable(
                                relativeLayoutInnerTextViewUserAbbStudentOne.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentOneUserSubAccountType())));
                        textViewUserAbbStudentOne.setBackground(ContextCompat.getDrawable(
                                textViewUserAbbStudentOne.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentOneUserSubAccountType())));
                    }

                    relativeLayoutImageMainStudentOne.setOnClickListener(view -> {
                        Intent intent = new Intent(view.getContext(), AccountStudentSelectionActivity.class);
                        intent.putExtra("account_pre_selected", true);
                        intent.putExtra("guardian_id", registrationAccountGuardian.getStudentOneGuardianId());
                        Activity activity = (Activity) context;
                        activity.overridePendingTransition(R.anim.open_next, R.anim.close_main);
                        context.startActivity(intent);
                        activity.finish();
                    });

                    if(registrationAccountGuardian.getStudentTwoHasImage() > 0){
                        circleImageViewUserPicStudentTwo.setVisibility(View.VISIBLE);
                        relativeLayoutInnerTextViewUserAbbStudentTwo.setVisibility(View.GONE);
                        if (!registrationAccountGuardian.getStudentTwoImageLink().equalsIgnoreCase("Default")) {
                            if (registrationAccountGuardian.getStudentTwoImageLink().endsWith("gif")) {
                                Glide.with(context)
                                        .load(registrationAccountGuardian.getStudentTwoImageLink())
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(circleImageViewUserPicStudentTwo);
                            } else {
                                Glide.with(context)
                                        .asBitmap()
                                        .load(registrationAccountGuardian.getStudentTwoImageLink())
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(circleImageViewUserPicStudentTwo);
                            }
                        } else {
                            Glide.with(circleImageViewUserPicStudentTwo.getContext()).clear(
                                    circleImageViewUserPicStudentTwo.getRootView());
                            circleImageViewUserPicStudentTwo.setImageResource(R.mipmap.ic_launcher);
                        }
                        circleImageViewUserPicStudentTwo.setBorderWidth(CIRCLE_STROKE_SMALL);
                        circleImageViewUserPicStudentTwo.setBackground(ContextCompat.getDrawable(
                                relativeLayoutInnerTextViewUserAbbStudentTwo.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentTwoUserSubAccountType())));
                    }else{
                        circleImageViewUserPicStudentTwo.setVisibility(View.GONE);
                        relativeLayoutInnerTextViewUserAbbStudentTwo.setVisibility(View.VISIBLE);
                        textViewUserAbbStudentTwo.setVisibility(View.VISIBLE);

                        textViewUserAbbStudentTwo.setText(registrationAccountGuardian.getStudentTwoAbb());
                        relativeLayoutInnerTextViewUserAbbStudentTwo.setBackground(ContextCompat.getDrawable(
                                relativeLayoutInnerTextViewUserAbbStudentTwo.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentTwoUserSubAccountType())));
                        textViewUserAbbStudentTwo.setBackground(ContextCompat.getDrawable(
                                textViewUserAbbStudentTwo.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentTwoUserSubAccountType())));
                    }

                    relativeLayoutImageMainStudentTwo.setOnClickListener(view -> {
                        Intent intent = new Intent(view.getContext(), AccountStudentSelectionActivity.class);
                        intent.putExtra("account_pre_selected", true);
                        intent.putExtra("guardian_id", registrationAccountGuardian.getStudentTwoGuardianId());
                        Activity activity = (Activity) context;
                        activity.overridePendingTransition(R.anim.open_next, R.anim.close_main);
                        context.startActivity(intent);
                        activity.finish();
                    });
                }break;

                case 4:{
                    relativeLayoutImageMainStudentOne.setVisibility(View.VISIBLE);
                    relativeLayoutImageMainStudentTwo.setVisibility(View.VISIBLE);
                    relativeLayoutImageMainStudentThree.setVisibility(View.VISIBLE);
                    relativeLayoutImageMainStudentFour.setVisibility(View.GONE);
                    relativeLayoutImageMainStudentFive.setVisibility(View.GONE);

                    if(registrationAccountGuardian.getStudentOneHasImage() > 0){
                        circleImageViewUserPicStudentOne.setVisibility(View.VISIBLE);
                        relativeLayoutInnerTextViewUserAbbStudentOne.setVisibility(View.GONE);
                        if (!registrationAccountGuardian.getStudentOneImageLink().equalsIgnoreCase("Default")) {
                            if (registrationAccountGuardian.getStudentOneImageLink().endsWith("gif")) {
                                Glide.with(context)
                                        .load(registrationAccountGuardian.getStudentOneImageLink())
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(circleImageViewUserPicStudentOne);
                            } else {
                                Glide.with(context)
                                        .asBitmap()
                                        .load(registrationAccountGuardian.getStudentOneImageLink())
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(circleImageViewUserPicStudentOne);
                            }
                        } else {
                            Glide.with(circleImageViewUserPicStudentOne.getContext()).clear(
                                    circleImageViewUserPicStudentOne.getRootView());
                            circleImageViewUserPicStudentOne.setImageResource(R.mipmap.ic_launcher);
                        }
                        circleImageViewUserPicStudentOne.setBorderWidth(CIRCLE_STROKE_SMALL);
                        circleImageViewUserPicStudentOne.setBackground(ContextCompat.getDrawable(
                                relativeLayoutInnerTextViewUserAbbStudentOne.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentOneUserSubAccountType())));
                    }else{
                        circleImageViewUserPicStudentOne.setVisibility(View.GONE);
                        relativeLayoutInnerTextViewUserAbbStudentOne.setVisibility(View.VISIBLE);
                        textViewUserAbbStudentOne.setVisibility(View.VISIBLE);

                        textViewUserAbbStudentOne.setText(registrationAccountGuardian.getStudentOneAbb());
                        relativeLayoutInnerTextViewUserAbbStudentOne.setBackground(ContextCompat.getDrawable(
                                relativeLayoutInnerTextViewUserAbbStudentOne.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentOneUserSubAccountType())));
                        textViewUserAbbStudentOne.setBackground(ContextCompat.getDrawable(
                                textViewUserAbbStudentOne.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentOneUserSubAccountType())));
                    }

                    relativeLayoutImageMainStudentOne.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick (View view) {
                            Intent intent = new Intent(view.getContext(), AccountStudentSelectionActivity.class);
                            intent.putExtra("account_pre_selected", true);
                            intent.putExtra("guardian_id", registrationAccountGuardian.getStudentOneGuardianId());
                            Activity activity = (Activity) context;
                            activity.overridePendingTransition(R.anim.open_next, R.anim.close_main);
                            context.startActivity(intent);
                            activity.finish();
                        }
                    });

                    if(registrationAccountGuardian.getStudentTwoHasImage() > 0){
                        circleImageViewUserPicStudentTwo.setVisibility(View.VISIBLE);
                        relativeLayoutInnerTextViewUserAbbStudentTwo.setVisibility(View.GONE);
                        if (!registrationAccountGuardian.getStudentTwoImageLink().equalsIgnoreCase("Default")) {
                            if (registrationAccountGuardian.getStudentTwoImageLink().endsWith("gif")) {
                                Glide.with(context)
                                        .load(registrationAccountGuardian.getStudentTwoImageLink())
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(circleImageViewUserPicStudentTwo);
                            } else {
                                Glide.with(context)
                                        .asBitmap()
                                        .load(registrationAccountGuardian.getStudentTwoImageLink())
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(circleImageViewUserPicStudentTwo);
                            }
                        } else {
                            Glide.with(circleImageViewUserPicStudentTwo.getContext()).clear(
                                    circleImageViewUserPicStudentTwo.getRootView());
                            circleImageViewUserPicStudentTwo.setImageResource(R.mipmap.ic_launcher);
                        }
                        circleImageViewUserPicStudentTwo.setBorderWidth(CIRCLE_STROKE_SMALL);
                        circleImageViewUserPicStudentTwo.setBackground(ContextCompat.getDrawable(
                                relativeLayoutInnerTextViewUserAbbStudentTwo.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentTwoUserSubAccountType())));
                    }else{
                        circleImageViewUserPicStudentTwo.setVisibility(View.GONE);
                        relativeLayoutInnerTextViewUserAbbStudentTwo.setVisibility(View.VISIBLE);
                        textViewUserAbbStudentTwo.setVisibility(View.VISIBLE);

                        textViewUserAbbStudentTwo.setText(registrationAccountGuardian.getStudentTwoAbb());
                        relativeLayoutInnerTextViewUserAbbStudentTwo.setBackground(ContextCompat.getDrawable(
                                relativeLayoutInnerTextViewUserAbbStudentTwo.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentTwoUserSubAccountType())));
                        textViewUserAbbStudentTwo.setBackground(ContextCompat.getDrawable(
                                textViewUserAbbStudentTwo.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentTwoUserSubAccountType())));
                    }

                    relativeLayoutImageMainStudentTwo.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Intent intent = new Intent(view.getContext(), AccountStudentSelectionActivity.class);
                            intent.putExtra("account_pre_selected", true);
                            intent.putExtra("guardian_id", registrationAccountGuardian.getStudentTwoGuardianId());
                            Activity activity = (Activity) context;
                            activity.overridePendingTransition(R.anim.open_next, R.anim.close_main);
                            context.startActivity(intent);
                            activity.finish();
                        }
                    });

                    if(registrationAccountGuardian.getStudentThreeHasImage() > 0){
                        circleImageViewUserPicStudentThree.setVisibility(View.VISIBLE);
                        relativeLayoutInnerTextViewUserAbbStudentThree.setVisibility(View.GONE);
                        if (!registrationAccountGuardian.getStudentThreeImageLink().equalsIgnoreCase("Default")) {
                            if (registrationAccountGuardian.getStudentThreeImageLink().endsWith("gif")) {
                                Glide.with(context)
                                        .load(registrationAccountGuardian.getStudentThreeImageLink())
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(circleImageViewUserPicStudentThree);
                            } else {
                                Glide.with(context)
                                        .asBitmap()
                                        .load(registrationAccountGuardian.getStudentThreeImageLink())
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(circleImageViewUserPicStudentThree);
                            }
                        } else {
                            Glide.with(circleImageViewUserPicStudentThree.getContext()).clear(
                                    circleImageViewUserPicStudentThree.getRootView());
                            circleImageViewUserPicStudentThree.setImageResource(R.mipmap.ic_launcher);
                        }
                        circleImageViewUserPicStudentThree.setBorderWidth(CIRCLE_STROKE_SMALL);
                        circleImageViewUserPicStudentThree.setBackground(ContextCompat.getDrawable(
                                relativeLayoutInnerTextViewUserAbbStudentThree.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentThreeUserSubAccountType())));
                    }else{
                        circleImageViewUserPicStudentThree.setVisibility(View.GONE);
                        relativeLayoutInnerTextViewUserAbbStudentThree.setVisibility(View.VISIBLE);
                        textViewUserAbbStudentThree.setVisibility(View.VISIBLE);

                        textViewUserAbbStudentThree.setText(registrationAccountGuardian.getStudentThreeAbb());
                        relativeLayoutInnerTextViewUserAbbStudentThree.setBackground(ContextCompat.getDrawable(
                                relativeLayoutInnerTextViewUserAbbStudentThree.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentThreeUserSubAccountType())));
                        textViewUserAbbStudentThree.setBackground(ContextCompat.getDrawable(
                                textViewUserAbbStudentThree.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentThreeUserSubAccountType())));
                    }

                    relativeLayoutImageMainStudentThree.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Intent intent = new Intent(view.getContext(), AccountStudentSelectionActivity.class);
                            intent.putExtra("account_pre_selected", true);
                            intent.putExtra("guardian_id", registrationAccountGuardian.getStudentThreeGuardianId());
                            Activity activity = (Activity) context;
                            activity.overridePendingTransition(R.anim.open_next, R.anim.close_main);
                            context.startActivity(intent);
                            activity.finish();
                        }
                    });
                }break;

                case 5:{
                    relativeLayoutImageMainStudentOne.setVisibility(View.VISIBLE);
                    relativeLayoutImageMainStudentTwo.setVisibility(View.VISIBLE);
                    relativeLayoutImageMainStudentThree.setVisibility(View.VISIBLE);
                    relativeLayoutImageMainStudentFour.setVisibility(View.VISIBLE);
                    relativeLayoutImageMainStudentFive.setVisibility(View.GONE);

                    if(registrationAccountGuardian.getStudentOneHasImage() > 0){
                        circleImageViewUserPicStudentOne.setVisibility(View.VISIBLE);
                        relativeLayoutInnerTextViewUserAbbStudentOne.setVisibility(View.GONE);
                        if (!registrationAccountGuardian.getStudentOneImageLink().equalsIgnoreCase("Default")) {
                            if (registrationAccountGuardian.getStudentOneImageLink().endsWith("gif")) {
                                Glide.with(context)
                                        .load(registrationAccountGuardian.getStudentOneImageLink())
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(circleImageViewUserPicStudentOne);
                            } else {
                                Glide.with(context)
                                        .asBitmap()
                                        .load(registrationAccountGuardian.getStudentOneImageLink())
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(circleImageViewUserPicStudentOne);
                            }
                        } else {
                            Glide.with(circleImageViewUserPicStudentOne.getContext()).clear(
                                    circleImageViewUserPicStudentOne.getRootView());
                            circleImageViewUserPicStudentOne.setImageResource(R.mipmap.ic_launcher);
                        }
                        circleImageViewUserPicStudentOne.setBorderWidth(CIRCLE_STROKE_SMALL);
                        circleImageViewUserPicStudentOne.setBackground(ContextCompat.getDrawable(
                                relativeLayoutInnerTextViewUserAbbStudentOne.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentOneUserSubAccountType())));
                    }else{
                        circleImageViewUserPicStudentOne.setVisibility(View.GONE);
                        relativeLayoutInnerTextViewUserAbbStudentOne.setVisibility(View.VISIBLE);
                        textViewUserAbbStudentOne.setVisibility(View.VISIBLE);

                        textViewUserAbbStudentOne.setText(registrationAccountGuardian.getStudentOneAbb());
                        relativeLayoutInnerTextViewUserAbbStudentOne.setBackground(ContextCompat.getDrawable(
                                relativeLayoutInnerTextViewUserAbbStudentOne.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentOneUserSubAccountType())));
                        textViewUserAbbStudentOne.setBackground(ContextCompat.getDrawable(
                                textViewUserAbbStudentOne.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentOneUserSubAccountType())));
                    }

                    relativeLayoutImageMainStudentOne.setOnClickListener(view -> {
                        Intent intent = new Intent(view.getContext(), AccountStudentSelectionActivity.class);
                        intent.putExtra("account_pre_selected", true);
                        intent.putExtra("guardian_id", registrationAccountGuardian.getStudentOneGuardianId());
                        Activity activity = (Activity) context;
                        activity.overridePendingTransition(R.anim.open_next, R.anim.close_main);
                        context.startActivity(intent);
                        activity.finish();
                    });

                    if(registrationAccountGuardian.getStudentTwoHasImage() > 0){
                        circleImageViewUserPicStudentTwo.setVisibility(View.VISIBLE);
                        relativeLayoutInnerTextViewUserAbbStudentTwo.setVisibility(View.GONE);
                        if (!registrationAccountGuardian.getStudentTwoImageLink().equalsIgnoreCase("Default")) {
                            if (registrationAccountGuardian.getStudentTwoImageLink().endsWith("gif")) {
                                Glide.with(context)
                                        .load(registrationAccountGuardian.getStudentTwoImageLink())
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(circleImageViewUserPicStudentTwo);
                            } else {
                                Glide.with(context)
                                        .asBitmap()
                                        .load(registrationAccountGuardian.getStudentTwoImageLink())
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(circleImageViewUserPicStudentTwo);
                            }
                        } else {
                            Glide.with(circleImageViewUserPicStudentTwo.getContext()).clear(
                                    circleImageViewUserPicStudentTwo.getRootView());
                            circleImageViewUserPicStudentTwo.setImageResource(R.mipmap.ic_launcher);
                        }
                        circleImageViewUserPicStudentTwo.setBorderWidth(CIRCLE_STROKE_SMALL);
                        circleImageViewUserPicStudentTwo.setBackground(ContextCompat.getDrawable(
                                relativeLayoutInnerTextViewUserAbbStudentTwo.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentTwoUserSubAccountType())));
                    }else{
                        circleImageViewUserPicStudentTwo.setVisibility(View.GONE);
                        relativeLayoutInnerTextViewUserAbbStudentTwo.setVisibility(View.VISIBLE);
                        textViewUserAbbStudentTwo.setVisibility(View.VISIBLE);

                        textViewUserAbbStudentTwo.setText(registrationAccountGuardian.getStudentTwoAbb());
                        relativeLayoutInnerTextViewUserAbbStudentTwo.setBackground(ContextCompat.getDrawable(
                                relativeLayoutInnerTextViewUserAbbStudentTwo.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentTwoUserSubAccountType())));
                        textViewUserAbbStudentTwo.setBackground(ContextCompat.getDrawable(
                                textViewUserAbbStudentTwo.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentTwoUserSubAccountType())));
                    }

                    relativeLayoutImageMainStudentTwo.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Intent intent = new Intent(view.getContext(), AccountStudentSelectionActivity.class);
                            intent.putExtra("account_pre_selected", true);
                            intent.putExtra("guardian_id", registrationAccountGuardian.getStudentTwoGuardianId());
                            Activity activity = (Activity) context;
                            activity.overridePendingTransition(R.anim.open_next, R.anim.close_main);
                            context.startActivity(intent);
                            activity.finish();
                        }
                    });

                    if(registrationAccountGuardian.getStudentThreeHasImage() > 0){
                        circleImageViewUserPicStudentThree.setVisibility(View.VISIBLE);
                        relativeLayoutInnerTextViewUserAbbStudentThree.setVisibility(View.GONE);
                        if (!registrationAccountGuardian.getStudentThreeImageLink().equalsIgnoreCase("Default")) {
                            if (registrationAccountGuardian.getStudentThreeImageLink().endsWith("gif")) {
                                Glide.with(context)
                                        .load(registrationAccountGuardian.getStudentThreeImageLink())
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(circleImageViewUserPicStudentThree);
                            } else {
                                Glide.with(context)
                                        .asBitmap()
                                        .load(registrationAccountGuardian.getStudentThreeImageLink())
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(circleImageViewUserPicStudentThree);
                            }
                        } else {
                            Glide.with(circleImageViewUserPicStudentThree.getContext()).clear(
                                    circleImageViewUserPicStudentThree.getRootView());
                            circleImageViewUserPicStudentThree.setImageResource(R.mipmap.ic_launcher);
                        }
                        circleImageViewUserPicStudentThree.setBorderWidth(CIRCLE_STROKE_SMALL);
                        circleImageViewUserPicStudentThree.setBackground(ContextCompat.getDrawable(
                                relativeLayoutInnerTextViewUserAbbStudentThree.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentThreeUserSubAccountType())));
                    }else{
                        circleImageViewUserPicStudentThree.setVisibility(View.GONE);
                        relativeLayoutInnerTextViewUserAbbStudentThree.setVisibility(View.VISIBLE);
                        textViewUserAbbStudentThree.setVisibility(View.VISIBLE);

                        textViewUserAbbStudentThree.setText(registrationAccountGuardian.getStudentThreeAbb());
                        relativeLayoutInnerTextViewUserAbbStudentThree.setBackground(ContextCompat.getDrawable(
                                relativeLayoutInnerTextViewUserAbbStudentThree.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentThreeUserSubAccountType())));
                        textViewUserAbbStudentThree.setBackground(ContextCompat.getDrawable(
                                textViewUserAbbStudentThree.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentThreeUserSubAccountType())));
                    }

                    relativeLayoutImageMainStudentThree.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Intent intent = new Intent(view.getContext(), AccountStudentSelectionActivity.class);
                            intent.putExtra("account_pre_selected", true);
                            intent.putExtra("guardian_id", registrationAccountGuardian.getStudentThreeGuardianId());
                            Activity activity = (Activity) context;
                            activity.overridePendingTransition(R.anim.open_next, R.anim.close_main);
                            context.startActivity(intent);
                            activity.finish();
                        }
                    });

                    if(registrationAccountGuardian.getStudentFourHasImage() > 0){
                        circleImageViewUserPicStudentFour.setVisibility(View.VISIBLE);
                        relativeLayoutInnerTextViewUserAbbStudentFour.setVisibility(View.GONE);
                        if (!registrationAccountGuardian.getStudentFourImageLink().equalsIgnoreCase("Default")) {
                            if (registrationAccountGuardian.getStudentFourImageLink().endsWith("gif")) {
                                Glide.with(context)
                                        .load(registrationAccountGuardian.getStudentFourImageLink())
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(circleImageViewUserPicStudentFour);
                            } else {
                                Glide.with(context)
                                        .asBitmap()
                                        .load(registrationAccountGuardian.getStudentFourImageLink())
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(circleImageViewUserPicStudentFour);
                            }
                        } else {
                            Glide.with(circleImageViewUserPicStudentFour.getContext()).clear(
                                    circleImageViewUserPicStudentFour.getRootView());
                            circleImageViewUserPicStudentFour.setImageResource(R.mipmap.ic_launcher);
                        }
                        circleImageViewUserPicStudentFour.setBorderWidth(CIRCLE_STROKE_SMALL);
                        circleImageViewUserPicStudentFour.setBackground(ContextCompat.getDrawable(
                                relativeLayoutInnerTextViewUserAbbStudentFour.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentFourUserSubAccountType())));
                    }else{
                        circleImageViewUserPicStudentFour.setVisibility(View.GONE);
                        relativeLayoutInnerTextViewUserAbbStudentFour.setVisibility(View.VISIBLE);
                        textViewUserAbbStudentFour.setVisibility(View.VISIBLE);

                        textViewUserAbbStudentFour.setText(registrationAccountGuardian.getStudentFourAbb());
                        relativeLayoutInnerTextViewUserAbbStudentFour.setBackground(ContextCompat.getDrawable(
                                relativeLayoutInnerTextViewUserAbbStudentFour.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentFourUserSubAccountType())));
                        textViewUserAbbStudentFour.setBackground(ContextCompat.getDrawable(
                                textViewUserAbbStudentFour.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentFourUserSubAccountType())));
                    }

                    relativeLayoutImageMainStudentFour.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Intent intent = new Intent(view.getContext(), AccountStudentSelectionActivity.class);
                            intent.putExtra("account_pre_selected", true);
                            intent.putExtra("guardian_id", registrationAccountGuardian.getStudentFourGuardianId());
                            Activity activity = (Activity) context;
                            activity.overridePendingTransition(R.anim.open_next, R.anim.close_main);
                            context.startActivity(intent);
                            activity.finish();
                        }
                    });
                }break;

                case 6:{
                    relativeLayoutImageMainStudentOne.setVisibility(View.VISIBLE);
                    relativeLayoutImageMainStudentTwo.setVisibility(View.VISIBLE);
                    relativeLayoutImageMainStudentThree.setVisibility(View.VISIBLE);
                    relativeLayoutImageMainStudentFour.setVisibility(View.VISIBLE);
                    relativeLayoutImageMainStudentFive.setVisibility(View.VISIBLE);

                    if(registrationAccountGuardian.getStudentOneHasImage() > 0){
                        circleImageViewUserPicStudentOne.setVisibility(View.VISIBLE);
                        relativeLayoutInnerTextViewUserAbbStudentOne.setVisibility(View.GONE);
                        if (!registrationAccountGuardian.getStudentOneImageLink().equalsIgnoreCase("Default")) {
                            if (registrationAccountGuardian.getStudentOneImageLink().endsWith("gif")) {
                                Glide.with(context)
                                        .load(registrationAccountGuardian.getStudentOneImageLink())
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(circleImageViewUserPicStudentOne);
                            } else {
                                Glide.with(context)
                                        .asBitmap()
                                        .load(registrationAccountGuardian.getStudentOneImageLink())
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(circleImageViewUserPicStudentOne);
                            }
                        } else {
                            Glide.with(circleImageViewUserPicStudentOne.getContext()).clear(
                                    circleImageViewUserPicStudentOne.getRootView());
                            circleImageViewUserPicStudentOne.setImageResource(R.mipmap.ic_launcher);
                        }
                        circleImageViewUserPicStudentOne.setBorderWidth(CIRCLE_STROKE_SMALL);
                        circleImageViewUserPicStudentOne.setBackground(ContextCompat.getDrawable(
                                relativeLayoutInnerTextViewUserAbbStudentOne.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentOneUserSubAccountType())));
                    }else{
                        circleImageViewUserPicStudentOne.setVisibility(View.GONE);
                        relativeLayoutInnerTextViewUserAbbStudentOne.setVisibility(View.VISIBLE);
                        textViewUserAbbStudentOne.setVisibility(View.VISIBLE);

                        textViewUserAbbStudentOne.setText(registrationAccountGuardian.getStudentOneAbb());
                        relativeLayoutInnerTextViewUserAbbStudentOne.setBackground(ContextCompat.getDrawable(
                                relativeLayoutInnerTextViewUserAbbStudentOne.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentOneUserSubAccountType())));
                        textViewUserAbbStudentOne.setBackground(ContextCompat.getDrawable(
                                textViewUserAbbStudentOne.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentOneUserSubAccountType())));
                    }

                    relativeLayoutImageMainStudentOne.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Intent intent = new Intent(view.getContext(), AccountStudentSelectionActivity.class);
                            intent.putExtra("account_pre_selected", true);
                            intent.putExtra("guardian_id", registrationAccountGuardian.getStudentOneGuardianId());
                            Activity activity = (Activity) context;
                            activity.overridePendingTransition(R.anim.open_next, R.anim.close_main);
                            context.startActivity(intent);
                            activity.finish();
                        }
                    });

                    if(registrationAccountGuardian.getStudentTwoHasImage() > 0){
                        circleImageViewUserPicStudentTwo.setVisibility(View.VISIBLE);
                        relativeLayoutInnerTextViewUserAbbStudentTwo.setVisibility(View.GONE);
                        if (!registrationAccountGuardian.getStudentTwoImageLink().equalsIgnoreCase("Default")) {
                            if (registrationAccountGuardian.getStudentTwoImageLink().endsWith("gif")) {
                                Glide.with(context)
                                        .load(registrationAccountGuardian.getStudentTwoImageLink())
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(circleImageViewUserPicStudentTwo);
                            } else {
                                Glide.with(context)
                                        .asBitmap()
                                        .load(registrationAccountGuardian.getStudentTwoImageLink())
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(circleImageViewUserPicStudentTwo);
                            }
                        } else {
                            Glide.with(circleImageViewUserPicStudentTwo.getContext()).clear(
                                    circleImageViewUserPicStudentTwo.getRootView());
                            circleImageViewUserPicStudentTwo.setImageResource(R.mipmap.ic_launcher);
                        }
                        circleImageViewUserPicStudentTwo.setBorderWidth(CIRCLE_STROKE_SMALL);
                        circleImageViewUserPicStudentTwo.setBackground(ContextCompat.getDrawable(
                                relativeLayoutInnerTextViewUserAbbStudentTwo.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentTwoUserSubAccountType())));
                    }else{
                        circleImageViewUserPicStudentTwo.setVisibility(View.GONE);
                        relativeLayoutInnerTextViewUserAbbStudentTwo.setVisibility(View.VISIBLE);
                        textViewUserAbbStudentTwo.setVisibility(View.VISIBLE);

                        textViewUserAbbStudentTwo.setText(registrationAccountGuardian.getStudentTwoAbb());
                        relativeLayoutInnerTextViewUserAbbStudentTwo.setBackground(ContextCompat.getDrawable(
                                relativeLayoutInnerTextViewUserAbbStudentTwo.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentTwoUserSubAccountType())));
                        textViewUserAbbStudentTwo.setBackground(ContextCompat.getDrawable(
                                textViewUserAbbStudentTwo.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentTwoUserSubAccountType())));
                    }

                    relativeLayoutImageMainStudentTwo.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Intent intent = new Intent(view.getContext(), AccountStudentSelectionActivity.class);
                            intent.putExtra("account_pre_selected", true);
                            intent.putExtra("guardian_id", registrationAccountGuardian.getStudentTwoGuardianId());
                            Activity activity = (Activity) context;
                            activity.overridePendingTransition(R.anim.open_next, R.anim.close_main);
                            context.startActivity(intent);
                            activity.finish();
                        }
                    });

                    if(registrationAccountGuardian.getStudentThreeHasImage() > 0){
                        circleImageViewUserPicStudentThree.setVisibility(View.VISIBLE);
                        relativeLayoutInnerTextViewUserAbbStudentThree.setVisibility(View.GONE);
                        if (!registrationAccountGuardian.getStudentThreeImageLink().equalsIgnoreCase("Default")) {
                            if (registrationAccountGuardian.getStudentThreeImageLink().endsWith("gif")) {
                                Glide.with(context)
                                        .load(registrationAccountGuardian.getStudentThreeImageLink())
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(circleImageViewUserPicStudentThree);
                            } else {
                                Glide.with(context)
                                        .asBitmap()
                                        .load(registrationAccountGuardian.getStudentThreeImageLink())
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(circleImageViewUserPicStudentThree);
                            }
                        } else {
                            Glide.with(circleImageViewUserPicStudentThree.getContext()).clear(
                                    circleImageViewUserPicStudentThree.getRootView());
                            circleImageViewUserPicStudentThree.setImageResource(R.mipmap.ic_launcher);
                        }
                        circleImageViewUserPicStudentThree.setBorderWidth(CIRCLE_STROKE_SMALL);
                        circleImageViewUserPicStudentThree.setBackground(ContextCompat.getDrawable(
                                relativeLayoutInnerTextViewUserAbbStudentThree.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentThreeUserSubAccountType())));
                    }else{
                        circleImageViewUserPicStudentThree.setVisibility(View.GONE);
                        relativeLayoutInnerTextViewUserAbbStudentThree.setVisibility(View.VISIBLE);
                        textViewUserAbbStudentThree.setVisibility(View.VISIBLE);

                        textViewUserAbbStudentThree.setText(registrationAccountGuardian.getStudentThreeAbb());
                        relativeLayoutInnerTextViewUserAbbStudentThree.setBackground(ContextCompat.getDrawable(
                                relativeLayoutInnerTextViewUserAbbStudentThree.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentThreeUserSubAccountType())));
                        textViewUserAbbStudentThree.setBackground(ContextCompat.getDrawable(
                                textViewUserAbbStudentThree.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentThreeUserSubAccountType())));
                    }

                    relativeLayoutImageMainStudentThree.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Intent intent = new Intent(view.getContext(), AccountStudentSelectionActivity.class);
                            intent.putExtra("account_pre_selected", true);
                            intent.putExtra("guardian_id", registrationAccountGuardian.getStudentThreeGuardianId());
                            Activity activity = (Activity) context;
                            activity.overridePendingTransition(R.anim.open_next, R.anim.close_main);
                            context.startActivity(intent);
                            activity.finish();
                        }
                    });

                    if(registrationAccountGuardian.getStudentFourHasImage() > 0){
                        circleImageViewUserPicStudentFour.setVisibility(View.VISIBLE);
                        relativeLayoutInnerTextViewUserAbbStudentFour.setVisibility(View.GONE);
                        if (!registrationAccountGuardian.getStudentFourImageLink().equalsIgnoreCase("Default")) {
                            if (registrationAccountGuardian.getStudentFourImageLink().endsWith("gif")) {
                                Glide.with(context)
                                        .load(registrationAccountGuardian.getStudentFourImageLink())
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(circleImageViewUserPicStudentFour);
                            } else {
                                Glide.with(context)
                                        .asBitmap()
                                        .load(registrationAccountGuardian.getStudentFourImageLink())
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(circleImageViewUserPicStudentFour);
                            }
                        } else {
                            Glide.with(circleImageViewUserPicStudentFour.getContext()).clear(
                                    circleImageViewUserPicStudentFour.getRootView());
                            circleImageViewUserPicStudentFour.setImageResource(R.mipmap.ic_launcher);
                        }
                        circleImageViewUserPicStudentFour.setBorderWidth(CIRCLE_STROKE_SMALL);
                        circleImageViewUserPicStudentFour.setBackground(ContextCompat.getDrawable(
                                relativeLayoutInnerTextViewUserAbbStudentFour.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentFourUserSubAccountType())));
                    }else{
                        circleImageViewUserPicStudentFour.setVisibility(View.GONE);
                        relativeLayoutInnerTextViewUserAbbStudentFour.setVisibility(View.VISIBLE);
                        textViewUserAbbStudentFour.setVisibility(View.VISIBLE);

                        textViewUserAbbStudentFour.setText(registrationAccountGuardian.getStudentFourAbb());
                        relativeLayoutInnerTextViewUserAbbStudentFour.setBackground(ContextCompat.getDrawable(
                                relativeLayoutInnerTextViewUserAbbStudentFour.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentFourUserSubAccountType())));
                        textViewUserAbbStudentFour.setBackground(ContextCompat.getDrawable(
                                textViewUserAbbStudentFour.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentFourUserSubAccountType())));
                    }

                    relativeLayoutImageMainStudentFour.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Intent intent = new Intent(view.getContext(), AccountStudentSelectionActivity.class);
                            intent.putExtra("account_pre_selected", true);
                            intent.putExtra("guardian_id", registrationAccountGuardian.getStudentFourGuardianId());
                            Activity activity = (Activity) context;
                            activity.overridePendingTransition(R.anim.open_next, R.anim.close_main);
                            context.startActivity(intent);
                            activity.finish();
                        }
                    });

                    if(registrationAccountGuardian.getStudentFiveHasImage() > 0){
                        circleImageViewUserPicStudentFive.setVisibility(View.VISIBLE);
                        relativeLayoutInnerTextViewUserAbbStudentFive.setVisibility(View.GONE);
                        if (!registrationAccountGuardian.getStudentFiveImageLink().equalsIgnoreCase("Default")) {
                            if (registrationAccountGuardian.getStudentFiveImageLink().endsWith("gif")) {
                                Glide.with(context)
                                        .load(registrationAccountGuardian.getStudentFiveImageLink())
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(circleImageViewUserPicStudentFive);
                            } else {
                                Glide.with(context)
                                        .asBitmap()
                                        .load(registrationAccountGuardian.getStudentFiveImageLink())
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(circleImageViewUserPicStudentFive);
                            }
                        } else {
                            Glide.with(circleImageViewUserPicStudentFive.getContext()).clear(
                                    circleImageViewUserPicStudentFive.getRootView());
                            circleImageViewUserPicStudentFive.setImageResource(R.mipmap.ic_launcher);
                        }
                        circleImageViewUserPicStudentFive.setBorderWidth(CIRCLE_STROKE_SMALL);
                        circleImageViewUserPicStudentFive.setBackground(ContextCompat.getDrawable(
                                relativeLayoutInnerTextViewUserAbbStudentFive.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentFiveUserSubAccountType())));
                    }else{
                        circleImageViewUserPicStudentFive.setVisibility(View.GONE);
                        relativeLayoutInnerTextViewUserAbbStudentFive.setVisibility(View.VISIBLE);
                        textViewUserAbbStudentFive.setVisibility(View.VISIBLE);

                        textViewUserAbbStudentFive.setText(registrationAccountGuardian.getStudentFiveAbb());
                        relativeLayoutInnerTextViewUserAbbStudentFive.setBackground(ContextCompat.getDrawable(
                                relativeLayoutInnerTextViewUserAbbStudentFive.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentFiveUserSubAccountType())));
                        textViewUserAbbStudentFive.setBackground(ContextCompat.getDrawable(
                                textViewUserAbbStudentFive.getContext(), CircleProvider.ColorDark(registrationAccountGuardian.getStudentFiveUserSubAccountType())));
                    }

                    relativeLayoutImageMainStudentFive.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Intent intent = new Intent(view.getContext(), AccountStudentSelectionActivity.class);
                            intent.putExtra("account_pre_selected", true);
                            intent.putExtra("guardian_id", registrationAccountGuardian.getStudentFiveGuardianId());
                            Activity activity = (Activity) context;
                            activity.overridePendingTransition(R.anim.open_next, R.anim.close_main);
                            context.startActivity(intent);
                            activity.finish();
                        }
                    });
                }break;
            }
        }


    }

    public static void setStaffNavigationHeader(NavigationView navigationViewMenu, final Context context){
        navigationViewMenu.getMenu().clear();
        navigationViewMenu.inflateMenu(R.menu.nav_menu_staff_drawer);

        ColorDrawable colorDrawable = new ColorDrawable(ContextCompat.getColor(context,
                ColorProvider.ColorNavigationDrawerBackground(USER_SUB_ACCOUNT_TYPE)));
        navigationViewMenu.setItemBackground(colorDrawable);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            navigationViewMenu.setItemTextColor(context.getResources().getColorStateList(
                    R.color.drawer_item_staff, context.getTheme()));
            navigationViewMenu.setItemIconTintList(context.getResources().getColorStateList(
                    R.color.drawer_icon_staff, context.getTheme()));
        } else {
            navigationViewMenu.setItemTextColor(context.getResources().getColorStateList(R.color.drawer_item_staff));
            navigationViewMenu.setItemIconTintList(context.getResources().getColorStateList(R.color.drawer_icon_staff));
        }

        View header = navigationViewMenu.inflateHeaderView(R.layout.nav_header_staff);

        CircleImageView circleImageViewProfileImage = header.findViewById(R.id.circle_image_view_user_pic);
        RelativeLayout relativeLayoutInnerTextViewUserAbb = header.findViewById(R.id.relative_layout_inner_text_view_user_abb);
        TextView textViewUserAbb = header.findViewById(R.id.text_view_user_abb);
        textViewUserAbb.setTypeface(mTypefaceHeading);
        textViewUserAbb.setTextColor(ContextCompat.getColor(context, R.color.ColorWhite));

        TextView textViewUserName = header.findViewById(R.id.text_view_user_name);
        textViewUserName.setTypeface(mTypefaceHeading);
        textViewUserName.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderText(USER_SUB_ACCOUNT_TYPE)));

        TextView textViewJobTitle = header.findViewById(R.id.text_view_job_title);
        textViewJobTitle.setTypeface(mTypefaceHeading);
        textViewJobTitle.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderText(USER_SUB_ACCOUNT_TYPE)));

        TextView textViewEmail = header.findViewById(R.id.text_view_email);
        textViewEmail.setTypeface(mTypefaceHeading);
        textViewEmail.setTextColor(ContextCompat.getColor(context,
                ColorProvider.ColorNavigationDrawerHeaderText(USER_SUB_ACCOUNT_TYPE)));

        SharedPreferences sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);

        String email = sharedPreferences.getString("google_profile_email", "default@gmail.com");
        Gson gson = new Gson();

        String registrationAccountStaffString =
                sharedPreferences.getString("registration_account_staff", "default");
        RegistrationAccountStaff registrationAccountStaff = gson.fromJson(registrationAccountStaffString,
                RegistrationAccountStaff.class);

        if(!registrationAccountStaffString.equalsIgnoreCase("default")){
            textViewEmail.setText(email);
            textViewUserName.setText(registrationAccountStaff.getStaffFirstName() + " "
                    +registrationAccountStaff.getStaffLastName());
            textViewJobTitle.setText("Job title - "+registrationAccountStaff.getStaffJobTitle());

            if(registrationAccountStaff.getStaffHasImage() > 0){
                circleImageViewProfileImage.setVisibility(View.VISIBLE);
                relativeLayoutInnerTextViewUserAbb.setVisibility(View.GONE);
                if (!registrationAccountStaff.getStaffImageLink().equalsIgnoreCase("Default")) {
                    if (registrationAccountStaff.getStaffImageLink().endsWith("gif")) {
                        Glide.with(context)
                                .load(registrationAccountStaff.getStaffImageLink())
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewProfileImage);
                    } else {
                        Glide.with(context)
                                .asBitmap()
                                .load(registrationAccountStaff.getStaffImageLink())
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewProfileImage);
                    }
                } else {
                    Glide.with(circleImageViewProfileImage.getContext()).clear(
                            circleImageViewProfileImage.getRootView());
                    circleImageViewProfileImage.setImageResource(R.mipmap.ic_launcher);
                }
            }else{
                circleImageViewProfileImage.setVisibility(View.GONE);
                relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                textViewUserAbb.setVisibility(View.VISIBLE);

                textViewUserAbb.setText(registrationAccountStaff.getStaffAbb());
                relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(
                        relativeLayoutInnerTextViewUserAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewUserAbb.setBackground(ContextCompat.getDrawable(
                        textViewUserAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            }

            header.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderBackground(USER_SUB_ACCOUNT_TYPE)));
            circleImageViewProfileImage.setBorderColor(ContextCompat.getColor(context, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            circleImageViewProfileImage.setBorderWidth(AppConstants.CIRCLE_STROKE_SMALL);
            navigationViewMenu.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerBackground(USER_SUB_ACCOUNT_TYPE)));

            circleImageViewProfileImage.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(v.getContext(), SelfUserProfileActivity.class);
                    Activity activity = (Activity) context;
                    activity.overridePendingTransition(R.anim.open_next, R.anim.close_main);
                    context.startActivity(intent);
                }
            });
        }
    }

    public static void setPrincipalNavigationHeader(NavigationView navigationViewMenu, final Context context){
        navigationViewMenu.getMenu().clear();
        navigationViewMenu.inflateMenu(R.menu.nav_menu_principal_drawer);

        ColorDrawable colorDrawable = new ColorDrawable(ContextCompat.getColor(context,
                ColorProvider.ColorNavigationDrawerBackground(USER_SUB_ACCOUNT_TYPE)));
        navigationViewMenu.setItemBackground(colorDrawable);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            navigationViewMenu.setItemTextColor(context.getResources().getColorStateList(R.color.drawer_item_principal, context.getTheme()));
            navigationViewMenu.setItemIconTintList(context.getResources().getColorStateList(R.color.drawer_icon_principal, context.getTheme()));
        } else {
            navigationViewMenu.setItemTextColor(context.getResources().getColorStateList(R.color.drawer_item_principal));
            navigationViewMenu.setItemIconTintList(context.getResources().getColorStateList(R.color.drawer_icon_principal));
        }

        View header = navigationViewMenu.inflateHeaderView(R.layout.nav_header_principal);

        CircleImageView circleImageViewProfileImage = header.findViewById(R.id.circle_image_view_user_pic);
        RelativeLayout relativeLayoutInnerTextViewUserAbb = header.findViewById(R.id.relative_layout_inner_text_view_user_abb);
        TextView textViewUserAbb = header.findViewById(R.id.text_view_user_abb);
        textViewUserAbb.setTypeface(mTypefaceHeading);
        textViewUserAbb.setTextColor(ContextCompat.getColor(context, R.color.ColorWhite));

        TextView textViewUserName = header.findViewById(R.id.text_view_user_name);
        textViewUserName.setTypeface(mTypefaceHeading);
        textViewUserName.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderText(USER_SUB_ACCOUNT_TYPE)));

        TextView textViewJobTitle = header.findViewById(R.id.text_view_job_title);
        textViewJobTitle.setTypeface(mTypefaceHeading);
        textViewJobTitle.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderText(USER_SUB_ACCOUNT_TYPE)));

        TextView textViewEmail = header.findViewById(R.id.text_view_email);
        textViewEmail.setTypeface(mTypefaceHeading);
        textViewEmail.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderText(USER_SUB_ACCOUNT_TYPE)));

        SharedPreferences sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);

        String email = sharedPreferences.getString("google_profile_email", "default@gmail.com");
        Gson gson = new Gson();

        String registrationAccountPrincipalString = sharedPreferences.getString("registration_account_principal", "default");
        RegistrationAccountPrincipal registrationAccountPrincipal = gson.fromJson(registrationAccountPrincipalString, RegistrationAccountPrincipal.class);

        if(!registrationAccountPrincipalString.equalsIgnoreCase("default")){
            textViewEmail.setText(email);
            textViewUserName.setText(registrationAccountPrincipal.getPrincipalFirstName() + " "+registrationAccountPrincipal.getPrincipalLastName());
            textViewJobTitle.setText("Job title - "+registrationAccountPrincipal.getPrincipalJobTitle());

            if(registrationAccountPrincipal.getPrincipalHasImage() > 0){
                circleImageViewProfileImage.setVisibility(View.VISIBLE);
                relativeLayoutInnerTextViewUserAbb.setVisibility(View.GONE);
                if (!registrationAccountPrincipal.getPrincipalImageLink().equalsIgnoreCase("Default")) {
                    if (registrationAccountPrincipal.getPrincipalImageLink().endsWith("gif")) {
                        Glide.with(context)
                                .load(registrationAccountPrincipal.getPrincipalImageLink())
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewProfileImage);
                    } else {
                        Glide.with(context)
                                .asBitmap()
                                .load(registrationAccountPrincipal.getPrincipalImageLink())
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewProfileImage);
                    }
                } else {
                    Glide.with(circleImageViewProfileImage.getContext()).clear(
                            circleImageViewProfileImage.getRootView());
                    circleImageViewProfileImage.setImageResource(R.mipmap.ic_launcher);
                }
            }else{
                circleImageViewProfileImage.setVisibility(View.GONE);
                relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                textViewUserAbb.setVisibility(View.VISIBLE);

                textViewUserAbb.setText(registrationAccountPrincipal.getPrincipalAbb());
                relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(
                        relativeLayoutInnerTextViewUserAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewUserAbb.setBackground(ContextCompat.getDrawable(
                        textViewUserAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            }

            header.setBackgroundColor(ContextCompat.getColor(context,
                    ColorProvider.ColorNavigationDrawerHeaderBackground(USER_SUB_ACCOUNT_TYPE)));
            circleImageViewProfileImage.setBorderColor(ContextCompat.getColor(context,
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            circleImageViewProfileImage.setBorderWidth(AppConstants.CIRCLE_STROKE_SMALL);
            navigationViewMenu.setBackgroundColor(ContextCompat.getColor(context,
                    ColorProvider.ColorNavigationDrawerBackground(USER_SUB_ACCOUNT_TYPE)));

            circleImageViewProfileImage.setOnClickListener(v -> {
                Intent intent = new Intent(v.getContext(), SelfUserProfileActivity.class);
                Activity activity = (Activity) context;
                activity.overridePendingTransition(R.anim.open_next, R.anim.close_main);
                context.startActivity(intent);
            });
        }
    }

    public static void setExStudentNavigationHeader(NavigationView navigationViewMenu, final Context context){
        navigationViewMenu.getMenu().clear();
        navigationViewMenu.inflateMenu(R.menu.nav_menu_ex_student_drawer);

        ColorDrawable colorDrawable = new ColorDrawable(ContextCompat.getColor(context,
                ColorProvider.ColorNavigationDrawerBackground(USER_SUB_ACCOUNT_TYPE)));
        navigationViewMenu.setItemBackground(colorDrawable);

        if (USER_SUB_ACCOUNT_TYPE.equalsIgnoreCase("ExStudentMale")) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                navigationViewMenu.setItemTextColor(context.getResources().getColorStateList(R.color.drawer_item_ex_student_male, context.getTheme()));
                navigationViewMenu.setItemIconTintList(context.getResources().getColorStateList(R.color.drawer_icon_ex_student_male, context.getTheme()));
            } else {
                navigationViewMenu.setItemTextColor(context.getResources().getColorStateList(R.color.drawer_item_ex_student_male));
                navigationViewMenu.setItemIconTintList(context.getResources().getColorStateList(R.color.drawer_icon_ex_student_male));
            }
        }

        if (USER_SUB_ACCOUNT_TYPE.equalsIgnoreCase("ExStudentFemale")) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                navigationViewMenu.setItemTextColor(context.getResources().getColorStateList(R.color.drawer_item_ex_student_female, context.getTheme()));
                navigationViewMenu.setItemIconTintList(context.getResources().getColorStateList(R.color.drawer_icon_ex_student_female, context.getTheme()));
            } else {
                navigationViewMenu.setItemTextColor(context.getResources().getColorStateList(R.color.drawer_item_ex_student_female));
                navigationViewMenu.setItemIconTintList(context.getResources().getColorStateList(R.color.drawer_icon_ex_student_female));
            }
        }

        View header = navigationViewMenu.inflateHeaderView(R.layout.nav_header_ex_student);

        CircleImageView circleImageViewProfileImage = header.findViewById(R.id.circle_image_view_user_pic);
        RelativeLayout relativeLayoutInnerTextViewUserAbb = header.findViewById(R.id.relative_layout_inner_text_view_user_abb);
        TextView textViewUserAbb = header.findViewById(R.id.text_view_user_abb);
        textViewUserAbb.setTypeface(mTypefaceHeading);
        textViewUserAbb.setTextColor(ContextCompat.getColor(context, R.color.ColorWhite));

        TextView textViewUserName = header.findViewById(R.id.text_view_user_name);
        textViewUserName.setTypeface(mTypefaceHeading);
        textViewUserName.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderText(USER_SUB_ACCOUNT_TYPE)));

        TextView textViewClassDivision = header.findViewById(R.id.text_view_class_division);
        textViewClassDivision.setTypeface(mTypefaceHeading);
        textViewClassDivision.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderText(USER_SUB_ACCOUNT_TYPE)));

        TextView textViewEmail = header.findViewById(R.id.text_view_email);
        textViewEmail.setTypeface(mTypefaceHeading);
        textViewEmail.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderText(USER_SUB_ACCOUNT_TYPE)));

        SharedPreferences sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);

        String email = sharedPreferences.getString("google_profile_email", "default@gmail.com");
        Gson gson = new Gson();

        String registrationAccountExStudentString = sharedPreferences.getString("registration_account_ex_student", "default");
        RegistrationAccountExStudent registrationAccountExStudent = gson.fromJson(registrationAccountExStudentString, RegistrationAccountExStudent.class);

        if(!registrationAccountExStudentString.equalsIgnoreCase("default")){
            textViewEmail.setText(email);
            textViewUserName.setText(registrationAccountExStudent.getExStudentFirstName() + " "+registrationAccountExStudent.getExStudentLastName());
            textViewClassDivision.setText("Division - "+registrationAccountExStudent.getExStudentDivisionName()+
                    "\nClass - "+registrationAccountExStudent.getExStudentClassName());

            if(registrationAccountExStudent.getExStudentHasImage() > 0){
                circleImageViewProfileImage.setVisibility(View.VISIBLE);
                relativeLayoutInnerTextViewUserAbb.setVisibility(View.GONE);
                if (!registrationAccountExStudent.getExStudentImageLink().equalsIgnoreCase("Default")) {
                    if (registrationAccountExStudent.getExStudentImageLink().endsWith("gif")) {
                        Glide.with(context)
                                .load(registrationAccountExStudent.getExStudentImageLink())
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewProfileImage);
                    } else {
                        Glide.with(context)
                                .asBitmap()
                                .load(registrationAccountExStudent.getExStudentImageLink())
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewProfileImage);
                    }
                } else {
                    Glide.with(circleImageViewProfileImage.getContext()).clear(
                            circleImageViewProfileImage.getRootView());
                    circleImageViewProfileImage.setImageResource(R.mipmap.ic_launcher);
                }
            }else{
                circleImageViewProfileImage.setVisibility(View.GONE);
                relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                textViewUserAbb.setVisibility(View.VISIBLE);

                textViewUserAbb.setText(registrationAccountExStudent.getExStudentAbb());
                relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(
                        relativeLayoutInnerTextViewUserAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewUserAbb.setBackground(ContextCompat.getDrawable(
                        textViewUserAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            }

            header.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderBackground(USER_SUB_ACCOUNT_TYPE)));
            circleImageViewProfileImage.setBorderColor(ContextCompat.getColor(context, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            circleImageViewProfileImage.setBorderWidth(AppConstants.CIRCLE_STROKE_SMALL);
            navigationViewMenu.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerBackground(USER_SUB_ACCOUNT_TYPE)));

            circleImageViewProfileImage.setOnClickListener(v -> {
                Intent intent = new Intent(v.getContext(), SelfUserProfileActivity.class);
                Activity activity = (Activity) context;
                activity.overridePendingTransition(R.anim.open_next, R.anim.close_main);
                context.startActivity(intent);
            });
        }
    }

    public static void setGuestNavigationHeader(NavigationView navigationViewMenu, final Context context){
        navigationViewMenu.getMenu().clear();
        navigationViewMenu.inflateMenu(R.menu.nav_menu_guest_drawer);

        ColorDrawable colorDrawable = new ColorDrawable(ContextCompat.getColor(context,
                ColorProvider.ColorNavigationDrawerBackground(USER_SUB_ACCOUNT_TYPE)));
        navigationViewMenu.setItemBackground(colorDrawable);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            navigationViewMenu.setItemTextColor(context.getResources().getColorStateList(R.color.drawer_item_guest, context.getTheme()));
            navigationViewMenu.setItemIconTintList(context.getResources().getColorStateList(R.color.drawer_icon_guest, context.getTheme()));
        } else {
            navigationViewMenu.setItemTextColor(context.getResources().getColorStateList(R.color.drawer_item_guest));
            navigationViewMenu.setItemIconTintList(context.getResources().getColorStateList(R.color.drawer_icon_guest));
        }

        View header = navigationViewMenu.inflateHeaderView(R.layout.nav_header_guest);

        CircleImageView circleImageViewProfileImage = header.findViewById(R.id.circle_image_view_user_pic);
        RelativeLayout relativeLayoutInnerTextViewUserAbb = header.findViewById(R.id.relative_layout_inner_text_view_user_abb);
        TextView textViewUserAbb = header.findViewById(R.id.text_view_user_abb);
        textViewUserAbb.setTypeface(mTypefaceHeading);
        textViewUserAbb.setTextColor(ContextCompat.getColor(context, R.color.ColorWhite));

        TextView textViewUserName = header.findViewById(R.id.text_view_user_name);
        textViewUserName.setTypeface(mTypefaceHeading);
        textViewUserName.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderText(USER_SUB_ACCOUNT_TYPE)));

        TextView textViewEmail = header.findViewById(R.id.text_view_email);
        textViewEmail.setTypeface(mTypefaceHeading);
        textViewEmail.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderText(USER_SUB_ACCOUNT_TYPE)));

        SharedPreferences sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);

        String userName = sharedPreferences.getString("google_profile_name", "Default Username");
        String email = sharedPreferences.getString("google_profile_email", "default@gmail.com");
        String userPicUrlGoogle = sharedPreferences.getString("google_profile_image", "");
        int userPicUrlAayaaSet = sharedPreferences.getInt("user_profile_pic_set", 0);
        String userPicUrlAayaa = sharedPreferences.getString("user_home_square_image", "");
        String userPicUrl;

        if (userPicUrlAayaaSet > 0) {
            userPicUrl = userPicUrlAayaa;
        } else {
            userPicUrl = userPicUrlGoogle;
        }

        textViewEmail.setText(email);
        textViewUserName.setText(userName);

        circleImageViewProfileImage.setVisibility(View.VISIBLE);
        relativeLayoutInnerTextViewUserAbb.setVisibility(View.GONE);
        if (!userPicUrl.equalsIgnoreCase("")) {
            if (userPicUrl.endsWith("gif")) {
                Glide.with(context)
                        .load(userPicUrl)
                        .apply(new RequestOptions()
                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                .fitCenter())
                        .into(circleImageViewProfileImage);
            } else {
                Glide.with(context)
                        .asBitmap()
                        .load(userPicUrl)
                        .apply(new RequestOptions()
                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                .fitCenter())
                        .into(circleImageViewProfileImage);
            }
        } else {
            Glide.with(circleImageViewProfileImage.getContext()).clear(
                            circleImageViewProfileImage.getRootView());
            circleImageViewProfileImage.setImageResource(R.mipmap.ic_launcher);
        }

        header.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderBackground(USER_SUB_ACCOUNT_TYPE)));
        circleImageViewProfileImage.setBorderColor(ContextCompat.getColor(context, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        circleImageViewProfileImage.setBorderWidth(AppConstants.CIRCLE_STROKE_SMALL);
        navigationViewMenu.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerBackground(USER_SUB_ACCOUNT_TYPE)));

        circleImageViewProfileImage.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), SelfUserProfileActivity.class);
            Activity activity = (Activity) context;
            activity.overridePendingTransition(R.anim.open_next, R.anim.close_main);
            context.startActivity(intent);
        });
    }

    public static void setSchoolAdminNavigationHeader(NavigationView navigationViewMenu, final Context context){
        navigationViewMenu.getMenu().clear();
        navigationViewMenu.inflateMenu(R.menu.nav_menu_school_admin_drawer);

        ColorDrawable colorDrawable = new ColorDrawable(ContextCompat.getColor(context,
                ColorProvider.ColorNavigationDrawerBackground(USER_SUB_ACCOUNT_TYPE)));
        navigationViewMenu.setItemBackground(colorDrawable);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            navigationViewMenu.setItemTextColor(context.getResources().getColorStateList(R.color.drawer_item_school_admin, context.getTheme()));
            navigationViewMenu.setItemIconTintList(context.getResources().getColorStateList(R.color.drawer_icon_school_admin, context.getTheme()));
        } else {
            navigationViewMenu.setItemTextColor(context.getResources().getColorStateList(R.color.drawer_item_school_admin));
            navigationViewMenu.setItemIconTintList(context.getResources().getColorStateList(R.color.drawer_icon_school_admin));
        }

        View header = navigationViewMenu.inflateHeaderView(R.layout.nav_header_school_admin);

        CircleImageView circleImageViewProfileImage = header.findViewById(R.id.circle_image_view_user_pic);
        RelativeLayout relativeLayoutInnerTextViewUserAbb = header.findViewById(R.id.relative_layout_inner_text_view_user_abb);
        TextView textViewUserAbb = header.findViewById(R.id.text_view_user_abb);
        textViewUserAbb.setTypeface(mTypefaceHeading);
        textViewUserAbb.setTextColor(ContextCompat.getColor(context, R.color.ColorWhite));

        TextView textViewUserName = header.findViewById(R.id.text_view_user_name);
        textViewUserName.setTypeface(mTypefaceHeading);
        textViewUserName.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderText(USER_SUB_ACCOUNT_TYPE)));

        TextView textViewJobTitle = header.findViewById(R.id.text_view_job_title);
        textViewJobTitle.setTypeface(mTypefaceHeading);
        textViewJobTitle.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderText(USER_SUB_ACCOUNT_TYPE)));

        TextView textViewEmail = header.findViewById(R.id.text_view_email);
        textViewEmail.setTypeface(mTypefaceHeading);
        textViewEmail.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderText(USER_SUB_ACCOUNT_TYPE)));

        SharedPreferences sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);

        String email = sharedPreferences.getString("google_profile_email", "default@gmail.com");
        Gson gson = new Gson();

        String registrationAccountSchoolAdminString = sharedPreferences.getString("registration_account_school_admin", "default");
        RegistrationAccountSchoolAdmin registrationAccountSchoolAdmin = gson.fromJson(registrationAccountSchoolAdminString, RegistrationAccountSchoolAdmin.class);

        if(!registrationAccountSchoolAdminString.equalsIgnoreCase("default")){
            textViewEmail.setText(email);
            textViewUserName.setText(registrationAccountSchoolAdmin.getSchoolAdminFirstName() + " "+registrationAccountSchoolAdmin.getSchoolAdminLastName());
            textViewJobTitle.setText("Job title - "+registrationAccountSchoolAdmin.getSchoolAdminJobTitle());

            if(registrationAccountSchoolAdmin.getSchoolAdminHasImage() > 0){
                circleImageViewProfileImage.setVisibility(View.VISIBLE);
                relativeLayoutInnerTextViewUserAbb.setVisibility(View.GONE);
                if (!registrationAccountSchoolAdmin.getSchoolAdminImageLink().equalsIgnoreCase("Default")) {
                    if (registrationAccountSchoolAdmin.getSchoolAdminImageLink().endsWith("gif")) {
                        Glide.with(context)
                                .load(registrationAccountSchoolAdmin.getSchoolAdminImageLink())
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewProfileImage);
                    } else {
                        Glide.with(context)
                                .asBitmap()
                                .load(registrationAccountSchoolAdmin.getSchoolAdminImageLink())
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewProfileImage);
                    }
                } else {
                    Glide.with(circleImageViewProfileImage.getContext()).clear(
                            circleImageViewProfileImage.getRootView());
                    circleImageViewProfileImage.setImageResource(R.mipmap.ic_launcher);
                }
            }else{
                circleImageViewProfileImage.setVisibility(View.GONE);
                relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                textViewUserAbb.setVisibility(View.VISIBLE);

                textViewUserAbb.setText(registrationAccountSchoolAdmin.getSchoolAdminAbb());
                relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(
                        relativeLayoutInnerTextViewUserAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewUserAbb.setBackground(ContextCompat.getDrawable(
                        textViewUserAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            }

            header.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderBackground(USER_SUB_ACCOUNT_TYPE)));
            circleImageViewProfileImage.setBorderColor(ContextCompat.getColor(context, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            circleImageViewProfileImage.setBorderWidth(AppConstants.CIRCLE_STROKE_SMALL);
            navigationViewMenu.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerBackground(USER_SUB_ACCOUNT_TYPE)));

            circleImageViewProfileImage.setOnClickListener(v -> {
                Intent intent = new Intent(v.getContext(), SelfUserProfileActivity.class);
                Activity activity = (Activity) context;
                activity.overridePendingTransition(R.anim.open_next, R.anim.close_main);
                context.startActivity(intent);
            });
        }
    }

    public static void setMainNavigationHeader(NavigationView navigationViewMenu, final Context context){
        navigationViewMenu.getMenu().clear();
        navigationViewMenu.inflateMenu(R.menu.nav_menu_main_drawer);

        ColorDrawable colorDrawable = new ColorDrawable(ContextCompat.getColor(context,
                ColorProvider.ColorNavigationDrawerBackground(USER_SUB_ACCOUNT_TYPE)));
        navigationViewMenu.setItemBackground(colorDrawable);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            navigationViewMenu.setItemTextColor(context.getResources().getColorStateList(R.color.drawer_item_main, context.getTheme()));
            navigationViewMenu.setItemIconTintList(context.getResources().getColorStateList(R.color.drawer_icon_main, context.getTheme()));
        } else {
            navigationViewMenu.setItemTextColor(context.getResources().getColorStateList(R.color.drawer_item_main));
            navigationViewMenu.setItemIconTintList(context.getResources().getColorStateList(R.color.drawer_icon_main));
        }

        View header = navigationViewMenu.inflateHeaderView(R.layout.nav_header_main);

        CircleImageView circleImageViewProfileImage = header.findViewById(R.id.circle_image_view_user_pic);
        RelativeLayout relativeLayoutInnerTextViewUserAbb = header.findViewById(R.id.relative_layout_inner_text_view_user_abb);
        TextView textViewUserAbb = header.findViewById(R.id.text_view_user_abb);
        textViewUserAbb.setTypeface(mTypefaceHeading);
        textViewUserAbb.setTextColor(ContextCompat.getColor(context, R.color.ColorWhite));

        TextView textViewUserName = header.findViewById(R.id.text_view_user_name);
        textViewUserName.setTypeface(mTypefaceHeading);
        textViewUserName.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderText(USER_SUB_ACCOUNT_TYPE)));

        TextView textViewJobTitle = header.findViewById(R.id.text_view_job_title);
        textViewJobTitle.setTypeface(mTypefaceHeading);
        textViewJobTitle.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderText(USER_SUB_ACCOUNT_TYPE)));

        TextView textViewEmail = header.findViewById(R.id.text_view_email);
        textViewEmail.setTypeface(mTypefaceHeading);
        textViewEmail.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderText(USER_SUB_ACCOUNT_TYPE)));

        SharedPreferences sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);

        String email = sharedPreferences.getString("google_profile_email", "default@gmail.com");
        Gson gson = new Gson();

        String registrationAccountMainString = sharedPreferences.getString("registration_account_main", "default");
        RegistrationAccountMain registrationAccountMain = gson.fromJson(registrationAccountMainString, RegistrationAccountMain.class);

        if(!registrationAccountMainString.equalsIgnoreCase("default")){
            textViewEmail.setText(email);
            textViewUserName.setText(registrationAccountMain.getMainFirstName() + " "+registrationAccountMain.getMainLastName());
            textViewJobTitle.setText("Job title - "+registrationAccountMain.getMainJobTitle());

            if(registrationAccountMain.getMainHasImage() > 0){
                circleImageViewProfileImage.setVisibility(View.VISIBLE);
                relativeLayoutInnerTextViewUserAbb.setVisibility(View.GONE);
                if (!registrationAccountMain.getMainImageLink().equalsIgnoreCase("Default")) {
                    if (registrationAccountMain.getMainImageLink().endsWith("gif")) {
                        Glide.with(context)
                                .load(registrationAccountMain.getMainImageLink())
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewProfileImage);
                    } else {
                        Glide.with(context)
                                .asBitmap()
                                .load(registrationAccountMain.getMainImageLink())
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewProfileImage);
                    }
                } else {
                    Glide.with(circleImageViewProfileImage.getContext()).clear(
                            circleImageViewProfileImage.getRootView());
                    circleImageViewProfileImage.setImageResource(R.mipmap.ic_launcher);
                }
            }else{
                circleImageViewProfileImage.setVisibility(View.GONE);
                relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                textViewUserAbb.setVisibility(View.VISIBLE);

                textViewUserAbb.setText(registrationAccountMain.getMainAbb());
                relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(
                        relativeLayoutInnerTextViewUserAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewUserAbb.setBackground(ContextCompat.getDrawable(
                        textViewUserAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            }

            header.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderBackground(USER_SUB_ACCOUNT_TYPE)));
            circleImageViewProfileImage.setBorderColor(ContextCompat.getColor(context, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            circleImageViewProfileImage.setBorderWidth(AppConstants.CIRCLE_STROKE_SMALL);
            navigationViewMenu.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerBackground(USER_SUB_ACCOUNT_TYPE)));

            circleImageViewProfileImage.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(v.getContext(), SelfUserProfileActivity.class);
                    Activity activity = (Activity) context;
                    activity.overridePendingTransition(R.anim.open_next, R.anim.close_main);
                    context.startActivity(intent);
                }
            });
        }
    }

    public static void setTrusteeNavigationHeader(NavigationView navigationViewMenu, final Context context){
        navigationViewMenu.getMenu().clear();
        navigationViewMenu.inflateMenu(R.menu.nav_menu_trustee_drawer);

        ColorDrawable colorDrawable = new ColorDrawable(ContextCompat.getColor(context,
                ColorProvider.ColorNavigationDrawerBackground(USER_SUB_ACCOUNT_TYPE)));
        navigationViewMenu.setItemBackground(colorDrawable);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            navigationViewMenu.setItemTextColor(context.getResources().getColorStateList(R.color.drawer_item_trustee, context.getTheme()));
            navigationViewMenu.setItemIconTintList(context.getResources().getColorStateList(R.color.drawer_icon_trustee, context.getTheme()));
        } else {
            navigationViewMenu.setItemTextColor(context.getResources().getColorStateList(R.color.drawer_item_trustee));
            navigationViewMenu.setItemIconTintList(context.getResources().getColorStateList(R.color.drawer_icon_trustee));
        }

        View header = navigationViewMenu.inflateHeaderView(R.layout.nav_header_trustee);

        CircleImageView circleImageViewProfileImage = header.findViewById(R.id.circle_image_view_user_pic);
        RelativeLayout relativeLayoutInnerTextViewUserAbb = header.findViewById(R.id.relative_layout_inner_text_view_user_abb);
        TextView textViewUserAbb = header.findViewById(R.id.text_view_user_abb);
        textViewUserAbb.setTypeface(mTypefaceHeading);
        textViewUserAbb.setTextColor(ContextCompat.getColor(context, R.color.ColorWhite));

        TextView textViewUserName = header.findViewById(R.id.text_view_user_name);
        textViewUserName.setTypeface(mTypefaceHeading);
        textViewUserName.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderText(USER_SUB_ACCOUNT_TYPE)));

        TextView textViewJobTitle = header.findViewById(R.id.text_view_job_title);
        textViewJobTitle.setTypeface(mTypefaceHeading);
        textViewJobTitle.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderText(USER_SUB_ACCOUNT_TYPE)));

        TextView textViewEmail = header.findViewById(R.id.text_view_email);
        textViewEmail.setTypeface(mTypefaceHeading);
        textViewEmail.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderText(USER_SUB_ACCOUNT_TYPE)));

        SharedPreferences sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);

        String email = sharedPreferences.getString("google_profile_email", "default@gmail.com");
        Gson gson = new Gson();

        String registrationAccountTrusteeString = sharedPreferences.getString("registration_account_trustee", "default");
        RegistrationAccountTrustee registrationAccountTrustee = gson.fromJson(registrationAccountTrusteeString, RegistrationAccountTrustee.class);

        if(!registrationAccountTrusteeString.equalsIgnoreCase("default")){
            textViewEmail.setText(email);
            textViewUserName.setText(registrationAccountTrustee.getTrusteeFirstName() + " "+registrationAccountTrustee.getTrusteeLastName());
            textViewJobTitle.setText("Job title - "+registrationAccountTrustee.getTrusteeJobTitle());

            if(registrationAccountTrustee.getTrusteeHasImage() > 0){
                circleImageViewProfileImage.setVisibility(View.VISIBLE);
                relativeLayoutInnerTextViewUserAbb.setVisibility(View.GONE);
                if (!registrationAccountTrustee.getTrusteeImageLink().equalsIgnoreCase("Default")) {
                    if (registrationAccountTrustee.getTrusteeImageLink().endsWith("gif")) {
                        Glide.with(context)
                                .load(registrationAccountTrustee.getTrusteeImageLink())
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewProfileImage);
                    } else {
                        Glide.with(context)
                                .asBitmap()
                                .load(registrationAccountTrustee.getTrusteeImageLink())
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewProfileImage);
                    }
                } else {
                    Glide.with(circleImageViewProfileImage.getContext()).clear(
                            circleImageViewProfileImage.getRootView());
                    circleImageViewProfileImage.setImageResource(R.mipmap.ic_launcher);
                }
            }else{
                circleImageViewProfileImage.setVisibility(View.GONE);
                relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                textViewUserAbb.setVisibility(View.VISIBLE);

                textViewUserAbb.setText(registrationAccountTrustee.getTrusteeAbb());
                relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(
                        relativeLayoutInnerTextViewUserAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewUserAbb.setBackground(ContextCompat.getDrawable(
                        textViewUserAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            }

            header.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerHeaderBackground(USER_SUB_ACCOUNT_TYPE)));
            circleImageViewProfileImage.setBorderColor(ContextCompat.getColor(context, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            circleImageViewProfileImage.setBorderWidth(AppConstants.CIRCLE_STROKE_SMALL);
            navigationViewMenu.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorNavigationDrawerBackground(USER_SUB_ACCOUNT_TYPE)));

            circleImageViewProfileImage.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(v.getContext(), SelfUserProfileActivity.class);
                    Activity activity = (Activity) context;
                    activity.overridePendingTransition(R.anim.open_next, R.anim.close_main);
                    context.startActivity(intent);
                }
            });
        }
    }

    public static void initiateSkypeUri(Context context, String mySkypeUri) {
        // Make sure the Skype for Android client is installed.
        if (!isSkypeClientInstalled(context)) {
            goToMarket(context);
            return;
        }else{
            // Create the Intent from our Skype URI.
            Uri skypeUri = Uri.parse(mySkypeUri);
            Intent myIntent = new Intent(Intent.ACTION_VIEW, skypeUri);

            // Restrict the Intent to being handled by the Skype for Android client only.
            myIntent.setComponent(new ComponentName("com.skype.raider", "com.skype.raider.Main"));
            myIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

            // Initiate the Intent. It should never fail because you've already established the
            // presence of its handler (although there is an extremely minute window where that
            // handler can go away).
            context.startActivity(myIntent);
            return;
        }
    }

    /**
     * Determine whether the Skype for Android client is installed on this device.
     */
    public static boolean isSkypeClientInstalled(Context myContext) {
        PackageManager myPackageMgr = myContext.getPackageManager();
        try {
            myPackageMgr.getPackageInfo("com.skype.raider", PackageManager.GET_ACTIVITIES);
        }
        catch (PackageManager.NameNotFoundException e) {
            return (false);
        }
        return (true);
    }

    public static void goToMarket(Context myContext) {
        Uri marketUri = Uri.parse("market://details?id=com.skype.raider");
        Intent myIntent = new Intent(Intent.ACTION_VIEW, marketUri);
        myIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        myContext.startActivity(myIntent);
        return;
    }
}
