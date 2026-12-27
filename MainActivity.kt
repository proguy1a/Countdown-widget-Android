package com.example.countdownwidget

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.time.LocalDate

class MainActivity : AppCompatActivity() {

    private var selectedDate: LocalDate = LocalDate.now().plusDays(7)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etEventName = findViewById<EditText>(R.id.et_event_name)
        val btnPickDate = findViewById<Button>(R.id.btn_pick_date)
        val tvSelectedDate = findViewById<TextView>(R.id.tv_selected_date)
        val btnSave = findViewById<Button>(R.id.btn_save)

        tvSelectedDate.text = "Selected date: $selectedDate"

        btnPickDate.setOnClickListener {
            DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    selectedDate = LocalDate.of(year, month + 1, dayOfMonth)
                    tvSelectedDate.text = "Selected date: $selectedDate"
                },
                selectedDate.year,
                selectedDate.monthValue - 1,
                selectedDate.dayOfMonth
            ).show()
        }

        btnSave.setOnClickListener {
            val title = etEventName.text.toString().trim().ifEmpty { "My Event" }
            CountdownWidgetProvider.saveEvent(this, title, selectedDate)
            Toast.makeText(this, "Widget updated!", Toast.LENGTH_SHORT).show()
        }
    }
}
