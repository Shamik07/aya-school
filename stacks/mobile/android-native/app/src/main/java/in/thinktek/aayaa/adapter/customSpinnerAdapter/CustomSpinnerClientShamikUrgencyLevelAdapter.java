package in.thinktek.aayaa.adapter.customSpinnerAdapter;

/**
 * Created by Shamik on 17-01-2017.
 */

import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import in.thinktek.aayaa.R;

public class CustomSpinnerClientShamikUrgencyLevelAdapter extends BaseAdapter {

    Context context;
    private int level[];
    private LayoutInflater inflter;

    public CustomSpinnerClientShamikUrgencyLevelAdapter(Context applicationContext, int[] level) {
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
        TextView names = (TextView) view.findViewById(R.id.textView);
        switch(level[i]){
            case 0:{
                names.setText(R.string.urgency_level_casual);
                names.setTypeface(mTypefaceHeading);
                names.setBackgroundResource(R.drawable.rounded_urgency_level_casual);
            }break;

            case 1:{
                names.setText(R.string.urgency_level_low);
                names.setTypeface(mTypefaceHeading);
                names.setBackgroundResource(R.drawable.rounded_urgency_level_low);
            }break;

            case 2:{
                names.setText(R.string.urgency_level_moderate);
                names.setTypeface(mTypefaceHeading);
                names.setBackgroundResource(R.drawable.rounded_urgency_level_moderate);
            }break;

            case 3:{
                names.setText(R.string.urgency_level_major);
                names.setTypeface(mTypefaceHeading);
                names.setBackgroundResource(R.drawable.rounded_urgency_level_major);
            }break;

            case 4:{
                names.setText(R.string.urgency_level_critical);
                names.setTypeface(mTypefaceHeading);
                names.setBackgroundResource(R.drawable.rounded_urgency_level_critical);
            }break;

            case 5:{
                names.setText(R.string.urgency_level_bug_report);
                names.setTypeface(mTypefaceHeading);
                names.setBackgroundResource(R.drawable.rounded_urgency_level_bug_report);
            }break;

            case 6:{
                names.setText(R.string.urgency_level_business);
                names.setTypeface(mTypefaceHeading);
                names.setBackgroundResource(R.drawable.rounded_urgency_level_business);
            }break;

            default:{
                names.setText(R.string.urgency_level_critical);
                names.setTypeface(mTypefaceHeading);
                names.setBackgroundResource(R.drawable.rounded_urgency_level_critical);
            }break;
        }
        return view;
    }
}

