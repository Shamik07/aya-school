package in.thinktek.aayaa.ui.activity;

import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

import android.Manifest;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.transition.Fade;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.snackbar.Snackbar;
import com.google.gson.Gson;

import java.util.ArrayList;

import in.thinktek.aayaa.R;
import in.thinktek.aayaa.adapter.GalleryAdapter;
import in.thinktek.aayaa.model.Image;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountStudent;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.Utils;
import in.thinktek.aayaa.tools.demo.DemoSessionBootstrap;
import in.thinktek.aayaa.ui.activity.list.kids.KidsAchievementsActivity;
import in.thinktek.aayaa.ui.activity.list.kids.KidsFriendsTeachersActivity;
import in.thinktek.aayaa.ui.activity.list.kids.KidsLibraryActivity;
import in.thinktek.aayaa.ui.activity.list.kids.KidsPhotosActivity;
import in.thinktek.aayaa.ui.activity.start.LoginActivity;

public class MainKidsActivity extends AppCompatActivity {

    private String TAG = MainKidsActivity.class.getSimpleName();

    public ArrayList<Image> images;
    private ProgressDialog progressDialog;
    private GalleryAdapter galleryAdapter;
    private RecyclerView recyclerView;
    private CoordinatorLayout coordinatorLayout;
    private Snackbar snackbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Log.d(TAG, "In onCreate event");

        switch (USER_SUB_ACCOUNT_TYPE) {
            case "MaleStudentJr":{
                setTheme(R.style.MaleStudentTheme);
            }
            break;
            case "FemaleStudentJr":{
                setTheme(R.style.FemaleStudentTheme);
            }
            break;
            default: {
                Intent i = getBaseContext().getPackageManager()
                        .getLaunchIntentForPackage(getBaseContext().getPackageName());
                if (i != null) {
                    i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                }
                startActivity(i);
            }
            break;
        }

        if (Utils.hasLollipop()) requestWindowFeature(Window.FEATURE_CONTENT_TRANSITIONS);
        if (Utils.hasLollipop()) {
            getWindow().setEnterTransition(new Fade());
        }

        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);

        setContentView(R.layout.activity_main_kids_activity);

        //Default Night Mode as Auto Mode
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);

        recyclerView = findViewById(R.id.recycler_view);
        coordinatorLayout = findViewById(R.id.root_layout);

        progressDialog = new ProgressDialog(this);
        images = new ArrayList<>();
        galleryAdapter = new GalleryAdapter(getApplicationContext(), images);

        RecyclerView.LayoutManager mLayoutManager = new GridLayoutManager(getApplicationContext(), 2);
        recyclerView.setLayoutManager(mLayoutManager);
        recyclerView.setItemAnimator(new DefaultItemAnimator());
        recyclerView.setAdapter(galleryAdapter);

        fetchFeatures(this);
    }

    public void setSnackbar(String message, String type) {
        snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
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

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            // Respond to the action bar's Up/Home button
            case android.R.id.home:
                Intent intentLogout = new Intent(this, LoginActivity.class);
                intentLogout.putExtra("logout_is",true);
                intentLogout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intentLogout);
                finish();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public void fetchFeatures(final Context context){
        Gson gson = new Gson();
        SharedPreferences sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        String registrationAccountStudentString = sharedPreferences.getString("registration_account_student", "default");
        RegistrationAccountStudent registrationAccountStudent = gson.fromJson(registrationAccountStudentString, RegistrationAccountStudent.class);

        if(!registrationAccountStudentString.equalsIgnoreCase("default")){
            images.clear();
            int isJunior = registrationAccountStudent.getIsJunior();
            if(isJunior > 0){
                final int hasGuardianOne = registrationAccountStudent.getHasGuardianOne();
                final int hasGuardianTwo = registrationAccountStudent.getHasGuardianTwo();
                final String guardianOneRelationship = registrationAccountStudent.getGuardianOneRelationship();
                final String guardianTwoRelationship = registrationAccountStudent.getGuardianTwoRelationship();
                final String guardianOneSkypeId = registrationAccountStudent.getGuardianOneSkypeId();
                final String guardianTwoSkypeId = registrationAccountStudent.getGuardianTwoSkypeId();
                final String guardianOnePhoneNumber = registrationAccountStudent.getGuardianOnePhoneNumber();
                final String guardianTwoPhoneNumber = registrationAccountStudent.getGuardianTwoPhoneNumber();
                int guardianOneHasImage = registrationAccountStudent.getGuardianOneHasImage();
                int guardianTwoHasImage = registrationAccountStudent.getGuardianTwoHasImage();
                String guardianOneImageLink = registrationAccountStudent.getGuardianOneImageLink();
                String guardianTwoImageLink = registrationAccountStudent.getGuardianTwoImageLink();
                final int chatActive = registrationAccountStudent.getChatActive();

                for (int i = 0; i < 12; i++) {
                    Image image = new Image();
                    switch(i){
                        case 0:
                            /*Video*/
                            image.setMedium(DemoSessionBootstrap.tileUrl("E53935", "Videos", "Watch & Learn"));
                            break;
                        case 1:
                            /*Games*/
                            image.setMedium(DemoSessionBootstrap.tileUrl("8E24AA", "Games", "Play & Think"));
                            break;
                        case 2:
                            /*Books*/
                            image.setMedium(DemoSessionBootstrap.tileUrl("1E88E5", "Books", "Story Time"));
                            break;
                        case 3:
                            /*Apps*/
                            image.setMedium(DemoSessionBootstrap.tileUrl("00897B", "Apps", "Explore"));
                            break;
                        case 4:
                            /*Friends*/
                            image.setMedium(DemoSessionBootstrap.tileUrl(chatActive > 0 ? "43A047" : "78909C", "Friends", chatActive > 0 ? "Classmates" : "Off"));
                            break;
                        case 5:
                            /*Teachers*/
                            image.setMedium(DemoSessionBootstrap.tileUrl(chatActive > 0 ? "00ACC1" : "78909C", "Teachers", "My Mentors"));
                            break;
                        case 6:
                            /*Mom*/
                            if(hasGuardianOne > 0 && guardianOneHasImage > 0 && guardianOneImageLink != null && !guardianOneImageLink.isEmpty()){
                                image.setMedium(guardianOneImageLink);
                            }else{
                                image.setMedium(DemoSessionBootstrap.tileUrl(hasGuardianOne > 0 ? "D81B60" : "90A4AE", guardianOneRelationship != null && !guardianOneRelationship.isEmpty() ? guardianOneRelationship : "Mom", "1-Tap Call"));
                            }
                            break;
                        case 7:
                            /*Dad*/
                            if(hasGuardianTwo > 0 && guardianTwoHasImage > 0 && guardianTwoImageLink != null && !guardianTwoImageLink.isEmpty()){
                                image.setMedium(guardianTwoImageLink);
                            }else{
                                image.setMedium(DemoSessionBootstrap.tileUrl(hasGuardianTwo > 0 ? "3949AB" : "90A4AE", guardianTwoRelationship != null && !guardianTwoRelationship.isEmpty() ? guardianTwoRelationship : "Dad", "1-Tap Call"));
                            }
                            break;
                        case 8:
                            /*Achievements*/
                            image.setMedium(DemoSessionBootstrap.tileUrl("FB8C00", "Badges", "Achievements"));
                            break;
                        case 9:
                            /*Photos*/
                            image.setMedium(DemoSessionBootstrap.tileUrl("5E35B1", "Photos", "My Memories"));
                            break;
                        case 10:
                            /*Switch*/
                            image.setMedium(DemoSessionBootstrap.tileUrl("546E7A", "Switch", "Change Account"));
                            break;
                        case 11:
                            /*Close*/
                            image.setMedium(DemoSessionBootstrap.tileUrl("37474F", "Exit", "Close App"));
                            break;
                        default:
                            image.setMedium(DemoSessionBootstrap.tileUrl("E53935", "Videos", "Watch & Learn"));
                            break;
                    }
                    images.add(image);
                }

                galleryAdapter.notifyDataSetChanged();
                progressDialog.hide();
                recyclerView.addOnItemTouchListener(new GalleryAdapter.RecyclerTouchListener(getApplicationContext(),
                        recyclerView, new GalleryAdapter.ClickListener() {
                    @Override
                    public void onClick(View view, int position) {
                        switch(position){
                            case 0:{
                                /*Video*/
                                Intent intentVideos = new Intent(recyclerView.getContext(), KidsLibraryActivity.class);
                                intentVideos.putExtra("type", "videos");
                                intentVideos.putExtra("activity_title", "Videos");
                                startActivity(intentVideos);
                            }break;

                            case 1:{
                                /*Games*/
                                Intent intentGames = new Intent(recyclerView.getContext(), KidsLibraryActivity.class);
                                intentGames.putExtra("type", "games");
                                intentGames.putExtra("activity_title", "Games");
                                startActivity(intentGames);
                            }break;

                            case 2:{
                                /*Books*/
                                Intent intentBooks = new Intent(recyclerView.getContext(), KidsLibraryActivity.class);
                                intentBooks.putExtra("type", "books");
                                intentBooks.putExtra("activity_title", "Books");
                                startActivity(intentBooks);
                            }break;

                            case 3:{
                                /*Apps*/
                                Intent intentApps = new Intent(recyclerView.getContext(), KidsLibraryActivity.class);
                                intentApps.putExtra("type", "apps");
                                intentApps.putExtra("activity_title", "Apps");
                                startActivity(intentApps);
                            }break;

                            case 4:{
                                /*Friends*/
                                if(chatActive > 0){
                                    Intent intentFriends = new Intent(recyclerView.getContext(), KidsFriendsTeachersActivity.class);
                                    intentFriends.putExtra("type", "friends");
                                    intentFriends.putExtra("activity_title", "Friends");
                                    startActivity(intentFriends);
                                }else{
                                    setSnackbar("Zzzz.. Your friends are sleeping right now. Try after sometime !", "alert");
                                }
                            }break;

                            case 5:
                                /*Teachers*/
                                if(chatActive > 0){
                                    Intent intentFriends = new Intent(recyclerView.getContext(), KidsFriendsTeachersActivity.class);
                                    intentFriends.putExtra("type", "teachers");
                                    intentFriends.putExtra("activity_title", "Teachers");
                                    startActivity(intentFriends);
                                }else{
                                    setSnackbar("Your teachers are busy right now. Try after sometime !", "alert");
                                }
                                break;

                            case 6:{
                                /*Mom*/
                                if(hasGuardianOne > 0){
                                    setSnackbar("Calling "+guardianOneRelationship, "confirm");
                                    if(guardianOneSkypeId.equalsIgnoreCase("none")){
                                        /*Normal call*/
                                        Uri call = Uri.parse("tel:" + guardianOnePhoneNumber);
                                        Intent surf = new Intent(Intent.ACTION_CALL, call);
                                        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE)
                                                != PackageManager.PERMISSION_GRANTED) {
                                            // TODO: Consider calling
                                            //    ActivityCompat#requestPermissions
                                            // here to request the missing permissions, and then overriding
                                            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                            //                                          int[] grantResults)
                                            // to handle the case where the user grants the permission. See the documentation
                                            // for ActivityCompat#requestPermissions for more details.
                                            return;
                                        }
                                        startActivity(surf);
                                    }else{
                                        General.initiateSkypeUri(context,guardianOneSkypeId);
                                    }
                                }else{
                                    setSnackbar("Parent account not added !", "alert");
                                }
                            }break;

                            case 7:{
                                /*Dad*/
                                if(hasGuardianTwo > 0){
                                    setSnackbar("Calling "+guardianTwoRelationship, "confirm");
                                    if(guardianTwoSkypeId.equalsIgnoreCase("none")){
                                        /*Normal call*/
                                        Uri call = Uri.parse("tel:" + guardianTwoPhoneNumber);
                                        Intent surf = new Intent(Intent.ACTION_CALL, call);
                                        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE)
                                                != PackageManager.PERMISSION_GRANTED) {
                                            // TODO: Consider calling
                                            //    ActivityCompat#requestPermissions
                                            // here to request the missing permissions, and then overriding
                                            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                            //                                          int[] grantResults)
                                            // to handle the case where the user grants the permission. See the documentation
                                            // for ActivityCompat#requestPermissions for more details.
                                            return;
                                        }
                                        startActivity(surf);
                                    }else{
                                        General.initiateSkypeUri(context,guardianTwoSkypeId);
                                    }
                                }else{
                                    setSnackbar("Parent account not added !", "alert");
                                }
                            }break;

                            case 8:{
                                /*Achievements*/
                                Intent intentAchievements = new Intent(recyclerView.getContext(), KidsAchievementsActivity.class);
                                intentAchievements.putExtra("type", "kids");
                                intentAchievements.putExtra("activity_title", "Achievements");
                                startActivity(intentAchievements);
                            }break;

                            case 9:{
                                /*Photos*/
                                Intent intentPhotos = new Intent(recyclerView.getContext(), KidsPhotosActivity.class);
                                intentPhotos.putExtra("activity_title", "Photos");
                                startActivity(intentPhotos);
                            }break;

                            case 10:{
                                /*Switch*/
                                Intent intentSwitchAccounts = new Intent(recyclerView.getContext(), LoginActivity.class);
                                intentSwitchAccounts.putExtra("switch", true);
                                intentSwitchAccounts.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                startActivity(intentSwitchAccounts);
                                finish();
                            }break;

                            case 11:{
                                /*Close*/
                                finish();
                            }break;

                            default:{
                                finish();
                            }break;
                        }
                    }

                    @Override
                    public void onLongClick(View view, int position) {

                    }
                }));
            }
        }else{
            Intent i = getBaseContext().getPackageManager()
                    .getLaunchIntentForPackage(getBaseContext().getPackageName());
            if (i != null) {
                i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            }
            startActivity(i);
        }
    }

    @Override
    public void onBackPressed() {
        Log.d(TAG, "onBackPressed");
        super.onBackPressed();
    }
}