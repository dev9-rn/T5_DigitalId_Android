package ai.tech5.digitalid.dialog;


import android.app.DatePickerDialog;
import android.app.Dialog;
import android.os.Bundle;

import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.FragmentManager;

import java.util.Calendar;
import java.util.Date;


public class DatePickerFragment extends DialogFragment {
    DatePickerDialog.OnDateSetListener onDateSetListener;
    private int year;
    private int month;
    private int day;


    private void setCallBack(DatePickerDialog.OnDateSetListener ondate) {
        onDateSetListener = ondate;
    }

    @Override
    public void setArguments(Bundle args) {
        super.setArguments(args);
        year = args.getInt("year");
        month = args.getInt("month");
        day = args.getInt("day");
    }

    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        DatePickerDialog datePickerDialog = new DatePickerDialog(getActivity(), onDateSetListener, year, month, day);
        // Create the new DatePickerDialog instance.

        datePickerDialog.getDatePicker().setMaxDate(Calendar.getInstance().getTimeInMillis());
        return datePickerDialog;
    }


    public void showDatePicker(Date date, FragmentManager fragmentManager, DatePickerDialog.OnDateSetListener onDobSetListener) {


        /**
         * Set Up Current Date Into dialog
         */
        Calendar calender;
        if (date == null) {
            calender = Calendar.getInstance();
        } else {
            calender = Calendar.getInstance();
            calender.setTime(date);
        }

        Bundle args = new Bundle();
        args.putInt("year", calender.get(Calendar.YEAR));
        args.putInt("month", calender.get(Calendar.MONTH));
        args.putInt("day", calender.get(Calendar.DAY_OF_MONTH));
        this.setArguments(args);

        /**
         * Set Call back to capture selected date
         */

        this.setCallBack(onDobSetListener);

        this.show(fragmentManager, "Date Picker");

    }

}  