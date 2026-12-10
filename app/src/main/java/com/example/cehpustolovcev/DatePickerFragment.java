package com.example.cehpustolovcev;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;

import java.util.Calendar;

/** Lekcija DatePicker: DialogFragment z DatePickerDialog, rezultat pošlje prek Fragment Result API. */
public class DatePickerFragment extends DialogFragment {

    public static final String REQUEST = "datum_request";
    public static final String YEAR = "year";
    public static final String MONTH = "month";
    public static final String DAY = "day";

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        Calendar danes = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(
                requireContext(),
                (view, leto, mesec, dan) -> {
                    Bundle rezultat = new Bundle();
                    rezultat.putInt(YEAR, leto);
                    rezultat.putInt(MONTH, mesec);
                    rezultat.putInt(DAY, dan);
                    getParentFragmentManager().setFragmentResult(REQUEST, rezultat);
                },
                danes.get(Calendar.YEAR),
                danes.get(Calendar.MONTH),
                danes.get(Calendar.DAY_OF_MONTH));

        // Naloge ne morejo imeti roka v preteklosti
        dialog.getDatePicker().setMinDate(danes.getTimeInMillis() - 1000);
        return dialog;
    }
}
