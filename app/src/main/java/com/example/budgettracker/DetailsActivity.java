/*
 * DetailsActivity.java
 * ------------------------------------------------------------
 * WHAT:  Shows ALL the information of one expense (opened by tapping
 *        a row in the Expenses tab), with Edit and Delete buttons.
 * IN:    the position of the expense, sent with an Intent extra under
 *        the constant KEY_INDEX.
 * OUT:   Edit sends the same position to AddExpenseActivity inside a Bundle.
 * LAYOUT: activity_details.xml (ConstraintLayout + ImageView + MaterialCardView)
 * CHECKLIST: Intent with constant, Intent with bundle, Constraint Layout,
 *            Image View, TextViews
 */
package com.example.budgettracker;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class DetailsActivity extends AppCompatActivity {

    // The key as a constant ("Intent with constant" checklist row)
    public static final String KEY_INDEX = "KEY_INDEX";

    int index;   // which expense this screen shows

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details);

        // Read the number the list sent (-1 if it's missing), then get that expense
        index = getIntent().getIntExtra(KEY_INDEX, -1);
        // a safety check: the list can be empty if Android restarted the app
        if (index < 0 || index >= ExpenseStore.expenses.size()) {
            finish();   // just go back to the list
            return;
        }
        Expense e = ExpenseStore.expenses.get(index);

        // Round category icon (ImageView): right picture + right colour
        ImageView imageCategory = findViewById(R.id.imageCategory);
        Categories.paint(imageCategory, e.category);

        TextView textDetailTitle = findViewById(R.id.textDetailTitle);
        textDetailTitle.setText(String.format("€%.2f", e.amount) + " " + e.note);

        TextView textDetailDate = findViewById(R.id.textDetailDate);
        textDetailDate.setText("Date: " + e.date);

        TextView textDetailCategory = findViewById(R.id.textDetailCategory);
        textDetailCategory.setText("Category: " + e.category);

        TextView textDetailPayment = findViewById(R.id.textDetailPayment);
        textDetailPayment.setText("Paid with: " + e.payment);

        // the Switch value (true/false) shown as friendly yes / no
        TextView textDetailEssential = findViewById(R.id.textDetailEssential);
        if (e.essential) {
            textDetailEssential.setText("Essential: yes");
        } else {
            textDetailEssential.setText("Essential: no");
        }

        // the CheckBox value shown as yes / no
        TextView textDetailRepeats = findViewById(R.id.textDetailRepeats);
        if (e.repeats) {
            textDetailRepeats.setText("Repeats: yes");
        } else {
            textDetailRepeats.setText("Repeats: no");
        }

        // the place is optional: show the coordinates, or "not set"
        TextView textDetailPlace = findViewById(R.id.textDetailPlace);
        if (e.hasPlace) {
            textDetailPlace.setText(String.format(Locale.US, "Place: %.4f, %.4f", e.lat, e.lng));
        } else {
            textDetailPlace.setText("Place: not set");
        }

        // Edit: send the index in a Bundle to the form
        Button buttonEdit = findViewById(R.id.buttonEdit);
        buttonEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DetailsActivity.this, AddExpenseActivity.class);
                Bundle bundle = new Bundle();
                bundle.putInt(AddExpenseActivity.KEY_EDIT_INDEX, index);
                intent.putExtras(bundle);
                startActivity(intent);
                finish();   // close Details, so Back from the form goes to the list
            }
        });

        // Delete: remove the row from Room on the worker, then close
        Button buttonDelete = findViewById(R.id.buttonDelete);
        buttonDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // ask first: a wrong tap should not lose an expense
                new AlertDialog.Builder(DetailsActivity.this)
                        .setTitle("Delete this expense?")
                        .setMessage("This can't be undone.")
                        .setPositiveButton("Delete", (dialog, which) -> {
                            Expense toDelete = ExpenseStore.expenses.get(index);
                            ExpenseDb db = ExpenseStore.get(DetailsActivity.this);
                            ExpenseStore.IO.execute(() -> {
                                db.expenses().delete(toDelete);
                                runOnUiThread(() -> finish());
                            });
                        })
                        .setNegativeButton("Cancel", null)   // null = just close the pop-up
                        .show();
            }
        });
    }
}