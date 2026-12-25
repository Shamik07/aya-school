package in.thinktek.aayaa.viewholder.tAndA;

import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import java.util.Calendar;
import java.util.List;

import eu.davidea.flexibleadapter.FlexibleAdapter;
import eu.davidea.flexibleadapter.helpers.AnimatorHelper;
import eu.davidea.flexibleadapter.items.IFilterable;
import eu.davidea.flexibleadapter.items.IFlexible;
import eu.davidea.flexibleadapter.items.IHeader;
import eu.davidea.flexibleadapter.items.ISectionable;
import eu.davidea.viewholders.FlexibleViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.lists.tAndA.TandAWeeksAttendanceDaysModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.ui.activity.viewpager.DeskActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class TandAWeeksAttendanceSubItem extends TandAWeeksAttendanceAbstractModelItem<TandAWeeksAttendanceSubItem.ChildViewHolder>
        implements ISectionable<TandAWeeksAttendanceSubItem.ChildViewHolder, IHeader>, IFilterable<String>{

    public static final String TAG = TandAWeeksAttendanceSubItem.class.getSimpleName();

    private IHeader header;

    public TandAWeeksAttendanceSubItem(String id) {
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
        return R.layout.list_item_t_and_a_weeks_attendance;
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
            holder.linearLayoutRootLayoutTandAWeeksAttendance.setVisibility(getTandAWeeksAttendanceRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.linearLayoutRootLayoutTandAWeeksAttendance.getVisibility() == View.VISIBLE) {
            holder.linearLayoutRootLayoutTandAWeeksAttendance.setBackgroundColor(
                    ContextCompat.getColor(holder.linearLayoutRootLayoutTandAWeeksAttendance.getContext(),
                            ColorProvider.ColorCardBackground()));
            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(
                    holder.viewDivider.getContext(),ColorProvider.ColorBackground()));

            List<TandAWeeksAttendanceDaysModel> tandAWeeksAttendanceDaysModel = gettAndAWeeksAttendanceDaysModel();
            TandAWeeksAttendanceDaysModel modelDay1 = tandAWeeksAttendanceDaysModel.get(0);
            TandAWeeksAttendanceDaysModel modelDay2 = tandAWeeksAttendanceDaysModel.get(1);
            TandAWeeksAttendanceDaysModel modelDay3 = tandAWeeksAttendanceDaysModel.get(2);
            TandAWeeksAttendanceDaysModel modelDay4 = tandAWeeksAttendanceDaysModel.get(3);
            TandAWeeksAttendanceDaysModel modelDay5 = tandAWeeksAttendanceDaysModel.get(4);
            TandAWeeksAttendanceDaysModel modelDay6 = tandAWeeksAttendanceDaysModel.get(5);
            TandAWeeksAttendanceDaysModel modelDay7 = tandAWeeksAttendanceDaysModel.get(6);

            Calendar c = Calendar.getInstance();
            int mDay = c.get(Calendar.DAY_OF_MONTH);

            holder.textViewLectureNumberWeeksAttendance1.setText(String.valueOf(modelDay1.getDayNumber()));
            holder.textViewLectureNumberWeeksAttendance1.setTypeface(AppConstants.mTypefaceHeading);
            if(mDay == modelDay1.getDayNumber()){
                holder.textViewLectureNumberWeeksAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberWeeksAttendance1.getContext(),
                        ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            }else{
                holder.textViewLectureNumberWeeksAttendance1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberWeeksAttendance1.getContext(),
                        ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));
            }


            holder.textViewLectureNumberWeeksAttendance2.setText(String.valueOf(modelDay2.getDayNumber()));
            holder.textViewLectureNumberWeeksAttendance2.setTypeface(AppConstants.mTypefaceHeading);
            if(mDay == modelDay2.getDayNumber()){
                holder.textViewLectureNumberWeeksAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberWeeksAttendance2.getContext(),
                        ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            }else{
                holder.textViewLectureNumberWeeksAttendance2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberWeeksAttendance2.getContext(),
                        ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));
            }


            holder.textViewLectureNumberWeeksAttendance3.setText(String.valueOf(modelDay3.getDayNumber()));
            holder.textViewLectureNumberWeeksAttendance3.setTypeface(AppConstants.mTypefaceHeading);
            if(mDay == modelDay3.getDayNumber()){
                holder.textViewLectureNumberWeeksAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberWeeksAttendance3.getContext(),
                        ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            }else{
                holder.textViewLectureNumberWeeksAttendance3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberWeeksAttendance3.getContext(),
                        ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));
            }

            holder.textViewLectureNumberWeeksAttendance4.setText(String.valueOf(modelDay4.getDayNumber()));
            holder.textViewLectureNumberWeeksAttendance4.setTypeface(AppConstants.mTypefaceHeading);
            if(mDay == modelDay4.getDayNumber()){
                holder.textViewLectureNumberWeeksAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberWeeksAttendance4.getContext(),
                        ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            }else{
                holder.textViewLectureNumberWeeksAttendance4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberWeeksAttendance4.getContext(),
                        ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));
            }

            holder.textViewLectureNumberWeeksAttendance5.setText(String.valueOf(modelDay5.getDayNumber()));
            holder.textViewLectureNumberWeeksAttendance5.setTypeface(AppConstants.mTypefaceHeading);
            if(mDay == modelDay5.getDayNumber()){
                holder.textViewLectureNumberWeeksAttendance5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberWeeksAttendance5.getContext(),
                        ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            }else{
                holder.textViewLectureNumberWeeksAttendance5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberWeeksAttendance5.getContext(),
                        ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));
            }

            holder.textViewLectureNumberWeeksAttendance6.setText(String.valueOf(modelDay6.getDayNumber()));
            holder.textViewLectureNumberWeeksAttendance6.setTypeface(AppConstants.mTypefaceHeading);
            if(mDay == modelDay6.getDayNumber()){
                holder.textViewLectureNumberWeeksAttendance6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberWeeksAttendance6.getContext(),
                        ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            }else{
                holder.textViewLectureNumberWeeksAttendance6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberWeeksAttendance6.getContext(),
                        ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));
            }

            holder.textViewLectureNumberWeeksAttendance7.setText(String.valueOf(modelDay7.getDayNumber()));
            holder.textViewLectureNumberWeeksAttendance7.setTypeface(AppConstants.mTypefaceHeading);
            if(mDay == modelDay7.getDayNumber()){
                holder.textViewLectureNumberWeeksAttendance7.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberWeeksAttendance7.getContext(),
                        ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            }else{
                holder.textViewLectureNumberWeeksAttendance7.setTextColor(ContextCompat.getColor(holder.textViewLectureNumberWeeksAttendance7.getContext(),
                        ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));
            }

            switch (modelDay1.getDayState()) {
                case 0: {
                /* Attendance Taken*/
                    if (modelDay1.getAttendanceState() > 0) {
                        holder.textViewWeeksAttendance1.setText("P");
                        holder.textViewWeeksAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewWeeksAttendance1.setTextColor(ContextCompat.getColor(holder.textViewWeeksAttendance1.getContext(), R.color.ColorWhite));
                        holder.textViewWeeksAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewWeeksAttendance1.getContext(),
                                R.drawable.circle_attendance_present));
                    } else {
                        holder.textViewWeeksAttendance1.setText("A");
                        holder.textViewWeeksAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewWeeksAttendance1.setTextColor(ContextCompat.getColor(holder.textViewWeeksAttendance1.getContext(), R.color.ColorWhite));
                        holder.textViewWeeksAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewWeeksAttendance1.getContext(),
                                R.drawable.circle_attendance_absent));
                    }
                }
                break;

                case 1: {
                /* Attendance Not taken or future*/
                    if(modelDay1.getDayState() > 1){
                        holder.textViewWeeksAttendance1.setText("H");
                        holder.textViewWeeksAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewWeeksAttendance1.setTextColor(ContextCompat.getColor(holder.textViewWeeksAttendance1.getContext(), R.color.ColorWhite));
                        holder.textViewWeeksAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewWeeksAttendance1.getContext(),
                                CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                    }else{
                        holder.textViewWeeksAttendance1.setText("F");
                        holder.textViewWeeksAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewWeeksAttendance1.setTextColor(ContextCompat.getColor(holder.textViewWeeksAttendance1.getContext(), R.color.ColorWhite));
                        holder.textViewWeeksAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewWeeksAttendance1.getContext(),
                                R.drawable.circle_attendance_na));
                    }
                }
                break;

                case 2: {
                /* Holiday */
                    holder.textViewWeeksAttendance1.setText("H");
                    holder.textViewWeeksAttendance1.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewWeeksAttendance1.setTextColor(ContextCompat.getColor(holder.textViewWeeksAttendance1.getContext(), R.color.ColorWhite));
                    holder.textViewWeeksAttendance1.setBackground(ContextCompat.getDrawable(holder.textViewWeeksAttendance1.getContext(),
                            CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                }
                break;
            }

            switch (modelDay2.getDayState()) {
                case 0: {
                /* Attendance Taken*/
                    if (modelDay2.getAttendanceState() > 0) {
                        holder.textViewWeeksAttendance2.setText("P");
                        holder.textViewWeeksAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewWeeksAttendance2.setTextColor(ContextCompat.getColor(holder.textViewWeeksAttendance2.getContext(), R.color.ColorWhite));
                        holder.textViewWeeksAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewWeeksAttendance2.getContext(),
                                R.drawable.circle_attendance_present));
                    } else {
                        holder.textViewWeeksAttendance2.setText("A");
                        holder.textViewWeeksAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewWeeksAttendance2.setTextColor(ContextCompat.getColor(holder.textViewWeeksAttendance2.getContext(), R.color.ColorWhite));
                        holder.textViewWeeksAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewWeeksAttendance2.getContext(),
                                R.drawable.circle_attendance_absent));
                    }
                }
                break;

                case 1: {
                /* Attendance Not taken or future*/
                    if(modelDay2.getDayState() > 1){
                        holder.textViewWeeksAttendance2.setText("H");
                        holder.textViewWeeksAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewWeeksAttendance2.setTextColor(ContextCompat.getColor(holder.textViewWeeksAttendance2.getContext(), R.color.ColorWhite));
                        holder.textViewWeeksAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewWeeksAttendance2.getContext(),
                                CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                    }else{
                        holder.textViewWeeksAttendance2.setText("F");
                        holder.textViewWeeksAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewWeeksAttendance2.setTextColor(ContextCompat.getColor(holder.textViewWeeksAttendance2.getContext(), R.color.ColorWhite));
                        holder.textViewWeeksAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewWeeksAttendance2.getContext(),
                                R.drawable.circle_attendance_na));
                    }
                }
                break;

                case 2: {
                /* Holiday */
                    holder.textViewWeeksAttendance2.setText("H");
                    holder.textViewWeeksAttendance2.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewWeeksAttendance2.setTextColor(ContextCompat.getColor(holder.textViewWeeksAttendance2.getContext(), R.color.ColorWhite));
                    holder.textViewWeeksAttendance2.setBackground(ContextCompat.getDrawable(holder.textViewWeeksAttendance2.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                }
                break;
            }

            switch (modelDay3.getDayState()) {
                case 0: {
                /* Attendance Taken*/
                    if (modelDay3.getAttendanceState() > 0) {
                        holder.textViewWeeksAttendance3.setText("P");
                        holder.textViewWeeksAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewWeeksAttendance3.setTextColor(ContextCompat.getColor(holder.textViewWeeksAttendance3.getContext(), R.color.ColorWhite));
                        holder.textViewWeeksAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewWeeksAttendance3.getContext(),
                                R.drawable.circle_attendance_present));
                    } else {
                        holder.textViewWeeksAttendance3.setText("A");
                        holder.textViewWeeksAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewWeeksAttendance3.setTextColor(ContextCompat.getColor(holder.textViewWeeksAttendance3.getContext(), R.color.ColorWhite));
                        holder.textViewWeeksAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewWeeksAttendance3.getContext(),
                                R.drawable.circle_attendance_absent));
                    }
                }
                break;

                case 1: {
                /* Attendance Not taken or future*/
                    if(modelDay3.getDayState() > 1){
                        holder.textViewWeeksAttendance3.setText("H");
                        holder.textViewWeeksAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewWeeksAttendance3.setTextColor(ContextCompat.getColor(holder.textViewWeeksAttendance3.getContext(), R.color.ColorWhite));
                        holder.textViewWeeksAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewWeeksAttendance3.getContext(),
                                CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                    }else{
                        holder.textViewWeeksAttendance3.setText("F");
                        holder.textViewWeeksAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewWeeksAttendance3.setTextColor(ContextCompat.getColor(holder.textViewWeeksAttendance3.getContext(), R.color.ColorWhite));
                        holder.textViewWeeksAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewWeeksAttendance3.getContext(),
                                R.drawable.circle_attendance_na));
                    }
                }
                break;

                case 2: {
                /* Holiday */
                    holder.textViewWeeksAttendance3.setText("H");
                    holder.textViewWeeksAttendance3.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewWeeksAttendance3.setTextColor(ContextCompat.getColor(holder.textViewWeeksAttendance3.getContext(), R.color.ColorWhite));
                    holder.textViewWeeksAttendance3.setBackground(ContextCompat.getDrawable(holder.textViewWeeksAttendance3.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                }
                break;
            }

            switch (modelDay4.getDayState()) {
                case 0: {
                /* Attendance Taken*/
                    if (modelDay4.getAttendanceState() > 0) {
                        holder.textViewWeeksAttendance4.setText("P");
                        holder.textViewWeeksAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewWeeksAttendance4.setTextColor(ContextCompat.getColor(holder.textViewWeeksAttendance4.getContext(), R.color.ColorWhite));
                        holder.textViewWeeksAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewWeeksAttendance4.getContext(),
                                R.drawable.circle_attendance_present));
                    } else {
                        holder.textViewWeeksAttendance4.setText("A");
                        holder.textViewWeeksAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewWeeksAttendance4.setTextColor(ContextCompat.getColor(holder.textViewWeeksAttendance4.getContext(), R.color.ColorWhite));
                        holder.textViewWeeksAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewWeeksAttendance4.getContext(),
                                R.drawable.circle_attendance_absent));
                    }
                }
                break;

                case 1: {
                /* Attendance Not taken or future*/
                    if(modelDay4.getDayState() > 1){
                        holder.textViewWeeksAttendance4.setText("H");
                        holder.textViewWeeksAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewWeeksAttendance4.setTextColor(ContextCompat.getColor(holder.textViewWeeksAttendance4.getContext(), R.color.ColorWhite));
                        holder.textViewWeeksAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewWeeksAttendance4.getContext(),
                                CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                    }else{
                        holder.textViewWeeksAttendance4.setText("F");
                        holder.textViewWeeksAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewWeeksAttendance4.setTextColor(ContextCompat.getColor(holder.textViewWeeksAttendance4.getContext(), R.color.ColorWhite));
                        holder.textViewWeeksAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewWeeksAttendance4.getContext(),
                                R.drawable.circle_attendance_na));
                    }
                }
                break;

                case 2: {
                /* Holiday */
                    holder.textViewWeeksAttendance4.setText("H");
                    holder.textViewWeeksAttendance4.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewWeeksAttendance4.setTextColor(ContextCompat.getColor(holder.textViewWeeksAttendance4.getContext(), R.color.ColorWhite));
                    holder.textViewWeeksAttendance4.setBackground(ContextCompat.getDrawable(holder.textViewWeeksAttendance4.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                }
                break;
            }

            switch (modelDay5.getDayState()) {
                case 0: {
                /* Attendance Taken*/
                    if (modelDay5.getAttendanceState() > 0) {
                        holder.textViewWeeksAttendance5.setText("P");
                        holder.textViewWeeksAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewWeeksAttendance5.setTextColor(ContextCompat.getColor(holder.textViewWeeksAttendance5.getContext(), R.color.ColorWhite));
                        holder.textViewWeeksAttendance5.setBackground(ContextCompat.getDrawable(holder.textViewWeeksAttendance5.getContext(),
                                R.drawable.circle_attendance_present));
                    } else {
                        holder.textViewWeeksAttendance5.setText("A");
                        holder.textViewWeeksAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewWeeksAttendance5.setTextColor(ContextCompat.getColor(holder.textViewWeeksAttendance5.getContext(), R.color.ColorWhite));
                        holder.textViewWeeksAttendance5.setBackground(ContextCompat.getDrawable(holder.textViewWeeksAttendance5.getContext(),
                                R.drawable.circle_attendance_absent));
                    }
                }
                break;

                case 1: {
                /* Attendance Not taken or future*/
                    if(modelDay5.getDayState() > 1){
                        holder.textViewWeeksAttendance5.setText("H");
                        holder.textViewWeeksAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewWeeksAttendance5.setTextColor(ContextCompat.getColor(holder.textViewWeeksAttendance5.getContext(), R.color.ColorWhite));
                        holder.textViewWeeksAttendance5.setBackground(ContextCompat.getDrawable(holder.textViewWeeksAttendance5.getContext(),
                                CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                    }else{
                        holder.textViewWeeksAttendance5.setText("F");
                        holder.textViewWeeksAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewWeeksAttendance5.setTextColor(ContextCompat.getColor(holder.textViewWeeksAttendance5.getContext(), R.color.ColorWhite));
                        holder.textViewWeeksAttendance5.setBackground(ContextCompat.getDrawable(holder.textViewWeeksAttendance5.getContext(),
                                R.drawable.circle_attendance_na));
                    }
                }
                break;

                case 2: {
                /* Holiday */
                    holder.textViewWeeksAttendance5.setText("H");
                    holder.textViewWeeksAttendance5.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewWeeksAttendance5.setTextColor(ContextCompat.getColor(holder.textViewWeeksAttendance5.getContext(), R.color.ColorWhite));
                    holder.textViewWeeksAttendance5.setBackground(ContextCompat.getDrawable(holder.textViewWeeksAttendance5.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                }
                break;
            }

            switch (modelDay6.getDayState()) {
                case 0: {
                /* Attendance Taken*/
                    if (modelDay6.getAttendanceState() > 0) {
                        holder.textViewWeeksAttendance6.setText("P");
                        holder.textViewWeeksAttendance6.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewWeeksAttendance6.setTextColor(ContextCompat.getColor(holder.textViewWeeksAttendance6.getContext(), R.color.ColorWhite));
                        holder.textViewWeeksAttendance6.setBackground(ContextCompat.getDrawable(holder.textViewWeeksAttendance6.getContext(),
                                R.drawable.circle_attendance_present));
                    } else {
                        holder.textViewWeeksAttendance6.setText("A");
                        holder.textViewWeeksAttendance6.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewWeeksAttendance6.setTextColor(ContextCompat.getColor(holder.textViewWeeksAttendance6.getContext(), R.color.ColorWhite));
                        holder.textViewWeeksAttendance6.setBackground(ContextCompat.getDrawable(holder.textViewWeeksAttendance6.getContext(),
                                R.drawable.circle_attendance_absent));
                    }
                }
                break;

                case 1: {
                /* Attendance Not taken or future*/
                    if(modelDay6.getDayState() > 1){
                        holder.textViewWeeksAttendance6.setText("H");
                        holder.textViewWeeksAttendance6.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewWeeksAttendance6.setTextColor(ContextCompat.getColor(holder.textViewWeeksAttendance6.getContext(), R.color.ColorWhite));
                        holder.textViewWeeksAttendance6.setBackground(ContextCompat.getDrawable(holder.textViewWeeksAttendance6.getContext(),
                                CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                    }else{
                        holder.textViewWeeksAttendance6.setText("F");
                        holder.textViewWeeksAttendance6.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewWeeksAttendance6.setTextColor(ContextCompat.getColor(holder.textViewWeeksAttendance6.getContext(), R.color.ColorWhite));
                        holder.textViewWeeksAttendance6.setBackground(ContextCompat.getDrawable(holder.textViewWeeksAttendance6.getContext(),
                                R.drawable.circle_attendance_na));
                    }
                }
                break;

                case 2: {
                /* Holiday */
                    holder.textViewWeeksAttendance6.setText("H");
                    holder.textViewWeeksAttendance6.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewWeeksAttendance6.setTextColor(ContextCompat.getColor(holder.textViewWeeksAttendance6.getContext(), R.color.ColorWhite));
                    holder.textViewWeeksAttendance6.setBackground(ContextCompat.getDrawable(holder.textViewWeeksAttendance6.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                }
                break;
            }

            switch (modelDay7.getDayState()) {
                case 0: {
                /* Attendance Taken*/
                    if (modelDay7.getAttendanceState() > 0) {
                        holder.textViewWeeksAttendance7.setText("P");
                        holder.textViewWeeksAttendance7.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewWeeksAttendance7.setTextColor(ContextCompat.getColor(holder.textViewWeeksAttendance7.getContext(), R.color.ColorWhite));
                        holder.textViewWeeksAttendance7.setBackground(ContextCompat.getDrawable(holder.textViewWeeksAttendance7.getContext(),
                                R.drawable.circle_attendance_present));
                    } else {
                        holder.textViewWeeksAttendance7.setText("A");
                        holder.textViewWeeksAttendance7.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewWeeksAttendance7.setTextColor(ContextCompat.getColor(holder.textViewWeeksAttendance7.getContext(), R.color.ColorWhite));
                        holder.textViewWeeksAttendance7.setBackground(ContextCompat.getDrawable(holder.textViewWeeksAttendance7.getContext(),
                                R.drawable.circle_attendance_absent));
                    }
                }
                break;

                case 1: {
                /* Attendance Not taken or future*/
                    if(modelDay7.getDayState() > 1){
                        holder.textViewWeeksAttendance7.setText("H");
                        holder.textViewWeeksAttendance7.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewWeeksAttendance7.setTextColor(ContextCompat.getColor(holder.textViewWeeksAttendance7.getContext(), R.color.ColorWhite));
                        holder.textViewWeeksAttendance7.setBackground(ContextCompat.getDrawable(holder.textViewWeeksAttendance7.getContext(),
                                CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                    }else{
                        holder.textViewWeeksAttendance7.setText("F");
                        holder.textViewWeeksAttendance7.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewWeeksAttendance7.setTextColor(ContextCompat.getColor(holder.textViewWeeksAttendance7.getContext(), R.color.ColorWhite));
                        holder.textViewWeeksAttendance7.setBackground(ContextCompat.getDrawable(holder.textViewWeeksAttendance7.getContext(),
                                R.drawable.circle_attendance_na));
                    }
                }
                break;

                case 2: {
                /* Holiday */
                    holder.textViewWeeksAttendance7.setText("H");
                    holder.textViewWeeksAttendance7.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewWeeksAttendance7.setTextColor(ContextCompat.getColor(holder.textViewWeeksAttendance7.getContext(), R.color.ColorWhite));
                    holder.textViewWeeksAttendance7.setBackground(ContextCompat.getDrawable(holder.textViewWeeksAttendance7.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                }
                break;
            }

            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), DeskActivity.class);
                    launchNewIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    launchNewIntent.putExtra("pager_position", 1);
                    view.getContext().startActivity(launchNewIntent);
                    ((Activity) view.getContext()).finish();
                }
            });
        }
    }

    @Override
    public boolean filter(String constraint) {
        return false;
    }

    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private LinearLayout linearLayoutRootLayoutTandAWeeksAttendance, linearLayoutLectureNumberWeeksAttendanceMain,
                linearLayoutLectureAttendanceMain;
        private TextView textViewLectureNumberWeeksAttendance1, textViewLectureNumberWeeksAttendance2,
                textViewLectureNumberWeeksAttendance3, textViewLectureNumberWeeksAttendance4,
                textViewLectureNumberWeeksAttendance5, textViewLectureNumberWeeksAttendance6,
                textViewLectureNumberWeeksAttendance7;

        private LinearLayout linearLayoutLectureAttendance1, linearLayoutLectureAttendance2, linearLayoutLectureAttendance3,
                linearLayoutLectureAttendance4, linearLayoutLectureAttendance5, linearLayoutLectureAttendance6, linearLayoutLectureAttendance7;
        private TextView textViewWeeksAttendance1, textViewWeeksAttendance2, textViewWeeksAttendance3,
                textViewWeeksAttendance4, textViewWeeksAttendance5, textViewWeeksAttendance6, textViewWeeksAttendance7;

        private View viewDivider;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.linearLayoutRootLayoutTandAWeeksAttendance = view.findViewById(R.id.root_layout_t_and_a_weeks_attendance);
            this.linearLayoutLectureNumberWeeksAttendanceMain = view.findViewById(R.id.linear_layout_day_number_weeks_attendance_main);
            this.linearLayoutLectureAttendanceMain = view.findViewById(R.id.linear_layout_lecture_attendance_main);

            this.textViewLectureNumberWeeksAttendance1 = view.findViewById(R.id.text_view_day_number_weeks_attendance_1);
            this.textViewLectureNumberWeeksAttendance2 = view.findViewById(R.id.text_view_day_number_weeks_attendance_2);
            this.textViewLectureNumberWeeksAttendance3 = view.findViewById(R.id.text_view_day_number_weeks_attendance_3);
            this.textViewLectureNumberWeeksAttendance4 = view.findViewById(R.id.text_view_day_number_weeks_attendance_4);
            this.textViewLectureNumberWeeksAttendance5 = view.findViewById(R.id.text_view_day_number_weeks_attendance_5);
            this.textViewLectureNumberWeeksAttendance6 = view.findViewById(R.id.text_view_day_number_weeks_attendance_6);
            this.textViewLectureNumberWeeksAttendance7 = view.findViewById(R.id.text_view_day_number_weeks_attendance_7);

            this.linearLayoutLectureAttendance1 = view.findViewById(R.id.linear_layout_lecture_attendance_1);
            this.linearLayoutLectureAttendance2 = view.findViewById(R.id.linear_layout_lecture_attendance_2);
            this.linearLayoutLectureAttendance3 = view.findViewById(R.id.linear_layout_lecture_attendance_3);
            this.linearLayoutLectureAttendance4 = view.findViewById(R.id.linear_layout_lecture_attendance_4);
            this.linearLayoutLectureAttendance5 = view.findViewById(R.id.linear_layout_lecture_attendance_5);
            this.linearLayoutLectureAttendance6 = view.findViewById(R.id.linear_layout_lecture_attendance_6);
            this.linearLayoutLectureAttendance7 = view.findViewById(R.id.linear_layout_lecture_attendance_7);

            this.textViewWeeksAttendance1 = view.findViewById(R.id.text_view_weeks_attendance_1);
            this.textViewWeeksAttendance2 = view.findViewById(R.id.text_view_weeks_attendance_2);
            this.textViewWeeksAttendance3 = view.findViewById(R.id.text_view_weeks_attendance_3);
            this.textViewWeeksAttendance4 = view.findViewById(R.id.text_view_weeks_attendance_4);
            this.textViewWeeksAttendance5 = view.findViewById(R.id.text_view_weeks_attendance_5);
            this.textViewWeeksAttendance6 = view.findViewById(R.id.text_view_weeks_attendance_6);
            this.textViewWeeksAttendance7 = view.findViewById(R.id.text_view_weeks_attendance_7);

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