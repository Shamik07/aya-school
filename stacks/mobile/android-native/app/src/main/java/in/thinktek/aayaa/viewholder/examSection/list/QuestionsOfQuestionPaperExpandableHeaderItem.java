package in.thinktek.aayaa.viewholder.examSection.list;

import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.util.Log;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import java.util.ArrayList;
import java.util.List;

import eu.davidea.flexibleadapter.FlexibleAdapter;
import eu.davidea.flexibleadapter.items.IExpandable;
import eu.davidea.flexibleadapter.items.IHeader;
import eu.davidea.viewholders.ExpandableViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.viewholder.examSection.list.QuestionsOfQuestionPaperExpandableHeaderItem.QuestionsOfQuestionPaperExpandableHeaderViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public class QuestionsOfQuestionPaperExpandableHeaderItem extends QuestionsOfQuestionPaperAbstractModelItem<QuestionsOfQuestionPaperExpandableHeaderViewHolder>
        implements IExpandable<QuestionsOfQuestionPaperExpandableHeaderViewHolder, QuestionsOfQuestionPaperSubItem>,
        IHeader<QuestionsOfQuestionPaperExpandableHeaderViewHolder> {

    public static final String TAG = QuestionsOfQuestionPaperExpandableHeaderItem.class.getSimpleName();

    /* Flags for FlexibleAdapter */
    private boolean mExpanded = false;

    /* subItems list */
    private List<QuestionsOfQuestionPaperSubItem> questionsOfQuestionPaperSubItem;

    public QuestionsOfQuestionPaperExpandableHeaderItem(String id) {
        super(id);
        setDraggable(false);
        setHidden(false);
        setExpanded(true);
        setSelectable(false);
    }

    @Override
    public boolean isExpanded() {
        return mExpanded;
    }

    @Override
    public void setExpanded(boolean expanded) {
        mExpanded = expanded;
    }

    @Override
    public int getExpansionLevel() {
        return 0;
    }

    @Override
    public List<QuestionsOfQuestionPaperSubItem> getSubItems() {
        return questionsOfQuestionPaperSubItem;
    }

    public final boolean hasSubItems() {
        return questionsOfQuestionPaperSubItem!= null && questionsOfQuestionPaperSubItem.size() > 0;
    }

    public boolean removeSubItem(QuestionsOfQuestionPaperSubItem item) {
        return item != null && questionsOfQuestionPaperSubItem.remove(item);
    }

    public boolean removeSubItem(int position) {
        if (questionsOfQuestionPaperSubItem != null && position >= 0 && position < questionsOfQuestionPaperSubItem.size()) {
            questionsOfQuestionPaperSubItem.remove(position);
            return true;
        }
        return false;
    }

    public void addQuestionsOfQuestionPaperSubItem(QuestionsOfQuestionPaperSubItem clubsOthersSubItem) {
        if (questionsOfQuestionPaperSubItem == null)
            questionsOfQuestionPaperSubItem = new ArrayList<QuestionsOfQuestionPaperSubItem>();
        questionsOfQuestionPaperSubItem.add(clubsOthersSubItem);
    }

    public void addSubItem(int position, QuestionsOfQuestionPaperSubItem subItem) {
        if (questionsOfQuestionPaperSubItem != null && position >= 0 && position < questionsOfQuestionPaperSubItem.size()) {
            questionsOfQuestionPaperSubItem.add(position, subItem);
        } else
            addQuestionsOfQuestionPaperSubItem(subItem);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.recycler_header_item_question_paper;
    }

    @Override
    public QuestionsOfQuestionPaperExpandableHeaderViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new QuestionsOfQuestionPaperExpandableHeaderViewHolder(view, adapter);
    }

    @Override
    public void bindViewHolder(FlexibleAdapter adapter, QuestionsOfQuestionPaperExpandableHeaderViewHolder holder,
                               int position, List payloads) {
        if (payloads.size() > 0) {
            Log.i(this.getClass().getSimpleName(), "ClientReminderNotesExpandableHeaderItem Payload " + payloads);
        } else {
            boolean hasError = false;
            if(getErrorMessage().equalsIgnoreCase("na")){
                hasError = false;
            }else{
                hasError = true;
            }

            boolean sectionDone = false;
            if(getNumberOfQuestions() == getNumberOfQuestionSelected()){
                sectionDone = true;
            }

            String title = "";
            if(hasError){
                if(getHeaderIsEmpty() > 0){
                    title = "Section number - "+String.valueOf(getSectionNumber())+
                            "\nNo questions added"+
                            "\n\nTime - "+String.valueOf(getQuestionTime())+" sec / "+String.valueOf(getSectionTimeNeeded()*60)+" sec"+
                            "\nQuestion - "+String.valueOf(getNumberOfQuestionSelected())+" / "+String.valueOf(getNumberOfQuestions())+
                            "\nMarks - "+String.valueOf(getQuestionMarks())+" / "+String.valueOf(getSectionMarks())+
                            "\nError - "+getErrorMessage();
                }else{
                    title = "Section number - "+String.valueOf(getSectionNumber())+
                            "\n\nTime - "+String.valueOf(getQuestionTime())+" sec / "+String.valueOf(getSectionTimeNeeded()*60)+" sec"+
                            "\nQuestion - "+String.valueOf(getNumberOfQuestionSelected())+" / "+String.valueOf(getNumberOfQuestions())+
                            "\nMarks - "+String.valueOf(getQuestionMarks())+" / "+String.valueOf(getSectionMarks())+
                            "\nError - "+getErrorMessage();
                }
            }else{
                if(getHeaderIsEmpty() > 0){
                    title = "Section number - "+String.valueOf(getSectionNumber())+
                            "\nNo questions added"+
                            "\n\nTime - "+String.valueOf(getQuestionTime())+" sec / "+String.valueOf(getSectionTimeNeeded()*60)+" sec"+
                            "\nQuestion - "+String.valueOf(getNumberOfQuestionSelected())+" / "+String.valueOf(getNumberOfQuestions())+
                            "\nMarks - "+String.valueOf(getQuestionMarks())+" / "+String.valueOf(getSectionMarks());
                }else{
                    title = "Section number - "+String.valueOf(getSectionNumber())+
                            "\n\nTime - "+String.valueOf(getQuestionTime())+" sec / "+String.valueOf(getSectionTimeNeeded()*60)+" sec"+
                            "\nQuestion - "+String.valueOf(getNumberOfQuestionSelected())+" / "+String.valueOf(getNumberOfQuestions())+
                            "\nMarks - "+String.valueOf(getQuestionMarks())+" / "+String.valueOf(getSectionMarks());
                }
            }



            holder.mTitle.setText(title);
            holder.mTitle.setTypeface(mTypefaceHeading);
            Log.d(TAG, "ColorFloatingHeaderText " +
                    String.valueOf(ColorProvider.ColorFloatingHeaderText(AppConstants.USER_SUB_ACCOUNT_TYPE)));
            holder.mTitle.setTextColor(ContextCompat.getColor(holder.itemView.getContext(),
                    R.color.ColorWhite));

            if(hasError){
                holder.mRoot.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(),
                        R.color.ColorAttendanceTransparentAbsent));
            }else if(sectionDone){
                holder.mRoot.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(),
                        R.color.ColorAttendanceTransparentPresent));
            }else{
                holder.mRoot.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(),
                        R.color.ColorAttendanceTransparentLate));
            }

            final QuestionsOfQuestionPaperExpandableHeaderViewHolder questionsOfQuestionPaperExpandableHeaderViewHolder = holder;
            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Log.d(TAG, "onClick");
                    questionsOfQuestionPaperExpandableHeaderViewHolder.toggleExpansion();
                }
            });
        }
    }

    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static class QuestionsOfQuestionPaperExpandableHeaderViewHolder extends ExpandableViewHolder {

        public TextView mTitle;
        private RelativeLayout mRoot;

        private QuestionsOfQuestionPaperExpandableHeaderViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter, true);//True for sticky
            mTitle = (TextView) view.findViewById(R.id.text_view_header_title);
            mRoot = (RelativeLayout) view.findViewById(R.id.header_root_layout);

            //Support for StaggeredGridLayoutManager
            if (itemView.getLayoutParams() instanceof StaggeredGridLayoutManager.LayoutParams) {
                ((StaggeredGridLayoutManager.LayoutParams) itemView.getLayoutParams()).setFullSpan(true);
            }
        }

        @Override
        protected boolean isViewExpandableOnClick() {
            return true;//true by default
        }

        @Override
        protected void expandView(int position) {
            super.expandView(position);
            //Let's notify the item has been expanded
            if (mAdapter.isExpanded(position)) mAdapter.notifyItemChanged(position, true);
        }

        @Override
        protected void collapseView(int position) {
            super.collapseView(position);
            //Let's notify the item has been collapsed
            if (!mAdapter.isExpanded(position)) mAdapter.notifyItemChanged(position, true);
        }

        @Override
        protected boolean isViewCollapsibleOnClick() {
            return true;//default=true
        }

        @Override
        protected boolean isViewCollapsibleOnLongClick() {
            return true;//default=true
        }

        @Override
        protected boolean shouldNotifyParentOnClick() {
            return true;//default=false
        }

        @Override
        protected void toggleExpansion() {
            super.toggleExpansion(); //If overridden, you must call the super method
        }
    }

    @Override
    public String toString() {
        return "ClientReminderNotesExpandableHeaderItem[" + super.toString() + "//ClientReminderNotesSubItem" + questionsOfQuestionPaperSubItem + "]";
    }

}
