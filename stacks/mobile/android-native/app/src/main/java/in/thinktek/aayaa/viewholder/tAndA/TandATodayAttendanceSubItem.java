package in.thinktek.aayaa.viewholder.tAndA;

import static in.thinktek.aayaa.tools.AppConstants.ATTENDANCE_SUBMIT_CHECK_IN;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_LAT;
import static in.thinktek.aayaa.tools.AppConstants.USER_LON;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_10_SECONDS;

import android.Manifest;
import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Criteria;
import android.location.Location;
import android.location.LocationManager;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.google.android.material.snackbar.Snackbar;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import eu.davidea.flexibleadapter.FlexibleAdapter;
import eu.davidea.flexibleadapter.helpers.AnimatorHelper;
import eu.davidea.flexibleadapter.items.IFilterable;
import eu.davidea.flexibleadapter.items.IFlexible;
import eu.davidea.flexibleadapter.items.IHeader;
import eu.davidea.flexibleadapter.items.ISectionable;
import eu.davidea.viewholders.FlexibleViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.lists.tAndA.TandATodayAttendanceLecturesModel;
import in.thinktek.aayaa.model.response.ResponseSubmitCheckInModel;
import in.thinktek.aayaa.model.response.ResponseSubmitCheckInObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;

/**
 * Created by shamik on 20-07-2016.
 */

public class TandATodayAttendanceSubItem extends TandATodayAttendanceAbstractModelItem<TandATodayAttendanceSubItem.ChildViewHolder>
        implements ISectionable<TandATodayAttendanceSubItem.ChildViewHolder, IHeader>, IFilterable<String>{

    public static final String TAG = TandATodayAttendanceSubItem.class.getSimpleName();

    private IHeader header;

    public TandATodayAttendanceSubItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public IHeader getHeader() {
        return header;
    }

    @Override
    public void setHeader(IHeader header) {
        this.header = header;
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_t_and_a_today_attendance;
    }

    @Override
    public ChildViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ChildViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(FlexibleAdapter<IFlexible> adapter, ChildViewHolder holder,
                               int position, List<Object> payloads) {
        try {
            holder.linearLayoutRootLayoutTandATodayAttendance.setVisibility(getTandATodayAttendanceRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.linearLayoutRootLayoutTandATodayAttendance.getVisibility() == View.VISIBLE) {
            holder.linearLayoutRootLayoutTandATodayAttendance.setBackgroundColor(ContextCompat.getColor(
                    holder.linearLayoutRootLayoutTandATodayAttendance.getContext(), ColorProvider.ColorCardBackground()));

            switch (getNumberOfLectures()) {
                case 0: {
                    holder.linearLayoutLectureNumberTodayAttendanceMain.setVisibility(View.GONE);
                    holder.linearLayoutLectureTodayMainAttendance.setVisibility(View.GONE);

                    if (getIsCheckInActive() > 0) {
                        holder.buttonCheckIn.setVisibility(View.VISIBLE);

                        holder.buttonCheckIn.setText(getCheckingMessage());
                        holder.buttonCheckIn.setTypeface(AppConstants.mTypefaceHeading);
                        holder.buttonCheckIn.setTextColor(ContextCompat.getColor(holder.buttonCheckIn.getContext(), R.color.ColorWhite));

                        holder.buttonCheckIn.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                View coordinatorLayout = getCoordinatorLayout();
                                setSnackbar(coordinatorLayout,"Submitting attendance ... ", "info");

                                /*Grab fresh location*/

                                // Get LocationManager object
                                LocationManager locationManager = (LocationManager) view.getContext().getSystemService(Context.LOCATION_SERVICE);
                                // Create a criteria object to retrieve provider
                                Criteria criteria = new Criteria();
                                // Get the name of the best provider
                                String provider = null;
                                if (locationManager != null) {
                                    // Get Current Location
                                    if (ActivityCompat.checkSelfPermission(view.getContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                                            != PackageManager.PERMISSION_GRANTED
                                            && ActivityCompat.checkSelfPermission(view.getContext(),
                                            Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                                        // TODO: Consider calling
                                        //    ActivityCompat#requestPermissions
                                        // here to request the missing permissions, and then overriding
                                        //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                        //                                          int[] grantResults)
                                        // to handle the case where the user grants the permission. See the documentation
                                        // for ActivityCompat#requestPermissions for more details.
                                        return;
                                    }else{
                                        setSnackbar(coordinatorLayout,"Location access required to send attendance ... ", "info");
                                    }

                                    provider = locationManager.getBestProvider(criteria, true);
                                    Location myLocation = locationManager.getLastKnownLocation(provider);
                                    //latitude of location
                                    USER_LAT = myLocation.getLatitude();

                                    //longitude og location
                                    USER_LON = myLocation.getLongitude();
                                }

                                submitCheckIn(view.getContext());
                            }
                        });
                    } else {
                        holder.buttonCheckIn.setVisibility(View.GONE);
                    }
                }
                break;

                case 1: {
                    holder.linearLayoutLectureNumberTodayAttendanceMain.setVisibility(View.VISIBLE);
                    holder.linearLayoutLectureTodayMainAttendance.setVisibility(View.VISIBLE);

                    holder.textViewLectureNumberTodayAttendance1.setVisibility(View.VISIBLE);
                    holder.textViewLectureNumberTodayAttendance2.setVisibility(View.GONE);
                    holder.textViewLectureNumberTodayAttendance3.setVisibility(View.GONE);
                    holder.textViewLectureNumberTodayAttendance4.setVisibility(View.GONE);
                    holder.textViewLectureNumberTodayAttendance5.setVisibility(View.GONE);
                    holder.textViewLectureNumberTodayAttendance6.setVisibility(View.GONE);
                    holder.textViewLectureNumberTodayAttendance7.setVisibility(View.GONE);
                    holder.textViewLectureNumberTodayAttendance8.setVisibility(View.GONE);

                    holder.relativeLayoutLectureTodayAttendance1.setVisibility(View.VISIBLE);
                    holder.relativeLayoutLectureTodayAttendance2.setVisibility(View.GONE);
                    holder.relativeLayoutLectureTodayAttendance3.setVisibility(View.GONE);
                    holder.relativeLayoutLectureTodayAttendance4.setVisibility(View.GONE);
                    holder.relativeLayoutLectureTodayAttendance5.setVisibility(View.GONE);
                    holder.relativeLayoutLectureTodayAttendance6.setVisibility(View.GONE);
                    holder.relativeLayoutLectureTodayAttendance7.setVisibility(View.GONE);
                    holder.relativeLayoutLectureTodayAttendance8.setVisibility(View.GONE);

                    List<TandATodayAttendanceLecturesModel> tandATodayAttendanceLecturesModel = gettAndATodayAttendanceLecturesModel();
                    TandATodayAttendanceLecturesModel modelLecture1 = tandATodayAttendanceLecturesModel.get(0);

                    Log.d(TAG, "Lecture number " + modelLecture1.getLectureNumber());
                    holder.textViewLectureNumberTodayAttendance1.setText(modelLecture1.getLectureNumber());
                    holder.textViewLectureNumberTodayAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLectureNumberTodayAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberTodayAttendance1.getContext(), ColorProvider.ColorPrimaryText()));

                    switch (modelLecture1.getLectureState()) {
                        case 0: {
                            switch (modelLecture1.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance1.setText("A");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance1.setText("P");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance1.setText("L");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance1.setText("N");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 1: {
                            /* Current */
                            switch (modelLecture1.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance1.setText("A");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance1.setText("P");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance1.setText("L");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance1.setText("N");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 2: {
                            /* Future */
                            holder.textViewLectureNumberAttendance1.setText("F");
                            holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                            holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                        }
                        break;
                    }

                    if (getIsCheckInActive() > 0) {
                        holder.buttonCheckIn.setVisibility(View.VISIBLE);

                        holder.buttonCheckIn.setText(getCheckingMessage());
                        holder.buttonCheckIn.setTypeface(AppConstants.mTypefaceHeading);
                        holder.buttonCheckIn.setTextColor(ContextCompat.getColor(holder.buttonCheckIn.getContext(), R.color.ColorWhite));

                        holder.buttonCheckIn.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                View coordinatorLayout = getCoordinatorLayout();
                                setSnackbar(coordinatorLayout,"Submitting attendance ... ", "info");

                                /*Grab fresh location*/

                                // Get LocationManager object
                                LocationManager locationManager = (LocationManager) view.getContext().getSystemService(Context.LOCATION_SERVICE);
                                // Create a criteria object to retrieve provider
                                Criteria criteria = new Criteria();
                                // Get the name of the best provider
                                String provider = null;
                                if (locationManager != null) {
                                    // Get Current Location
                                    if (ActivityCompat.checkSelfPermission(view.getContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                                            && ActivityCompat.checkSelfPermission(view.getContext(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                                        // TODO: Consider calling
                                        //    ActivityCompat#requestPermissions
                                        // here to request the missing permissions, and then overriding
                                        //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                        //                                          int[] grantResults)
                                        // to handle the case where the user grants the permission. See the documentation
                                        // for ActivityCompat#requestPermissions for more details.
                                        return;
                                    }else{
                                        setSnackbar(coordinatorLayout,"Location access required to send attendance ... ", "info");
                                    }

                                    provider = locationManager.getBestProvider(criteria, true);
                                    Location myLocation = locationManager.getLastKnownLocation(provider);
                                    //latitude of location
                                    USER_LAT = myLocation.getLatitude();

                                    //longitude og location
                                    USER_LON = myLocation.getLongitude();
                                }

                                submitCheckIn(view.getContext());
                            }
                        });
                    } else {
                        holder.buttonCheckIn.setVisibility(View.GONE);
                    }
                }
                break;

                case 2: {
                    holder.linearLayoutLectureNumberTodayAttendanceMain.setVisibility(View.VISIBLE);
                    holder.linearLayoutLectureTodayMainAttendance.setVisibility(View.VISIBLE);

                    holder.textViewLectureNumberTodayAttendance1.setVisibility(View.VISIBLE);
                    holder.textViewLectureNumberTodayAttendance2.setVisibility(View.VISIBLE);
                    holder.textViewLectureNumberTodayAttendance3.setVisibility(View.GONE);
                    holder.textViewLectureNumberTodayAttendance4.setVisibility(View.GONE);
                    holder.textViewLectureNumberTodayAttendance5.setVisibility(View.GONE);
                    holder.textViewLectureNumberTodayAttendance6.setVisibility(View.GONE);
                    holder.textViewLectureNumberTodayAttendance7.setVisibility(View.GONE);
                    holder.textViewLectureNumberTodayAttendance8.setVisibility(View.GONE);

                    holder.relativeLayoutLectureTodayAttendance1.setVisibility(View.VISIBLE);
                    holder.relativeLayoutLectureTodayAttendance2.setVisibility(View.VISIBLE);
                    holder.relativeLayoutLectureTodayAttendance3.setVisibility(View.GONE);
                    holder.relativeLayoutLectureTodayAttendance4.setVisibility(View.GONE);
                    holder.relativeLayoutLectureTodayAttendance5.setVisibility(View.GONE);
                    holder.relativeLayoutLectureTodayAttendance6.setVisibility(View.GONE);
                    holder.relativeLayoutLectureTodayAttendance7.setVisibility(View.GONE);
                    holder.relativeLayoutLectureTodayAttendance8.setVisibility(View.GONE);

                    List<TandATodayAttendanceLecturesModel> tandATodayAttendanceLecturesModel = gettAndATodayAttendanceLecturesModel();
                    TandATodayAttendanceLecturesModel modelLecture1 = tandATodayAttendanceLecturesModel.get(0);
                    TandATodayAttendanceLecturesModel modelLecture2 = tandATodayAttendanceLecturesModel.get(1);

                    holder.textViewLectureNumberTodayAttendance1.setText(modelLecture1.getLectureNumber());
                    holder.textViewLectureNumberTodayAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLectureNumberTodayAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberTodayAttendance1.getContext(), ColorProvider.ColorPrimaryText()));

                    holder.textViewLectureNumberTodayAttendance2.setText(modelLecture2.getLectureNumber());
                    holder.textViewLectureNumberTodayAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLectureNumberTodayAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberTodayAttendance2.getContext(), ColorProvider.ColorPrimaryText()));

                    switch (modelLecture1.getLectureState()) {
                        case 0: {
                            switch (modelLecture1.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance1.setText("A");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance1.setText("P");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance1.setText("L");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance1.setText("N");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 1: {
                            /* Current */
                            switch (modelLecture1.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance1.setText("A");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance1.setText("P");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance1.setText("L");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance1.setText("N");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 2: {
                            /* Future */
                            holder.textViewLectureNumberAttendance1.setText("F");
                            holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                            holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                        }
                        break;
                    }

                    switch (modelLecture2.getLectureState()) {
                        case 0: {
                            switch (modelLecture2.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance2.setText("A");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance2.setText("P");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance2.setText("L");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance2.setText("N");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 1: {
                            /* Current */
                            switch (modelLecture2.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance2.setText("A");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance2.setText("P");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance2.setText("L");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance2.setText("N");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 2: {
                            /* Future */
                            holder.textViewLectureNumberAttendance2.setText("F");
                            holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                            holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                        }
                        break;
                    }

                    if (getIsCheckInActive() > 0) {
                        holder.buttonCheckIn.setVisibility(View.VISIBLE);

                        holder.buttonCheckIn.setText(getCheckingMessage());
                        holder.buttonCheckIn.setTypeface(AppConstants.mTypefaceHeading);
                        holder.buttonCheckIn.setTextColor(ContextCompat.getColor(holder.buttonCheckIn.getContext(), R.color.ColorWhite));

                        holder.buttonCheckIn.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                View coordinatorLayout = getCoordinatorLayout();
                                setSnackbar(coordinatorLayout,"Submitting attendance ... ", "info");

                                /*Grab fresh location*/

                                // Get LocationManager object
                                LocationManager locationManager = (LocationManager) view.getContext().getSystemService(Context.LOCATION_SERVICE);
                                // Create a criteria object to retrieve provider
                                Criteria criteria = new Criteria();
                                // Get the name of the best provider
                                String provider = null;
                                if (locationManager != null) {
                                    // Get Current Location
                                    if (ActivityCompat.checkSelfPermission(view.getContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                                            && ActivityCompat.checkSelfPermission(view.getContext(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                                        // TODO: Consider calling
                                        //    ActivityCompat#requestPermissions
                                        // here to request the missing permissions, and then overriding
                                        //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                        //                                          int[] grantResults)
                                        // to handle the case where the user grants the permission. See the documentation
                                        // for ActivityCompat#requestPermissions for more details.
                                        return;
                                    }else{
                                        setSnackbar(coordinatorLayout,"Location access required to send attendance ... ", "info");
                                    }

                                    provider = locationManager.getBestProvider(criteria, true);
                                    Location myLocation = locationManager.getLastKnownLocation(provider);
                                    //latitude of location
                                    USER_LAT = myLocation.getLatitude();

                                    //longitude og location
                                    USER_LON = myLocation.getLongitude();
                                }

                                submitCheckIn(view.getContext());
                            }
                        });
                    } else {
                        holder.buttonCheckIn.setVisibility(View.GONE);
                    }
                }
                break;

                case 3: {
                    holder.linearLayoutLectureNumberTodayAttendanceMain.setVisibility(View.VISIBLE);
                    holder.linearLayoutLectureTodayMainAttendance.setVisibility(View.VISIBLE);

                    holder.textViewLectureNumberTodayAttendance1.setVisibility(View.VISIBLE);
                    holder.textViewLectureNumberTodayAttendance2.setVisibility(View.VISIBLE);
                    holder.textViewLectureNumberTodayAttendance3.setVisibility(View.VISIBLE);
                    holder.textViewLectureNumberTodayAttendance4.setVisibility(View.GONE);
                    holder.textViewLectureNumberTodayAttendance5.setVisibility(View.GONE);
                    holder.textViewLectureNumberTodayAttendance6.setVisibility(View.GONE);
                    holder.textViewLectureNumberTodayAttendance7.setVisibility(View.GONE);
                    holder.textViewLectureNumberTodayAttendance8.setVisibility(View.GONE);

                    holder.relativeLayoutLectureTodayAttendance1.setVisibility(View.VISIBLE);
                    holder.relativeLayoutLectureTodayAttendance2.setVisibility(View.VISIBLE);
                    holder.relativeLayoutLectureTodayAttendance3.setVisibility(View.VISIBLE);
                    holder.relativeLayoutLectureTodayAttendance4.setVisibility(View.GONE);
                    holder.relativeLayoutLectureTodayAttendance5.setVisibility(View.GONE);
                    holder.relativeLayoutLectureTodayAttendance6.setVisibility(View.GONE);
                    holder.relativeLayoutLectureTodayAttendance7.setVisibility(View.GONE);
                    holder.relativeLayoutLectureTodayAttendance8.setVisibility(View.GONE);

                    List<TandATodayAttendanceLecturesModel> tandATodayAttendanceLecturesModel = gettAndATodayAttendanceLecturesModel();
                    TandATodayAttendanceLecturesModel modelLecture1 = tandATodayAttendanceLecturesModel.get(0);
                    TandATodayAttendanceLecturesModel modelLecture2 = tandATodayAttendanceLecturesModel.get(1);
                    TandATodayAttendanceLecturesModel modelLecture3 = tandATodayAttendanceLecturesModel.get(2);

                    holder.textViewLectureNumberTodayAttendance1.setText(modelLecture1.getLectureNumber());
                    holder.textViewLectureNumberTodayAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLectureNumberTodayAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberTodayAttendance1.getContext(), ColorProvider.ColorPrimaryText()));

                    holder.textViewLectureNumberTodayAttendance2.setText(modelLecture2.getLectureNumber());
                    holder.textViewLectureNumberTodayAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLectureNumberTodayAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberTodayAttendance2.getContext(), ColorProvider.ColorPrimaryText()));

                    holder.textViewLectureNumberTodayAttendance3.setText(modelLecture3.getLectureNumber());
                    holder.textViewLectureNumberTodayAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLectureNumberTodayAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberTodayAttendance3.getContext(), ColorProvider.ColorPrimaryText()));

                    switch (modelLecture1.getLectureState()) {
                        case 0: {
                            switch (modelLecture1.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance1.setText("A");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance1.setText("P");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance1.setText("L");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance1.setText("N");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 1: {
                            /* Current */
                            switch (modelLecture1.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance1.setText("A");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance1.setText("P");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance1.setText("L");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance1.setText("N");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 2: {
                            /* Future */
                            holder.textViewLectureNumberAttendance1.setText("F");
                            holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                            holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                        }
                        break;
                    }

                    switch (modelLecture2.getLectureState()) {
                        case 0: {
                            switch (modelLecture2.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance2.setText("A");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance2.setText("P");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance2.setText("L");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance2.setText("N");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 1: {
                            /* Current */
                            switch (modelLecture2.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance2.setText("A");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance2.setText("P");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance2.setText("L");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance2.setText("N");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 2: {
                            /* Future */
                            holder.textViewLectureNumberAttendance2.setText("F");
                            holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                            holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                        }
                        break;
                    }

                    switch (modelLecture3.getLectureState()) {
                        case 0: {
                            switch (modelLecture3.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance3.setText("A");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance3.setText("P");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance3.setText("L");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance3.setText("N");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 1: {
                            /* Current */
                            switch (modelLecture3.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance3.setText("A");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance3.setText("P");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance3.setText("L");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance3.setText("N");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 2: {
                            /* Future */
                            holder.textViewLectureNumberAttendance3.setText("F");
                            holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                            holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                        }
                        break;
                    }

                    if (getIsCheckInActive() > 0) {
                        holder.buttonCheckIn.setVisibility(View.VISIBLE);

                        holder.buttonCheckIn.setText(getCheckingMessage());
                        holder.buttonCheckIn.setTypeface(AppConstants.mTypefaceHeading);
                        holder.buttonCheckIn.setTextColor(ContextCompat.getColor(holder.buttonCheckIn.getContext(), R.color.ColorWhite));

                        holder.buttonCheckIn.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                View coordinatorLayout = getCoordinatorLayout();
                                setSnackbar(coordinatorLayout,"Submitting attendance ... ", "info");

                                /*Grab fresh location*/

                                // Get LocationManager object
                                LocationManager locationManager = (LocationManager) view.getContext().getSystemService(Context.LOCATION_SERVICE);
                                // Create a criteria object to retrieve provider
                                Criteria criteria = new Criteria();
                                // Get the name of the best provider
                                String provider = null;
                                if (locationManager != null) {
                                    // Get Current Location
                                    if (ActivityCompat.checkSelfPermission(view.getContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                                            && ActivityCompat.checkSelfPermission(view.getContext(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                                        // TODO: Consider calling
                                        //    ActivityCompat#requestPermissions
                                        // here to request the missing permissions, and then overriding
                                        //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                        //                                          int[] grantResults)
                                        // to handle the case where the user grants the permission. See the documentation
                                        // for ActivityCompat#requestPermissions for more details.
                                        return;
                                    }else{
                                        setSnackbar(coordinatorLayout,"Location access required to send attendance ... ", "info");
                                    }

                                    provider = locationManager.getBestProvider(criteria, true);
                                    Location myLocation = locationManager.getLastKnownLocation(provider);
                                    //latitude of location
                                    USER_LAT = myLocation.getLatitude();

                                    //longitude og location
                                    USER_LON = myLocation.getLongitude();
                                }

                                submitCheckIn(view.getContext());
                            }
                        });
                    } else {
                        holder.buttonCheckIn.setVisibility(View.GONE);
                    }
                }
                break;

                case 4: {
                    holder.linearLayoutLectureNumberTodayAttendanceMain.setVisibility(View.VISIBLE);
                    holder.linearLayoutLectureTodayMainAttendance.setVisibility(View.VISIBLE);

                    holder.textViewLectureNumberTodayAttendance1.setVisibility(View.VISIBLE);
                    holder.textViewLectureNumberTodayAttendance2.setVisibility(View.VISIBLE);
                    holder.textViewLectureNumberTodayAttendance3.setVisibility(View.VISIBLE);
                    holder.textViewLectureNumberTodayAttendance4.setVisibility(View.VISIBLE);
                    holder.textViewLectureNumberTodayAttendance5.setVisibility(View.GONE);
                    holder.textViewLectureNumberTodayAttendance6.setVisibility(View.GONE);
                    holder.textViewLectureNumberTodayAttendance7.setVisibility(View.GONE);
                    holder.textViewLectureNumberTodayAttendance8.setVisibility(View.GONE);

                    holder.relativeLayoutLectureTodayAttendance1.setVisibility(View.VISIBLE);
                    holder.relativeLayoutLectureTodayAttendance2.setVisibility(View.VISIBLE);
                    holder.relativeLayoutLectureTodayAttendance3.setVisibility(View.VISIBLE);
                    holder.relativeLayoutLectureTodayAttendance4.setVisibility(View.VISIBLE);
                    holder.relativeLayoutLectureTodayAttendance5.setVisibility(View.GONE);
                    holder.relativeLayoutLectureTodayAttendance6.setVisibility(View.GONE);
                    holder.relativeLayoutLectureTodayAttendance7.setVisibility(View.GONE);
                    holder.relativeLayoutLectureTodayAttendance8.setVisibility(View.GONE);

                    List<TandATodayAttendanceLecturesModel> tandATodayAttendanceLecturesModel = gettAndATodayAttendanceLecturesModel();
                    TandATodayAttendanceLecturesModel modelLecture1 = tandATodayAttendanceLecturesModel.get(0);
                    TandATodayAttendanceLecturesModel modelLecture2 = tandATodayAttendanceLecturesModel.get(1);
                    TandATodayAttendanceLecturesModel modelLecture3 = tandATodayAttendanceLecturesModel.get(2);
                    TandATodayAttendanceLecturesModel modelLecture4 = tandATodayAttendanceLecturesModel.get(3);

                    holder.textViewLectureNumberTodayAttendance1.setText(modelLecture1.getLectureNumber());
                    holder.textViewLectureNumberTodayAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLectureNumberTodayAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberTodayAttendance1.getContext(), ColorProvider.ColorPrimaryText()));

                    holder.textViewLectureNumberTodayAttendance2.setText(modelLecture2.getLectureNumber());
                    holder.textViewLectureNumberTodayAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLectureNumberTodayAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberTodayAttendance2.getContext(), ColorProvider.ColorPrimaryText()));

                    holder.textViewLectureNumberTodayAttendance3.setText(modelLecture3.getLectureNumber());
                    holder.textViewLectureNumberTodayAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLectureNumberTodayAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberTodayAttendance3.getContext(), ColorProvider.ColorPrimaryText()));

                    holder.textViewLectureNumberTodayAttendance4.setText(modelLecture4.getLectureNumber());
                    holder.textViewLectureNumberTodayAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLectureNumberTodayAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberTodayAttendance4.getContext(), ColorProvider.ColorPrimaryText()));

                    switch (modelLecture1.getLectureState()) {
                        case 0: {
                            switch (modelLecture1.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance1.setText("A");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance1.setText("P");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance1.setText("L");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance1.setText("N");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 1: {
                            /* Current */
                            switch (modelLecture1.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance1.setText("A");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance1.setText("P");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance1.setText("L");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance1.setText("N");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 2: {
                            /* Future */
                            holder.textViewLectureNumberAttendance1.setText("F");
                            holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                            holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                        }
                        break;
                    }

                    switch (modelLecture2.getLectureState()) {
                        case 0: {
                            switch (modelLecture2.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance2.setText("A");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance2.setText("P");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance2.setText("L");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance2.setText("N");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 1: {
                            /* Current */
                            switch (modelLecture2.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance2.setText("A");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance2.setText("P");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance2.setText("L");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance2.setText("N");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 2: {
                            /* Future */
                            holder.textViewLectureNumberAttendance2.setText("F");
                            holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                            holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                        }
                        break;
                    }

                    switch (modelLecture3.getLectureState()) {
                        case 0: {
                            switch (modelLecture3.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance3.setText("A");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance3.setText("P");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance3.setText("L");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance3.setText("N");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 1: {
                            /* Current */
                            switch (modelLecture3.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance3.setText("A");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance3.setText("P");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance3.setText("L");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance3.setText("N");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 2: {
                            /* Future */
                            holder.textViewLectureNumberAttendance3.setText("F");
                            holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                            holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                        }
                        break;
                    }

                    switch (modelLecture4.getLectureState()) {
                        case 0: {
                            switch (modelLecture4.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance4.setText("A");
                                    holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance4.setText("P");
                                    holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance4.setText("L");
                                    holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance4.setText("N");
                                    holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 1: {
                            /* Current */
                            switch (modelLecture4.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance4.setText("A");
                                    holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance4.setText("P");
                                    holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance4.setText("L");
                                    holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance4.setText("N");
                                    holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 2: {
                            /* Future */
                            holder.textViewLectureNumberAttendance4.setText("F");
                            holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                            holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                        }
                        break;
                    }

                    if (getIsCheckInActive() > 0) {
                        holder.buttonCheckIn.setVisibility(View.VISIBLE);

                        holder.buttonCheckIn.setText(getCheckingMessage());
                        holder.buttonCheckIn.setTypeface(AppConstants.mTypefaceHeading);
                        holder.buttonCheckIn.setTextColor(ContextCompat.getColor(holder.buttonCheckIn.getContext(), R.color.ColorWhite));

                        holder.buttonCheckIn.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                View coordinatorLayout = getCoordinatorLayout();
                                setSnackbar(coordinatorLayout,"Submitting attendance ... ", "info");

                                /*Grab fresh location*/

                                // Get LocationManager object
                                LocationManager locationManager = (LocationManager) view.getContext().getSystemService(Context.LOCATION_SERVICE);
                                // Create a criteria object to retrieve provider
                                Criteria criteria = new Criteria();
                                // Get the name of the best provider
                                String provider = null;
                                if (locationManager != null) {
                                    // Get Current Location
                                    if (ActivityCompat.checkSelfPermission(view.getContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                                            && ActivityCompat.checkSelfPermission(view.getContext(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                                        // TODO: Consider calling
                                        //    ActivityCompat#requestPermissions
                                        // here to request the missing permissions, and then overriding
                                        //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                        //                                          int[] grantResults)
                                        // to handle the case where the user grants the permission. See the documentation
                                        // for ActivityCompat#requestPermissions for more details.
                                        return;
                                    }else{
                                        setSnackbar(coordinatorLayout,"Location access required to send attendance ... ", "info");
                                    }

                                    provider = locationManager.getBestProvider(criteria, true);
                                    Location myLocation = locationManager.getLastKnownLocation(provider);
                                    //latitude of location
                                    USER_LAT = myLocation.getLatitude();

                                    //longitude og location
                                    USER_LON = myLocation.getLongitude();
                                }

                                submitCheckIn(view.getContext());
                            }
                        });
                    } else {
                        holder.buttonCheckIn.setVisibility(View.GONE);
                    }
                }
                break;

                case 5: {
                    holder.linearLayoutLectureNumberTodayAttendanceMain.setVisibility(View.VISIBLE);
                    holder.linearLayoutLectureTodayMainAttendance.setVisibility(View.VISIBLE);

                    holder.textViewLectureNumberTodayAttendance1.setVisibility(View.VISIBLE);
                    holder.textViewLectureNumberTodayAttendance2.setVisibility(View.VISIBLE);
                    holder.textViewLectureNumberTodayAttendance3.setVisibility(View.VISIBLE);
                    holder.textViewLectureNumberTodayAttendance4.setVisibility(View.VISIBLE);
                    holder.textViewLectureNumberTodayAttendance5.setVisibility(View.VISIBLE);
                    holder.textViewLectureNumberTodayAttendance6.setVisibility(View.GONE);
                    holder.textViewLectureNumberTodayAttendance7.setVisibility(View.GONE);
                    holder.textViewLectureNumberTodayAttendance8.setVisibility(View.GONE);

                    holder.relativeLayoutLectureTodayAttendance1.setVisibility(View.VISIBLE);
                    holder.relativeLayoutLectureTodayAttendance2.setVisibility(View.VISIBLE);
                    holder.relativeLayoutLectureTodayAttendance3.setVisibility(View.VISIBLE);
                    holder.relativeLayoutLectureTodayAttendance4.setVisibility(View.VISIBLE);
                    holder.relativeLayoutLectureTodayAttendance5.setVisibility(View.VISIBLE);
                    holder.relativeLayoutLectureTodayAttendance6.setVisibility(View.GONE);
                    holder.relativeLayoutLectureTodayAttendance7.setVisibility(View.GONE);
                    holder.relativeLayoutLectureTodayAttendance8.setVisibility(View.GONE);

                    List<TandATodayAttendanceLecturesModel> tandATodayAttendanceLecturesModel = gettAndATodayAttendanceLecturesModel();
                    TandATodayAttendanceLecturesModel modelLecture1 = tandATodayAttendanceLecturesModel.get(0);
                    TandATodayAttendanceLecturesModel modelLecture2 = tandATodayAttendanceLecturesModel.get(1);
                    TandATodayAttendanceLecturesModel modelLecture3 = tandATodayAttendanceLecturesModel.get(2);
                    TandATodayAttendanceLecturesModel modelLecture4 = tandATodayAttendanceLecturesModel.get(3);
                    TandATodayAttendanceLecturesModel modelLecture5 = tandATodayAttendanceLecturesModel.get(4);

                    holder.textViewLectureNumberTodayAttendance1.setText(modelLecture1.getLectureNumber());
                    holder.textViewLectureNumberTodayAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLectureNumberTodayAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberTodayAttendance1.getContext(), ColorProvider.ColorPrimaryText()));

                    holder.textViewLectureNumberTodayAttendance2.setText(modelLecture2.getLectureNumber());
                    holder.textViewLectureNumberTodayAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLectureNumberTodayAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberTodayAttendance2.getContext(), ColorProvider.ColorPrimaryText()));

                    holder.textViewLectureNumberTodayAttendance3.setText(modelLecture3.getLectureNumber());
                    holder.textViewLectureNumberTodayAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLectureNumberTodayAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberTodayAttendance3.getContext(), ColorProvider.ColorPrimaryText()));

                    holder.textViewLectureNumberTodayAttendance4.setText(modelLecture4.getLectureNumber());
                    holder.textViewLectureNumberTodayAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLectureNumberTodayAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberTodayAttendance4.getContext(), ColorProvider.ColorPrimaryText()));

                    holder.textViewLectureNumberTodayAttendance5.setText(modelLecture5.getLectureNumber());
                    holder.textViewLectureNumberTodayAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLectureNumberTodayAttendance5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberTodayAttendance5.getContext(), ColorProvider.ColorPrimaryText()));

                    switch (modelLecture1.getLectureState()) {
                        case 0: {
                            switch (modelLecture1.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance1.setText("A");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance1.setText("P");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance1.setText("L");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance1.setText("N");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 1: {
                            /* Current */
                            switch (modelLecture1.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance1.setText("A");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance1.setText("P");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance1.setText("L");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance1.setText("N");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 2: {
                            /* Future */
                            holder.textViewLectureNumberAttendance1.setText("F");
                            holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                            holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                        }
                        break;
                    }

                    switch (modelLecture2.getLectureState()) {
                        case 0: {
                            switch (modelLecture2.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance2.setText("A");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance2.setText("P");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance2.setText("L");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance2.setText("N");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 1: {
                            /* Current */
                            switch (modelLecture2.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance2.setText("A");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance2.setText("P");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance2.setText("L");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance2.setText("N");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 2: {
                            /* Future */
                            holder.textViewLectureNumberAttendance2.setText("F");
                            holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                            holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                        }
                        break;
                    }

                    switch (modelLecture3.getLectureState()) {
                        case 0: {
                            switch (modelLecture3.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance3.setText("A");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance3.setText("P");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance3.setText("L");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance3.setText("N");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 1: {
                            /* Current */
                            switch (modelLecture3.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance3.setText("A");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance3.setText("P");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance3.setText("L");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance3.setText("N");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 2: {
                            /* Future */
                            holder.textViewLectureNumberAttendance3.setText("F");
                            holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                            holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                        }
                        break;
                    }

                    switch (modelLecture4.getLectureState()) {
                        case 0: {
                            switch (modelLecture4.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance4.setText("A");
                                    holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance4.setText("P");
                                    holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance4.setText("L");
                                    holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance4.setText("N");
                                    holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 1: {
                            /* Current */
                            switch (modelLecture4.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance4.setText("A");
                                    holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance4.setText("P");
                                    holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance4.setText("L");
                                    holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance4.setText("N");
                                    holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 2: {
                            /* Future */
                            holder.textViewLectureNumberAttendance4.setText("F");
                            holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                            holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                        }
                        break;
                    }

                    switch (modelLecture5.getLectureState()) {
                        case 0: {
                            switch (modelLecture5.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance5.setText("A");
                                    holder.textViewLectureNumberAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance5.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance5.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance5.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance5.setText("P");
                                    holder.textViewLectureNumberAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance5.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance5.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance5.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance5.setText("L");
                                    holder.textViewLectureNumberAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance5.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance5.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance5.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance5.setText("N");
                                    holder.textViewLectureNumberAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance5.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance5.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance5.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 1: {
                            /* Current */
                            switch (modelLecture5.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance5.setText("A");
                                    holder.textViewLectureNumberAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance5.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance5.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance5.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance5.setText("P");
                                    holder.textViewLectureNumberAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance5.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance5.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance5.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance5.setText("L");
                                    holder.textViewLectureNumberAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance5.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance5.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance5.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance5.setText("N");
                                    holder.textViewLectureNumberAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance5.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance5.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance5.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 2: {
                            /* Future */
                            holder.textViewLectureNumberAttendance5.setText("F");
                            holder.textViewLectureNumberAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewLectureNumberAttendance5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance5.getContext(), R.color.ColorWhite));
                            holder.textViewLectureNumberAttendance5.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance5.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                        }
                        break;
                    }

                    if (getIsCheckInActive() > 0) {
                        holder.buttonCheckIn.setVisibility(View.VISIBLE);

                        holder.buttonCheckIn.setText(getCheckingMessage());
                        holder.buttonCheckIn.setTypeface(AppConstants.mTypefaceHeading);
                        holder.buttonCheckIn.setTextColor(ContextCompat.getColor(holder.buttonCheckIn.getContext(), R.color.ColorWhite));

                        holder.buttonCheckIn.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                View coordinatorLayout = getCoordinatorLayout();
                                setSnackbar(coordinatorLayout,"Submitting attendance ... ", "info");

                                /*Grab fresh location*/

                                // Get LocationManager object
                                LocationManager locationManager = (LocationManager) view.getContext().getSystemService(Context.LOCATION_SERVICE);
                                // Create a criteria object to retrieve provider
                                Criteria criteria = new Criteria();
                                // Get the name of the best provider
                                String provider = null;
                                if (locationManager != null) {
                                    // Get Current Location
                                    if (ActivityCompat.checkSelfPermission(view.getContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                                            && ActivityCompat.checkSelfPermission(view.getContext(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                                        // TODO: Consider calling
                                        //    ActivityCompat#requestPermissions
                                        // here to request the missing permissions, and then overriding
                                        //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                        //                                          int[] grantResults)
                                        // to handle the case where the user grants the permission. See the documentation
                                        // for ActivityCompat#requestPermissions for more details.
                                        return;
                                    }else{
                                        setSnackbar(coordinatorLayout,"Location access required to send attendance ... ", "info");
                                    }

                                    provider = locationManager.getBestProvider(criteria, true);
                                    Location myLocation = locationManager.getLastKnownLocation(provider);
                                    //latitude of location
                                    USER_LAT = myLocation.getLatitude();

                                    //longitude og location
                                    USER_LON = myLocation.getLongitude();
                                }

                                submitCheckIn(view.getContext());
                            }
                        });
                    } else {
                        holder.buttonCheckIn.setVisibility(View.GONE);
                    }
                }
                break;

                case 6: {
                    holder.linearLayoutLectureNumberTodayAttendanceMain.setVisibility(View.VISIBLE);
                    holder.linearLayoutLectureTodayMainAttendance.setVisibility(View.VISIBLE);

                    holder.textViewLectureNumberTodayAttendance1.setVisibility(View.VISIBLE);
                    holder.textViewLectureNumberTodayAttendance2.setVisibility(View.VISIBLE);
                    holder.textViewLectureNumberTodayAttendance3.setVisibility(View.VISIBLE);
                    holder.textViewLectureNumberTodayAttendance4.setVisibility(View.VISIBLE);
                    holder.textViewLectureNumberTodayAttendance5.setVisibility(View.VISIBLE);
                    holder.textViewLectureNumberTodayAttendance6.setVisibility(View.VISIBLE);
                    holder.textViewLectureNumberTodayAttendance7.setVisibility(View.GONE);
                    holder.textViewLectureNumberTodayAttendance8.setVisibility(View.GONE);

                    holder.relativeLayoutLectureTodayAttendance1.setVisibility(View.VISIBLE);
                    holder.relativeLayoutLectureTodayAttendance2.setVisibility(View.VISIBLE);
                    holder.relativeLayoutLectureTodayAttendance3.setVisibility(View.VISIBLE);
                    holder.relativeLayoutLectureTodayAttendance4.setVisibility(View.VISIBLE);
                    holder.relativeLayoutLectureTodayAttendance5.setVisibility(View.VISIBLE);
                    holder.relativeLayoutLectureTodayAttendance6.setVisibility(View.VISIBLE);
                    holder.relativeLayoutLectureTodayAttendance7.setVisibility(View.GONE);
                    holder.relativeLayoutLectureTodayAttendance8.setVisibility(View.GONE);

                    List<TandATodayAttendanceLecturesModel> tandATodayAttendanceLecturesModel = gettAndATodayAttendanceLecturesModel();
                    TandATodayAttendanceLecturesModel modelLecture1 = tandATodayAttendanceLecturesModel.get(0);
                    TandATodayAttendanceLecturesModel modelLecture2 = tandATodayAttendanceLecturesModel.get(1);
                    TandATodayAttendanceLecturesModel modelLecture3 = tandATodayAttendanceLecturesModel.get(2);
                    TandATodayAttendanceLecturesModel modelLecture4 = tandATodayAttendanceLecturesModel.get(3);
                    TandATodayAttendanceLecturesModel modelLecture5 = tandATodayAttendanceLecturesModel.get(4);
                    TandATodayAttendanceLecturesModel modelLecture6 = tandATodayAttendanceLecturesModel.get(5);

                    holder.textViewLectureNumberTodayAttendance1.setText(modelLecture1.getLectureNumber());
                    holder.textViewLectureNumberTodayAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLectureNumberTodayAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberTodayAttendance1.getContext(), ColorProvider.ColorPrimaryText()));

                    holder.textViewLectureNumberTodayAttendance2.setText(modelLecture2.getLectureNumber());
                    holder.textViewLectureNumberTodayAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLectureNumberTodayAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberTodayAttendance2.getContext(), ColorProvider.ColorPrimaryText()));

                    holder.textViewLectureNumberTodayAttendance3.setText(modelLecture3.getLectureNumber());
                    holder.textViewLectureNumberTodayAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLectureNumberTodayAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberTodayAttendance3.getContext(), ColorProvider.ColorPrimaryText()));

                    holder.textViewLectureNumberTodayAttendance4.setText(modelLecture4.getLectureNumber());
                    holder.textViewLectureNumberTodayAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLectureNumberTodayAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberTodayAttendance4.getContext(), ColorProvider.ColorPrimaryText()));

                    holder.textViewLectureNumberTodayAttendance5.setText(modelLecture5.getLectureNumber());
                    holder.textViewLectureNumberTodayAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLectureNumberTodayAttendance5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberTodayAttendance5.getContext(), ColorProvider.ColorPrimaryText()));

                    holder.textViewLectureNumberTodayAttendance6.setText(modelLecture6.getLectureNumber());
                    holder.textViewLectureNumberTodayAttendance6.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLectureNumberTodayAttendance6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberTodayAttendance6.getContext(), ColorProvider.ColorPrimaryText()));

                    switch (modelLecture1.getLectureState()) {
                        case 0: {
                            switch (modelLecture1.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance1.setText("A");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance1.setText("P");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance1.setText("L");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance1.setText("N");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 1: {
                            /* Current */
                            switch (modelLecture1.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance1.setText("A");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance1.setText("P");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance1.setText("L");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance1.setText("N");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 2: {
                            /* Future */
                            holder.textViewLectureNumberAttendance1.setText("F");
                            holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                            holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                        }
                        break;
                    }

                    switch (modelLecture2.getLectureState()) {
                        case 0: {
                            switch (modelLecture2.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance2.setText("A");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance2.setText("P");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance2.setText("L");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance2.setText("N");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 1: {
                            /* Current */
                            switch (modelLecture2.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance2.setText("A");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance2.setText("P");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance2.setText("L");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance2.setText("N");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 2: {
                            /* Future */
                            holder.textViewLectureNumberAttendance2.setText("F");
                            holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                            holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                        }
                        break;
                    }

                    switch (modelLecture3.getLectureState()) {
                        case 0: {
                            switch (modelLecture3.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance3.setText("A");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance3.setText("P");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance3.setText("L");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance3.setText("N");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 1: {
                            /* Current */
                            switch (modelLecture3.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance3.setText("A");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance3.setText("P");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance3.setText("L");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance3.setText("N");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 2: {
                            /* Future */
                            holder.textViewLectureNumberAttendance3.setText("F");
                            holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                            holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                        }
                        break;
                    }

                    switch (modelLecture4.getLectureState()) {
                        case 0: {
                            switch (modelLecture4.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance4.setText("A");
                                    holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance4.setText("P");
                                    holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance4.setText("L");
                                    holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance4.setText("N");
                                    holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 1: {
                            /* Current */
                            switch (modelLecture4.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance4.setText("A");
                                    holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance4.setText("P");
                                    holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance4.setText("L");
                                    holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance4.setText("N");
                                    holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 2: {
                            /* Future */
                            holder.textViewLectureNumberAttendance4.setText("F");
                            holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                            holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                        }
                        break;
                    }

                    switch (modelLecture5.getLectureState()) {
                        case 0: {
                            switch (modelLecture5.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance5.setText("A");
                                    holder.textViewLectureNumberAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance5.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance5.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance5.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance5.setText("P");
                                    holder.textViewLectureNumberAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance5.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance5.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance5.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance5.setText("L");
                                    holder.textViewLectureNumberAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance5.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance5.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance5.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance5.setText("N");
                                    holder.textViewLectureNumberAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance5.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance5.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance5.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 1: {
                            /* Current */
                            switch (modelLecture5.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance5.setText("A");
                                    holder.textViewLectureNumberAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance5.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance5.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance5.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance5.setText("P");
                                    holder.textViewLectureNumberAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance5.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance5.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance5.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance5.setText("L");
                                    holder.textViewLectureNumberAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance5.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance5.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance5.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance5.setText("N");
                                    holder.textViewLectureNumberAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance5.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance5.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance5.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 2: {
                            /* Future */
                            holder.textViewLectureNumberAttendance5.setText("F");
                            holder.textViewLectureNumberAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewLectureNumberAttendance5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance5.getContext(), R.color.ColorWhite));
                            holder.textViewLectureNumberAttendance5.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance5.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                        }
                        break;
                    }

                    switch (modelLecture6.getLectureState()) {
                        case 0: {
                            switch (modelLecture6.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance6.setText("A");
                                    holder.textViewLectureNumberAttendance6.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance6.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance6.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance6.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance6.setText("P");
                                    holder.textViewLectureNumberAttendance6.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance6.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance6.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance6.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance6.setText("L");
                                    holder.textViewLectureNumberAttendance6.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance6.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance6.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance6.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance6.setText("N");
                                    holder.textViewLectureNumberAttendance6.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance6.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance6.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance6.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 1: {
                            /* Current */
                            switch (modelLecture6.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance6.setText("A");
                                    holder.textViewLectureNumberAttendance6.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance6.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance6.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance6.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance6.setText("P");
                                    holder.textViewLectureNumberAttendance6.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance6.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance6.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance6.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance6.setText("L");
                                    holder.textViewLectureNumberAttendance6.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance6.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance6.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance6.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance6.setText("N");
                                    holder.textViewLectureNumberAttendance6.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance6.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance6.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance6.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 2: {
                            /* Future */
                            holder.textViewLectureNumberAttendance6.setText("F");
                            holder.textViewLectureNumberAttendance6.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewLectureNumberAttendance6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance6.getContext(), R.color.ColorWhite));
                            holder.textViewLectureNumberAttendance6.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance6.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                        }
                        break;
                    }

                    if (getIsCheckInActive() > 0) {
                        holder.buttonCheckIn.setVisibility(View.VISIBLE);

                        holder.buttonCheckIn.setText(getCheckingMessage());
                        holder.buttonCheckIn.setTypeface(AppConstants.mTypefaceHeading);
                        holder.buttonCheckIn.setTextColor(ContextCompat.getColor(holder.buttonCheckIn.getContext(), R.color.ColorWhite));

                        holder.buttonCheckIn.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                View coordinatorLayout = getCoordinatorLayout();
                                setSnackbar(coordinatorLayout,"Submitting attendance ... ", "info");

                                /*Grab fresh location*/

                                // Get LocationManager object
                                LocationManager locationManager = (LocationManager) view.getContext().getSystemService(Context.LOCATION_SERVICE);
                                // Create a criteria object to retrieve provider
                                Criteria criteria = new Criteria();
                                // Get the name of the best provider
                                String provider = null;
                                if (locationManager != null) {
                                    // Get Current Location
                                    if (ActivityCompat.checkSelfPermission(view.getContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                                            && ActivityCompat.checkSelfPermission(view.getContext(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                                        // TODO: Consider calling
                                        //    ActivityCompat#requestPermissions
                                        // here to request the missing permissions, and then overriding
                                        //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                        //                                          int[] grantResults)
                                        // to handle the case where the user grants the permission. See the documentation
                                        // for ActivityCompat#requestPermissions for more details.
                                        return;
                                    }else{
                                        setSnackbar(coordinatorLayout,"Location access required to send attendance ... ", "info");
                                    }

                                    provider = locationManager.getBestProvider(criteria, true);
                                    Location myLocation = locationManager.getLastKnownLocation(provider);
                                    //latitude of location
                                    USER_LAT = myLocation.getLatitude();

                                    //longitude og location
                                    USER_LON = myLocation.getLongitude();
                                }

                                submitCheckIn(view.getContext());
                            }
                        });
                    } else {
                        holder.buttonCheckIn.setVisibility(View.GONE);
                    }
                }
                break;

                case 7: {
                    holder.linearLayoutLectureNumberTodayAttendanceMain.setVisibility(View.VISIBLE);
                    holder.linearLayoutLectureTodayMainAttendance.setVisibility(View.VISIBLE);

                    holder.textViewLectureNumberTodayAttendance1.setVisibility(View.VISIBLE);
                    holder.textViewLectureNumberTodayAttendance2.setVisibility(View.VISIBLE);
                    holder.textViewLectureNumberTodayAttendance3.setVisibility(View.VISIBLE);
                    holder.textViewLectureNumberTodayAttendance4.setVisibility(View.VISIBLE);
                    holder.textViewLectureNumberTodayAttendance5.setVisibility(View.VISIBLE);
                    holder.textViewLectureNumberTodayAttendance6.setVisibility(View.VISIBLE);
                    holder.textViewLectureNumberTodayAttendance7.setVisibility(View.VISIBLE);
                    holder.textViewLectureNumberTodayAttendance8.setVisibility(View.GONE);

                    holder.relativeLayoutLectureTodayAttendance1.setVisibility(View.VISIBLE);
                    holder.relativeLayoutLectureTodayAttendance2.setVisibility(View.VISIBLE);
                    holder.relativeLayoutLectureTodayAttendance3.setVisibility(View.VISIBLE);
                    holder.relativeLayoutLectureTodayAttendance4.setVisibility(View.VISIBLE);
                    holder.relativeLayoutLectureTodayAttendance5.setVisibility(View.VISIBLE);
                    holder.relativeLayoutLectureTodayAttendance6.setVisibility(View.VISIBLE);
                    holder.relativeLayoutLectureTodayAttendance7.setVisibility(View.VISIBLE);
                    holder.relativeLayoutLectureTodayAttendance8.setVisibility(View.GONE);

                    List<TandATodayAttendanceLecturesModel> tandATodayAttendanceLecturesModel = gettAndATodayAttendanceLecturesModel();
                    TandATodayAttendanceLecturesModel modelLecture1 = tandATodayAttendanceLecturesModel.get(0);
                    TandATodayAttendanceLecturesModel modelLecture2 = tandATodayAttendanceLecturesModel.get(1);
                    TandATodayAttendanceLecturesModel modelLecture3 = tandATodayAttendanceLecturesModel.get(2);
                    TandATodayAttendanceLecturesModel modelLecture4 = tandATodayAttendanceLecturesModel.get(3);
                    TandATodayAttendanceLecturesModel modelLecture5 = tandATodayAttendanceLecturesModel.get(4);
                    TandATodayAttendanceLecturesModel modelLecture6 = tandATodayAttendanceLecturesModel.get(5);
                    TandATodayAttendanceLecturesModel modelLecture7 = tandATodayAttendanceLecturesModel.get(6);

                    holder.textViewLectureNumberTodayAttendance1.setText(modelLecture1.getLectureNumber());
                    holder.textViewLectureNumberTodayAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLectureNumberTodayAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberTodayAttendance1.getContext(), ColorProvider.ColorPrimaryText()));

                    holder.textViewLectureNumberTodayAttendance2.setText(modelLecture2.getLectureNumber());
                    holder.textViewLectureNumberTodayAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLectureNumberTodayAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberTodayAttendance2.getContext(), ColorProvider.ColorPrimaryText()));

                    holder.textViewLectureNumberTodayAttendance3.setText(modelLecture3.getLectureNumber());
                    holder.textViewLectureNumberTodayAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLectureNumberTodayAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberTodayAttendance3.getContext(), ColorProvider.ColorPrimaryText()));

                    holder.textViewLectureNumberTodayAttendance4.setText(modelLecture4.getLectureNumber());
                    holder.textViewLectureNumberTodayAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLectureNumberTodayAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberTodayAttendance4.getContext(), ColorProvider.ColorPrimaryText()));

                    holder.textViewLectureNumberTodayAttendance5.setText(modelLecture5.getLectureNumber());
                    holder.textViewLectureNumberTodayAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLectureNumberTodayAttendance5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberTodayAttendance5.getContext(), ColorProvider.ColorPrimaryText()));

                    holder.textViewLectureNumberTodayAttendance6.setText(modelLecture6.getLectureNumber());
                    holder.textViewLectureNumberTodayAttendance6.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLectureNumberTodayAttendance6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberTodayAttendance6.getContext(), ColorProvider.ColorPrimaryText()));

                    holder.textViewLectureNumberTodayAttendance7.setText(modelLecture7.getLectureNumber());
                    holder.textViewLectureNumberTodayAttendance7.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLectureNumberTodayAttendance7.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberTodayAttendance7.getContext(), ColorProvider.ColorPrimaryText()));

                    switch (modelLecture1.getLectureState()) {
                        case 0: {
                            switch (modelLecture1.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance1.setText("A");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance1.setText("P");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance1.setText("L");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance1.setText("N");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 1: {
                            /* Current */
                            switch (modelLecture1.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance1.setText("A");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance1.setText("P");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance1.setText("L");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance1.setText("N");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 2: {
                            /* Future */
                            holder.textViewLectureNumberAttendance1.setText("F");
                            holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                            holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                        }
                        break;
                    }

                    switch (modelLecture2.getLectureState()) {
                        case 0: {
                            switch (modelLecture2.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance2.setText("A");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance2.setText("P");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance2.setText("L");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance2.setText("N");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 1: {
                            /* Current */
                            switch (modelLecture2.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance2.setText("A");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance2.setText("P");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance2.setText("L");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance2.setText("N");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 2: {
                            /* Future */
                            holder.textViewLectureNumberAttendance2.setText("F");
                            holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                            holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                        }
                        break;
                    }

                    switch (modelLecture3.getLectureState()) {
                        case 0: {
                            switch (modelLecture3.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance3.setText("A");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance3.setText("P");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance3.setText("L");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance3.setText("N");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 1: {
                            /* Current */
                            switch (modelLecture3.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance3.setText("A");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance3.setText("P");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance3.setText("L");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance3.setText("N");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 2: {
                            /* Future */
                            holder.textViewLectureNumberAttendance3.setText("F");
                            holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                            holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                        }
                        break;
                    }

                    switch (modelLecture4.getLectureState()) {
                        case 0: {
                            switch (modelLecture4.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance4.setText("A");
                                    holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance4.setText("P");
                                    holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance4.setText("L");
                                    holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance4.setText("N");
                                    holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 1: {
                            /* Current */
                            switch (modelLecture4.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance4.setText("A");
                                    holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance4.setText("P");
                                    holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance4.setText("L");
                                    holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance4.setText("N");
                                    holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 2: {
                            /* Future */
                            holder.textViewLectureNumberAttendance4.setText("F");
                            holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                            holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                        }
                        break;
                    }

                    switch (modelLecture5.getLectureState()) {
                        case 0: {
                            switch (modelLecture5.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance5.setText("A");
                                    holder.textViewLectureNumberAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance5.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance5.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance5.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance5.setText("P");
                                    holder.textViewLectureNumberAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance5.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance5.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance5.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance5.setText("L");
                                    holder.textViewLectureNumberAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance5.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance5.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance5.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance5.setText("N");
                                    holder.textViewLectureNumberAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance5.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance5.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance5.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 1: {
                            /* Current */
                            switch (modelLecture5.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance5.setText("A");
                                    holder.textViewLectureNumberAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance5.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance5.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance5.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance5.setText("P");
                                    holder.textViewLectureNumberAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance5.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance5.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance5.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance5.setText("L");
                                    holder.textViewLectureNumberAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance5.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance5.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance5.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance5.setText("N");
                                    holder.textViewLectureNumberAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance5.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance5.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance5.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 2: {
                            /* Future */
                            holder.textViewLectureNumberAttendance5.setText("F");
                            holder.textViewLectureNumberAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewLectureNumberAttendance5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance5.getContext(), R.color.ColorWhite));
                            holder.textViewLectureNumberAttendance5.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance5.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                        }
                        break;
                    }

                    switch (modelLecture6.getLectureState()) {
                        case 0: {
                            switch (modelLecture6.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance6.setText("A");
                                    holder.textViewLectureNumberAttendance6.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance6.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance6.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance6.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance6.setText("P");
                                    holder.textViewLectureNumberAttendance6.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance6.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance6.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance6.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance6.setText("L");
                                    holder.textViewLectureNumberAttendance6.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance6.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance6.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance6.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance6.setText("N");
                                    holder.textViewLectureNumberAttendance6.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance6.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance6.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance6.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 1: {
                            /* Current */
                            switch (modelLecture6.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance6.setText("A");
                                    holder.textViewLectureNumberAttendance6.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance6.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance6.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance6.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance6.setText("P");
                                    holder.textViewLectureNumberAttendance6.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance6.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance6.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance6.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance6.setText("L");
                                    holder.textViewLectureNumberAttendance6.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance6.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance6.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance6.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance6.setText("N");
                                    holder.textViewLectureNumberAttendance6.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance6.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance6.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance6.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 2: {
                            /* Future */
                            holder.textViewLectureNumberAttendance6.setText("F");
                            holder.textViewLectureNumberAttendance6.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewLectureNumberAttendance6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance6.getContext(), R.color.ColorWhite));
                            holder.textViewLectureNumberAttendance6.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance6.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                        }
                        break;
                    }

                    switch (modelLecture7.getLectureState()) {
                        case 0: {
                            switch (modelLecture7.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance7.setText("A");
                                    holder.textViewLectureNumberAttendance7.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance7.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance7.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance7.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance7.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance7.setText("P");
                                    holder.textViewLectureNumberAttendance7.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance7.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance7.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance7.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance7.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance7.setText("L");
                                    holder.textViewLectureNumberAttendance7.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance7.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance7.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance7.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance7.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance7.setText("N");
                                    holder.textViewLectureNumberAttendance7.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance7.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance7.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance7.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance7.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 1: {
                            /* Current */
                            switch (modelLecture7.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance7.setText("A");
                                    holder.textViewLectureNumberAttendance7.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance7.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance7.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance7.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance7.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance7.setText("P");
                                    holder.textViewLectureNumberAttendance7.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance7.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance7.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance7.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance7.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance7.setText("L");
                                    holder.textViewLectureNumberAttendance7.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance7.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance7.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance7.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance7.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance7.setText("N");
                                    holder.textViewLectureNumberAttendance7.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance7.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance7.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance7.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance7.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 2: {
                            /* Future */
                            holder.textViewLectureNumberAttendance7.setText("F");
                            holder.textViewLectureNumberAttendance7.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewLectureNumberAttendance7.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance7.getContext(), R.color.ColorWhite));
                            holder.textViewLectureNumberAttendance7.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance7.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                        }
                        break;
                    }

                    if (getIsCheckInActive() > 0) {
                        holder.buttonCheckIn.setVisibility(View.VISIBLE);

                        holder.buttonCheckIn.setText(getCheckingMessage());
                        holder.buttonCheckIn.setTypeface(AppConstants.mTypefaceHeading);
                        holder.buttonCheckIn.setTextColor(ContextCompat.getColor(holder.buttonCheckIn.getContext(), R.color.ColorWhite));

                        holder.buttonCheckIn.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                View coordinatorLayout = getCoordinatorLayout();
                                setSnackbar(coordinatorLayout,"Submitting attendance ... ", "info");

                                /*Grab fresh location*/

                                // Get LocationManager object
                                LocationManager locationManager = (LocationManager) view.getContext().getSystemService(Context.LOCATION_SERVICE);
                                // Create a criteria object to retrieve provider
                                Criteria criteria = new Criteria();
                                // Get the name of the best provider
                                String provider = null;
                                if (locationManager != null) {
                                    // Get Current Location
                                    if (ActivityCompat.checkSelfPermission(view.getContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                                            && ActivityCompat.checkSelfPermission(view.getContext(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                                        // TODO: Consider calling
                                        //    ActivityCompat#requestPermissions
                                        // here to request the missing permissions, and then overriding
                                        //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                        //                                          int[] grantResults)
                                        // to handle the case where the user grants the permission. See the documentation
                                        // for ActivityCompat#requestPermissions for more details.
                                        return;
                                    }else{
                                        setSnackbar(coordinatorLayout,"Location access required to send attendance ... ", "info");
                                    }

                                    provider = locationManager.getBestProvider(criteria, true);
                                    Location myLocation = locationManager.getLastKnownLocation(provider);
                                    //latitude of location
                                    USER_LAT = myLocation.getLatitude();

                                    //longitude og location
                                    USER_LON = myLocation.getLongitude();
                                }

                                submitCheckIn(view.getContext());
                            }
                        });
                    } else {
                        holder.buttonCheckIn.setVisibility(View.GONE);
                    }
                }
                break;

                case 8: {
                    holder.linearLayoutLectureNumberTodayAttendanceMain.setVisibility(View.VISIBLE);
                    holder.linearLayoutLectureTodayMainAttendance.setVisibility(View.VISIBLE);

                    holder.textViewLectureNumberTodayAttendance1.setVisibility(View.VISIBLE);
                    holder.textViewLectureNumberTodayAttendance2.setVisibility(View.VISIBLE);
                    holder.textViewLectureNumberTodayAttendance3.setVisibility(View.VISIBLE);
                    holder.textViewLectureNumberTodayAttendance4.setVisibility(View.VISIBLE);
                    holder.textViewLectureNumberTodayAttendance5.setVisibility(View.VISIBLE);
                    holder.textViewLectureNumberTodayAttendance6.setVisibility(View.VISIBLE);
                    holder.textViewLectureNumberTodayAttendance7.setVisibility(View.VISIBLE);
                    holder.textViewLectureNumberTodayAttendance8.setVisibility(View.VISIBLE);

                    holder.relativeLayoutLectureTodayAttendance1.setVisibility(View.VISIBLE);
                    holder.relativeLayoutLectureTodayAttendance2.setVisibility(View.VISIBLE);
                    holder.relativeLayoutLectureTodayAttendance3.setVisibility(View.VISIBLE);
                    holder.relativeLayoutLectureTodayAttendance4.setVisibility(View.VISIBLE);
                    holder.relativeLayoutLectureTodayAttendance5.setVisibility(View.VISIBLE);
                    holder.relativeLayoutLectureTodayAttendance6.setVisibility(View.VISIBLE);
                    holder.relativeLayoutLectureTodayAttendance7.setVisibility(View.VISIBLE);
                    holder.relativeLayoutLectureTodayAttendance8.setVisibility(View.VISIBLE);

                    List<TandATodayAttendanceLecturesModel> tandATodayAttendanceLecturesModel = gettAndATodayAttendanceLecturesModel();
                    TandATodayAttendanceLecturesModel modelLecture1 = tandATodayAttendanceLecturesModel.get(0);
                    TandATodayAttendanceLecturesModel modelLecture2 = tandATodayAttendanceLecturesModel.get(1);
                    TandATodayAttendanceLecturesModel modelLecture3 = tandATodayAttendanceLecturesModel.get(2);
                    TandATodayAttendanceLecturesModel modelLecture4 = tandATodayAttendanceLecturesModel.get(3);
                    TandATodayAttendanceLecturesModel modelLecture5 = tandATodayAttendanceLecturesModel.get(4);
                    TandATodayAttendanceLecturesModel modelLecture6 = tandATodayAttendanceLecturesModel.get(5);
                    TandATodayAttendanceLecturesModel modelLecture7 = tandATodayAttendanceLecturesModel.get(6);
                    TandATodayAttendanceLecturesModel modelLecture8 = tandATodayAttendanceLecturesModel.get(7);

                    holder.textViewLectureNumberTodayAttendance1.setText(modelLecture1.getLectureNumber());
                    holder.textViewLectureNumberTodayAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLectureNumberTodayAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberTodayAttendance1.getContext(), ColorProvider.ColorPrimaryText()));

                    holder.textViewLectureNumberTodayAttendance2.setText(modelLecture2.getLectureNumber());
                    holder.textViewLectureNumberTodayAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLectureNumberTodayAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberTodayAttendance2.getContext(), ColorProvider.ColorPrimaryText()));

                    holder.textViewLectureNumberTodayAttendance3.setText(modelLecture3.getLectureNumber());
                    holder.textViewLectureNumberTodayAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLectureNumberTodayAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberTodayAttendance3.getContext(), ColorProvider.ColorPrimaryText()));

                    holder.textViewLectureNumberTodayAttendance4.setText(modelLecture4.getLectureNumber());
                    holder.textViewLectureNumberTodayAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLectureNumberTodayAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberTodayAttendance4.getContext(), ColorProvider.ColorPrimaryText()));

                    holder.textViewLectureNumberTodayAttendance5.setText(modelLecture5.getLectureNumber());
                    holder.textViewLectureNumberTodayAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLectureNumberTodayAttendance5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberTodayAttendance5.getContext(), ColorProvider.ColorPrimaryText()));

                    holder.textViewLectureNumberTodayAttendance6.setText(modelLecture6.getLectureNumber());
                    holder.textViewLectureNumberTodayAttendance6.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLectureNumberTodayAttendance6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberTodayAttendance6.getContext(), ColorProvider.ColorPrimaryText()));

                    holder.textViewLectureNumberTodayAttendance7.setText(modelLecture7.getLectureNumber());
                    holder.textViewLectureNumberTodayAttendance7.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLectureNumberTodayAttendance7.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberTodayAttendance7.getContext(), ColorProvider.ColorPrimaryText()));

                    holder.textViewLectureNumberTodayAttendance8.setText(modelLecture8.getLectureNumber());
                    holder.textViewLectureNumberTodayAttendance8.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLectureNumberTodayAttendance8.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberTodayAttendance8.getContext(), ColorProvider.ColorPrimaryText()));

                    switch (modelLecture1.getLectureState()) {
                        case 0: {
                            switch (modelLecture1.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance1.setText("A");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance1.setText("P");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance1.setText("L");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance1.setText("N");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 1: {
                            /* Current */
                            switch (modelLecture1.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance1.setText("A");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance1.setText("P");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance1.setText("L");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance1.setText("N");
                                    holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 2: {
                            /* Future */
                            holder.textViewLectureNumberAttendance1.setText("F");
                            holder.textViewLectureNumberAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewLectureNumberAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance1.getContext(), R.color.ColorWhite));
                            holder.textViewLectureNumberAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance1.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                        }
                        break;
                    }

                    switch (modelLecture2.getLectureState()) {
                        case 0: {
                            switch (modelLecture2.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance2.setText("A");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance2.setText("P");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance2.setText("L");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance2.setText("N");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 1: {
                            /* Current */
                            switch (modelLecture2.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance2.setText("A");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance2.setText("P");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance2.setText("L");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance2.setText("N");
                                    holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 2: {
                            /* Future */
                            holder.textViewLectureNumberAttendance2.setText("F");
                            holder.textViewLectureNumberAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewLectureNumberAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance2.getContext(), R.color.ColorWhite));
                            holder.textViewLectureNumberAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance2.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                        }
                        break;
                    }

                    switch (modelLecture3.getLectureState()) {
                        case 0: {
                            switch (modelLecture3.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance3.setText("A");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance3.setText("P");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance3.setText("L");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance3.setText("N");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 1: {
                            /* Current */
                            switch (modelLecture3.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance3.setText("A");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance3.setText("P");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance3.setText("L");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance3.setText("N");
                                    holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 2: {
                            /* Future */
                            holder.textViewLectureNumberAttendance3.setText("F");
                            holder.textViewLectureNumberAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewLectureNumberAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance3.getContext(), R.color.ColorWhite));
                            holder.textViewLectureNumberAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance3.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                        }
                        break;
                    }

                    switch (modelLecture4.getLectureState()) {
                        case 0: {
                            switch (modelLecture4.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance4.setText("A");
                                    holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance4.setText("P");
                                    holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance4.setText("L");
                                    holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance4.setText("N");
                                    holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 1: {
                            /* Current */
                            switch (modelLecture4.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance4.setText("A");
                                    holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance4.setText("P");
                                    holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance4.setText("L");
                                    holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance4.setText("N");
                                    holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 2: {
                            /* Future */
                            holder.textViewLectureNumberAttendance4.setText("F");
                            holder.textViewLectureNumberAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewLectureNumberAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance4.getContext(), R.color.ColorWhite));
                            holder.textViewLectureNumberAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance4.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                        }
                        break;
                    }

                    switch (modelLecture5.getLectureState()) {
                        case 0: {
                            switch (modelLecture5.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance5.setText("A");
                                    holder.textViewLectureNumberAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance5.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance5.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance5.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance5.setText("P");
                                    holder.textViewLectureNumberAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance5.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance5.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance5.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance5.setText("L");
                                    holder.textViewLectureNumberAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance5.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance5.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance5.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance5.setText("N");
                                    holder.textViewLectureNumberAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance5.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance5.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance5.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 1: {
                            /* Current */
                            switch (modelLecture5.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance5.setText("A");
                                    holder.textViewLectureNumberAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance5.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance5.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance5.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance5.setText("P");
                                    holder.textViewLectureNumberAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance5.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance5.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance5.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance5.setText("L");
                                    holder.textViewLectureNumberAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance5.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance5.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance5.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance5.setText("N");
                                    holder.textViewLectureNumberAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance5.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance5.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance5.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 2: {
                            /* Future */
                            holder.textViewLectureNumberAttendance5.setText("F");
                            holder.textViewLectureNumberAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewLectureNumberAttendance5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance5.getContext(), R.color.ColorWhite));
                            holder.textViewLectureNumberAttendance5.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance5.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                        }
                        break;
                    }

                    switch (modelLecture6.getLectureState()) {
                        case 0: {
                            switch (modelLecture6.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance6.setText("A");
                                    holder.textViewLectureNumberAttendance6.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance6.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance6.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance6.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance6.setText("P");
                                    holder.textViewLectureNumberAttendance6.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance6.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance6.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance6.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance6.setText("L");
                                    holder.textViewLectureNumberAttendance6.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance6.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance6.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance6.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance6.setText("N");
                                    holder.textViewLectureNumberAttendance6.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance6.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance6.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance6.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 1: {
                            /* Current */
                            switch (modelLecture6.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance6.setText("A");
                                    holder.textViewLectureNumberAttendance6.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance6.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance6.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance6.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance6.setText("P");
                                    holder.textViewLectureNumberAttendance6.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance6.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance6.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance6.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance6.setText("L");
                                    holder.textViewLectureNumberAttendance6.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance6.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance6.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance6.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance6.setText("N");
                                    holder.textViewLectureNumberAttendance6.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance6.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance6.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance6.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 2: {
                            /* Future */
                            holder.textViewLectureNumberAttendance6.setText("F");
                            holder.textViewLectureNumberAttendance6.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewLectureNumberAttendance6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance6.getContext(), R.color.ColorWhite));
                            holder.textViewLectureNumberAttendance6.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance6.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                        }
                        break;
                    }

                    switch (modelLecture7.getLectureState()) {
                        case 0: {
                            switch (modelLecture7.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance7.setText("A");
                                    holder.textViewLectureNumberAttendance7.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance7.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance7.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance7.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance7.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance7.setText("P");
                                    holder.textViewLectureNumberAttendance7.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance7.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance7.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance7.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance7.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance7.setText("L");
                                    holder.textViewLectureNumberAttendance7.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance7.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance7.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance7.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance7.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance7.setText("N");
                                    holder.textViewLectureNumberAttendance7.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance7.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance7.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance7.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance7.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 1: {
                            /* Current */
                            switch (modelLecture7.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance7.setText("A");
                                    holder.textViewLectureNumberAttendance7.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance7.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance7.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance7.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance7.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance7.setText("P");
                                    holder.textViewLectureNumberAttendance7.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance7.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance7.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance7.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance7.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance7.setText("L");
                                    holder.textViewLectureNumberAttendance7.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance7.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance7.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance7.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance7.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance7.setText("N");
                                    holder.textViewLectureNumberAttendance7.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance7.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance7.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance7.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance7.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 2: {
                            /* Future */
                            holder.textViewLectureNumberAttendance7.setText("F");
                            holder.textViewLectureNumberAttendance7.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewLectureNumberAttendance7.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance7.getContext(), R.color.ColorWhite));
                            holder.textViewLectureNumberAttendance7.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance7.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                        }
                        break;
                    }

                    switch (modelLecture8.getLectureState()) {
                        case 0: {
                            switch (modelLecture8.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance8.setText("A");
                                    holder.textViewLectureNumberAttendance8.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance8.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance8.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance8.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance8.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance8.setText("P");
                                    holder.textViewLectureNumberAttendance8.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance8.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance8.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance8.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance8.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance8.setText("L");
                                    holder.textViewLectureNumberAttendance8.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance8.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance8.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance8.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance8.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance8.setText("N");
                                    holder.textViewLectureNumberAttendance8.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance8.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance8.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance8.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance8.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 1: {
                            /* Current */
                            switch (modelLecture8.getLectureAttendance()) {
                                case 0: {
                                    /* Absent */
                                    holder.textViewLectureNumberAttendance8.setText("A");
                                    holder.textViewLectureNumberAttendance8.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance8.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance8.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance8.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance8.getContext(),
                                            R.drawable.circle_attendance_absent));
                                }
                                break;

                                case 1: {
                                    /* Present */
                                    holder.textViewLectureNumberAttendance8.setText("P");
                                    holder.textViewLectureNumberAttendance8.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance8.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance8.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance8.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance8.getContext(),
                                            R.drawable.circle_attendance_present));
                                }
                                break;

                                case 2: {
                                    /* Late */
                                    holder.textViewLectureNumberAttendance8.setText("L");
                                    holder.textViewLectureNumberAttendance8.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance8.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance8.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance8.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance8.getContext(),
                                            R.drawable.circle_attendance_late));
                                }
                                break;

                                case 3: {
                                    /* Not Taken */
                                    holder.textViewLectureNumberAttendance8.setText("N");
                                    holder.textViewLectureNumberAttendance8.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewLectureNumberAttendance8.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance8.getContext(), R.color.ColorWhite));
                                    holder.textViewLectureNumberAttendance8.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance8.getContext(),
                                            R.drawable.circle_attendance_na));
                                }
                                break;
                            }
                        }
                        break;

                        case 2: {
                            /* Future */
                            holder.textViewLectureNumberAttendance8.setText("F");
                            holder.textViewLectureNumberAttendance8.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewLectureNumberAttendance8.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberAttendance8.getContext(), R.color.ColorWhite));
                            holder.textViewLectureNumberAttendance8.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumberAttendance8.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                        }
                        break;
                    }

                    if (getIsCheckInActive() > 0) {
                        holder.buttonCheckIn.setVisibility(View.VISIBLE);

                        holder.buttonCheckIn.setText(getCheckingMessage());
                        holder.buttonCheckIn.setTypeface(AppConstants.mTypefaceHeading);
                        holder.buttonCheckIn.setTextColor(ContextCompat.getColor(holder.buttonCheckIn.getContext(), R.color.ColorWhite));

                        holder.buttonCheckIn.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                View coordinatorLayout = getCoordinatorLayout();
                                setSnackbar(coordinatorLayout,"Submitting attendance ... ", "info");

                                /*Grab fresh location*/

                                // Get LocationManager object
                                LocationManager locationManager = (LocationManager) view.getContext().getSystemService(Context.LOCATION_SERVICE);
                                // Create a criteria object to retrieve provider
                                Criteria criteria = new Criteria();
                                // Get the name of the best provider
                                String provider = null;
                                if (locationManager != null) {
                                    // Get Current Location
                                    if (ActivityCompat.checkSelfPermission(view.getContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                                            && ActivityCompat.checkSelfPermission(view.getContext(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                                        // TODO: Consider calling
                                        //    ActivityCompat#requestPermissions
                                        // here to request the missing permissions, and then overriding
                                        //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                        //                                          int[] grantResults)
                                        // to handle the case where the user grants the permission. See the documentation
                                        // for ActivityCompat#requestPermissions for more details.
                                        return;
                                    }else{
                                        setSnackbar(coordinatorLayout,"Location access required to send attendance ... ", "info");
                                    }

                                    provider = locationManager.getBestProvider(criteria, true);
                                    Location myLocation = locationManager.getLastKnownLocation(provider);
                                    //latitude of location
                                    USER_LAT = myLocation.getLatitude();

                                    //longitude og location
                                    USER_LON = myLocation.getLongitude();
                                }

                                submitCheckIn(view.getContext());
                            }
                        });
                    }else{
                        holder.buttonCheckIn.setVisibility(View.GONE);
                    }
                }break;
            }


            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(), ColorProvider.ColorBackground()));
        }
    }

    private void submitCheckIn(Context context){
        String url = URL_API + ATTENDANCE_SUBMIT_CHECK_IN;
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        if(General.isOnline()){
            if (IS_COMPRESSED > 0) {
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response register " + response);
                        GsonBuilder builder = new GsonBuilder();
                        Gson mGson = builder.create();
                        ResponseSubmitCheckInObjectModel responseSubmitCheckInObjectModel;
                        ResponseSubmitCheckInModel responseSubmitCheckInModel;
                        Boolean error;
                        String errorMessage;

                        responseSubmitCheckInObjectModel = mGson.fromJson(response, ResponseSubmitCheckInObjectModel.class);
                        responseSubmitCheckInModel = responseSubmitCheckInObjectModel.getResponseSubmitCheckInModel();
                        error = responseSubmitCheckInObjectModel.isError();
                        errorMessage = responseSubmitCheckInObjectModel.getErrorMessage();

                        View coordinatorLayout = getCoordinatorLayout();

                        if (error == null) {
                            if (error) {
                                setSnackbar(coordinatorLayout,errorMessage, "alert");
                            }else{
                                boolean result = responseSubmitCheckInModel.isResult();
                                boolean locationResult = responseSubmitCheckInModel.isLocationResult();
                                String location = responseSubmitCheckInModel.getLocation();

                                if(result){
                                    if(locationResult){
                                        setSnackbar(coordinatorLayout,location, "confirm");
                                    }else{
                                        setSnackbar(coordinatorLayout,location, "alert");
                                    }
                                }else{
                                    setSnackbar(coordinatorLayout,location, "alert");
                                }
                            }
                        }
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        View coordinatorLayout = getCoordinatorLayout();
                        setSnackbar(coordinatorLayout,"Could not submit attendance check in. Please try again", "alert");

                        // Toast.makeText(this,"Error...",Toast.LENGTH_SHORT).show();
                        error.printStackTrace();
                    }
                }) {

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

                        params.put("user_lat", String.valueOf(USER_LAT));
                        params.put("user_long", String.valueOf(USER_LON));
                        params.put("check_in_type", getIsCheckInType());
                        params.put("check_in_id", String.valueOf(getIsCheckInId()));

                        Log.d(TAG, "user_id " + USER_ID);
                        Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                        Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                        Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                        Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                        Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                        Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                        Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                        Log.d(TAG, "user_lat " + String.valueOf(USER_LAT));
                        Log.d(TAG, "user_long " + String.valueOf(USER_LON));
                        Log.d(TAG, "check_in_type " + getIsCheckInType());
                        Log.d(TAG, "check_in_id " + String.valueOf(getIsCheckInId()));
                        return params;
                    }
                };

                gZipRequest.setRetryPolicy(new RetryPolicy() {
                    @Override
                    public int getCurrentTimeout() {
                        Log.d(TAG, "getCurrentTimeout called");
                        return VOLLEY_TIME_OUT_10_SECONDS;
                    }
                    @Override
                    public int getCurrentRetryCount() {
                        Log.d(TAG, "getCurrentRetryCount called");
                        return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                    }
                    @Override
                    public void retry(VolleyError error) throws VolleyError {
                        VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                        Log.d(TAG, "retry called");
                        Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                        if(VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0){
                            /* Restart app maybe */
                            setSnackbar(getCoordinatorLayout(),"Something went wrong here ", "info");
                            throw error;
                        }
                    }
                });
                MySingleton.getInstance(context).addToRequestQueue(gZipRequest);
            }else{
                StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response register " + response);
                        GsonBuilder builder = new GsonBuilder();
                        Gson mGson = builder.create();
                        ResponseSubmitCheckInObjectModel responseSubmitCheckInObjectModel;
                        ResponseSubmitCheckInModel responseSubmitCheckInModel;
                        Boolean error;
                        String errorMessage;

                        responseSubmitCheckInObjectModel = mGson.fromJson(response, ResponseSubmitCheckInObjectModel.class);
                        responseSubmitCheckInModel = responseSubmitCheckInObjectModel.getResponseSubmitCheckInModel();
                        error = responseSubmitCheckInObjectModel.isError();
                        errorMessage = responseSubmitCheckInObjectModel.getErrorMessage();

                        View coordinatorLayout = getCoordinatorLayout();

                        if (error == null) {
                            if (error) {
                                setSnackbar(coordinatorLayout,errorMessage, "alert");
                            }else{
                                boolean result = responseSubmitCheckInModel.isResult();
                                boolean locationResult = responseSubmitCheckInModel.isLocationResult();
                                String location = responseSubmitCheckInModel.getLocation();

                                if(result){
                                    if(locationResult){
                                        setSnackbar(coordinatorLayout,location, "confirm");
                                    }else{
                                        setSnackbar(coordinatorLayout,location, "alert");
                                    }
                                }else{
                                    setSnackbar(coordinatorLayout,location, "alert");
                                }
                            }
                        }
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        View coordinatorLayout = getCoordinatorLayout();
                        setSnackbar(coordinatorLayout,"Could not submit attendance check in. Please try again", "alert");

                        // Toast.makeText(this,"Error...",Toast.LENGTH_SHORT).show();
                        error.printStackTrace();
                    }
                }) {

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

                        params.put("user_lat", String.valueOf(USER_LAT));
                        params.put("user_long", String.valueOf(USER_LON));
                        params.put("check_in_type", getIsCheckInType());
                        params.put("check_in_id", String.valueOf(getIsCheckInId()));

                        Log.d(TAG, "user_id " + USER_ID);
                        Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                        Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                        Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                        Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                        Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                        Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                        Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                        Log.d(TAG, "user_lat " + String.valueOf(USER_LAT));
                        Log.d(TAG, "user_long " + String.valueOf(USER_LON));
                        Log.d(TAG, "check_in_type " + getIsCheckInType());
                        Log.d(TAG, "check_in_id " + String.valueOf(getIsCheckInId()));
                        return params;
                    }
                };

                stringRequest.setRetryPolicy(new RetryPolicy() {
                    @Override
                    public int getCurrentTimeout() {
                        Log.d(TAG, "getCurrentTimeout called");
                        return VOLLEY_TIME_OUT_10_SECONDS;
                    }
                    @Override
                    public int getCurrentRetryCount() {
                        Log.d(TAG, "getCurrentRetryCount called");
                        return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                    }
                    @Override
                    public void retry(VolleyError error) throws VolleyError {
                        VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                        Log.d(TAG, "retry called");
                        Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                        if(VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0){
                            /* Restart app maybe */
                            setSnackbar(getCoordinatorLayout(),"Something went wrong here ", "info");
                            throw error;
                        }
                    }
                });
                MySingleton.getInstance(context).addToRequestQueue(stringRequest);
            }
        }
    }

    public void setSnackbar(final View coordinatorLayout, final String message, String type) {
        Snackbar snackbar;
        switch (type) {
            case "alert":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.alert(snackbar).show();
                break;
            case "info":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.info(snackbar).show();
                break;
            case "warning":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.warning(snackbar).show();
                break;
            case "confirm":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.confirm(snackbar).show();
                break;
            case "undo":
                Snackbar snackbarLeaveApplied = Snackbar
                        .make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("UNDO", new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                Snackbar snackbarLeaveCancelled = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_SHORT);
                                General.ColoredSnackbar.alert(snackbarLeaveCancelled).show();
                            }
                        });
                General.ColoredSnackbar.confirm(snackbarLeaveApplied).show();
                break;
            default:
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.info(snackbar).show();
                break;
        }
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        /*if (getHolidayTitle() != null) {
            name = getHolidayTitle();
            Log.v(TAG, "filter called! " + getHolidayTitle().toLowerCase().trim().contains(constraint));
        }
        return (getHolidayTitle() != null && name.toLowerCase().trim().contains(constraint));*/
        return false;
    }

    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private LinearLayout linearLayoutRootLayoutTandATodayAttendance, linearLayoutLectureNumberTodayAttendanceMain;
        private TextView textViewLectureNumberTodayAttendance1, textViewLectureNumberTodayAttendance2,
                textViewLectureNumberTodayAttendance3, textViewLectureNumberTodayAttendance4,
                textViewLectureNumberTodayAttendance5, textViewLectureNumberTodayAttendance6,
                textViewLectureNumberTodayAttendance7, textViewLectureNumberTodayAttendance8;
        private LinearLayout linearLayoutLectureTodayMainAttendance;
        private RelativeLayout relativeLayoutLectureTodayAttendance1, relativeLayoutLectureTodayAttendance2,
        relativeLayoutLectureTodayAttendance3, relativeLayoutLectureTodayAttendance4,
        relativeLayoutLectureTodayAttendance5, relativeLayoutLectureTodayAttendance6,
        relativeLayoutLectureTodayAttendance7, relativeLayoutLectureTodayAttendance8;
        private TextView textViewLectureNumberAttendance1, textViewLectureNumberAttendance2,
                textViewLectureNumberAttendance3, textViewLectureNumberAttendance4,
                textViewLectureNumberAttendance5, textViewLectureNumberAttendance6,
                textViewLectureNumberAttendance7, textViewLectureNumberAttendance8;
        private Button buttonCheckIn;
        private View viewDivider;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.linearLayoutRootLayoutTandATodayAttendance = view.findViewById(R.id.root_layout_t_and_a_today_attendance);
            this.linearLayoutLectureNumberTodayAttendanceMain = view.findViewById(R.id.linear_layout_lecture_number_today_attendance_main);

            this.textViewLectureNumberTodayAttendance1 = view.findViewById(R.id.text_view_lecture_number_today_attendance_1);
            this.textViewLectureNumberTodayAttendance2 = view.findViewById(R.id.text_view_lecture_number_today_attendance_2);
            this.textViewLectureNumberTodayAttendance3 = view.findViewById(R.id.text_view_lecture_number_today_attendance_3);
            this.textViewLectureNumberTodayAttendance4 = view.findViewById(R.id.text_view_lecture_number_today_attendance_4);
            this.textViewLectureNumberTodayAttendance5 = view.findViewById(R.id.text_view_lecture_number_today_attendance_5);
            this.textViewLectureNumberTodayAttendance6 = view.findViewById(R.id.text_view_lecture_number_today_attendance_6);
            this.textViewLectureNumberTodayAttendance7 = view.findViewById(R.id.text_view_lecture_number_today_attendance_7);
            this.textViewLectureNumberTodayAttendance8 = view.findViewById(R.id.text_view_lecture_number_today_attendance_8);

            this.linearLayoutLectureTodayMainAttendance = view.findViewById(R.id.linear_layout_lecture_today_attendance_main);

            this.relativeLayoutLectureTodayAttendance1 = view.findViewById(R.id.relative_layout_lecture_today_attendance_1);
            this.relativeLayoutLectureTodayAttendance2 = view.findViewById(R.id.relative_layout_lecture_today_attendance_2);
            this.relativeLayoutLectureTodayAttendance3 = view.findViewById(R.id.relative_layout_lecture_today_attendance_3);
            this.relativeLayoutLectureTodayAttendance4 = view.findViewById(R.id.relative_layout_lecture_today_attendance_4);
            this.relativeLayoutLectureTodayAttendance5 = view.findViewById(R.id.relative_layout_lecture_today_attendance_5);
            this.relativeLayoutLectureTodayAttendance6 = view.findViewById(R.id.relative_layout_lecture_today_attendance_6);
            this.relativeLayoutLectureTodayAttendance7 = view.findViewById(R.id.relative_layout_lecture_today_attendance_7);
            this.relativeLayoutLectureTodayAttendance8 = view.findViewById(R.id.relative_layout_lecture_today_attendance_8);

            this.textViewLectureNumberAttendance1 = view.findViewById(R.id.text_view_lecture_number_attendance_1);
            this.textViewLectureNumberAttendance2 = view.findViewById(R.id.text_view_lecture_number_attendance_2);
            this.textViewLectureNumberAttendance3 = view.findViewById(R.id.text_view_lecture_number_attendance_3);
            this.textViewLectureNumberAttendance4 = view.findViewById(R.id.text_view_lecture_number_attendance_4);
            this.textViewLectureNumberAttendance5 = view.findViewById(R.id.text_view_lecture_number_attendance_5);
            this.textViewLectureNumberAttendance6 = view.findViewById(R.id.text_view_lecture_number_attendance_6);
            this.textViewLectureNumberAttendance7 = view.findViewById(R.id.text_view_lecture_number_attendance_7);
            this.textViewLectureNumberAttendance8 = view.findViewById(R.id.text_view_lecture_number_attendance_8);

            this.buttonCheckIn = view.findViewById(R.id.button_check_in);
            this.viewDivider = view.findViewById(R.id.view_divider);
        }

        @Override
        public float getActivationElevation() {
            return in.thinktek.aayaa.tools.Utils.dpToPx(itemView.getContext(), 4f);
        }

        @Override
        public void scrollAnimators(@NonNull List<Animator> animators, int position, boolean isForward) {
            AnimatorHelper.scaleAnimator(animators, itemView, 0f);
        }
    }

    @Override
    public String toString() {
        return "VacanciesMessagesSubItem[" + super.toString() + "]";
    }

}