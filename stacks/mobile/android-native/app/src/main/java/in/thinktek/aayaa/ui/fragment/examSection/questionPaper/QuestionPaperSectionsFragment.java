package in.thinktek.aayaa.ui.fragment.examSection.questionPaper;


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
import in.thinktek.aayaa.service.examSection.questions.DatabaseQuestionPaperSectionsListService;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.ui.activity.createEditView.examSection.questionBank.CreateEditViewQuestionPaperActivity;
import in.thinktek.aayaa.ui.activity.createEditView.examSection.questionBank.CreateEditViewQuestionPaperSectionActivity;

/**
 * A simple {@link Fragment} subclass.
 */
public class QuestionPaperSectionsFragment extends Fragment implements SearchView.OnQueryTextListener,
        AppFlexibleAdapter.OnUpdateListener{

    public static final String TAG = QuestionPaperSectionsFragment.class.getSimpleName();

    private AppFlexibleAdapter adapter;
    public SwipeRefreshLayout swipeRefreshLayout;
    RecyclerView recyclerView;
    ImageView imageViewInstruct;
    TextView textViewInstruct;
    RelativeLayout relativeLayoutRootLayout;
    View layout;
    private AVLoadingIndicatorView avLoadingIndicatorView;
    private FloatingActionButton fab, fabQuestionPaper;
    private SearchView searchView;
    public Snackbar snackbar;
    View coordinatorLayout;
    private DatabaseQuestionPaperSectionsListService databaseQuestionPaperSectionsListService;

    int isPracticeExam = 0;
    int questionPaperIsSet = 0;
    int selectId = 0;
    int hasOutSideQuestions = 0;

    public static QuestionPaperSectionsFragment newInstance(int isPracticeExam, int selectId,
                                                            int questionPaperIsSet, int hasOutSideQuestions) {
        Bundle bundle = new Bundle();
        bundle.putInt("is_practice_exam", isPracticeExam);
        bundle.putInt("select_id", selectId);
        bundle.putInt("question_paper_is_set", questionPaperIsSet);
        bundle.putInt("has_out_side_questions", hasOutSideQuestions);
        QuestionPaperSectionsFragment fragment = new QuestionPaperSectionsFragment();
        fragment.setArguments(bundle);
        return fragment;
    }

    private void readBundle(Bundle bundle) {
        Log.d(TAG, "readBundle of fragment");
        if (bundle != null) {
            isPracticeExam = bundle.getInt("is_practice_exam");
            selectId = bundle.getInt("select_id");
            questionPaperIsSet = bundle.getInt("question_paper_is_set");
            hasOutSideQuestions = bundle.getInt("has_out_side_questions");
            Log.v(TAG, "is_practice_exam is "+String.valueOf(isPracticeExam));
            Log.v(TAG, "select_id is "+String.valueOf(selectId));
            Log.v(TAG, "question_paper_is_set is "+String.valueOf(questionPaperIsSet));
            Log.v(TAG, "has_out_side_questions is "+String.valueOf(hasOutSideQuestions));
        }else{
            Log.v(TAG, "bundle is null");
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
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        Log.d(TAG, "onCreateView of fragment");
        readBundle(getArguments());

        databaseQuestionPaperSectionsListService = new DatabaseQuestionPaperSectionsListService();

        layout = inflater.inflate(R.layout.fragment_template_5, container, false);

        relativeLayoutRootLayout = layout.findViewById(R.id.root_layout_fragment_template_2);
        relativeLayoutRootLayout.setBackgroundColor(ContextCompat.getColor(getActivity(),
                ColorProvider.ColorBackground()));

        avLoadingIndicatorView = layout.findViewById(R.id.avi_loading);
        coordinatorLayout = getActivity().findViewById(android.R.id.content);

        recyclerView = layout.findViewById(R.id.recycler_view);
        adapter = new AppFlexibleAdapter(databaseQuestionPaperSectionsListService.getDatabaseList(), getActivity());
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


        fabQuestionPaper = layout.findViewById(R.id.fab_button_2);
        fabQuestionPaper.setSize(FloatingActionButton.SIZE_MINI);
        fabQuestionPaper.setImageResource(R.drawable.ic_settings_white_24dp);
        fabQuestionPaper.setBackgroundColor(ContextCompat.getColor(getActivity(),
                R.color.MainColorPrimary));

        fab = layout.findViewById(R.id.fab_button_1);
        fab.setSize(FloatingActionButton.SIZE_MINI);
        fab.setImageResource(R.drawable.ic_add_white_24dp);
        fab.setBackgroundColor(ContextCompat.getColor(getActivity(), ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        if(USER_ACCOUNT_TYPE.equalsIgnoreCase("schooladmin")){
            fabQuestionPaper.show();
            if(questionPaperIsSet > 0){
                fab.hide();
            }else{
                fab.show();
            }
        }else if(USER_ACCOUNT_TYPE.equalsIgnoreCase("teacher")){
            fabQuestionPaper.show();
            if(questionPaperIsSet > 0){
                fab.hide();
            }else{
                fab.show();
            }
        } else{
            fabQuestionPaper.hide();
            fab.hide();
        }

        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(view.getContext(), CreateEditViewQuestionPaperSectionActivity.class);
                intent.putExtra("type","create");
                intent.putExtra("activity_title","Create a section");
                intent.putExtra("is_practice_exam",isPracticeExam);
                intent.putExtra("select_id",selectId);
                getActivity().overridePendingTransition(R.anim.open_next, R.anim.close_main);
                startActivity(intent);
            }
        });

        fabQuestionPaper.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(view.getContext(), CreateEditViewQuestionPaperActivity.class);
                intent.putExtra("type","update");
                intent.putExtra("is_practice_exam",isPracticeExam);
                intent.putExtra("select_id",selectId);
                intent.putExtra("has_out_side_questions",hasOutSideQuestions);
                intent.putExtra("is_creator",1);
                getActivity().overridePendingTransition(R.anim.open_next, R.anim.close_main);
                startActivity(intent);
            }
        });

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
                databaseQuestionPaperSectionsListService.createQuestionPaperSectionsListDatabase(swipeRefreshLayout,updateDatabase,getActivity(),adapter,coordinatorLayout,
                        textViewInstruct,imageViewInstruct,true,
                        avLoadingIndicatorView, isPracticeExam, selectId, questionPaperIsSet);
            } else {
                databaseQuestionPaperSectionsListService.createQuestionPaperSectionsListDatabase(swipeRefreshLayout,updateDatabase,getActivity(),adapter,coordinatorLayout,
                        textViewInstruct,imageViewInstruct,false,
                        avLoadingIndicatorView, isPracticeExam, selectId, questionPaperIsSet);
                noInternetError();
            }
        } else {
            databaseQuestionPaperSectionsListService.createQuestionPaperSectionsListDatabase(swipeRefreshLayout,updateDatabase,getActivity(),adapter,coordinatorLayout,
                    textViewInstruct,imageViewInstruct,false,
                    avLoadingIndicatorView, isPracticeExam, selectId, questionPaperIsSet);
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
