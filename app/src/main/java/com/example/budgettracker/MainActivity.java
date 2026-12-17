/*
 * MainActivity.java
 * ------------------------------------------------------------
 * WHAT:  The first screen that opens. It holds:
 *          - the black top bar with the ⋮ menu (menu_main.xml)
 *          - the 3 tabs Expenses / Map / Summary (TabLayout + ViewPager2)
 *        and runs the menu actions:
 *          - Export (share icon, always visible): my_expenses.csv to the Share sheet
 *          - Save CSV file / Import CSV (BONUS, Portability)
 *          - About -> AboutActivity
 *          - Clear this month (asks first, deletes only the month shown)
 *          - Clear all (asks first, then empties the database)
 * LAYOUT: activity_main.xml
 * CHECKLIST: Empty Activity, Tabbed Activity, Menu with showAsAction
 *            never + always, Data Persistency (CSV + Room)
 */
package com.example.budgettracker;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    TabLayoutMediator mediator;

    // CSV FILES (Portability). Android shows its own file screens, and gives us back a Uri
    // (an address of the file). Same registerForActivityResult idea as "Pick on map".

    // 1. "Save CSV file": the user picks a folder + name, we write the text into it
    ActivityResultLauncher<String> saveCsvFile = registerForActivityResult(
            new ActivityResultContracts.CreateDocument("text/csv"),
            uri -> {
                if (uri != null) writeCsvTo(uri);   // null = the user pressed back
            });

    // 2. "Import CSV": the user picks a file, we read it
    ActivityResultLauncher<String[]> openCsvFile = registerForActivityResult(
            new ActivityResultContracts.OpenDocument(),
            uri -> {
                if (uri != null) importCsvFrom(uri);
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        TabLayout tabs = findViewById(R.id.tabs);
        ViewPager2 pager = findViewById(R.id.pager);
        String[] names = getResources().getStringArray(R.array.tabs);

        pager.setAdapter(new TabsAdapter(this));   // TabsAdapter decides which fragment is in each tab

        // On the Map tab, a finger drag should move the MAP, not swipe to another tab.
        // So swiping is switched off only while the Map tab (position 1) is shown.
        pager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                pager.setUserInputEnabled(position != 1);
            }
        });

        // keeps the tab bar and the swiping in sync
        mediator = new TabLayoutMediator(tabs, pager,
                (tab, position) -> tab.setText(names[position]));
        mediator.attach();
    }

    @Override
    protected void onDestroy() {
        mediator.detach();   // unhook the tabs when the screen closes
        super.onDestroy();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        // which menu item was tapped? one if / else if per item

        if (id == R.id.menuExport) {
            exportCsv();
            return true;
        }
        else if (id == R.id.menuSaveCsv) {
            // no expenses = nothing to write, so don't open the file screen
            if (ExpenseStore.expenses.isEmpty()) {
                Toast.makeText(this, "Nothing to save yet", Toast.LENGTH_SHORT).show();
            } else {
                saveCsvFile.launch("my_expenses.csv");   // suggested file name
            }
            return true;
        }
        else if (id == R.id.menuImportCsv) {
            openCsvFile.launch(new String[]{"*/*"});   // any file; we check the lines ourselves
            return true;
        }
        else if (id == R.id.menuAbout) {
            Intent intent = new Intent(MainActivity.this, AboutActivity.class);
            startActivity(intent);
            return true;
        }
        else if (id == R.id.menuClearMonth) {
            // the month the tabs are showing, e.g. "12/2026" and "December 2026"
            String key = String.format("%02d/%d", ExpensesFragment.month, ExpensesFragment.year);
            String name = ExpensesFragment.MONTH_NAMES[ExpensesFragment.month - 1] + " " + ExpensesFragment.year;

            // count this month's expenses first: none = nothing to delete
            int count = 0;
            for (Expense e : ExpenseStore.expenses) {
                if (e.getMonth().equals(key)) {
                    count++;
                }
            }
            if (count == 0) {
                Toast.makeText(this, "No expenses in " + name, Toast.LENGTH_SHORT).show();
                return true;
            }

            // ask first, then delete only this month on the worker and reload the tabs
            new AlertDialog.Builder(this)
                    .setTitle("Delete " + name + "?")
                    .setMessage(count + (count == 1 ? " expense" : " expenses") + " of " + name + " will be deleted. Other months stay.")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        ExpenseDb db = ExpenseStore.get(this);
                        ExpenseStore.IO.execute(() -> {
                            db.expenses().deleteMonth(key);
                            runOnUiThread(() -> recreate());
                        });
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            return true;
        }
        else if (id == R.id.menuClearAll) {
            // ask first, then empty the whole table on the worker and reload the tabs
            new AlertDialog.Builder(this)
                    .setTitle("Delete ALL expenses?")
                    .setMessage("Every month will be emptied. Tip: Save CSV file first as a backup.")
                    .setPositiveButton("Delete all", (dialog, which) -> {
                        ExpenseDb db = ExpenseStore.get(this);
                        ExpenseStore.IO.execute(() -> {
                            db.expenses().deleteAll();
                            runOnUiThread(() -> recreate());
                        });
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    // The CSV text: a header line, then one line per expense.
    // Used by Export (Share sheet) AND Save CSV file, so both give the same columns.
    String buildCsv() {
        StringBuilder csv = new StringBuilder();
        csv.append("date,note,category,payment,amount,essential,repeats,lat,lng\n");
        // one CSV line per expense, columns in the same order as the header
        for (Expense e : ExpenseStore.expenses) {
            csv.append(e.date).append(",")
                    .append(e.note.replace(",", " ")).append(",")   // a comma in the note would break the columns
                    .append(e.category).append(",")
                    .append(e.payment).append(",")
                    .append(String.format(Locale.US, "%.2f", e.amount)).append(",")
                    .append(e.essential).append(",")
                    .append(e.repeats).append(",");
            // a map pin is optional: write lat,lng only if there is one
            if (e.hasPlace) {
                csv.append(e.lat).append(",").append(e.lng);
            } else {
                csv.append(",");   // empty lat and lng
            }
            csv.append("\n");
        }
        return csv.toString();
    }

    // Export (share icon): writes my_expenses.csv into the app's cache folder,
    // then hands that FILE to the Share sheet (Gmail attaches it, Drive saves it).
    void exportCsv() {
        // nothing saved yet -> just a message, no empty Share sheet
        if (ExpenseStore.expenses.isEmpty()) {
            Toast.makeText(this, "Nothing to export yet", Toast.LENGTH_SHORT).show();
            return;
        }
        // try: writing a file can fail, so catch it instead of crashing
        try {
            // 1. write the CSV text into a file in the app's private cache folder
            File file = new File(getCacheDir(), "my_expenses.csv");
            try (FileOutputStream out = new FileOutputStream(file)) {
                out.write(buildCsv().getBytes());
            }

            // 2. other apps can't open our private folder, so FileProvider gives the file
            //    a safe content:// address (set up in AndroidManifest + res/xml/file_paths.xml)
            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", file);

            // 3. implicit Intent: Android asks which app gets the file
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("text/csv");
            share.putExtra(Intent.EXTRA_SUBJECT, "My expenses (CSV)");
            share.putExtra(Intent.EXTRA_STREAM, uri);                  // the file itself
            share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);     // let that app read it
            startActivity(Intent.createChooser(share, "Export expenses"));
        } catch (Exception ex) {
            Toast.makeText(this, "Could not export the file", Toast.LENGTH_SHORT).show();
        }
    }

    // Save CSV file: write the same text into the file the user created
    void writeCsvTo(Uri uri) {
        // try: writing a file can fail (no space, no permission), so catch it instead of crashing
        try (OutputStream out = getContentResolver().openOutputStream(uri)) {
            out.write(buildCsv().getBytes());
            Toast.makeText(this, "Saved " + ExpenseStore.expenses.size() + " expenses", Toast.LENGTH_SHORT).show();
        } catch (Exception ex) {
            Toast.makeText(this, "Could not save the file", Toast.LENGTH_SHORT).show();
        }
    }

    // Import CSV: read the file line by line on the worker, turn each line back
    // into an Expense, skip exact duplicates, insert the rest into Room.
    void importCsvFrom(Uri uri) {
        ExpenseDb db = ExpenseStore.get(this);
        ExpenseStore.IO.execute(() -> {
            int added = 0, skipped = 0;
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(getContentResolver().openInputStream(uri)))) {

                // what's already saved, as "date|note|category|amount" keys
                HashSet<String> existing = new HashSet<>();
                List<Expense> rows = db.expenses().getAll();
                // loop: remember every saved expense so we can spot duplicates
                for (Expense e : rows) {
                    existing.add(keyOf(e));
                }

                // while loop: read one line at a time until the end of the file (null)
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.trim().isEmpty() || line.startsWith("date,")) {
                        continue;   // empty line or the header
                    }
                    try {
                        // -1 keeps the empty lat,lng at the end as "" instead of dropping them
                        String[] f = line.split(",", -1);
                        Expense e = new Expense(
                                Double.parseDouble(f[4]),      // amount
                                f[0],                          // date
                                f[1],                          // note
                                f[2],                          // category
                                f[3],                          // payment
                                Boolean.parseBoolean(f[5]),    // essential
                                Boolean.parseBoolean(f[6]));   // repeats
                        // lat and lng present? then this expense has a map pin
                        if (f.length >= 9 && !f[7].isEmpty() && !f[8].isEmpty()) {
                            e.hasPlace = true;
                            e.lat = Double.parseDouble(f[7]);
                            e.lng = Double.parseDouble(f[8]);
                        }
                        if (existing.contains(keyOf(e))) {
                            skipped++;   // already in the app: don't add it twice
                            continue;
                        }
                        db.expenses().insert(e);
                        existing.add(keyOf(e));
                        added++;
                    } catch (Exception badLine) {
                        skipped++;   // a broken line must not crash the import
                    }
                }
            } catch (Exception ex) {
                runOnUiThread(() -> Toast.makeText(this, "Could not read the file", Toast.LENGTH_SHORT).show());
                return;
            }

            String msg = "Imported " + added + ", skipped " + skipped;
            runOnUiThread(() -> {
                Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                recreate();   // reload the tabs so the new expenses show
            });
        });
    }

    // same expense = same date, note, category and amount
    String keyOf(Expense e) {
        return e.date + "|" + e.note.replace(",", " ") + "|" + e.category + "|"
                + String.format(Locale.US, "%.2f", e.amount);
    }
}
