package in.thinktek.aayaa.ui.fragment.home;


import static in.thinktek.aayaa.tools.AppConstants.LOADING_INDICATOR_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.USER_NAME;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VIDEO_SERVER;
import static in.thinktek.aayaa.tools.General.isNetworkAvailable;
import static in.thinktek.aayaa.tools.General.isOnline;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.wang.avi.AVLoadingIndicatorView;

import in.thinktek.aayaa.tools.conference.AyaConferenceAdapter;

import java.net.MalformedURLException;
import java.net.URL;

import eu.davidea.flexibleadapter.common.SmoothScrollLinearLayoutManager;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.adapter.AppFlexibleAdapter;
import in.thinktek.aayaa.service.subscription.DatabaseSchoolAdminOverviewService;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.ui.activity.createEditView.UpdateEditViewSchoolActivity;

/**
 * A simple {@link Fragment} subclass.
 */
public class OverviewFragment extends Fragment{

    public static final String TAG = OverviewFragment.class.getSimpleName();

    private AppFlexibleAdapter adapter;
    public SwipeRefreshLayout swipeRefreshLayout;
    RecyclerView recyclerView;
    ImageView imageViewInstruct;
    TextView textViewInstruct;
    RelativeLayout relativeLayoutRootLayout;
    private AVLoadingIndicatorView avLoadingIndicatorView;
    private FloatingActionButton fab;
    View layout;
    public Snackbar snackbar;
    View coordinatorLayout;

    private DatabaseSchoolAdminOverviewService databaseSchoolAdminOverviewService;
    
    public OverviewFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //Contribution for specific action buttons in the Toolbar
        setHasOptionsMenu(true);
        Log.d(TAG, "onCreate of fragment ");
    }

    protected LinearLayoutManager createNewLinearLayoutManager() {
        return new SmoothScrollLinearLayoutManager(getActivity());
    }
    
    
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        Log.d(TAG, "onCreateView of fragment");

        databaseSchoolAdminOverviewService = new DatabaseSchoolAdminOverviewService();

        layout = inflater.inflate(R.layout.fragment_template_overview, container, false);

        relativeLayoutRootLayout = layout.findViewById(R.id.root_layout_fragment_template_2);
        relativeLayoutRootLayout.setBackgroundColor(ContextCompat.getColor(getActivity(),
                ColorProvider.ColorBackground()));

        avLoadingIndicatorView = layout.findViewById(R.id.avi_loading);
        coordinatorLayout = getActivity().findViewById(android.R.id.content);

        recyclerView = layout.findViewById(R.id.recycler_view);
        adapter = new AppFlexibleAdapter(databaseSchoolAdminOverviewService.getDatabaseList(), getActivity());
        swipeRefreshLayout = layout.findViewById(R.id.swipe_refresh_layout);
        textViewInstruct = layout.findViewById(R.id.text_view_instruct);
        imageViewInstruct = layout.findViewById(R.id.image_view_instruct);
        textViewInstruct.setVisibility(View.VISIBLE);
        imageViewInstruct.setVisibility(View.GONE);

        swipeRefreshLayout.setDistanceToTriggerSync(390);
        swipeRefreshLayout.setEnabled(true);
        swipeRefreshLayout.setProgressBackgroundColorSchemeResource(ColorProvider.ColorSwipeRefreshBackground());
        swipeRefreshLayout.setColorSchemeResources(
                android.R.color.holo_purple, android.R.color.holo_blue_light,
                android.R.color.holo_green_light, android.R.color.holo_orange_light);

        avLoadingIndicatorView.setVisibility(View.VISIBLE);
        avLoadingIndicatorView.setIndicator(LOADING_INDICATOR_TYPE);
        avLoadingIndicatorView.show();
        avLoadingIndicatorView.setIndicatorColor(ContextCompat.getColor(avLoadingIndicatorView.getContext(),
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));

        fab = layout.findViewById(R.id.fab_button_1);
        fab.setSize(FloatingActionButton.SIZE_MINI);
        fab.setImageResource(R.drawable.ic_settings_white_24dp);
        fab.setBackgroundColor(ContextCompat.getColor(getActivity(), ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        if(USER_ACCOUNT_TYPE.equalsIgnoreCase("SchoolAdmin")){
            fab.show();
        }else{
            fab.hide();
        }

        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(view.getContext(), UpdateEditViewSchoolActivity.class);
                getActivity().overridePendingTransition(R.anim.open_next, R.anim.close_main);
                startActivity(intent);

                /*Intent intent = new Intent(view.getContext(), VideoCallActivity.class);
                getActivity().overridePendingTransition(R.anim.open_next, R.anim.close_main);
                startActivity(intent);*/

                //jitsiTest(view.getContext());
            }
        });

        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                initializeRecyclerView(swipeRefreshLayout,true,avLoadingIndicatorView);
            }
        });

        adapter.expandItemsAtStartUp()
                .setNotifyMoveOfFilteredItems(true)
                .setNotifyChangeOfUnfilteredItems(true);

        recyclerView.setAdapter(adapter);
        recyclerView.setHasFixedSize(false);
        recyclerView.setLayoutManager(createNewLinearLayoutManager());
        adapter.setLongPressDragEnabled(false);

        initializeRecyclerView(swipeRefreshLayout,false,avLoadingIndicatorView);
        return layout;
    }

    private void jitsiTest(Context context) {
        AyaConferenceAdapter.launchConference(context, "TestLecture", USER_NAME);
    }

    @SuppressWarnings({"ConstantConditions", "NullableProblems"})
    private void initializeRecyclerView(SwipeRefreshLayout swipeRefreshLayout,Boolean updateDatabase,AVLoadingIndicatorView avLoadingIndicatorView) {
        if (isNetworkAvailable(getActivity())) {
            if (isOnline()) {
                databaseSchoolAdminOverviewService.createSchoolAdminOverviewDatabase(swipeRefreshLayout,updateDatabase,getActivity(),
                        adapter,coordinatorLayout,textViewInstruct,
                        imageViewInstruct,true,avLoadingIndicatorView);
            } else {
                databaseSchoolAdminOverviewService.createSchoolAdminOverviewDatabase(swipeRefreshLayout,updateDatabase,getActivity(),
                        adapter,coordinatorLayout,textViewInstruct,
                        imageViewInstruct,false,avLoadingIndicatorView);
                noInternetError();
            }
        } else {
            databaseSchoolAdminOverviewService.createSchoolAdminOverviewDatabase(swipeRefreshLayout,updateDatabase,getActivity(),
                    adapter,coordinatorLayout,textViewInstruct,
                    imageViewInstruct,false,avLoadingIndicatorView);
            noInternetError();
        }
    }

    public void noInternetError() {
        setSnackbar("Please check your internet connection", "alert");
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d(TAG, "onResume of fragment ");
    }

    @Override
    public void onPause() {
        super.onPause();
        Log.d(TAG, "onPause of fragment ");
    }

    @Override
    public void onStop() {
        super.onStop();
        Log.d(TAG, "onStop of fragment ");
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        freeMemory();
        Log.d(TAG, "onDestroy of fragment ");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        unbindDrawables(layout);
        recyclerView.setAdapter(null);
        freeMemory();
        Log.d(TAG, "onDestroyView of fragment ");
    }

    @Override
    public void onDetach() {
        super.onDetach();
        Log.d(TAG, "onDetach of fragment ");
    }

    public void freeMemory(){
        System.runFinalization();
        Runtime.getRuntime().gc();
        System.gc();
    }

    private void unbindDrawables(View view)
    {
        if (view != null) {
            if (view.getBackground() != null) {
                view.getBackground().setCallback(null);
            }
            if (view instanceof ViewGroup && !(view instanceof AdapterView)) {
                for (int i = 0; i < ((ViewGroup) view).getChildCount(); i++) {
                    unbindDrawables(((ViewGroup) view).getChildAt(i));
                }
                ((ViewGroup) view).removeAllViews();
            }
        }
    }

    public void setSnackbar(final String message, String type) {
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
}
