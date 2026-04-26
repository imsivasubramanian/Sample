package com.example.sample;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private EditText etAmount;
    private Button btnAddIncome, btnAddExpense, btnViewTransactions;
    private TextView tvBalance;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize UI components
        etAmount = findViewById(R.id.etAmount);
        btnAddIncome = findViewById(R.id.btnAddIncome);
        btnAddExpense = findViewById(R.id.btnAddExpense);
        btnViewTransactions = findViewById(R.id.btnViewTransactions);
        tvBalance = findViewById(R.id.tvBalance);

        // Initialize Database Helper
        dbHelper = new DBHelper(this);

        // Load and display current balance
        updateBalance();

        // Add Income Button Click Listener
        btnAddIncome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                processTransaction("Income");
            }
        });

        // Add Expense Button Click Listener
        btnAddExpense.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                processTransaction("Expense");
            }
        });

        // View Transactions Button Click Listener
        btnViewTransactions.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showTransactions();
            }
        });
    }

    private void processTransaction(String type) {
        String amountStr = etAmount.getText().toString().trim();

        // Handle empty input safely
        if (amountStr.isEmpty()) {
            Toast.makeText(this, "Please enter an amount", Toast.LENGTH_SHORT).show();
            return;
        }

        int amount = Integer.parseInt(amountStr);

        // Insert into database
        boolean isInserted = dbHelper.addTransaction(type, amount);

        if (isInserted) {
            Toast.makeText(this, type + " added successfully!", Toast.LENGTH_SHORT).show();
            etAmount.setText(""); // Clear input
            updateBalance(); // Refresh balance
        } else {
            Toast.makeText(this, "Failed to add " + type, Toast.LENGTH_SHORT).show();
        }
    }

    private void updateBalance() {
        int totalIncome = dbHelper.getTotalByType("Income");
        int totalExpense = dbHelper.getTotalByType("Expense");
        int balance = totalIncome - totalExpense;

        tvBalance.setText("Current Balance: ₹" + balance);

        // Show AlertDialog when expenses exceed income
        if (totalExpense > totalIncome) {
            showExceedWarning();
        }
    }

    private void showExceedWarning() {
        new AlertDialog.Builder(this)
                .setTitle("Warning")
                .setMessage("Expenses exceed Income!")
                .setPositiveButton("OK", null)
                .show();
    }

    private void showTransactions() {
        Cursor cursor = dbHelper.getAllTransactions();
        if (cursor.getCount() == 0) {
            Toast.makeText(this, "No transactions found", Toast.LENGTH_SHORT).show();
            return;
        }

        StringBuilder builder = new StringBuilder();
        while (cursor.moveToNext()) {
            builder.append("ID: ").append(cursor.getInt(0))
                    .append(" | ").append(cursor.getString(1))
                    .append(": ₹").append(cursor.getInt(2))
                    .append("\n");
        }
        cursor.close();

        // Display transactions in an AlertDialog
        new AlertDialog.Builder(this)
                .setTitle("All Transactions")
                .setMessage(builder.toString())
                .setPositiveButton("Close", null)
                .show();
    }
}
