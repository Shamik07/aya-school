package in.thinktek.aayaa.ui.fragment;


import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.ui.activity.list.finances.SalaryListActivity;

/**
 * A simple {@link Fragment} subclass.
 */
public class WorkFragment extends Fragment {

    private Fragment singleSalaryThisMonth, singleSalaryExpected;
    private Button buttonApplyForLeave;
    private static final int REQUEST_CODE = 1;
    protected TextView emptyView ,textViewCircleUpComingHoliday;
    private ImageView imageViewCircleUpComingHolidays;
    private CardView cardViewDaysTillNextSalary, cardViewUpComingHoliday, cardViewLeavesAvailable, cardViewAttendanceThisWeek, cardViewWorkTask;
    private FrameLayout frameLayoutHeaderDaysTillNextSalary, frameLayoutHeaderLeavesAvailable, frameLayoutHeaderUpComingHoliday, frameLayoutHeaderAttendanceThisWeek, frameLayoutHeaderWorkTask;
    private FloatingActionButton fabSalaryList;


    public WorkFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_work, container, false);

        String data[] = {"64000", "3200", "2800", "2000", "16496", "3452", "6400", "9280", "7680", "400", "6400", "2000", "10000", "Salary received last month was "};
        String current_data[] = {"32000", "1600", "1400", "1000", "8248", "1726", "3200", "4640", "3840", "200", "3200", "1000", "5000", "Salary expected month is "};

        Bundle bundle_current = new Bundle();
        bundle_current.putStringArray("data", current_data);
        singleSalaryThisMonth = new SingleSalaryFragment();
        singleSalaryThisMonth.setArguments(bundle_current);

        Bundle bundle = new Bundle();
        bundle.putStringArray("data", data);
        singleSalaryExpected = new SingleSalaryFragment();
        singleSalaryExpected.setArguments(bundle);

        cardViewDaysTillNextSalary = (CardView) view.findViewById(R.id.cardViewDaysTillNextSalary);
        cardViewDaysTillNextSalary.setBackgroundColor(ContextCompat.getColor(getActivity(), R.color.ColorCardBackground));

        cardViewLeavesAvailable = (CardView) view.findViewById(R.id.cardViewLeavesAvailable);
        cardViewLeavesAvailable.setBackgroundColor(ContextCompat.getColor(getActivity(), R.color.ColorCardBackground));

        cardViewUpComingHoliday = (CardView) view.findViewById(R.id.cardViewUpComingHoliday);
        cardViewUpComingHoliday.setBackgroundColor(ContextCompat.getColor(getActivity(), R.color.ColorCardBackground));

        cardViewAttendanceThisWeek = (CardView) view.findViewById(R.id.cardViewAttendanceThisWeek);
        cardViewAttendanceThisWeek.setBackgroundColor(ContextCompat.getColor(getActivity(), R.color.ColorCardBackground));

        cardViewWorkTask = (CardView) view.findViewById(R.id.cardViewWorkTask);
        cardViewWorkTask.setBackgroundColor(ContextCompat.getColor(getActivity(), R.color.ColorCardBackground));

        frameLayoutHeaderDaysTillNextSalary = (FrameLayout) view.findViewById(R.id.frameLayoutHeaderDaysTillNextSalary);
        frameLayoutHeaderDaysTillNextSalary.setBackgroundColor(ContextCompat.getColor(getActivity(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        frameLayoutHeaderLeavesAvailable = (FrameLayout) view.findViewById(R.id.frameLayoutHeaderLeavesAvailable);
        frameLayoutHeaderLeavesAvailable.setBackgroundColor(ContextCompat.getColor(getActivity(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        frameLayoutHeaderUpComingHoliday = (FrameLayout) view.findViewById(R.id.frameLayoutHeaderUpComingHoliday);
        frameLayoutHeaderUpComingHoliday.setBackgroundColor(ContextCompat.getColor(getActivity(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        frameLayoutHeaderAttendanceThisWeek = (FrameLayout) view.findViewById(R.id.frameLayoutHeaderAttendanceThisWeek);
        frameLayoutHeaderAttendanceThisWeek.setBackgroundColor(ContextCompat.getColor(getActivity(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        frameLayoutHeaderWorkTask = (FrameLayout) view.findViewById(R.id.frameLayoutHeaderWorkTask);
        frameLayoutHeaderWorkTask.setBackgroundColor(ContextCompat.getColor(getActivity(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        fabSalaryList = (FloatingActionButton) view.findViewById(R.id.fab_salary_list);
        fabSalaryList.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), SalaryListActivity.class);
                view.getContext().startActivity(launchNewIntent);
            }
        });


        this.getFragmentManager().beginTransaction()
                .replace(R.id.container_work_1, singleSalaryThisMonth, "Salary_this_month")
                .addToBackStack(null)
                .commit();

        this.getFragmentManager().beginTransaction()
                .replace(R.id.container_work_2, singleSalaryExpected, "Salary_expected_next_month")
                .addToBackStack(null)
                .commit();


        buttonApplyForLeave = (Button) view.findViewById(R.id.buttonApplyForLeave);
        buttonApplyForLeave.setBackgroundColor(ContextCompat.getColor(getActivity(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        buttonApplyForLeave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //startActivity(intentApplyForLeave);

            }
        });

        imageViewCircleUpComingHolidays = (ImageView) view.findViewById(R.id.imageViewCircleUpComingHolidays);
        imageViewCircleUpComingHolidays.setBackground(ContextCompat.getDrawable(getActivity(),CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE))); // CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE))

        textViewCircleUpComingHoliday = (TextView) view.findViewById(R.id.textViewCircleUpComingHoliday);
        textViewCircleUpComingHoliday.setBackground(ContextCompat.getDrawable(getActivity(),CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        return view;
    }

}
