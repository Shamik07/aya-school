package in.thinktek.aayaa.adapter.customSpinnerAdapter;

/**
 * Created by Shamik on 17-01-2017.
 */

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import in.thinktek.aayaa.R;

public class CustomSpinnerQuestionTypeAdapter extends BaseAdapter {

    Context context;
    int level[];
    LayoutInflater inflter;

    public CustomSpinnerQuestionTypeAdapter(Context applicationContext, int[] level) {
        this.context = applicationContext;
        this.level = level;
        inflter = (LayoutInflater.from(applicationContext));
    }

    @Override
    public int getCount() {
        return level.length;
    }

    @Override
    public Object getItem(int i) {
        return null;
    }

    @Override
    public long getItemId(int i) {
        return 0;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        view = inflter.inflate(R.layout.custom_spinner_items, null);
        TextView names = view.findViewById(R.id.textView);
        names.setBackgroundResource(R.drawable.rounded_background);
        names.setTextColor(ContextCompat.getColor(view.getContext(),R.color.ColorWhite));

        switch(level[i]){
            case 0:{
                names.setText(R.string.conversation_question_catergory_places);
            }break;

            case 1:{
                names.setText(R.string.conversation_question_catergory_celebs);
            }break;

            case 2:{
                names.setText(R.string.conversation_question_catergory_tv_shows);
            }break;

            case 3:{
                names.setText(R.string.conversation_question_catergory_movies);
            }break;

            case 4:{
                names.setText(R.string.conversation_question_catergory_nouns);
            }break;

            case 5:{
                names.setText(R.string.conversation_question_catergory_adjectives);
            }break;

            case 6:{
                names.setText(R.string.conversation_question_catergory_products);
            }break;

            case 7:{
                names.setText(R.string.conversation_question_catergory_animals);
            }break;

            case 8:{
                names.setText(R.string.conversation_question_catergory_sports);
            }break;

            case 9:{
                names.setText(R.string.conversation_question_catergory_events);
            }break;
        }
        return view;
    }
}

