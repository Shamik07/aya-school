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

import androidx.core.content.ContextCompat;

import in.thinktek.aayaa.R;

public class CustomSpinnerStudentLevelAdapter extends BaseAdapter {
    
    Context context;
    int level[];
    LayoutInflater inflter;

    public CustomSpinnerStudentLevelAdapter(Context applicationContext, int[] level) {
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
        names.setTypeface(mTypefaceHeading);
        names.setTextColor(ContextCompat.getColor(names.getContext(),R.color.ColorWhite));
        switch(level[i]){
            case 0:{
                names.setText(R.string.exam_coach_low);
                names.setBackgroundResource(R.drawable.circle_student_level_low);
            }break;

            case 1:{
                names.setText(R.string.exam_coach_below_average);
                names.setBackgroundResource(R.drawable.circle_student_level_below_average);
            }break;

            case 2:{
                names.setText(R.string.exam_coach_average);
                names.setBackgroundResource(R.drawable.circle_student_level_average);
            }break;

            case 3:{
                names.setText(R.string.exam_coach_above_average);
                names.setBackgroundResource(R.drawable.circle_student_level_above_average);
            }break;

            case 4:{
                names.setText(R.string.exam_coach_high);
                names.setBackgroundResource(R.drawable.circle_student_level_high);
            }break;

            case 5:{
                names.setText(R.string.exam_coach_exceptional);
                names.setBackgroundResource(R.drawable.circle_student_level_exceptional);
            }break;

            default:{
                names.setText(R.string.exam_coach_average);
                names.setBackgroundResource(R.drawable.circle_student_level_average);
            }break;
        }
        return view;
    }
}

