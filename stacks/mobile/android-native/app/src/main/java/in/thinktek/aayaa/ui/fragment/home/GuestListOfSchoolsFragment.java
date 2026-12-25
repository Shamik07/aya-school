package in.thinktek.aayaa.ui.fragment.home;


import static android.app.Activity.RESULT_OK;
import static in.thinktek.aayaa.tools.AppConstants.COURSE_ID;
import static in.thinktek.aayaa.tools.AppConstants.COURSE_NAME;
import static in.thinktek.aayaa.tools.AppConstants.LOADING_INDICATOR_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.MAP_OF_SCHOOLS_DATABASE_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.STICKY_HEADER_ELEVATION;
import static in.thinktek.aayaa.tools.AppConstants.STREAM_ID;
import static in.thinktek.aayaa.tools.AppConstants.STREAM_NAME;
import static in.thinktek.aayaa.tools.AppConstants.USER_LAT;
import static in.thinktek.aayaa.tools.AppConstants.USER_LON;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;
import static in.thinktek.aayaa.tools.General.isNetworkAvailable;
import static in.thinktek.aayaa.tools.General.isOnline;

import android.app.SearchManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.appcompat.widget.SearchView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.github.clans.fab.FloatingActionMenu;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.wang.avi.AVLoadingIndicatorView;

import eu.davidea.flexibleadapter.common.SmoothScrollLinearLayoutManager;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.adapter.AppFlexibleAdapter;
import in.thinktek.aayaa.service.home.DatabaseGuestListOfSchoolsService;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.ui.activity.list.SelectActivity;
import in.thinktek.aayaa.ui.activity.single.FilterActivity;

/**
 * A simple {@link Fragment} subclass.
 */
public class GuestListOfSchoolsFragment extends Fragment implements View.OnClickListener, SearchView.OnQueryTextListener,
        AppFlexibleAdapter.OnUpdateListener{

    public static final String TAG = GuestListOfSchoolsFragment.class.getSimpleName();

    private AppFlexibleAdapter adapter;
    public SwipeRefreshLayout swipeRefreshLayout;
    RecyclerView recyclerView;
    ImageView imageViewInstruct;
    TextView textViewInstruct;
    RelativeLayout relativeLayoutRootLayout;
    private static final int REQUEST_FILTER_STREAM = 101;
    private static final int REQUEST_FILTER_COURSE = 102;
    private FloatingActionButton fabFilter;
    View layout;
    private String databaseType = "all_nearest";
    private FloatingActionMenu fabMenu;
    private com.github.clans.fab.FloatingActionButton fabShowAll, fabFilterByStream, fabFilterByCourse;
    private AVLoadingIndicatorView avLoadingIndicatorView;
    private ImageView imageViewCurrentFilter;
    private boolean streamSelected = false, courseSelected = false;
    private boolean isFilterActive = false;
    private DatabaseGuestListOfSchoolsService databaseGuestListOfSchoolsService;

    private SearchView searchView;
    public Snackbar snackbar;
    View coordinatorLayout;

    public GuestListOfSchoolsFragment() {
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
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        databaseGuestListOfSchoolsService = new DatabaseGuestListOfSchoolsService();

        layout = inflater.inflate(R.layout.fragment_template_4, container, false);
        Log.d("FragmentLifecycleTest", "onCreateView of fragment " + TAG);
        relativeLayoutRootLayout = layout.findViewById(R.id.root_layout_fragment_template_1);
        relativeLayoutRootLayout.setBackgroundColor(ContextCompat.getColor(getActivity(),
                ColorProvider.ColorBackground()));

        imageViewCurrentFilter = layout.findViewById(R.id.image_view_current_filter);
        avLoadingIndicatorView = layout.findViewById(R.id.avi_loading);
        coordinatorLayout = getActivity().findViewById(android.R.id.content);

        recyclerView = layout.findViewById(R.id.recycler_view);
        adapter = new AppFlexibleAdapter(databaseGuestListOfSchoolsService.getDatabaseList(), getActivity());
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

        fabMenu = layout.findViewById(R.id.fab_menu);
        fabFilter = layout.findViewById(R.id.fab_filter);
        fabFilter.show();

        fabShowAll = layout.findViewById(R.id.fab_button_1);
        fabShowAll.setColorNormal(ContextCompat.getColor(getActivity(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        fabShowAll.setColorPressed(ContextCompat.getColor(getActivity(), ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabShowAll.setImageResource(R.drawable.ic_all_out_white_24dp);
        fabShowAll.setLabelText("Show all");
        fabShowAll.setPressed(true);
        fabShowAll.setOnClickListener(this);

        fabFilterByStream = layout.findViewById(R.id.fab_button_2);
        fabFilterByStream.setColorNormal(ContextCompat.getColor(getActivity(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        fabFilterByStream.setColorPressed(ContextCompat.getColor(getActivity(), ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabFilterByStream.setImageResource(R.drawable.ic_grid_on_white_24dp);
        fabFilterByStream.setLabelText("Filter by stream");
        fabFilterByStream.setPressed(false);
        fabFilterByStream.setOnClickListener(this);

        fabFilterByCourse = layout.findViewById(R.id.fab_button_3);
        fabFilterByCourse.setColorNormal(ContextCompat.getColor(getActivity(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        fabFilterByCourse.setColorPressed(ContextCompat.getColor(getActivity(), ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabFilterByCourse.setImageResource(R.drawable.ic_gradient_white_24dp);
        fabFilterByCourse.setLabelText("Filter by course");
        fabFilterByCourse.setPressed(false);
        fabFilterByCourse.setOnClickListener(this);

        fabFilter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                isFilterActive = true;
                fabFilter.hide();
                fabMenu.open(true);
                fabMenu.setVisibility(View.VISIBLE);
                fabMenu.performClick();
            }
        });

        fabMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (isFilterActive) {
                    fabFilter.hide();
                    fabMenu.setVisibility(View.VISIBLE);
                    isFilterActive = false;
                } else {
                    fabFilter.show();
                    fabMenu.setVisibility(View.GONE);
                    isFilterActive = true;
                }
            }
        });

        recyclerView.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                if (isFilterActive) {
                } else {
                    if (fabMenu.isOpened()) {
                        fabMenu.close(true);
                    }
                    fabFilter.show();
                    fabMenu.setVisibility(View.GONE);
                    isFilterActive = true;
                }
                return false;
            }
        });

        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                checkMapDatabaseType();
                initializeRecyclerView(swipeRefreshLayout, true, avLoadingIndicatorView);
            }
        });

        checkMapDatabaseType();

        adapter.expandItemsAtStartUp()
                .setAutoCollapseOnExpand(true)
                .setMinCollapsibleLevel(1)
                .setAutoScrollOnExpand(true)
                .setAnimateToLimit(Integer.MAX_VALUE)
                .setNotifyMoveOfFilteredItems(true)
                .setNotifyChangeOfUnfilteredItems(true)
                .setAnimationOnReverseScrolling(true);

        recyclerView.setAdapter(adapter);
        recyclerView.setHasFixedSize(false);
        recyclerView.setLayoutManager(createNewLinearLayoutManager());
        adapter.setLongPressDragEnabled(false);
        adapter.setDisplayHeadersAtStartUp(true);
        adapter.setStickyHeaders(true);
        adapter.setStickyHeaderElevation(STICKY_HEADER_ELEVATION);

        initializeRecyclerView(swipeRefreshLayout, false, avLoadingIndicatorView);
        return layout;
    }

    @SuppressWarnings({"ConstantConditions", "NullableProblems"})
    private void initializeRecyclerView(SwipeRefreshLayout swipeRefreshLayout, Boolean updateDatabase, AVLoadingIndicatorView avLoadingIndicatorView) {
        if (isNetworkAvailable(getActivity())) {
            if (isOnline()) {
                databaseGuestListOfSchoolsService.createGuestListOfSchoolsDatabase(swipeRefreshLayout, databaseType, updateDatabase, getActivity(),
                        adapter, coordinatorLayout, textViewInstruct, imageViewInstruct, true,
                        avLoadingIndicatorView);
            } else {
                databaseGuestListOfSchoolsService.createGuestListOfSchoolsDatabase(swipeRefreshLayout, databaseType, updateDatabase, getActivity(),
                        adapter, coordinatorLayout, textViewInstruct, imageViewInstruct, false,
                        avLoadingIndicatorView);
                noInternetError();
            }
        } else {
            databaseGuestListOfSchoolsService.createGuestListOfSchoolsDatabase(swipeRefreshLayout, databaseType, updateDatabase, getActivity(),
                    adapter, coordinatorLayout, textViewInstruct, imageViewInstruct, false,
                    avLoadingIndicatorView);
            noInternetError();
        }
    }

    public void noInternetError() {
        setSnackbar("Please check your internet connection", "alert");
    }

    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        super.onCreateOptionsMenu(menu, inflater);
        Log.v(TAG, "onCreateOptionsMenu called!");
        inflater.inflate(R.menu.menu_just_search_white, menu);
        //Associate searchable configuration with the SearchView
        SearchManager searchManager = (SearchManager) getActivity().getSystemService(Context.SEARCH_SERVICE);
        MenuItem searchItem = menu.findItem(R.id.action_search);
        searchView = (SearchView) searchItem.getActionView();
        searchView.setInputType(InputType.TYPE_TEXT_VARIATION_FILTER);
        searchView.setImeOptions(EditorInfo.IME_ACTION_DONE | EditorInfo.IME_FLAG_NO_FULLSCREEN);
        searchView.setQueryHint(getString(R.string.action_search));
        if (searchManager != null) {
            searchView.setSearchableInfo(searchManager.getSearchableInfo(getActivity().getComponentName()));
        }
        searchView.setOnQueryTextListener(this);

        EditText searchEditText = searchView.findViewById(androidx.appcompat.R.id.search_src_text);
        searchEditText.setHintTextColor(ContextCompat.getColor(searchEditText.getContext(), ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        searchEditText.setTypeface(mTypefaceHeading);
        searchEditText.setTextColor(ContextCompat.getColor(searchEditText.getContext(), ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));
        searchEditText.setHint("Search ..");
    }

    @Override
    public void onPrepareOptionsMenu(Menu menu) {
        if (searchView != null) {
            if (adapter != null) {
                if (!adapter.hasFilter()) {
                    Log.d(TAG, "onPrepareOptionsMenu Clearing SearchView!");
                    searchView.setIconified(true);
                } else {
                    menu.findItem(R.id.action_search).expandActionView();
                    searchView.setQuery(adapter.getFilter(String.class), false);
                    searchView.clearFocus();//Optionally the keyboard can be closed
                }
            }
        }
        super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void setUserVisibleHint(boolean isVisibleToUser) {
        super.setUserVisibleHint(isVisibleToUser);
        if (isVisibleToUser) {
            Log.d(TAG, "Fragment is visible.");
            if (adapter.getItemCount() == 0) {
                if(USER_LAT == 0 && USER_LON == 0){
                    /*Do nothing*/
                    Log.d(TAG, "Fragment is visible. USER_LAT USER_LON is 0");
                }else{
                    Log.d(TAG, "Fragment is visible. USER_LAT USER_LON is > 0");
                    initializeRecyclerView(swipeRefreshLayout, true, avLoadingIndicatorView);
                }
            }
        } else {
            Log.d(TAG, "Fragment is not visible.");
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        initializeRecyclerView(swipeRefreshLayout, false, avLoadingIndicatorView);
        Log.d(TAG, "onResume of fragment ");

        if (getView() == null) {
            return;
        }
        getView().setFocusableInTouchMode(true);
        getView().requestFocus();
        getView().setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if (event.getAction() == KeyEvent.ACTION_UP && keyCode == KeyEvent.KEYCODE_BACK) {
                    // handle back button's click listener
                    if (searchView != null && !searchView.isIconified()) {
                        searchView.setIconified(true);
                        return true;
                    } else {
                        return true;
                    }
                }
                return false;
            }
        });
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

    public void freeMemory() {
        System.runFinalization();
        Runtime.getRuntime().gc();
        System.gc();
    }

    private void unbindDrawables(View view) {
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

    @Override
    public boolean onQueryTextSubmit(String query) {
        Log.v(TAG, "onQueryTextSubmit called!");
        return onQueryTextChange(query);
    }

    @Override
    public boolean onQueryTextChange(String newText) {
        if (adapter.hasNewFilter(newText)) {
            Log.d(TAG, "onQueryTextChange newText: " + newText);
            adapter.setFilter(newText);
            adapter.filterItems(0L);
            adapter.notifyDataSetChanged();
            setSnackbar(String.valueOf(adapter.getItemCount())
                    + " search results found", "info");
        }
        swipeRefreshLayout.setEnabled(!adapter.hasFilter());
        return false;
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        Log.d(TAG, "onActivityResult");
        if (resultCode == RESULT_OK) {
            switch (requestCode) {
                // Check for the integer request code originally supplied to startResolutionForResult().
                // If OK selected, then update user location, else if no button selected use default
                // location.

                case REQUEST_FILTER_STREAM: {
                    streamSelected = true;
                    STREAM_ID = data.getIntExtra("select_id", 0);
                    STREAM_NAME = data.getStringExtra("select_title");
                    setSnackbar("Showing " + STREAM_NAME + " stream related schools and institutes", "info");
                    initializeRecyclerView(swipeRefreshLayout, false, avLoadingIndicatorView);
                }
                break;

                case REQUEST_FILTER_COURSE: {
                    courseSelected = true;
                    COURSE_ID = data.getIntExtra("select_id", 0);
                    COURSE_NAME = data.getStringExtra("select_title");
                    setSnackbar("Showing " + COURSE_NAME + " course related schools and institutes", "info");
                    initializeRecyclerView(swipeRefreshLayout, false, avLoadingIndicatorView);
                }
                break;
            }
        } else {
            if (requestCode == REQUEST_FILTER_STREAM) {
                streamSelected = false;
                setSnackbar("Failed to select stream", "alert");
            } else if (requestCode == REQUEST_FILTER_COURSE) {
                courseSelected = false;
                setSnackbar("Failed to select course", "alert");
            }
        }
    }

    @Override
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.fab_button_1: {
                // Show all
                checkMapDatabaseType();
                fabMenu.close(true);
                fabFilter.show();
                fabMenu.setVisibility(View.GONE);
                isFilterActive = false;
                if (MAP_OF_SCHOOLS_DATABASE_TYPE.equalsIgnoreCase("all_nearest")) {
                    /*Do nothing*/
                } else {
                    MAP_OF_SCHOOLS_DATABASE_TYPE = "all_nearest";
                    checkMapDatabaseType();
                    initializeRecyclerView(swipeRefreshLayout, false, avLoadingIndicatorView);
                }
                setSnackbar("Showing all schools and institutes", "info");
            }
            break;

            case R.id.fab_button_2: {
                // Filter by stream
                checkMapDatabaseType();
                fabMenu.close(true);
                fabFilter.show();
                fabMenu.setVisibility(View.GONE);
                isFilterActive = false;
                if (MAP_OF_SCHOOLS_DATABASE_TYPE.equalsIgnoreCase("stream_nearest")) {
                    /*Do nothing*/
                } else {
                    MAP_OF_SCHOOLS_DATABASE_TYPE = "stream_nearest";
                }

                Intent intent = new Intent(view.getContext(), SelectActivity.class);
                intent.putExtra("activity_title", "Select stream");
                intent.putExtra("select", "stream");
                intent.putExtra("type", "all");
                intent.putExtra("id", 0);
                startActivityForResult(intent, REQUEST_FILTER_STREAM);
                Log.d(TAG, "FAB fab_button_2 Clicked");
            }
            break;

            case R.id.fab_button_3: {
                // Filter by course
                checkMapDatabaseType();
                fabMenu.close(true);
                fabFilter.show();
                fabMenu.setVisibility(View.GONE);
                isFilterActive = false;
                if (MAP_OF_SCHOOLS_DATABASE_TYPE.equalsIgnoreCase("course_nearest")) {
                    /*Do nothing*/
                } else {
                    MAP_OF_SCHOOLS_DATABASE_TYPE = "course_nearest";
                }

                Intent intent = new Intent(getActivity(), FilterActivity.class);
                startActivityForResult(intent, REQUEST_FILTER_COURSE);
                Log.d(TAG, "FAB fab_button_3 Clicked");
            }
            break;
        }
    }

    private void checkMapDatabaseType() {
        switch (MAP_OF_SCHOOLS_DATABASE_TYPE) {
            case "map_all_nearest":
            case "vacancy_map_all_nearest":
            case "vacancy_map_my_subjects_nearest": {
                databaseType = "all_nearest";
                if (layout != null) {
                    imageViewCurrentFilter.setImageResource(R.mipmap.map_marker_all);
                    fabShowAll.setPressed(true);
                    fabFilterByCourse.setPressed(false);
                    fabFilterByStream.setPressed(false);
                }
            }
            break;

            case "map_stream_nearest":
            case "vacancy_map_stream_nearest": {
                databaseType = "stream_nearest";
                if (layout != null) {
                    imageViewCurrentFilter.setImageResource(R.mipmap.map_marker_filter_by_stream);
                    fabShowAll.setPressed(false);
                    fabFilterByCourse.setPressed(false);
                    fabFilterByStream.setPressed(true);
                }
            }
            break;

            case "map_course_nearest":
            case "vacancy_map_course_nearest": {
                databaseType = "course_nearest";
                if (layout != null) {
                    imageViewCurrentFilter.setImageResource(R.mipmap.map_marker_filter_by_course);
                    fabShowAll.setPressed(false);
                    fabFilterByStream.setPressed(false);
                    fabFilterByCourse.setPressed(true);
                }
            }
            break;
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

    @Override
    public void onUpdateEmptyView(int size) {
    }
}
