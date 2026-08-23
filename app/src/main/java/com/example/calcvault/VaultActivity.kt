package com.example.calcvault

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.calcvault.data.VaultRepository
import java.io.File

class VaultActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                VaultScreen()
            }
        }
    }
}

@Composable
fun VaultScreen() {
    val context = LocalContext.current
    val repo = remember { VaultRepository(context) }
    var files by remember { mutableStateOf(repo.listFiles()) }

    val pickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> ->
        uris.forEach { repo.addFile(it) }
        files = repo.listFiles()
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Хранилище") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { pickerLauncher.launch("*/*") }) {
                Text("+")
            }
        }
    ) { padding ->
        if (files.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                Text("Пусто. Нажми + чтобы добавить файлы, фото или видео.")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(8.dp)
            ) {
                items(files) { file ->
                    VaultItem(
                        file = file,
                        onDelete = {
                            repo.deleteFile(file)
                            files = repo.listFiles()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun VaultItem(file: File, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            Text(
                text = file.name.substringAfter("_"),
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onDelete) {
                Text("Удалить")
            }
        }
    }
}
