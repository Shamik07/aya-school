package in.thinktek.aayaa.ui.fragment;

import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

import android.content.res.Resources;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.txusballesteros.widgets.FitChart;
import com.txusballesteros.widgets.FitChartValue;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Locale;

import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.ColorProvider;

/**
 * Created by shamik on 21-07-2016.
 */
public class SingleSalaryFragment extends Fragment {

    int basicSal = 32000, conveyanceSal = 1600, educationalAllowanceSal = 1400, medicalAllowanceSal = 1000, houseRentAllowanceSal = 8248, ltaAllowanceSal = 1726, incentivesSal = 3200, specialAllowanceSal = 4640, earningsSal = 0,
            providentFundSal = 3840, professionTaxSal = 200, incomeTaxSal = 3200, leavesDeductionsSal = 1000, bankLoanSal = 5000, deductionsSal = 0, inHandSal = 0;

    float basicSalPer = 64, conveyanceSalPer = 70, educationalAllowanceSalPer = 35, medicalAllowanceSalPer = 88, houseRentAllowanceSalPer = 50, ltaAllowanceSalPer = 50, incentivesSalPer = 50, specialAllowanceSalPer = 50,
            providentFundSalPer = 50, professionTaxSalPer = 50, incomeTaxSalPer = 50, leavesDeductionsSalPer = 50, bankLoanSalPer = 50;

    String salaryTitle = "Salary Expected this month is 40,610 ₹";

    RelativeLayout relativeLayoutSalaryTitleContainer;
    CardView cardViewSingleSalary;

    public SingleSalaryFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_single_salary, container, false);
        String myValue[] = this.getArguments().getStringArray("data");

        TextView textViewHeaderSalaryExpectedTitle = (TextView) view.findViewById(R.id.text_view_salary_title);
        textViewHeaderSalaryExpectedTitle.setText("Salary Expected this month is 40,610 ₹");
        salaryTitle = "Salary Expected this month is ";

        relativeLayoutSalaryTitleContainer = (RelativeLayout) view.findViewById(R.id.relative_layout_salary_title_container);
        relativeLayoutSalaryTitleContainer.setBackgroundColor(ContextCompat.getColor(getActivity(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        cardViewSingleSalary = (CardView) view.findViewById(R.id.card_view_single_salary);
        cardViewSingleSalary.setBackgroundColor(ContextCompat.getColor(getActivity(),R.color.ColorCardBackground));

        // Initializing Amount TextViews
        // Earnings
        TextView textViewSalaryEarningsBasicAmount = (TextView) view.findViewById(R.id.textViewSalaryEarningsBasicAmount);
        TextView textViewSalaryEarningsConveyanceAmount = (TextView) view.findViewById(R.id.textViewSalaryEarningsConveyanceAmount);
        TextView textViewSalaryEarningsEducationalAllowanceAmount = (TextView) view.findViewById(R.id.textViewSalaryEarningsEducationalAllowanceAmount);
        TextView textViewSalaryEarningsMedicalAllowanceAmount = (TextView) view.findViewById(R.id.textViewSalaryEarningsMedicalAllowanceAmount);
        TextView textViewSalaryEarningsHouseRentAllowanceAmount = (TextView) view.findViewById(R.id.textViewSalaryEarningsHouseRentAllowanceAmount);
        TextView textViewSalaryEarningsLTAAmount = (TextView) view.findViewById(R.id.textViewSalaryEarningsLTAAmount);
        TextView textViewSalaryEarningsIncentivesAllowanceAmount = (TextView) view.findViewById(R.id.textViewSalaryEarningsIncentivesAllowanceAmount);
        TextView textViewSalaryEarningsSpecialAllowanceAmount = (TextView) view.findViewById(R.id.textViewSalaryEarningsSpecialAllowanceAmount);

        //Deducations
        TextView textViewSalaryDeductionsProvidentFundAmount = (TextView) view.findViewById(R.id.textViewSalaryDeductionsProvidentFundAmount);
        TextView textViewSalaryDeductionsProfessionTaxAmount = (TextView) view.findViewById(R.id.textViewSalaryDeductionsProfessionTaxAmount);
        TextView textViewSalaryDeductionsIncomeTaxAmount = (TextView) view.findViewById(R.id.textViewSalaryDeductionsIncomeTaxAmount);
        TextView textViewSalaryDeductionsLeavesAmount = (TextView) view.findViewById(R.id.textViewSalaryDeductionsLeavesAmount);
        TextView textViewSalaryDeductionsBankLoanAmount = (TextView) view.findViewById(R.id.textViewSalaryDeductionsBankLoanAmount);

        TextView textViewSalaryEarningsAmount = (TextView) view.findViewById(R.id.textViewSalaryEarningsAmount);
        TextView textViewSalaryDeductionsAmount = (TextView) view.findViewById(R.id.textViewSalaryDeductionsAmount);

        TextView textViewSalaryEarningsEducationalAllowanceTitle = (TextView) view.findViewById(R.id.textViewSalaryEarningsEducationalAllowanceTitle);
        textViewSalaryEarningsEducationalAllowanceTitle.setSelected(true);

        final FitChart chartDialEarnings = (FitChart) view.findViewById(R.id.chartDialEarnings);
        chartDialEarnings.setMinValue(0f);
        chartDialEarnings.setMaxValue(100f);

        final FitChart chartDialDeductions = (FitChart) view.findViewById(R.id.chartDialDeductions);
        chartDialDeductions.setMinValue(0f);
        chartDialDeductions.setMaxValue(100f);

        getValues(myValue);

        earningsSal = basicSal + conveyanceSal + educationalAllowanceSal + medicalAllowanceSal + houseRentAllowanceSal + ltaAllowanceSal + incentivesSal + specialAllowanceSal;
        deductionsSal = providentFundSal + professionTaxSal + incomeTaxSal + leavesDeductionsSal + bankLoanSal;
        inHandSal = earningsSal - deductionsSal;

        NumberFormat indiaFormat = NumberFormat.getCurrencyInstance(new Locale("en", "in"));

        basicSalPer = (float) (basicSal * 100) / earningsSal;
        conveyanceSalPer = (float) (conveyanceSal * 100) / earningsSal;
        educationalAllowanceSalPer = (float) (educationalAllowanceSal * 100) / earningsSal;
        medicalAllowanceSalPer = (float) (medicalAllowanceSal * 100) / earningsSal;
        houseRentAllowanceSalPer = (float) (houseRentAllowanceSal * 100) / earningsSal;
        ltaAllowanceSalPer = (float) (ltaAllowanceSal * 100) / earningsSal;
        incentivesSalPer = (float) (incentivesSal * 100) / earningsSal;
        specialAllowanceSalPer = (float) (specialAllowanceSal * 100) / earningsSal;

        providentFundSalPer = (float) (providentFundSal * 100) / deductionsSal;
        professionTaxSalPer = (float) (professionTaxSal * 100) / deductionsSal;
        incomeTaxSalPer = (float) (incomeTaxSal * 100) / deductionsSal;
        leavesDeductionsSalPer = (float) (leavesDeductionsSal * 100) / deductionsSal;
        bankLoanSalPer = (float) (bankLoanSal * 100) / deductionsSal;


        final float finalBasicSalPer = basicSalPer;
        final float finalConveyanceSalPer = conveyanceSalPer;
        final float finalEducationalAllowanceSalPer = educationalAllowanceSalPer;
        final float finalMedicalAllowanceSalPer = medicalAllowanceSalPer;
        final float finalHouseRentAllowanceSalPer = houseRentAllowanceSalPer;
        final float finalLtaAllowanceSalPer = ltaAllowanceSalPer;
        final float finalIncentivesSalPer = incentivesSalPer;
        final float finalSpecialAllowanceSalPer = specialAllowanceSalPer;

        final float finalProvidentFundSalPer = providentFundSalPer;
        final float finalProfessionTaxSalPer = professionTaxSalPer;
        final float finalIncomeTaxSalPer = incomeTaxSalPer;
        final float finalLeavesDeductionsSalPer = leavesDeductionsSalPer;
        final float finalBankLoanSalPer = bankLoanSalPer;


        // Setting Values
        textViewHeaderSalaryExpectedTitle.setText(salaryTitle + indiaFormat.format(inHandSal).replaceAll("\\.00", "") + " ₹");
        // Dial Titles
        textViewSalaryEarningsAmount.setText(indiaFormat.format(earningsSal).replaceAll("\\.00", "") + " ₹");
        textViewSalaryDeductionsAmount.setText(indiaFormat.format(deductionsSal).replaceAll("\\.00", "") + " ₹");
        // Earnings
        textViewSalaryEarningsBasicAmount.setText(indiaFormat.format(basicSal).replaceAll("\\.00", "") + " ₹");
        textViewSalaryEarningsConveyanceAmount.setText(indiaFormat.format(conveyanceSal).replaceAll("\\.00", "") + " ₹");
        textViewSalaryEarningsEducationalAllowanceAmount.setText(indiaFormat.format(educationalAllowanceSal).replaceAll("\\.00", "") + " ₹");
        textViewSalaryEarningsMedicalAllowanceAmount.setText(indiaFormat.format(medicalAllowanceSal).replaceAll("\\.00", "") + " ₹");
        textViewSalaryEarningsHouseRentAllowanceAmount.setText(indiaFormat.format(houseRentAllowanceSal).replaceAll("\\.00", "") + " ₹");
        textViewSalaryEarningsLTAAmount.setText(indiaFormat.format(ltaAllowanceSal).replaceAll("\\.00", "") + " ₹");
        textViewSalaryEarningsIncentivesAllowanceAmount.setText(indiaFormat.format(incentivesSal).replaceAll("\\.00", "") + " ₹");
        textViewSalaryEarningsSpecialAllowanceAmount.setText(indiaFormat.format(specialAllowanceSal).replaceAll("\\.00", "") + " ₹");
        // Deductions
        textViewSalaryDeductionsProvidentFundAmount.setText(indiaFormat.format(providentFundSal).replaceAll("\\.00", "") + " ₹");
        textViewSalaryDeductionsProfessionTaxAmount.setText(indiaFormat.format(professionTaxSal).replaceAll("\\.00", "") + " ₹");
        textViewSalaryDeductionsIncomeTaxAmount.setText(indiaFormat.format(incomeTaxSal).replaceAll("\\.00", "") + " ₹");
        textViewSalaryDeductionsLeavesAmount.setText(indiaFormat.format(leavesDeductionsSal).replaceAll("\\.00", "") + " ₹");
        textViewSalaryDeductionsBankLoanAmount.setText(indiaFormat.format(bankLoanSal).replaceAll("\\.00", "").replaceAll("\\.00", "") + " ₹");


        view.findViewById(R.id.chartDialEarnings).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //getValues(chartDialEarnings,basicSalPerValue,conveyanceSalPerValue,educationalAllowanceSalPerValue,medicalAllowanceSalPerValue,houseRentAllowanceSalPerValue,ltaAllowanceSalPerValue,incentivesSalPerValue,specialAllowanceSalPerValue);
                Resources resources = getResources();
                Collection<FitChartValue> values = new ArrayList<>();
                values.add(new FitChartValue(finalBasicSalPer, resources.getColor(R.color.ColorBasic)));
                values.add(new FitChartValue(finalConveyanceSalPer, resources.getColor(R.color.ColorConveyance)));
                values.add(new FitChartValue(finalEducationalAllowanceSalPer, resources.getColor(R.color.ColorEducationalAllowance)));
                values.add(new FitChartValue(finalMedicalAllowanceSalPer, resources.getColor(R.color.ColorMedicalAllowance)));
                values.add(new FitChartValue(finalHouseRentAllowanceSalPer, resources.getColor(R.color.ColorHouseRentAllowance)));
                values.add(new FitChartValue(finalLtaAllowanceSalPer, resources.getColor(R.color.ColorLTA)));
                values.add(new FitChartValue(finalIncentivesSalPer, resources.getColor(R.color.ColorIncentives)));
                values.add(new FitChartValue(finalSpecialAllowanceSalPer, resources.getColor(R.color.ColorSpecialAllowance)));
                chartDialEarnings.setValues(values);

            }
        });

        view.findViewById(R.id.chartDialDeductions).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //getValues(chartDialEarnings,basicSalPerValue,conveyanceSalPerValue,educationalAllowanceSalPerValue,medicalAllowanceSalPerValue,houseRentAllowanceSalPerValue,ltaAllowanceSalPerValue,incentivesSalPerValue,specialAllowanceSalPerValue);
                Resources resources = getResources();
                Collection<FitChartValue> values = new ArrayList<>();
                values.add(new FitChartValue(finalProvidentFundSalPer, resources.getColor(R.color.ColorProvidentFund)));
                values.add(new FitChartValue(finalProfessionTaxSalPer, resources.getColor(R.color.ColorProfessionTax)));
                values.add(new FitChartValue(finalIncomeTaxSalPer, resources.getColor(R.color.ColorIncomeTax)));
                values.add(new FitChartValue(finalLeavesDeductionsSalPer, resources.getColor(R.color.ColorLeavesDeductions)));
                values.add(new FitChartValue(finalBankLoanSalPer, resources.getColor(R.color.ColorBankLoan)));
                chartDialDeductions.setValues(values);

            }
        });

        return view;
    }

    public void getValues(String[] data) {
        basicSal = Integer.parseInt(data[0]);
        conveyanceSal = Integer.parseInt(data[1]);
        educationalAllowanceSal = Integer.parseInt(data[2]);
        medicalAllowanceSal = Integer.parseInt(data[3]);
        houseRentAllowanceSal = Integer.parseInt(data[4]);
        ltaAllowanceSal = Integer.parseInt(data[5]);
        incentivesSal = Integer.parseInt(data[6]);
        specialAllowanceSal = Integer.parseInt(data[7]);
        providentFundSal = Integer.parseInt(data[8]);
        professionTaxSal = Integer.parseInt(data[9]);
        incomeTaxSal = Integer.parseInt(data[10]);
        leavesDeductionsSal = Integer.parseInt(data[11]);
        bankLoanSal = Integer.parseInt(data[12]);
        salaryTitle = data[13];
    }
}
