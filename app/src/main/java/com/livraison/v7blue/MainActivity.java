package com.livraison.v7blue;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {

    private DBHelper dbHelper;
    private SQLiteDatabase db;
    private LinearLayout contentBox;
    private String currentTab = "today";

    private String selectedDate;
    private String selectedTime = "09:00";

    private final int COLOR_BG = Color.rgb(240, 247, 255);
    private final int COLOR_HEADER = Color.rgb(10, 56, 110);
    private final int COLOR_BLUE_BTN = Color.rgb(20, 89, 173);
    private final int COLOR_GREEN_BTN = Color.rgb(22, 130, 74);
    private final int COLOR_ORANGE_BTN = Color.rgb(214, 118, 22);
    private final int COLOR_LIGHT_BTN = Color.rgb(224, 237, 250);
    private final int COLOR_TEXT_DARK = Color.rgb(20, 51, 87);
    private final int COLOR_TEXT_SUB = Color.rgb(31, 87, 143);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        dbHelper = new DBHelper(this);
        db = dbHelper.getWritableDatabase();
        selectedDate = today();

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(COLOR_BG);

        LinearLayout header = new LinearLayout(this);
        header.setBackgroundColor(COLOR_HEADER);
        header.setPadding(dp(14), dp(14), dp(14), dp(14));
        TextView title = new TextView(this);
        title.setText("APPLI DE LIVRAISON");
        title.setTextColor(Color.WHITE);
        title.setTextSize(19);
        title.setTypeface(null, Typeface.BOLD);
        header.addView(title);
        root.addView(header);

        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setPadding(dp(6), dp(6), dp(6), dp(4));
        nav.addView(navButton("Livraisons du Jour", "today"));
        nav.addView(navButton("Toutes les Journées", "all"));
        root.addView(nav);

        ScrollView scrollView = new ScrollView(this);
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f);
        scrollView.setLayoutParams(scrollParams);

        contentBox = new LinearLayout(this);
        contentBox.setOrientation(LinearLayout.VERTICAL);
        contentBox.setPadding(dp(12), dp(10), dp(12), dp(20));
        scrollView.addView(contentBox);
        root.addView(scrollView);

        setContentView(root);
        refresh();
    }

    private Button navButton(String label, final String tab) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextSize(13);
        b.setTypeface(null, Typeface.BOLD);
        b.setTextColor(COLOR_TEXT_DARK);
        b.setBackgroundColor(COLOR_LIGHT_BTN);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(42), 1.0f);
        lp.setMargins(dp(3), 0, dp(3), 0);
        b.setLayoutParams(lp);
        b.setOnClickListener(v -> {
            currentTab = tab;
            refresh();
        });
        return b;
    }

    private void refresh() {
        contentBox.removeAllViews();
        if ("today".equals(currentTab)) {
            showTodayView();
        } else {
            showAllDaysView();
        }
    }

    private void showTodayView() {
        addLabel(contentBox, "NOUVELLE LIVRAISON", 16, true, COLOR_TEXT_DARK);

        Button dateBtn = new Button(this);
        dateBtn.setText("Date : " + selectedDate + "  (Toucher pour choisir)");
        dateBtn.setAllCaps(false);
        dateBtn.setTextSize(14);
        dateBtn.setTextColor(COLOR_TEXT_DARK);
        dateBtn.setBackgroundColor(Color.WHITE);
        dateBtn.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        dateBtn.setPadding(dp(12), dp(10), dp(12), dp(10));
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(46));
        dlp.setMargins(0, dp(4), 0, dp(6));
        dateBtn.setLayoutParams(dlp);
        dateBtn.setOnClickListener(v -> pickDate(selectedDate, newDate -> {
            selectedDate = newDate;
            dateBtn.setText("Date : " + selectedDate + "  (Toucher pour choisir)");
        }));
        contentBox.addView(dateBtn);

        Button timeBtn = new Button(this);
        timeBtn.setText("Heure de livraison : " + selectedTime + "  (Toucher pour choisir)");
        timeBtn.setAllCaps(false);
        timeBtn.setTextSize(14);
        timeBtn.setTextColor(COLOR_TEXT_DARK);
        timeBtn.setBackgroundColor(Color.WHITE);
        timeBtn.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        timeBtn.setPadding(dp(12), dp(10), dp(12), dp(10));
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(46));
        tlp.setMargins(0, dp(2), 0, dp(6));
        timeBtn.setLayoutParams(tlp);
        timeBtn.setOnClickListener(v -> pickTime(selectedTime, newTime -> {
            selectedTime = newTime;
            timeBtn.setText("Heure de livraison : " + selectedTime + "  (Toucher pour choisir)");
        }));
        contentBox.addView(timeBtn);

        EditText placeIn = addField(contentBox, "Lieu de livraison (ex: Analakely, Ivandry...)", "", false, false);
        EditText phoneIn = addField(contentBox, "Numéro téléphone client (ex: 034...)", "", true, false);
        EditText productsIn = addField(contentBox, "Liste des produits (ex: 20 barquettes, 50 gobelets...)", "", false, true);

        addButton(contentBox, "AJOUTER AU TABLEAU DE LIVRAISON", COLOR_BLUE_BTN, Color.WHITE, () -> {
            String place = placeIn.getText().toString().trim();
            String phone = phoneIn.getText().toString().trim();
            String prods = productsIn.getText().toString().trim();

            if (place.isEmpty()) {
                notice("Veuillez saisir le lieu de livraison.");
                return;
            }
            if (prods.isEmpty()) {
                notice("Veuillez saisir la liste des produits.");
                return;
            }

            ContentValues cv = new ContentValues();
            cv.put("deliv_date", selectedDate);
            cv.put("deliv_time", selectedTime);
            cv.put("place", place);
            cv.put("phone", phone);
            cv.put("products", prods);
            cv.put("status", "En attente");
            db.insert("deliveries", null, cv);

            refresh();
            notice("Livraison ajoutée pour le " + selectedDate + " à " + selectedTime + ".");
        });

        String todayStr = today();
        addLabel(contentBox, "TABLEAU DES LIVRAISONS DU JOUR (" + todayStr + ")", 15, true, COLOR_HEADER);
        renderDayTable(todayStr);
    }

    private void showAllDaysView() {
        addLabel(contentBox, "TABLEAUX DES LIVRAISONS PAR JOUR", 16, true, COLOR_TEXT_DARK);
        Cursor dates = db.rawQuery("SELECT DISTINCT deliv_date FROM deliveries ORDER BY deliv_date DESC", null);
        if (dates.getCount() == 0) {
            addLabel(contentBox, "Aucune livraison enregistrée.", 14, false, COLOR_TEXT_DARK);
            dates.close();
            return;
        }
        while (dates.moveToNext()) {
            String d = dates.getString(0);
            addLabel(contentBox, "JOURNÉE DU " + d, 15, true, COLOR_BLUE_BTN);
            renderDayTable(d);
        }
        dates.close();
    }

    private void renderDayTable(String dateStr) {
        Cursor rows = db.rawQuery(
                "SELECT id, deliv_date, deliv_time, place, phone, products, status FROM deliveries WHERE deliv_date=? ORDER BY deliv_time ASC, id ASC",
                new String[]{dateStr});

        if (rows.getCount() == 0) {
            addLabel(contentBox, "Aucune livraison prévue pour le " + dateStr + ".", 14, false, COLOR_TEXT_DARK);
            rows.close();
            return;
        }

        HorizontalScrollView hScroll = new HorizontalScrollView(this);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.setMargins(0, dp(4), 0, dp(14));
        hScroll.setLayoutParams(hlp);

        LinearLayout table = new LinearLayout(this);
        table.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable border = new GradientDrawable();
        border.setColor(Color.WHITE);
        border.setStroke(dp(1), COLOR_HEADER);
        table.setBackground(border);

        LinearLayout headerRow = new LinearLayout(this);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setBackgroundColor(COLOR_HEADER);
        headerRow.addView(tableCell("Date", 95, Color.WHITE, true));
        headerRow.addView(tableCell("Heure", 65, Color.WHITE, true));
        headerRow.addView(tableCell("Lieu", 130, Color.WHITE, true));
        headerRow.addView(tableCell("Numéro", 115, Color.WHITE, true));
        headerRow.addView(tableCell("Liste des produits", 190, Color.WHITE, true));
        headerRow.addView(tableCell("État / Action", 115, Color.WHITE, true));
        table.addView(headerRow);

        int count = 0;
        int doneCount = 0;
        while (rows.moveToNext()) {
            count++;
            final long id = rows.getLong(0);
            final String dDate = rows.getString(1);
            final String dTime = rows.getString(2);
            final String dPlace = rows.getString(3);
            final String dPhone = rows.getString(4);
            final String dProds = rows.getString(5);
            final String dStatus = rows.getString(6);

            boolean isDone = "Livrée".equals(dStatus);
            if (isDone) doneCount++;

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setBackgroundColor(isDone ? Color.rgb(230, 247, 236) : (count % 2 == 0 ? Color.rgb(245, 250, 255) : Color.WHITE));

            row.addView(tableCell(dDate, 95, COLOR_TEXT_DARK, false));
            row.addView(tableCell(dTime, 65, COLOR_BLUE_BTN, true));
            row.addView(tableCell(dPlace, 130, COLOR_TEXT_DARK, true));

            TextView phoneCell = tableCell(dPhone.isEmpty() ? "-" : dPhone, 115, COLOR_TEXT_SUB, true);
            if (!dPhone.isEmpty()) {
                phoneCell.setOnClickListener(v -> {
                    Intent callIntent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + dPhone));
                    startActivity(callIntent);
                });
            }
            row.addView(phoneCell);

            row.addView(tableCell(dProds, 190, COLOR_TEXT_DARK, false));

            TextView statusCell = tableCell(isDone ? "LIVRÉE ✓" : "EN COURS...", 115,
                    isDone ? COLOR_GREEN_BTN : COLOR_ORANGE_BTN, true);
            row.addView(statusCell);

            row.setOnClickListener(v -> showRowActionsDialog(id, dDate, dTime, dPlace, dPhone, dProds, dStatus));

            table.addView(row);
        }
        rows.close();

        LinearLayout footRow = new LinearLayout(this);
        footRow.setOrientation(LinearLayout.HORIZONTAL);
        footRow.setBackgroundColor(COLOR_LIGHT_BTN);
        TextView summary = new TextView(this);
        summary.setText("Total du " + dateStr + " : " + count + " livraison(s)  |  Livrées : " + doneCount + "  |  Restantes : " + (count - doneCount) + "  (Toucher une ligne pour gérer)");
        summary.setTextColor(COLOR_HEADER);
        summary.setTextSize(12);
        summary.setTypeface(null, Typeface.BOLD);
        summary.setPadding(dp(10), dp(8), dp(10), dp(8));
        footRow.addView(summary);
        table.addView(footRow);

        hScroll.addView(table);
        contentBox.addView(hScroll);
    }

    private TextView tableCell(String text, int widthDp, int textColor, boolean bold) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(textColor);
        tv.setTextSize(13);
        if (bold) tv.setTypeface(null, Typeface.BOLD);
        tv.setPadding(dp(8), dp(10), dp(8), dp(10));
        GradientDrawable cellBorder = new GradientDrawable();
        cellBorder.setStroke(1, Color.rgb(210, 225, 242));
        tv.setBackground(cellBorder);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(widthDp), ViewGroup.LayoutParams.MATCH_PARENT);
        tv.setLayoutParams(lp);
        return tv;
    }

    private void showRowActionsDialog(long id, String date, String time, String place, String phone, String prods, String status) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(16), dp(12), dp(16), dp(12));

        TextView info = new TextView(this);
        info.setText("Date : " + date + " à " + time + "\nLieu : " + place + "\nTél : " + (phone.isEmpty() ? "-" : phone) + "\nProduits : " + prods);
        info.setTextColor(COLOR_TEXT_DARK);
        info.setTextSize(14);
        info.setPadding(0, 0, 0, dp(10));
        box.addView(info);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Gérer cette livraison")
                .setView(box)
                .setNegativeButton("Fermer", null)
                .create();

        boolean isDone = "Livrée".equals(status);
        addButton(box, isDone ? "Remettre EN COURS" : "MARQUER COMME LIVRÉE ✓",
                isDone ? COLOR_ORANGE_BTN : COLOR_GREEN_BTN, Color.WHITE, () -> {
                    String newStatus = isDone ? "En attente" : "Livrée";
                    db.execSQL("UPDATE deliveries SET status=? WHERE id=?", new Object[]{newStatus, id});
                    dialog.dismiss();
                    refresh();
                });

        if (!phone.isEmpty()) {
            addButton(box, "Appeler le client (" + phone + ")", COLOR_BLUE_BTN, Color.WHITE, () -> {
                dialog.dismiss();
                startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phone)));
            });
        }

        addButton(box, "Modifier les infos", COLOR_LIGHT_BTN, COLOR_TEXT_DARK, () -> {
            dialog.dismiss();
            editDeliveryDialog(id, date, time, place, phone, prods);
        });

        addButton(box, "Supprimer cette livraison", Color.rgb(200, 45, 45), Color.WHITE, () -> {
            db.execSQL("DELETE FROM deliveries WHERE id=?", new Object[]{id});
            dialog.dismiss();
            refresh();
        });

        dialog.show();
    }

    private void editDeliveryDialog(long id, String oldDate, String oldTime, String oldPlace, String oldPhone, String oldProds) {
        ScrollView sv = new ScrollView(this);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(16), dp(12), dp(16), dp(12));
        sv.addView(layout);

        final String[] tempDate = {oldDate};
        final String[] tempTime = {oldTime};

        Button dBtn = new Button(this);
        dBtn.setText("Date : " + tempDate[0]);
        dBtn.setAllCaps(false);
        dBtn.setOnClickListener(v -> pickDate(tempDate[0], nd -> {
            tempDate[0] = nd;
            dBtn.setText("Date : " + nd);
        }));
        layout.addView(dBtn);

        Button tBtn = new Button(this);
        tBtn.setText("Heure : " + tempTime[0]);
        tBtn.setAllCaps(false);
        tBtn.setOnClickListener(v -> pickTime(tempTime[0], nt -> {
            tempTime[0] = nt;
            tBtn.setText("Heure : " + nt);
        }));
        layout.addView(tBtn);

        EditText pIn = addField(layout, "Lieu de livraison", oldPlace, false, false);
        EditText phIn = addField(layout, "Numéro téléphone", oldPhone, true, false);
        EditText prIn = addField(layout, "Liste des produits", oldProds, false, true);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Modifier la livraison")
                .setView(sv)
                .setNegativeButton("Annuler", null)
                .create();

        addButton(layout, "ENREGISTRER", COLOR_BLUE_BTN, Color.WHITE, () -> {
            String np = pIn.getText().toString().trim();
            String npr = prIn.getText().toString().trim();
            if (np.isEmpty() || npr.isEmpty()) {
                notice("Lieu et produits obligatoires.");
                return;
            }
            db.execSQL("UPDATE deliveries SET deliv_date=?, deliv_time=?, place=?, phone=?, products=? WHERE id=?",
                    new Object[]{tempDate[0], tempTime[0], np, phIn.getText().toString().trim(), npr, id});
            dialog.dismiss();
            refresh();
        });

        dialog.show();
    }

    private interface OnValuePicked {
        void onPicked(String value);
    }

    private void pickDate(String currentStr, OnValuePicked callback) {
        Calendar cal = Calendar.getInstance();
        try {
            String[] parts = currentStr.split("-");
            cal.set(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]) - 1, Integer.parseInt(parts[2]));
        } catch (Exception ignored) {
        }
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            String formatted = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth);
            callback.onPicked(formatted);
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void pickTime(String currentStr, OnValuePicked callback) {
        int hour = 9, minute = 0;
        try {
            String[] parts = currentStr.split(":");
            hour = Integer.parseInt(parts[0]);
            minute = Integer.parseInt(parts[1]);
        } catch (Exception ignored) {
        }
        new TimePickerDialog(this, (view, hourOfDay, min) -> {
            String formatted = String.format(Locale.US, "%02d:%02d", hourOfDay, min);
            callback.onPicked(formatted);
        }, hour, minute, true).show();
    }

    private TextView addLabel(LinearLayout parent, String text, int sp, boolean bold, int color) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(sp);
        tv.setTextColor(color);
        if (bold) tv.setTypeface(null, Typeface.BOLD);
        tv.setPadding(0, dp(6), 0, dp(4));
        parent.addView(tv);
        return tv;
    }

    private EditText addField(LinearLayout parent, String hint, String value, boolean phoneType, boolean multiLine) {
        EditText et = new EditText(this);
        et.setHint(hint);
        et.setText(value);
        if (phoneType) {
            et.setInputType(InputType.TYPE_CLASS_PHONE);
            et.setSingleLine(true);
        } else if (multiLine) {
            et.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
            et.setMinLines(2);
        } else {
            et.setSingleLine(true);
        }
        et.setBackgroundColor(Color.WHITE);
        et.setPadding(dp(12), dp(10), dp(12), dp(10));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(3), 0, dp(6));
        et.setLayoutParams(lp);
        parent.addView(et);
        return et;
    }

    private void addButton(LinearLayout parent, String text, int bgColor, int txtColor, Runnable action) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(14);
        b.setTypeface(null, Typeface.BOLD);
        b.setBackgroundColor(bgColor);
        b.setTextColor(txtColor);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(44));
        lp.setMargins(0, dp(4), 0, dp(6));
        b.setLayoutParams(lp);
        b.setOnClickListener(v -> action.run());
        parent.addView(b);
    }

    private void notice(String msg) {
        new AlertDialog.Builder(this)
                .setTitle("Appli de Livraison")
                .setMessage(msg)
                .setPositiveButton("OK", null)
                .show();
    }

    private String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    private int dp(int val) {
        return Math.round(val * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        if (db != null && db.isOpen()) db.close();
        super.onDestroy();
    }

    private static class DBHelper extends SQLiteOpenHelper {
        DBHelper(Context context) {
            super(context, "gestion_livraison.db", null, 1);
        }

        @Override
        public void onCreate(SQLiteDatabase db) {
            db.execSQL("CREATE TABLE IF NOT EXISTS deliveries(" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "deliv_date TEXT NOT NULL," +
                    "deliv_time TEXT NOT NULL," +
                    "place TEXT NOT NULL," +
                    "phone TEXT NOT NULL DEFAULT ''," +
                    "products TEXT NOT NULL," +
                    "status TEXT NOT NULL DEFAULT 'En attente')");
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        }
    }
}
