package in.thinktek.aayaa.adapter;

/**
 * Created by Shamik on 02-09-2016.
 */

import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;

import java.util.ArrayList;
import java.util.List;

import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.lists.library.review.ReviewListModel;
import in.thinktek.aayaa.tools.SquareLayout;

public class FlipReviewAdapter extends BaseAdapter{

    public static final String TAG = FlipReviewAdapter.class.getSimpleName();

    static class Item {
        static long id = 0;
        long mId;
        Item() {
            mId = id++;
        }
        long getId(){
            return mId;
        }
    }

    private LayoutInflater inflater;
    private List<ReviewListModel> listOfReviewListModel;
    private int currentPosition;

    private List<Item> items = new ArrayList<Item>();

    public FlipReviewAdapter(Context context,
                             List<ReviewListModel> listOfReviewListModel,
                             int currentPosition) {
        inflater = LayoutInflater.from(context);
        this.listOfReviewListModel = listOfReviewListModel;
        this.currentPosition = currentPosition;
        Log.d(TAG, "FlipReviewAdapter currentPosition - "+String.valueOf(currentPosition));
    }

    @Override
    public int getCount() {
        return items.size();
    }

    @Override
    public Object getItem(int position) {
        return position;
    }

    @Override
    public long getItemId(int position) {
        return items.get(position).getId();
    }

    @Override
    public boolean hasStableIds() {
        return true;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if(convertView == null){
            holder = new ViewHolder();
            convertView = inflater.inflate(R.layout.flip_review_page, parent, false);

            holder.textContent = convertView.findViewById(R.id.text_view_review_content);
            holder.imageViewReviewImage = convertView.findViewById(R.id.image_view_review_pic);
            holder.squareLayoutReviewImage = convertView.findViewById(R.id.square_layout_review_pic);
            holder.textViewTag = convertView.findViewById(R.id.text_view_tag);

            convertView.setTag(holder);
        }else{
            holder = (ViewHolder) convertView.getTag();
        }

        Log.d(TAG, "position "+String.valueOf(position));
        Log.d(TAG, "FlipReviewAdapter currentPosition - "+String.valueOf(currentPosition));
        int isQuestion;
        if(position > 0){
            isQuestion = 0;
            Log.d(TAG, "listCount "+String.valueOf(isQuestion));
        }else{
            isQuestion = 1;
            Log.d(TAG, "listCount "+String.valueOf(isQuestion));
        }

        ReviewListModel reviewListModel = listOfReviewListModel.get(currentPosition);
        /*Odd = answer Even = Question */

        int hasImage = 0;
        String imageLink = "";
        int hasText = 0;
        String text = "";

        if(isQuestion > 0){
            hasImage = reviewListModel.getQuestionHasImage();
            imageLink = reviewListModel.getQuestionImageLink();
            hasText = reviewListModel.getQuestionHasText();
            text = reviewListModel.getQuestionText();
            holder.textViewTag.setText("Question");
        }else{
            hasImage = reviewListModel.getAnswerHasImage();
            imageLink = reviewListModel.getAnswerImageLink();
            hasText = reviewListModel.getAnswerHasText();
            text = reviewListModel.getAnswerText();
            holder.textViewTag.setText("Answer");
        }

        if(hasText > 0){
            holder.textContent.setVisibility(View.VISIBLE);
            holder.textContent.setText(text);
            holder.textContent.setTypeface(mTypefaceHeading);
        }else{
            holder.textContent.setVisibility(View.GONE);
        }

        if(hasImage > 0){
            holder.imageViewReviewImage.setVisibility(View.VISIBLE);
            holder.squareLayoutReviewImage.setVisibility(View.VISIBLE);
            if (imageLink != null) {
                if (imageLink.endsWith("gif")) {
                    Glide.with(holder.imageViewReviewImage.getContext())
                            .load(imageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(holder.imageViewReviewImage);
                } else {
                    Glide.with(holder.imageViewReviewImage.getContext())
                            .asBitmap()
                            .load(imageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(holder.imageViewReviewImage);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(holder.imageViewReviewImage.getContext()).clear(
                        holder.imageViewReviewImage.getRootView());
                // remove the placeholder (optional); read comments below
                holder.imageViewReviewImage.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
        }else{
            holder.imageViewReviewImage.setVisibility(View.GONE);
            holder.squareLayoutReviewImage.setVisibility(View.GONE);
        }

        return convertView;
    }

    static class ViewHolder{
        TextView textViewTag;
        TextView textContent;
        ImageView imageViewReviewImage;
        SquareLayout squareLayoutReviewImage;
    }

    public void addItems(int amount) {
        for(int i = 0 ; i<amount ; i++){
            items.add(new Item());
        }
        notifyDataSetChanged();
    }

}
