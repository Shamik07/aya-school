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

import in.thinktek.aayaa.R;

public class CustomSpinnerHelpUserTypeAdapter extends BaseAdapter {

    Context context;
    int level[];
    LayoutInflater inflter;

    public CustomSpinnerHelpUserTypeAdapter(Context applicationContext, int[] level) {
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
        switch(level[i]){
            case 0:{
                /*Guest*/
                names.setText(R.string.spinner_text_help_user_type_guest);
                names.setBackgroundResource(R.drawable.bg_bubble_chat_guest);
            }break;
            case 1:{
                /*Student*/
                names.setText(R.string.spinner_text_help_user_type_student);
                names.setBackgroundResource(R.drawable.bg_bubble_chat_male_student);
            }break;

            case 2:{
                /*Teacher*/
                names.setText(R.string.spinner_text_help_user_type_teacher);
                names.setBackgroundResource(R.drawable.bg_bubble_chat_teacher);
            }break;

            case 3:{
                /*Parent*/
                names.setText(R.string.spinner_text_help_user_type_guardian);
                names.setBackgroundResource(R.drawable.bg_bubble_chat_guardian);
            }break;

            case 4:{
                /*Ex Student*/
                names.setText(R.string.spinner_text_help_user_type_ex_student);
                names.setBackgroundResource(R.drawable.bg_bubble_chat_male_ex_student);
            }break;

            case 5:{
                /*Staff*/
                names.setText(R.string.spinner_text_help_user_type_staff);
                names.setBackgroundResource(R.drawable.bg_bubble_chat_staff);
            }break;

            case 6:{
                /*Principal*/
                names.setText(R.string.spinner_text_help_user_type_principal);
                names.setBackgroundResource(R.drawable.bg_bubble_chat_principal);
            }break;

            case 7:{
                /*School admin*/
                names.setText(R.string.spinner_text_help_user_type_school_admin);
                names.setBackgroundResource(R.drawable.bg_bubble_chat_school_admin);
            }break;

            case 8:{
                /*Trustee*/
                names.setText(R.string.spinner_text_help_user_type_trustee);
                names.setBackgroundResource(R.drawable.bg_bubble_chat_trustee);
            }break;

            case 9:{
                /*Main*/
                names.setText(R.string.spinner_text_help_user_type_main);
                names.setBackgroundResource(R.drawable.bg_bubble_chat_main);
            }break;
        }
        return view;
    }
}

