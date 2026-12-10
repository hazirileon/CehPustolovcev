package com.example.cehpustolovcev;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

/**
 * Prvi zaslon: ustvarjanje junaka.
 * Vsebuje: Button + poslušalec, EditText/TextView, Spinner, CheckBox, RadioButton,
 * Toast + strings.xml, Intent za nov Activity in robni sij (EdgeGlowView).
 */
public class MainActivity extends AppCompatActivity {

    public static final String EXTRA_IME = "ime";
    public static final String EXTRA_RAZRED = "razred";
    public static final String EXTRA_TEZAVNOST = "tezavnost";
    public static final String EXTRA_OPREMA = "oprema";
    public static final String EXTRA_BARVA = "barva";

    // Barva sija za vsak razred (vrstni red kot v strings.xml → razredi)
    private static final int[] BARVE_RAZREDOV = {
            0xFFFF5A4E, // Bojevnik – rdeča
            0xFF9B6BFF, // Čarovnik – vijolična
            0xFF57F58B, // Lokostrelec – zelena
            0xFFFFE27A, // Zdravilec – zlata
            0xFF4FC3F7  // Senčni morilec – modra
    };

    private EdgeGlowView glow;
    private boolean prviIzbor = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // --- Posebni učinki: robni sij nad vsebino v FrameLayout ---
        FrameLayout root = findViewById(R.id.root);
        glow = new EdgeGlowView(this);
        root.addView(glow, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
        glow.setEffect(EdgeGlowView.Effect.AURORA);
        glow.setDirection(EdgeGlowView.Direction.BOTH_SIDES);
        glow.setGlowColor(0xFFE8B851);
        glow.replay();

        // --- Gumb in poslušalec: pozdrav junaka ---
        EditText editIme = findViewById(R.id.editIme);
        Button btnPozdravi = findViewById(R.id.btnPozdravi);
        Button btnPocisti = findViewById(R.id.btnPocisti);
        TextView txtPozdrav = findViewById(R.id.txtPozdrav);

        btnPozdravi.setOnClickListener(v -> {
            String ime = editIme.getText().toString().trim();
            if (ime.isEmpty()) {
                txtPozdrav.setText(R.string.napaka_ime);
            } else {
                txtPozdrav.setText(getString(R.string.pozdrav, ime));
            }
        });

        btnPocisti.setOnClickListener(v -> {
            editIme.setText("");
            txtPozdrav.setText("");
        });

        // --- Spinner: izbira razreda ---
        Spinner spinnerRazred = findViewById(R.id.spinnerRazred);
        String[] razredi = getResources().getStringArray(R.array.razredi);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                razredi);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRazred.setAdapter(adapter);

        spinnerRazred.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (prviIzbor) { // ob zagonu Android sam izbere prvi element
                    prviIzbor = false;
                    return;
                }
                glow.setGlowColor(BARVE_RAZREDOV[position]);
                glow.setEffect(EdgeGlowView.Effect.MIST);
                glow.replay();
                Toast.makeText(MainActivity.this,
                        getString(R.string.toast_razred, razredi[position]),
                        Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        // --- RadioGroup in CheckBox ---
        RadioGroup groupTezavnost = findViewById(R.id.groupTezavnost);
        CheckBox checkMec = findViewById(R.id.checkMec);
        CheckBox checkScit = findViewById(R.id.checkScit);
        CheckBox checkNapoj = findViewById(R.id.checkNapoj);
        CheckBox checkZvitek = findViewById(R.id.checkZvitek);

        // --- Odpiranje novega Activitija z Intentom ---
        Button btnVstopi = findViewById(R.id.btnVstopi);
        btnVstopi.setOnClickListener(v -> {
            String ime = editIme.getText().toString().trim();
            if (ime.isEmpty()) {
                editIme.setError(getString(R.string.napaka_ime));
                Toast.makeText(this, R.string.napaka_ime, Toast.LENGTH_SHORT).show();
                return;
            }

            int izbranId = groupTezavnost.getCheckedRadioButtonId();
            if (izbranId == -1) {
                Toast.makeText(this, R.string.napaka_tezavnost, Toast.LENGTH_SHORT).show();
                return;
            }
            RadioButton izbrana = findViewById(izbranId);

            List<String> oprema = new ArrayList<>();
            if (checkMec.isChecked()) oprema.add(checkMec.getText().toString());
            if (checkScit.isChecked()) oprema.add(checkScit.getText().toString());
            if (checkNapoj.isChecked()) oprema.add(checkNapoj.getText().toString());
            if (checkZvitek.isChecked()) oprema.add(checkZvitek.getText().toString());
            String opremaBesedilo = oprema.isEmpty()
                    ? getString(R.string.brez_opreme)
                    : String.join(", ", oprema);

            int pozicija = spinnerRazred.getSelectedItemPosition();

            Toast.makeText(this, getString(R.string.toast_vstop, ime), Toast.LENGTH_LONG).show();

            Intent intent = new Intent(MainActivity.this, TablaNalogActivity.class);
            intent.putExtra(EXTRA_IME, ime);
            intent.putExtra(EXTRA_RAZRED, spinnerRazred.getSelectedItem().toString());
            intent.putExtra(EXTRA_TEZAVNOST, izbrana.getText().toString());
            intent.putExtra(EXTRA_OPREMA, opremaBesedilo);
            intent.putExtra(EXTRA_BARVA, BARVE_RAZREDOV[pozicija]);
            startActivity(intent);
        });
    }
}
