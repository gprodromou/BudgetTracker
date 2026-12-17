/*
 * AddExpenseActivity.java
 * ------------------------------------------------------------
 * WHAT:  The form screen. ONE screen does both jobs:
 *          - ADD  a new expense   (opened by the + button, no extras)
 *          - EDIT an old expense  (opened by Details, with a Bundle)
 *        It reads every field, checks it (validation), builds an
 *        Expense and saves it to Room on the background worker.
 * LAYOUT: activity_add_expense.xml (white cards on a grey page)
 * CHECKLIST: Empty Activity, Intent with bundle (receives it), EditTexts,
 *            RadioButtons, CheckBoxes, Switch, Linear Vertical with margins
 */
package com.example.budgettracker;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AddExpenseActivity extends AppCompatActivity {

    // key for the Bundle that DetailsActivity sends when we EDIT
    public static final String KEY_EDIT_INDEX = "edit_index";
    int editIndex = -1;   // -1 = adding a new expense, anything else = editing that one

    // The widgets this screen reads (up here so every method can use them)
    EditText editAmount, editDate, editNote;
    RadioGroup radioGroupCategory, radioGroupPayment;
    Switch switchEssential;
    CheckBox checkRepeats;
    TextView textPlace;

    // The place picked on the map (which is optional)
    boolean hasPlace = false;
    double lat, lng;

    // Opens PickPlaceActivity and receives its answer (the coordinates actually)
    ActivityResultLauncher<Intent> pickPlace = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                // only when the user pressed "Use this place" (not Back)
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    lat = result.getData().getDoubleExtra(PickPlaceActivity.KEY_LAT, 0);
                    lng = result.getData().getDoubleExtra(PickPlaceActivity.KEY_LNG, 0);
                    hasPlace = true;
                    showPlace();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_expense);

        // connect every Java variable to its XML widget by id
        editAmount = findViewById(R.id.editAmount);
        editDate = findViewById(R.id.editDate);
        editNote = findViewById(R.id.editNote);
        radioGroupCategory = findViewById(R.id.radioGroupCategory);
        radioGroupPayment = findViewById(R.id.radioGroupPayment);
        switchEssential = findViewById(R.id.switchEssential);
        checkRepeats = findViewById(R.id.checkRepeats);
        textPlace = findViewById(R.id.textPlace);

        // open the bag from Details (it's empty/null when we came from the + button)
        Bundle bundle = getIntent().getExtras();
        if (bundle != null) {
            editIndex = bundle.getInt(KEY_EDIT_INDEX, -1);
        }

        // EDIT mode: fill the form with the old values so the user can change them
        if (editIndex >= 0 && editIndex < ExpenseStore.expenses.size()) {
            Expense e = ExpenseStore.expenses.get(editIndex);
            setTitle("Edit expense");
            editAmount.setText(String.valueOf(e.amount));
            editDate.setText(e.date);
            editNote.setText(e.note);
            checkByText(radioGroupCategory, e.category);
            checkByText(radioGroupPayment, e.payment);
            switchEssential.setChecked(e.essential);
            checkRepeats.setChecked(e.repeats);
            hasPlace = e.hasPlace;
            lat = e.lat;
            lng = e.lng;
        } else {
            // new expense: today's date is already filled in
            String today = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
            editDate.setText(today);
        }
        showPlace();

        // tapping the date opens a calendar instead of the keyboard
        editDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePicker();
            }
        });

        Button buttonPickPlace = findViewById(R.id.buttonPickPlace);
        buttonPickPlace.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AddExpenseActivity.this, PickPlaceActivity.class);
                if (hasPlace) {   // already has a place? start the map on the old pin
                    intent.putExtra(PickPlaceActivity.KEY_LAT, lat);
                    intent.putExtra(PickPlaceActivity.KEY_LNG, lng);
                }
                pickPlace.launch(intent);
            }
        });

        Button buttonSave = findViewById(R.id.buttonSave);
        buttonSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveExpense();
            }
        });
    }

    // ticks the radio button whose text matches, e.g. "Food"
    void checkByText(RadioGroup group, String text) {
        // loop over every RadioButton inside the group...
        for (int i = 0; i < group.getChildCount(); i++) {
            RadioButton rb = (RadioButton) group.getChildAt(i);
            // ...and tick the one whose label matches the saved value
            if (rb.getText().toString().equals(text)) {
                rb.setChecked(true);
            }
        }
    }

    // Opens a calendar on the date that is in the box, then writes the picked day back as dd/mm/yyyy
    void showDatePicker() {
        Calendar c = Calendar.getInstance();
        String d = editDate.getText().toString();
        // if the box already has a full date, open the calendar on that day
        if (d.length() == 10) {
            try {
                int day = Integer.parseInt(d.substring(0, 2));
                int mon = Integer.parseInt(d.substring(3, 5));
                int yr = Integer.parseInt(d.substring(6));
                c.set(yr, mon - 1, day);   // Calendar months start at 0
            } catch (NumberFormatException ignored) { }   // bad text: just open on today
        }
        DatePickerDialog dialog = new DatePickerDialog(this,
                (picker, y, m, day) -> editDate.setText(
                        String.format(Locale.US, "%02d/%02d/%d", day, m + 1, y)),
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    // "Place: 35.1856, 33.3823" or "Place: not set"
    void showPlace() {
        if (hasPlace) {
            textPlace.setText(String.format(Locale.US, "Place: %.4f, %.4f", lat, lng));
        } else {
            textPlace.setText("Place: not set");
        }
    }

    // Save button: check every field from top to bottom. The first problem
    // shows a Toast and "return" stops, so nothing half-filled is saved.
    void saveExpense() {
        // Amount
        String amountText = editAmount.getText().toString();
        if (amountText.isEmpty()) {   // nothing typed
            Toast.makeText(this, "Enter an amount", Toast.LENGTH_SHORT).show();
            return;
        }
        double amount;
        try {
            amount = Double.parseDouble(amountText);   // "." or "1.2.3" would crash without try
        } catch (NumberFormatException ex) {
            Toast.makeText(this, "Enter a valid amount", Toast.LENGTH_SHORT).show();
            return;
        }
        if (amount <= 0) {   // 0 or negative makes no sense for an expense
            Toast.makeText(this, "Amount must be more than 0", Toast.LENGTH_SHORT).show();
            return;
        }

        // Date
        String date = editDate.getText().toString();
        if (date.isEmpty()) {
            Toast.makeText(this, "Enter a date", Toast.LENGTH_SHORT).show();
            return;
        }
        if (date.length() != 10) {   // "dd/mm/yyyy" is exactly 10 characters
            Toast.makeText(this, "Date must be dd/mm/yyyy", Toast.LENGTH_SHORT).show();
            return;
        }

        // Note
        String note = editNote.getText().toString();
        if (note.isEmpty()) {
            Toast.makeText(this, "Enter a note", Toast.LENGTH_SHORT).show();
            return;
        }

        // Category
        int categoryId = radioGroupCategory.getCheckedRadioButtonId();
        if (categoryId == -1) {   // -1 = no radio button ticked
            Toast.makeText(this, "Pick a category", Toast.LENGTH_SHORT).show();
            return;
        }
        RadioButton categoryButton = findViewById(categoryId);   // the ticked one -> its text is the category
        String category = categoryButton.getText().toString();

        // Payment
        int paymentId = radioGroupPayment.getCheckedRadioButtonId();
        if (paymentId == -1) {   // -1 = neither Cash nor Card ticked
            Toast.makeText(this, "Pick a payment", Toast.LENGTH_SHORT).show();
            return;
        }
        RadioButton paymentButton = findViewById(paymentId);
        String payment = paymentButton.getText().toString();

        // Essential (Switch) and Repeats (CheckBox): on/off = true/false
        boolean essential = switchEssential.isChecked();
        boolean repeats = checkRepeats.isChecked();

        // Make the Expense (+ the optional place)
        Expense e = new Expense(amount, date, note, category, payment, essential, repeats);
        e.hasPlace = hasPlace;
        e.lat = lat;
        e.lng = lng;
        ExpenseDb db = ExpenseStore.get(this);

        // Editing? Give the new object the OLD row's id, so Room changes that row
        if (editIndex != -1) {
            e.id = ExpenseStore.expenses.get(editIndex).id;
        }

        // Room work on the background worker, never on the screen thread
        ExpenseStore.IO.execute(() -> {
            if (editIndex == -1) {   // ADD mode: a new row
                db.expenses().insert(e);
            } else {                 // EDIT mode: change the existing row
                db.expenses().update(e);
            }

            // back on the screen thread: say "Saved" and close the form
            runOnUiThread(() -> {
                Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show();
                finish();   // the list reloads itself in onResume()
            });
        });
    }
}