package com.example.quoteapp

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            QuoteApp()
        }
    }
}

@Composable
fun QuoteApp() {
    val context = LocalContext.current
    val sharedPref = context.getSharedPreferences("quote_prefs", Context.MODE_PRIVATE)

    var inputQuote by remember { mutableStateOf("") }
    var quotesList by remember { mutableStateOf(loadQuotes(sharedPref)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = inputQuote,
            onValueChange = { inputQuote = it },
            label = { Text("Type your quote here") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (inputQuote.isBlank()) {
                    Toast.makeText(context, "Please type a quote first", Toast.LENGTH_SHORT).show()
                } else {
                    val currentDate = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
                    val newEntry = inputQuote.replace("|||", "").replace("<<<>>>", "") + "|||$currentDate<<<>>>"

                    // Append new entry to existing string
                    val existing = sharedPref.getString("quotes_string", "") ?: ""
                    val updated = existing + newEntry

                    sharedPref.edit().putString("quotes_string", updated).apply()

                    // Update local list
                    quotesList = loadQuotes(sharedPref)

                    inputQuote = ""
                    Toast.makeText(context, "Quote saved!", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Quote")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("Saved Quotes:", style = MaterialTheme.typography.titleMedium)

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.fillMaxWidth()
        ) {
            items(quotesList.reversed()) { item ->
                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Text(text = item.first, style = MaterialTheme.typography.bodyLarge)
                    Text(text = item.second, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

// Load quotes from SharedPreferences, return List of Pair<Quote, Date>
fun loadQuotes(sharedPref: android.content.SharedPreferences): List<Pair<String, String>> {
    val allQuotes = sharedPref.getString("quotes_string", "") ?: ""
    if (allQuotes.isBlank()) return emptyList()

    // Split entries by <<<>>>
    val entries = allQuotes.split("<<<>>>").filter { it.isNotBlank() }
    val list = mutableListOf<Pair<String, String>>()

    for (entry in entries) {
        val parts = entry.split("|||")
        if (parts.size == 2) {
            list.add(Pair(parts[0], parts[1]))
        }
    }
    return list
}
