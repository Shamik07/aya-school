package in.thinktek.aayaa.ui.fragment.social;


import static in.thinktek.aayaa.tools.AppConstants.IS_CLASS_TEACHER;
import static in.thinktek.aayaa.tools.AppConstants.LOADING_INDICATOR_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.STICKY_HEADER_ELEVATION;
import static in.thinktek.aayaa.tools.AppConstants.STUDENT_CAN_REVIEW_NEWS;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;
import static in.thinktek.aayaa.tools.General.isNetworkAvailable;
import static in.thinktek.aayaa.tools.General.isOnline;

import android.app.SearchManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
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
import in.thinktek.aayaa.service.social.DatabaseNewsViewService;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.ui.activity.list.social.NewsFavArticlesActivity;
import in.thinktek.aayaa.ui.activity.list.social.NewsReviewArticlesActivity;
import in.thinktek.aayaa.ui.activity.list.social.NewsYourArticlesActivity;

/**
 * A simple {@link Fragment} subclass.
 */
public class NewsSchoolNewsViewFragment extends Fragment implements SearchView.OnQueryTextListener,
        AppFlexibleAdapter.OnUpdateListener{

    public static final String TAG = NewsSchoolNewsViewFragment.class.getSimpleName();

    private AppFlexibleAdapter adapter;
    public SwipeRefreshLayout swipeRefreshLayout;
    RecyclerView recyclerView;
    ImageView imageViewInstruct;
    TextView textViewInstruct;
    String newsType = "school";
    View layout;
    FloatingActionButton fabFav,fabMy,fabReview;
    RelativeLayout relativeLayoutRootLayout;
    private AVLoadingIndicatorView avLoadingIndicatorView;
    private SearchView searchView;

    private DatabaseNewsViewService databaseNewsViewService;
    public Snackbar snackbar;
    View coordinatorLayout;

    public NewsSchoolNewsViewFragment() {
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
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        databaseNewsViewService = new DatabaseNewsViewService();

        layout = inflater.inflate(R.layout.fragment_template_7, container, false);
        Log.d(TAG, "onCreateView of fragment ");

        relativeLayoutRootLayout = layout.findViewById(R.id.root_layout_fragment_template_7);
        relativeLayoutRootLayout.setBackgroundColor(ContextCompat.getColor(getActivity(), ColorProvider.ColorBackground()));

        avLoadingIndicatorView = layout.findViewById(R.id.avi_loading);
        coordinatorLayout = getActivity().findViewById(android.R.id.content);

        recyclerView = layout.findViewById(R.id.recycler_view);
        adapter = new AppFlexibleAdapter(databaseNewsViewService.getDatabaseList(), getActivity());
        swipeRefreshLayout = layout.findViewById(R.id.swipe_refresh_layout);
        textViewInstruct = layout.findViewById(R.id.text_view_instruct);
        imageViewInstruct = layout.findViewById(R.id.image_view_instruct);

        textViewInstruct.setVisibility(View.VISIBLE);
        imageViewInstruct.setVisibility(View.GONE);

        swipeRefreshLayout.setDistanceToTriggerSync(390);
        swipeRefreshLayout.setEnabled(true);
        swipeRefreshLayout.setProgressBackgroundColorSchemeResource(
                ColorProvider.ColorSwipeRefreshBackground());
        swipeRefreshLayout.setColorSchemeResources(
                android.R.color.holo_purple, android.R.color.holo_blue_light,
                android.R.color.holo_green_light, android.R.color.holo_orange_light);

        avLoadingIndicatorView.setIndicator(LOADING_INDICATOR_TYPE);
        avLoadingIndicatorView.setVisibility(View.VISIBLE);
        avLoadingIndicatorView.show();
        avLoadingIndicatorView.setIndicatorColor(ContextCompat.getColor(avLoadingIndicatorView.getContext(),
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));

        fabFav = layout.findViewById(R.id.fab_fav);
        fabFav.setImageResource(R.drawable.ic_fav_white_24dp);
        fabFav.setBackgroundColor(ContextCompat.getColor(getActivity(),
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabFav.setSize(FloatingActionButton.SIZE_MINI);

        fabMy = layout.findViewById(R.id.fab_my);
        fabMy.setImageResource(R.drawable.ic_face_white_24dp);
        fabMy.setBackgroundColor(ContextCompat.getColor(getActivity(),
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabMy.setSize(FloatingActionButton.SIZE_MINI);

        fabReview = layout.findViewById(R.id.fab_review);
        fabReview.setImageResource(R.drawable.ic_review_white_24dp);
        fabReview.setBackgroundColor(ContextCompat.getColor(getActivity(),
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabReview.setSize(FloatingActionButton.SIZE_MINI);

        fabMy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SharedPreferences sharedPreferences = view.getContext().getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
                int hasNews = sharedPreferences.getInt("user_has_news", 0);
                if(hasNews > 0){
                    Intent intent = new Intent(getActivity(), NewsYourArticlesActivity.class);
                    intent.putExtra("type","create");
                    getActivity().overridePendingTransition(R.anim.open_next, R.anim.close_main);
                    startActivity(intent);
                }else{
                    setSnackbar("Your institute has not activated this feature yet !", "warning");
                }
            }
        });

        fabReview.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SharedPreferences sharedPreferences = view.getContext().getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
                int hasNews = sharedPreferences.getInt("user_has_news", 0);
                if(hasNews > 0){
                    Intent intent = new Intent(getActivity(), NewsReviewArticlesActivity.class);
                    getActivity().overridePendingTransition(R.anim.open_next, R.anim.close_main);
                    startActivity(intent);
                }else{
                    setSnackbar("Your institute has not activated this feature yet !", "warning");
                }
            }
        });

        fabFav.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SharedPreferences sharedPreferences = view.getContext().getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
                int hasNews = sharedPreferences.getInt("user_has_news", 0);
                if(hasNews > 0){
                    Intent intent = new Intent(getActivity(), NewsFavArticlesActivity.class);
                    getActivity().overridePendingTransition(R.anim.open_next, R.anim.close_main);
                    startActivity(intent);
                }else{
                    setSnackbar("Your institute has not activated this feature yet !", "warning");
                }
            }
        });

        switch (USER_ACCOUNT_TYPE.toLowerCase()) {
            case "student":{
                fabMy.show();
                fabFav.show();
                if(STUDENT_CAN_REVIEW_NEWS > 0){
                    fabReview.show();
                }else{
                    fabReview.show();
                }
            }break;

            case "teacher":{
                fabFav.show();
                fabMy.hide();
                if(IS_CLASS_TEACHER){
                    fabReview.show();
                }else{
                    fabReview.hide();
                }
            }break;

            case "guardian":{
                fabMy.show();
                fabFav.show();
                fabReview.hide();
            }break;

            case "guest":{
                fabMy.hide();
                fabReview.hide();
                fabFav.hide();
            }break;

            case "staff":
            case "principal":
            case "exstudent":
            case "schooladmin":
            case "main":
            case "trustee": {
                fabFav.show();
                fabReview.hide();
                fabMy.hide();
            }break;
        }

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
        adapter.setLongPressDragEnabled(false);
        adapter.setDisplayHeadersAtStartUp(true);
        adapter.setStickyHeaders(true);
        adapter.setStickyHeaderElevation(STICKY_HEADER_ELEVATION);

        initializeRecyclerView(swipeRefreshLayout,false,avLoadingIndicatorView);
        return layout;
    }

    @SuppressWarnings({"ConstantConditions", "NullableProblems"})
    private void initializeRecyclerView(SwipeRefreshLayout swipeRefreshLayout,Boolean updateDatabase,AVLoadingIndicatorView avLoadingIndicatorView) {
        if (isNetworkAvailable(getActivity())) {
            if (isOnline()) {
                databaseNewsViewService.createNewsViewDatabase(swipeRefreshLayout,updateDatabase,getActivity(),adapter,coordinatorLayout,
                        textViewInstruct,imageViewInstruct,true, newsType,
                        avLoadingIndicatorView);
            } else {
                databaseNewsViewService.createNewsViewDatabase(swipeRefreshLayout,updateDatabase,getActivity(),adapter,coordinatorLayout,
                        textViewInstruct,imageViewInstruct,false, newsType,
                        avLoadingIndicatorView);
                noInternetError();
            }
        } else {
            databaseNewsViewService.createNewsViewDatabase(swipeRefreshLayout,updateDatabase,getActivity(),adapter,coordinatorLayout,
                    textViewInstruct,imageViewInstruct,false, newsType,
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
