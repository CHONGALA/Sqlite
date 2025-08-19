package com.example.sqllitedemo

import android.database.Cursor
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var nameInput: EditText
    private lateinit var messageInput: EditText
    private lateinit var saveButton: Button
    private lateinit var nameSpinner: Spinner
    private lateinit var messageListView: ListView
    private lateinit var deleteMessageButton: Button
    private lateinit var deleteAllMessagesButton: Button

    private lateinit var messageAdapter: ArrayAdapter<String>
    private lateinit var nameAdapter: ArrayAdapter<String>

    private var selectedMessage: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        dbHelper = DatabaseHelper(this)
        nameInput = findViewById(R.id.editText1)
        messageInput = findViewById(R.id.editText2)
        saveButton = findViewById(R.id.button1)
        nameSpinner = findViewById(R.id.nameSpinner)
        messageListView = findViewById(R.id.messageListView)
        deleteMessageButton = findViewById(R.id.deleteMessageButton)
        deleteAllMessagesButton = findViewById(R.id.deleteAllMessagesButton)


        nameAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, mutableListOf())
        nameAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        nameSpinner.adapter = nameAdapter

        messageAdapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, mutableListOf())
        messageListView.adapter = messageAdapter


        loadNamesIntoSpinner()

        saveButton.setOnClickListener {
            val name = nameInput.text.toString()
            val message = messageInput.text.toString()

            if (name.isNotEmpty() && message.isNotEmpty()) {
                if (dbHelper.insertUser(name, message)) {
                    Toast.makeText(this, "Message saved!", Toast.LENGTH_SHORT).show()

                    // Clear input fields
                    nameInput.text.clear()
                    messageInput.text.clear()

                    // Reload names into the spinner (in case the name is new)
                    loadNamesIntoSpinner()

                    // Reload messages for the selected name
                    val selectedName = nameSpinner.selectedItem as? String
                    if (selectedName != null && selectedName == name) {
                        loadMessagesForName(selectedName)
                    } else {
                        // If the selected name is different, set the spinner to the new name
                        val position = nameAdapter.getPosition(name)
                        if (position >= 0) {
                            nameSpinner.setSelection(position)
                            loadMessagesForName(name)
                        }
                    }
                } else {
                    Toast.makeText(this, "Message already exists!", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Please fill out both fields", Toast.LENGTH_SHORT).show()
            }
        }

        nameSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedName = nameAdapter.getItem(position)
                selectedName?.let { loadMessagesForName(it) }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Track ListView item selection
        messageListView.onItemClickListener = AdapterView.OnItemClickListener { _, _, position, _ ->
            selectedMessage = messageAdapter.getItem(position)
            Toast.makeText(this, "Selected: $selectedMessage", Toast.LENGTH_SHORT).show()
        }

        deleteMessageButton.setOnClickListener {
            if (selectedMessage != null) {
                val selectedName = nameSpinner.selectedItem as String
                if (dbHelper.deleteMessage(selectedName, selectedMessage!!)) {
                    Toast.makeText(this, "Message deleted!", Toast.LENGTH_SHORT).show()
                    loadMessagesForName(selectedName)
                    selectedMessage = null // Reset selected message
                } else {
                    Toast.makeText(this, "Error deleting message", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Please select a message to delete", Toast.LENGTH_SHORT).show()
            }
        }

        deleteAllMessagesButton.setOnClickListener {
            val selectedName = nameSpinner.selectedItem as String
            if (dbHelper.deleteAllMessagesForName(selectedName)) {
                Toast.makeText(this, "All messages for $selectedName deleted!", Toast.LENGTH_SHORT).show()
                loadMessagesForName(selectedName)
                loadNamesIntoSpinner()
            } else {
                Toast.makeText(this, "Error deleting messages", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadNamesIntoSpinner() {
        val names = dbHelper.getAllUniqueNames()
        nameAdapter.clear()
        nameAdapter.addAll(names)
        nameAdapter.notifyDataSetChanged()
    }

    private fun loadMessagesForName(name: String) {
        val messages = dbHelper.getMessagesForName(name)
        messageAdapter.clear()
        messageAdapter.addAll(messages)
        messageAdapter.notifyDataSetChanged()
    }
}