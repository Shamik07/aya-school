package in.thinktek.aayaa.ui.fragment.schoolUsers;


import static in.thinktek.aayaa.tools.AppConstants.LOADING_INDICATOR_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.STICKY_HEADER_ELEVATION;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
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

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.wang.avi.AVLoadingIndicatorView;

import eu.davidea.flexibleadapter.common.SmoothScrollLinearLayoutManager;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.adapter.AppFlexibleAdapter;
import in.thinktek.aayaa.service.schoolUsers.DatabaseSchoolUsersStudentsService;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.ui.activity.createEditView.manageUsers.CreateEditViewManageUsersStudentActivity;
import in.thinktek.aayaa.ui.activity.list.SetStudentSubjectEvaluationActivity;

/**
 * A simple {@link Fragment} subclass.
 */
public class SchoolUsersStudentsFragment extends Fragment implements SearchView.OnQueryTextListener,
        AppFlexibleAdapter.OnUpdateListener{

    public static final String TAG = SchoolUsersStudentsFragment.class.getSimpleName();

    private AppFlexibleAdapter adapter;
    public SwipeRefreshLayout swipeRefreshLayout;
    RecyclerView recyclerView;
    ImageView imageViewInstruct;
    TextView textViewInstruct;
    RelativeLayout relativeLayoutRootLayout;
    FloatingActionButton fab,fabStudentEvaluation;
    View layout;
    private AVLoadingIndicatorView avLoadingIndicatorView;
    private SearchView searchView;
    String sendTo;

    private DatabaseSchoolUsersStudentsService databaseSchoolUsersStudentsService;
    public Snackbar snackbar;
    View coordinatorLayout;

    public static SchoolUsersStudentsFragment newInstance(String sendTo) {
        Bundle bundle = new Bundle();
        bundle.putString("send_to", sendTo);
        SchoolUsersStudentsFragment fragment = new SchoolUsersStudentsFragment();
        fragment.setArguments(bundle);
        return fragment;
    }

    private void readBundle(Bundle bundle) {
        if (bundle != null) {
            sendTo = bundle.getString("send_to");
        }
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
        Log.d(TAG, "onActivityCreated of fragment ");
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        databaseSchoolUsersStudentsService = new DatabaseSchoolUsersStudentsService();

        layout = inflater.inflate(R.layout.fragment_template_5, container, false);
        Log.d("FragmentLifecycleTest", "onCreateView of fragment "+TAG);

        relativeLayoutRootLayout = layout.findViewById(R.id.root_layout_fragment_template_2);
        relativeLayoutRootLayout.setBackgroundColor(ContextCompat.getColor(getActivity(), ColorProvider.ColorBackground()));

        avLoadingIndicatorView = layout.findViewById(R.id.avi_loading);
        coordinatorLayout = getActivity().findViewById(android.R.id.content);

        recyclerView = layout.findViewById(R.id.recycler_view);
        adapter = new AppFlexibleAdapter(databaseSchoolUsersStudentsService.getDatabaseList(), getActivity());
        swipeRefreshLayout = layout.findViewById(R.id.swipe_refresh_layout);
        textViewInstruct = layout.findViewById(R.id.text_view_instruct);
        imageViewInstruct = layout.findViewById(R.id.image_view_instruct);

        swipeRefreshLayout.setDistanceToTriggerSync(390);
        swipeRefreshLayout.setEnabled(true);
        swipeRefreshLayout.setProgressBackgroundColorSchemeResource(
                ColorProvider.ColorSwipeRefreshBackground());
        swipeRefreshLayout.setColorSchemeResources(
                android.R.color.holo_purple, android.R.color.holo_blue_light,
                android.R.color.holo_green_light, android.R.color.holo_orange_light);

        textViewInstruct.setVisibility(View.VISIBLE);
        imageViewInstruct.setVisibility(View.GONE);

        avLoadingIndicatorView.setIndicator(LOADING_INDICATOR_TYPE);
        avLoadingIndicatorView.setVisibility(View.VISIBLE);
        avLoadingIndicatorView.show();
        avLoadingIndicatorView.setIndicatorColor(ContextCompat.getColor(avLoadingIndicatorView.getContext(),
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));

        readBundle(getArguments());

        fab = layout.findViewById(R.id.fab_button_1);
        fab.setSize(FloatingActionButton.SIZE_MINI);
        fab.setImageResource(R.drawable.ic_add_white_24dp);
        fab.setBackgroundColor(ContextCompat.getColor(getActivity(), ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        if(sendTo.equalsIgnoreCase("CreateEditViewManageUsersStudentActivity")){
            fab.show();
        }else{
            fab.hide();
        }

        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(view.getContext(), CreateEditViewManageUsersStudentActivity.class);
                intent.putExtra("type","create");
                getActivity().overridePendingTransition(R.anim.open_next, R.anim.close_main);
                startActivity(intent);
            }
        });

        fabStudentEvaluation = layout.findViewById(R.id.fab_button_2);
        fabStudentEvaluation.setSize(FloatingActionButton.SIZE_MINI);
        fabStudentEvaluation.setImageResource(R.drawable.ic_review_white_24dp);
        fabStudentEvaluation.setBackgroundColor(ContextCompat.getColor(getActivity(),
                R.color.MainColorPrimary));

        if(sendTo.equalsIgnoreCase("EvaluateDetailsActivity")){
            if(USER_ACCOUNT_TYPE.equalsIgnoreCase("schooladmin")){
                fabStudentEvaluation.show();
            }else if(USER_ACCOUNT_TYPE.equalsIgnoreCase("teacher")){
                fabStudentEvaluation.show();
            } else{
                fabStudentEvaluation.hide();
            }
        }else{
            fabStudentEvaluation.hide();
        }

        fabStudentEvaluation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(view.getContext(), SetStudentSubjectEvaluationActivity.class);
                getActivity().overridePendingTransition(R.anim.open_next, R.anim.close_main);
                startActivity(intent);
            }
        });

        /*fabDownloadStudentsList = (com.github.clans.fab.FloatingActionButton) layout.findViewById(R.id.fab_report);
        fabDownloadStudentsList.setColorNormal(ContextCompat.getColor(getActivity(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        fabDownloadStudentsList.setColorPressed(ContextCompat.getColor(getActivity(), ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabDownloadStudentsList.setImageResource(R.drawable.ic_file_download_white_24dp);
        fabDownloadStudentsList.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                *//*
                String url = URL_API + CARMEL_SA_STUDENT; // "http://52.29.164.171/Aayaa/public/api/plan";

                request = new InputStreamVolleyRequest(Request.Method.GET, url, ManageUsersTrusteeFragment.this, ManageUsersTrusteeFragment.this, null);
                RequestQueue mRequestQueue = Volley.newRequestQueue(MyApplication.getAppContext(),
                        new HurlStack());
                mRequestQueue.add(request);
                *//*
                String url = URL_API + STUDENT_DOWNLOAD_LIST_OF_SCHOOL_STUDENTS;
                Uri uri = Uri.parse(url+"/"+String.valueOf(SCHOOL_ID));
                // create an intent builder
                CustomTabsIntent.Builder intentBuilder = new CustomTabsIntent.Builder();
                // Begin customizing
                // set toolbar colors
                intentBuilder.setToolbarColor(ContextCompat.getColor(view.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                intentBuilder.setSecondaryToolbarColor(ContextCompat.getColor(view.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                // set start and exit animations
                intentBuilder.setStartAnimations(view.getContext(), android.R.anim.slide_out_right, android.R.anim.slide_in_left);
                intentBuilder.setExitAnimations(view.getContext(), android.R.anim.slide_in_left,
                        android.R.anim.slide_out_right);

                // build custom tabs intent
                CustomTabsIntent customTabsIntent = intentBuilder.build();

                // launch the url
                customTabsIntent.launchUrl(view.getContext(), uri);
            }
        });*/

        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                initializeRecyclerView(swipeRefreshLayout,true,avLoadingIndicatorView);
            }
        });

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

        if(recyclerView != null && recyclerView.getAdapter() != null){
            adapter.setLongPressDragEnabled(false);
            adapter.setDisplayHeadersAtStartUp(true);
            adapter.setStickyHeaders(true);
            adapter.setStickyHeaderElevation(STICKY_HEADER_ELEVATION);
        }

        initializeRecyclerView(swipeRefreshLayout,false,avLoadingIndicatorView);
        return layout;
    }

    @SuppressWarnings({"ConstantConditions", "NullableProblems"})
    private void initializeRecyclerView(SwipeRefreshLayout swipeRefreshLayout,Boolean updateDatabase,AVLoadingIndicatorView avLoadingIndicatorView) {
        if (isNetworkAvailable(getActivity())) {
            if (isOnline()) {
                databaseSchoolUsersStudentsService.createSchoolUsersStudentsDatabase(swipeRefreshLayout,updateDatabase,getActivity(),
                        adapter,coordinatorLayout,textViewInstruct,
                        imageViewInstruct,true,avLoadingIndicatorView,sendTo);
            } else {
                databaseSchoolUsersStudentsService.createSchoolUsersStudentsDatabase(swipeRefreshLayout,updateDatabase,getActivity(),
                        adapter,coordinatorLayout,textViewInstruct,
                        imageViewInstruct,false,avLoadingIndicatorView,sendTo);
                noInternetError();
            }
        } else {
            databaseSchoolUsersStudentsService.createSchoolUsersStudentsDatabase(swipeRefreshLayout,updateDatabase,getActivity(),
                    adapter,coordinatorLayout,textViewInstruct,
                    imageViewInstruct,false,avLoadingIndicatorView,sendTo);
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
            if(adapter != null){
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
    public void onResume() {
        super.onResume();
        initializeRecyclerView(swipeRefreshLayout, false,avLoadingIndicatorView);
        Log.d(TAG, "onResume of fragment ");

        if(getView() == null){
            return;
        }
        getView().setFocusableInTouchMode(true);
        getView().requestFocus();
        getView().setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if (event.getAction() == KeyEvent.ACTION_UP && keyCode == KeyEvent.KEYCODE_BACK){
                    // handle back button's click listener
                    if (searchView != null && !searchView.isIconified()) {
                        searchView.setIconified(true);
                        return true;
                    }else{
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
