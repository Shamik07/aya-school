package in.thinktek.aayaa.ui.fragment.examSection.questionPaper;


import static in.thinktek.aayaa.tools.AppConstants.EXAMS_ACCEPT_AND_SET_QUESTION_PAPER;
import static in.thinktek.aayaa.tools.AppConstants.EXAMS_MAKE_QUESTION_PAPER;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.LOADING_INDICATOR_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.STICKY_HEADER_ELEVATION;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_MAX_ATTEMPTS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_15_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;
import static in.thinktek.aayaa.tools.General.isNetworkAvailable;
import static in.thinktek.aayaa.tools.General.isOnline;

import android.app.ProgressDialog;
import android.app.SearchManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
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

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.wang.avi.AVLoadingIndicatorView;

import java.util.HashMap;
import java.util.Map;

import eu.davidea.flexibleadapter.common.SmoothScrollLinearLayoutManager;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.adapter.AppFlexibleAdapter;
import in.thinktek.aayaa.model.response.ResponseObjectModel;
import in.thinktek.aayaa.service.examSection.questions.DatabaseQuestionsOfQuestionPaperService;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.ui.activity.createEditView.examSection.exam.CreateEditViewExamActivity;
import in.thinktek.aayaa.ui.activity.createEditView.examSection.exam.CreateEditViewExamPractice;

/**
 * A simple {@link Fragment} subclass.
 */
public class QuestionsOfQuestionPaperFragment extends Fragment implements SearchView.OnQueryTextListener{

    public static final String TAG = QuestionsOfQuestionPaperFragment.class.getSimpleName();

    private AppFlexibleAdapter adapter;
    public SwipeRefreshLayout swipeRefreshLayout;
    RecyclerView recyclerView;
    ImageView imageViewInstruct;
    TextView textViewInstruct;
    RelativeLayout relativeLayoutRootLayout;
    View layout;
    private AVLoadingIndicatorView avLoadingIndicatorView;
    private FloatingActionButton fabMake, fabAccept;
    private SearchView searchView;
    public Snackbar snackbar;
    View coordinatorLayout;
    private DatabaseQuestionsOfQuestionPaperService databaseQuestionsOfQuestionPaperService;
    private ProgressDialog progressDialog;

    int isPracticeExam = 0;
    int questionPaperIsSet = 0;
    int selectId = 0;

    public static QuestionsOfQuestionPaperFragment newInstance(int isPracticeExam, int selectId, int questionPaperIsSet) {
        Bundle bundle = new Bundle();
        bundle.putInt("is_practice_exam", isPracticeExam);
        bundle.putInt("select_id", selectId);
        bundle.putInt("question_paper_is_set", questionPaperIsSet);
        QuestionsOfQuestionPaperFragment fragment = new QuestionsOfQuestionPaperFragment();
        fragment.setArguments(bundle);
        return fragment;
    }

    private void readBundle(Bundle bundle) {
        if (bundle != null) {
            isPracticeExam = bundle.getInt("is_practice_exam");
            selectId = bundle.getInt("select_id");
            questionPaperIsSet = bundle.getInt("question_paper_is_set");
            Log.v(TAG, "is_practice_exam is "+String.valueOf(isPracticeExam));
            Log.v(TAG, "select_id is "+String.valueOf(selectId));
            Log.v(TAG, "question_paper_is_set is "+String.valueOf(questionPaperIsSet));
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

        databaseQuestionsOfQuestionPaperService = new DatabaseQuestionsOfQuestionPaperService();

        layout = inflater.inflate(R.layout.fragment_question_paper, container, false);

        relativeLayoutRootLayout = layout.findViewById(R.id.root_layout_fragment_template_2);
        relativeLayoutRootLayout.setBackgroundColor(ContextCompat.getColor(getActivity(),
                ColorProvider.ColorBackground()));

        avLoadingIndicatorView = layout.findViewById(R.id.avi_loading);
        coordinatorLayout = getActivity().findViewById(android.R.id.content);

        recyclerView = layout.findViewById(R.id.recycler_view);
        adapter = new AppFlexibleAdapter(databaseQuestionsOfQuestionPaperService.getDatabaseList(), getActivity());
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



        fabMake = layout.findViewById(R.id.fab_button_1);
        fabMake.setSize(FloatingActionButton.SIZE_MINI);
        fabMake.setImageResource(R.drawable.ic_settings_backup_restore_white_24dp);
        fabMake.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(getActivity(),
                R.color.MainColorPrimary)));

        fabAccept = layout.findViewById(R.id.fab_button_2);
        fabAccept.setSize(FloatingActionButton.SIZE_MINI);
        fabAccept.setImageResource(R.drawable.ic_action_done);
        fabAccept.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(getActivity(),
                R.color.GuestColorAccent)));

        if(USER_ACCOUNT_TYPE.equalsIgnoreCase("schooladmin")){
            if(questionPaperIsSet > 0){
                fabMake.hide();
                fabAccept.hide();
            }else{
                fabMake.show();
                fabAccept.show();
            }
        }else if(USER_ACCOUNT_TYPE.equalsIgnoreCase("teacher")){
            if(questionPaperIsSet > 0){
                fabMake.hide();
                fabAccept.hide();
            }else{
                fabMake.show();
                fabAccept.show();
            }
        } else{
            fabMake.hide();
            fabAccept.hide();
        }

        fabMake.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(questionPaperIsSet == 0){
                    makeQuestionPaper(view.getContext());
                }
            }
        });

        fabAccept.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(questionPaperIsSet == 0){
                    acceptQuestionPaper(view.getContext());
                }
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

        adapter.registerAdapterDataObserver(new RecyclerView.AdapterDataObserver() {
            @Override
            public void onChanged() {
                super.onChanged();
                Log.d(TAG, "onChanged registerAdapterDataObserver reached");

                if(!adapter.hasFilter()){
                    initializeRecyclerView(swipeRefreshLayout,true,avLoadingIndicatorView);
                }
            }
        });

        initializeRecyclerView(swipeRefreshLayout,false,avLoadingIndicatorView);
        return layout;
    }

    @SuppressWarnings({"ConstantConditions", "NullableProblems"})
    private void initializeRecyclerView(SwipeRefreshLayout swipeRefreshLayout,Boolean updateDatabase,AVLoadingIndicatorView avLoadingIndicatorView) {
        if (isNetworkAvailable(getActivity())) {
            if (isOnline()) {
                databaseQuestionsOfQuestionPaperService.createQuestionsOfQuestionPaperDatabase(swipeRefreshLayout,updateDatabase,getActivity(),adapter,coordinatorLayout,
                        textViewInstruct,imageViewInstruct,true,
                        avLoadingIndicatorView, isPracticeExam, selectId, questionPaperIsSet);
            } else {
                databaseQuestionsOfQuestionPaperService.createQuestionsOfQuestionPaperDatabase(swipeRefreshLayout,updateDatabase,getActivity(),adapter,coordinatorLayout,
                        textViewInstruct,imageViewInstruct,false,
                        avLoadingIndicatorView, isPracticeExam, selectId, questionPaperIsSet);
                noInternetError();
            }
        } else {
            databaseQuestionsOfQuestionPaperService.createQuestionsOfQuestionPaperDatabase(swipeRefreshLayout,updateDatabase,getActivity(),adapter,coordinatorLayout,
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

    /*@Override
    public void onUpdateEmptyView(int size) {
        Log.v(TAG, "onUpdateEmptyView reached size - "+String.valueOf(size));
    }*/

    private void makeQuestionPaper(Context context) {
        progressDialog = new ProgressDialog(context);
        progressDialog.setMessage("Making...");
        progressDialog.show();

        String url = URL_API + EXAMS_MAKE_QUESTION_PAPER;
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        if (IS_COMPRESSED > 0) {
            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Response register " + response);
                    if(progressDialog != null){
                        if (progressDialog.isShowing()) {
                            progressDialog.dismiss();
                            progressDialog = null;
                        }
                    }

                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();
                    boolean error, result;
                    String errorMessage;
                    if(snackbar != null){
                        snackbar.dismiss();
                    }
                    if (!response.isEmpty()) {
                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                        error = responseObjectModel.isError();
                        errorMessage = responseObjectModel.getErrorMessage();
                        if (error) {
                            setSnackbar(errorMessage, "alert");
                            Log.d(TAG, "Response Error " + errorMessage);
                        } else {
                            result = responseObjectModel.getResponse();
                            if(result){
                                setSnackbar("Question paper made !", "confirm");
                                initializeRecyclerView(swipeRefreshLayout,true,avLoadingIndicatorView);
                            }else{
                                setSnackbar(errorMessage, "alert");
                            }
                        }
                    }
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    if(progressDialog != null){
                        if (progressDialog.isShowing()) {
                            progressDialog.dismiss();
                            progressDialog = null;
                        }
                    }

                    if(snackbar != null){
                        snackbar.dismiss();
                    }
                    setSnackbar("Unable to make question paper. Please try again !", "alert");
                    Log.d(TAG, "Response Error " + error);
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

                    Log.d(TAG, "user_id " + USER_ID);
                    Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                    Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                    Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                    Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                    Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                    Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                    Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                    params.put("select_id", String.valueOf(selectId));
                    Log.d(TAG, "select_id " + String.valueOf(selectId));
                    params.put("is_practice_exam", String.valueOf(isPracticeExam));
                    Log.d(TAG, "is_practice_exam " + String.valueOf(isPracticeExam));
                    return params;
                }
            };

            gZipRequest.setRetryPolicy(new RetryPolicy() {
                @Override
                public int getCurrentTimeout() {
                    Log.d(TAG, "getCurrentTimeout called");
                    return VOLLEY_TIME_OUT_15_SECONDS;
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
                    Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                    if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS) {
                        /* Restart app maybe */
                        throw error;
                    }
                }
            });
            MySingleton.getInstance(getActivity()).addToRequestQueue(gZipRequest);
        } else {
            StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Response register " + response);

                    if(progressDialog != null){
                        if (progressDialog.isShowing()) {
                            progressDialog.dismiss();
                            progressDialog = null;
                        }
                    }

                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();
                    boolean error, result;
                    String errorMessage;
                    if(snackbar != null){
                        snackbar.dismiss();
                    }
                    if (!response.isEmpty()) {
                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                        error = responseObjectModel.isError();
                        errorMessage = responseObjectModel.getErrorMessage();
                        if (error) {
                            setSnackbar(errorMessage, "alert");
                            Log.d(TAG, "Response Error " + errorMessage);
                        } else {
                            result = responseObjectModel.getResponse();
                            if(result){
                                setSnackbar("Question paper made !", "confirm");
                                initializeRecyclerView(swipeRefreshLayout,true,avLoadingIndicatorView);
                            }else{
                                setSnackbar(errorMessage, "alert");
                            }
                        }
                    }
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    if(progressDialog != null){
                        if (progressDialog.isShowing()) {
                            progressDialog.dismiss();
                            progressDialog = null;
                        }
                    }

                    if(snackbar != null){
                        snackbar.dismiss();
                    }
                    setSnackbar("Unable to make question paper. Please try again !", "alert");
                    Log.d(TAG, "Response Error " + error);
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

                    Log.d(TAG, "user_id " + USER_ID);
                    Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                    Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                    Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                    Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                    Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                    Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                    Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                    params.put("select_id", String.valueOf(selectId));
                    Log.d(TAG, "select_id " + String.valueOf(selectId));
                    params.put("is_practice_exam", String.valueOf(isPracticeExam));
                    Log.d(TAG, "is_practice_exam " + String.valueOf(isPracticeExam));
                    return params;
                }
            };

            stringRequest.setRetryPolicy(new RetryPolicy() {
                @Override
                public int getCurrentTimeout() {
                    Log.d(TAG, "getCurrentTimeout called");
                    return VOLLEY_TIME_OUT_15_SECONDS;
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
                    Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                    if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS) {
                        /* Restart app maybe */
                        throw error;
                    }
                }
            });
            MySingleton.getInstance(getActivity()).addToRequestQueue(stringRequest);
        }
    }

    private void acceptQuestionPaper(Context context) {
        progressDialog = new ProgressDialog(context);
        progressDialog.setMessage("Accepting...");
        progressDialog.show();

        String url = URL_API + EXAMS_ACCEPT_AND_SET_QUESTION_PAPER;
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        if (IS_COMPRESSED > 0) {
            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Response register " + response);
                    if(progressDialog != null){
                        if (progressDialog.isShowing()) {
                            progressDialog.dismiss();
                            progressDialog = null;
                        }
                    }

                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();
                    boolean error, result;
                    String errorMessage;
                    if(snackbar != null){
                        snackbar.dismiss();
                    }
                    if (!response.isEmpty()) {
                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                        error = responseObjectModel.isError();
                        errorMessage = responseObjectModel.getErrorMessage();
                        if (error) {
                            setSnackbar(errorMessage, "alert");
                            Log.d(TAG, "Response Error " + errorMessage);
                        } else {
                            result = responseObjectModel.getResponse();
                            if(result){
                                setSnackbar("Question paper set !", "confirm");
                                if(isPracticeExam > 0){
                                    Intent launchNewIntent = new Intent(getActivity(), CreateEditViewExamPractice.class);
                                    launchNewIntent.putExtra("type", "view");
                                    launchNewIntent.putExtra("activity_title", "Exam practice");
                                    launchNewIntent.putExtra("exam_practice_id", selectId);
                                    launchNewIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                    startActivity(launchNewIntent);
                                }else{
                                    Intent launchNewIntent = new Intent(getActivity(), CreateEditViewExamActivity.class);
                                    launchNewIntent.putExtra("type", "view");
                                    launchNewIntent.putExtra("activity_title", "Exam");
                                    launchNewIntent.putExtra("exam_id", selectId);
                                    launchNewIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                    startActivity(launchNewIntent);
                                }
                            }else{
                                setSnackbar(errorMessage, "alert");
                            }
                        }
                    }
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    if(progressDialog != null){
                        if (progressDialog.isShowing()) {
                            progressDialog.dismiss();
                            progressDialog = null;
                        }
                    }

                    if(snackbar != null){
                        snackbar.dismiss();
                    }
                    setSnackbar("Unable to accept question paper. Please try again !", "alert");
                    Log.d(TAG, "Response Error " + error);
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

                    Log.d(TAG, "user_id " + USER_ID);
                    Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                    Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                    Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                    Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                    Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                    Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                    Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                    params.put("select_id", String.valueOf(selectId));
                    Log.d(TAG, "select_id " + String.valueOf(selectId));
                    params.put("is_practice_exam", String.valueOf(isPracticeExam));
                    Log.d(TAG, "is_practice_exam " + String.valueOf(isPracticeExam));
                    return params;
                }
            };

            gZipRequest.setRetryPolicy(new RetryPolicy() {
                @Override
                public int getCurrentTimeout() {
                    Log.d(TAG, "getCurrentTimeout called");
                    return VOLLEY_TIME_OUT_15_SECONDS;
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
                    Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                    if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS) {
                        /* Restart app maybe */
                        throw error;
                    }
                }
            });
            MySingleton.getInstance(getActivity()).addToRequestQueue(gZipRequest);
        } else {
            StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Response register " + response);
                    if(progressDialog != null){
                        if (progressDialog.isShowing()) {
                            progressDialog.dismiss();
                            progressDialog = null;
                        }
                    }

                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();
                    boolean error, result;
                    String errorMessage;
                    if(snackbar != null){
                        snackbar.dismiss();
                    }
                    if (!response.isEmpty()) {
                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                        error = responseObjectModel.isError();
                        errorMessage = responseObjectModel.getErrorMessage();
                        if (error) {
                            setSnackbar(errorMessage, "alert");
                            Log.d(TAG, "Response Error " + errorMessage);
                        } else {
                            result = responseObjectModel.getResponse();
                            if(result){
                                setSnackbar("Question paper set !", "confirm");
                                if(isPracticeExam > 0){
                                    Intent launchNewIntent = new Intent(getActivity(), CreateEditViewExamPractice.class);
                                    launchNewIntent.putExtra("type", "view");
                                    launchNewIntent.putExtra("activity_title", "Exam practice");
                                    launchNewIntent.putExtra("exam_practice_id", selectId);
                                    launchNewIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                    startActivity(launchNewIntent);
                                }else{
                                    Intent launchNewIntent = new Intent(getActivity(), CreateEditViewExamActivity.class);
                                    launchNewIntent.putExtra("type", "view");
                                    launchNewIntent.putExtra("activity_title", "Exam");
                                    launchNewIntent.putExtra("exam_id", selectId);
                                    launchNewIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                    startActivity(launchNewIntent);
                                }
                            }else{
                                setSnackbar(errorMessage, "alert");
                            }
                        }
                    }
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    if(progressDialog != null){
                        if (progressDialog.isShowing()) {
                            progressDialog.dismiss();
                            progressDialog = null;
                        }
                    }

                    if(snackbar != null){
                        snackbar.dismiss();
                    }
                    setSnackbar("Unable to accept question paper. Please try again !", "alert");
                    Log.d(TAG, "Response Error " + error);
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

                    Log.d(TAG, "user_id " + USER_ID);
                    Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                    Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                    Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                    Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                    Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                    Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                    Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                    params.put("select_id", String.valueOf(selectId));
                    Log.d(TAG, "select_id " + String.valueOf(selectId));
                    params.put("is_practice_exam", String.valueOf(isPracticeExam));
                    Log.d(TAG, "is_practice_exam " + String.valueOf(isPracticeExam));
                    return params;
                }
            };

            stringRequest.setRetryPolicy(new RetryPolicy() {
                @Override
                public int getCurrentTimeout() {
                    Log.d(TAG, "getCurrentTimeout called");
                    return VOLLEY_TIME_OUT_15_SECONDS;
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
                    Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                    if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS) {
                        /* Restart app maybe */
                        throw error;
                    }
                }
            });
            MySingleton.getInstance(getActivity()).addToRequestQueue(stringRequest);
        }
    }
}
