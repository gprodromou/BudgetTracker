/*
 * ExpenseDb.java
 * ------------------------------------------------------------
 * WHAT:  The Room database itself. It has ONE table ("expenses",
 *        made from the Expense class) and gives us the DAO to use it.
 * HOW:   Room writes the real SQLite code for us when the app builds.
 * USED BY: ExpenseStore.get(context) creates the single copy of it.
 * CHECKLIST: Data Persistency
 */
package com.example.budgettracker;

import androidx.room.Database;
import androidx.room.RoomDatabase;

// entities = the tables; version = 1 (first version of the table design)
@Database(entities = {Expense.class}, version = 1, exportSchema = false)
public abstract class ExpenseDb extends RoomDatabase {

    // the "remote control" for the expenses table (insert, update, delete, read) -> CRUD basically
    public abstract ExpenseDao expenses();

}
