package com.example.cehpustolovcev;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/**
 * Drugi zaslon: oglasna tabla nalog.
 * Vsebuje: RecyclerView + Adapter, DatePicker, Spinner, Toast, Notification,
 * finish() za vrnitev in robni sij ob opravljeni nalogi.
 */
public class TablaNalogActivity extends AppCompatActivity {

    private static final String KANAL_ID = "opomniki_nalog";
    private static final int OBVESTILO_ID = 1001;

    private final List<Naloga> naloge = new ArrayList<>();
    private NalogaAdapter adapter;
    private EdgeGlowView glow;

    private String ime;
    private String razred;
    private String tezavnost;
    private String oprema;
    private int barva;

    // Izbrani datum (-1 = ni izbran)
    private int izbranoLeto = -1;
    private int izbranMesec;
    private int izbranDan;

    private TextView txtDatum;

    // Lekcija Notifications: zahteva za dovoljenje POST_NOTIFICATIONS (Android 13+)
    private final ActivityResultLauncher<String> zahtevaDovoljenja =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), odobreno -> {
                if (odobreno) {
                    prikaziObvestilo();
                } else {
                    Toast.makeText(this, R.string.dovoljenje_zavrnjeno, Toast.LENGTH_LONG).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tabla_nalog);

        preberiJunaka(getIntent());

        // --- Robni sij ---
        FrameLayout root = findViewById(R.id.root);
        glow = new EdgeGlowView(this);
        root.addView(glow, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
        glow.setGlowColor(barva);
        glow.setEffect(EdgeGlowView.Effect.WAVE);
        glow.setDirection(EdgeGlowView.Direction.LEFT_TO_RIGHT);
        glow.replay();

        prikaziJunaka();

        // --- RecyclerView + Adapter ---
        naloge.add(new Naloga("Očisti podzemlje pod gradom", 2026, 11, 20, "100 zlatnikov"));
        naloge.add(new Naloga("Najdi izgubljeni amulet", 2026, 11, 24, "Redek artefakt"));

        RecyclerView recycler = findViewById(R.id.recyclerNaloge);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NalogaAdapter(naloge, new NalogaAdapter.OnNalogaListener() {
            @Override
            public void onKlik(int pozicija) {
                Naloga n = naloge.get(pozicija);
                n.setOpravljena(!n.isOpravljena());
                adapter.notifyItemChanged(pozicija);
                if (n.isOpravljena()) {
                    glow.setEffect(EdgeGlowView.Effect.ECHO);
                    glow.setDirection(EdgeGlowView.Direction.BOTH_SIDES);
                    glow.replay();
                    Toast.makeText(TablaNalogActivity.this,
                            getString(R.string.toast_opravljena, n.getNaslov()),
                            Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(TablaNalogActivity.this,
                            getString(R.string.toast_odprta, n.getNaslov()),
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onDolgKlik(int pozicija) {
                Naloga n = naloge.remove(pozicija);
                adapter.notifyItemRemoved(pozicija);
                Toast.makeText(TablaNalogActivity.this,
                        getString(R.string.toast_izbrisana, n.getNaslov()),
                        Toast.LENGTH_SHORT).show();
            }
        });
        recycler.setAdapter(adapter);

        // --- Spinner z nagradami ---
        Spinner spinnerNagrada = findViewById(R.id.spinnerNagrada);
        ArrayAdapter<String> nagradeAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                getResources().getStringArray(R.array.nagrade));
        nagradeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerNagrada.setAdapter(nagradeAdapter);

        // --- DatePicker (DialogFragment + Fragment Result API) ---
        txtDatum = findViewById(R.id.txtDatum);
        Button btnDatum = findViewById(R.id.btnDatum);
        btnDatum.setOnClickListener(v ->
                new DatePickerFragment().show(getSupportFragmentManager(), "datePicker"));

        getSupportFragmentManager().setFragmentResultListener(
                DatePickerFragment.REQUEST, this, (kljuc, rezultat) -> {
                    izbranoLeto = rezultat.getInt(DatePickerFragment.YEAR);
                    izbranMesec = rezultat.getInt(DatePickerFragment.MONTH);
                    izbranDan = rezultat.getInt(DatePickerFragment.DAY);
                    txtDatum.setText(getString(R.string.datum_format,
                            izbranDan, izbranMesec + 1, izbranoLeto));
                });

        // --- Dodajanje naloge ---
        EditText editNaloga = findViewById(R.id.editNaloga);
        Button btnDodaj = findViewById(R.id.btnDodaj);
        btnDodaj.setOnClickListener(v -> {
            String naslov = editNaloga.getText().toString().trim();
            if (naslov.isEmpty()) {
                Toast.makeText(this, R.string.napaka_naloga, Toast.LENGTH_SHORT).show();
                return;
            }
            if (izbranoLeto == -1) {
                Toast.makeText(this, R.string.napaka_datum, Toast.LENGTH_SHORT).show();
                return;
            }
            naloge.add(0, new Naloga(naslov, izbranoLeto, izbranMesec, izbranDan,
                    spinnerNagrada.getSelectedItem().toString()));
            adapter.notifyItemInserted(0);
            recycler.scrollToPosition(0);

            editNaloga.setText("");
            izbranoLeto = -1;
            txtDatum.setText(R.string.ni_datuma);
            Toast.makeText(this, R.string.toast_dodana, Toast.LENGTH_SHORT).show();
        });

        // --- Notification ---
        ustvariKanal();
        Button btnOpomnik = findViewById(R.id.btnOpomnik);
        btnOpomnik.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                    && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                zahtevaDovoljenja.launch(Manifest.permission.POST_NOTIFICATIONS);
            } else {
                prikaziObvestilo();
            }
        });

        // --- Vrnitev na prejšnji zaslon ---
        Button btnNazaj = findViewById(R.id.btnNazaj);
        btnNazaj.setOnClickListener(v -> finish());
    }

    // Ko uporabnik tapne obvestilo in je zaslon že odprt (singleTop)
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        glow.replay();
    }

    private void preberiJunaka(Intent intent) {
        ime = intent.getStringExtra(MainActivity.EXTRA_IME);
        razred = intent.getStringExtra(MainActivity.EXTRA_RAZRED);
        tezavnost = intent.getStringExtra(MainActivity.EXTRA_TEZAVNOST);
        oprema = intent.getStringExtra(MainActivity.EXTRA_OPREMA);
        barva = intent.getIntExtra(MainActivity.EXTRA_BARVA, 0xFFE8B851);
        if (ime == null) ime = "Neznanec";
        if (razred == null) razred = "?";
        if (tezavnost == null) tezavnost = "?";
        if (oprema == null) oprema = getString(R.string.brez_opreme);
    }

    private void prikaziJunaka() {
        TextView txtJunak = findViewById(R.id.txtJunak);
        txtJunak.setText(getString(R.string.junak_info, ime, razred, tezavnost, oprema));
    }

    /** Android 8+ potrebuje NotificationChannel. */
    private void ustvariKanal() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel kanal = new NotificationChannel(
                    KANAL_ID,
                    getString(R.string.kanal_ime),
                    NotificationManager.IMPORTANCE_DEFAULT);
            kanal.setDescription(getString(R.string.kanal_opis));
            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.createNotificationChannel(kanal);
        }
    }

    private void prikaziObvestilo() {
        // Poiščemo prvo odprto nalogo
        Naloga naslednja = null;
        for (Naloga n : naloge) {
            if (!n.isOpravljena()) {
                naslednja = n;
                break;
            }
        }
        if (naslednja == null) {
            Toast.makeText(this, R.string.prazna_tabla, Toast.LENGTH_SHORT).show();
            return;
        }

        // Dotik obvestila odpre ta zaslon (z istimi podatki o junaku)
        Intent odpri = new Intent(this, TablaNalogActivity.class);
        odpri.putExtras(getIntent());
        odpri.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, odpri,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, KANAL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(getString(R.string.obvestilo_naslov, ime))
                .setContentText(getString(R.string.obvestilo_besedilo, naslednja.getNaslov()))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
                || ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED) {
            NotificationManagerCompat.from(this).notify(OBVESTILO_ID, builder.build());
        }
    }
}
