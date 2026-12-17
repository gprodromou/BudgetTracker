/*
 * ExpenseStore.java
 * ------------------------------------------------------------
 * WHAT:  One place that every screen shares:
 *          1. expenses -> the list in memory that the screens draw from
 *          2. IO       -> ONE background worker thread for all database work
 *          3. get()    -> the ONE Room database of the app (singleton)
 * WHY:   Room is not allowed to run on the main (screen) thread, because a
 *        slow read would freeze the app. So: work on IO, then runOnUiThread.
 * USED BY: every Activity / Fragment that reads or saves expenses.
 * CHECKLIST: Data Persistency
 */
package com.example.budgettracker;

import android.content.Context;

import androidx.room.Room;

import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ExpenseStore {

    // The list the screens show. Refilled from Room in ExpensesFragment.loadExpenses()
    public static ArrayList<Expense> expenses = new ArrayList<>();

    // One background worker for all database work.
    // Room is not allowed to run on the main (screen) thread.
    public static final ExecutorService IO = Executors.newSingleThreadExecutor();

    // Only ONE database for the whole app
    private static ExpenseDb db;

    // synchronized = two threads can't create the database at the same time
    public static synchronized ExpenseDb get(Context c) {
        // first call only: build the database file "budget.db" on the phone
        if (db == null) {
            db = Room.databaseBuilder(c.getApplicationContext(),
                    ExpenseDb.class, "budget.db").build();
        }
        // every later call: hand back the same one
        return db;
    }
}
