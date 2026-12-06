package com.example.notesapplication

import android.app.Application
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.copy
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

/*
 * MATERIAL NOTES - STUDENT SKELETON
 * All imports from the example are retained.
 * Implement the TODOs below. No custom Material 3 styling is provided.
 * The NoteMD, NoteMDViewModel, and NoteMDDatabase classes are supplied separately.
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteMDScreen(viewModel: NoteMDViewModel) {
    // STARTER STATE: keep these variables and use them in your implementation.
    val notes by viewModel.notes.collectAsState()
    var titleInput by remember { mutableStateOf("") }
    var isTitleValid by remember { mutableStateOf(false) }
    var titleTouched by remember { mutableStateOf(false) }
    var contentInput by remember { mutableStateOf("") }
    var isContentValid by remember { mutableStateOf(false) }
    var contentTouched by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<NoteMD?>(null) }
    var showDeleteDialog by remember { mutableStateOf<NoteMD?>(null) }
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val isDarkTheme = isSystemInDarkTheme()
    val focusRequester = remember { FocusRequester() }

    // TODO 1 - MATERIAL 3 THEME
    val lightColors = lightColorScheme(
        primary = Color(0xFF6200EE),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFBB86FC),
        onPrimaryContainer = Color.Black,
        secondary = Color(0xFF03DAC6),
        onSecondary = Color.Black,
        background = Color(0xFFF0F0F0),
        onBackground = Color.Black,
        surface = Color.White,
        onSurface = Color.Black,
        error = Color(0xFFB00020),
        onError = Color.White
    )

    val darkColors = darkColorScheme(
        primary = Color(0xFFBB86FC),
        onPrimary = Color.Black,
        primaryContainer = Color(0xFF3700B3),
        onPrimaryContainer = Color.White,
        secondary = Color(0xFF03DAC6),
        onSecondary = Color.Black,
        background = Color(0xFF121212),
        onBackground = Color.White,
        surface = Color(0xFF1E1E1E),
        onSurface = Color.White,
        error = Color(0xFFCF6679),
        onError = Color.Black
    )

    val appShapes = Shapes(
        extraSmall = RoundedCornerShape(4.dp),
        small = RoundedCornerShape(8.dp),
        medium = RoundedCornerShape(12.dp),
        large = RoundedCornerShape(16.dp),
        extraLarge = RoundedCornerShape(28.dp)
    )

    MaterialTheme(
        colorScheme = if (isDarkTheme) darkColors else lightColors,
        typography = Typography(),
        shapes = appShapes
    ) {
        // TODO 2 - SCAFFOLD
        // Build a Scaffold with a TopAppBar, a centered FloatingActionButton,
        // and a SnackbarHost. Apply your own Material 3 styling to each.
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Material Notes") },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        titleInput = ""
                        contentInput = ""
                        editingNote = null
                        isTitleValid = false
                        isContentValid = false
                        titleTouched = false
                        contentTouched = false

                        focusRequester.requestFocus()
                    },
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                    shape = MaterialTheme.shapes.medium,
                    elevation = FloatingActionButtonDefaults.elevation(
                        defaultElevation = 8.dp
                    )
                ) {
                    Icon(
                        Icons.Filled.Add,
                        contentDescription = "Add new note"
                    )
                }
                // TODO: Apply FAB colors, shape, and elevation.
            },
            floatingActionButtonPosition = FabPosition.Center,
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
            ) {
                // TODO 3 - NOTE EDITOR CARD
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 4.dp
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            if (editingNote == null) "Create New Note" else "Edit Note",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // TODO 4 - TITLE FIELD AND VALIDATION
                        OutlinedTextField(
                            value = titleInput,
                            onValueChange = {
                                titleInput = it
                                titleTouched = true
                                isTitleValid = it.isNotBlank()
                            },
                            label = { Text("Title") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester),
                            singleLine = true,
                            isError = titleTouched && !isTitleValid,
                            supportingText = {
                                if (titleTouched && !isTitleValid) {
                                    Text("Title cannot be empty")
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = contentInput,
                            onValueChange = {
                                contentInput = it
                                contentTouched = true
                                isContentValid = it.isNotBlank()
                            },

                            label = { Text("Content") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3,
                            isError = contentTouched && !isContentValid,
                            supportingText = {
                                if (contentTouched && !isContentValid) {
                                    Text("Content cannot be empty")
                                }
                            },

                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Button(
                                onClick = {
                                    titleTouched = true
                                    contentTouched = true

                                    isTitleValid = titleInput.isNotBlank()
                                    isContentValid = contentInput.isNotBlank()

                                    if (isTitleValid && isContentValid) {
                                        val currentDate =
                                            dateFormat.format(Date())

                                        if (editingNote == null) {
                                            viewModel.addNote(
                                                title = titleInput.trim(),
                                                content = contentInput.trim(),
                                                date = currentDate
                                            )

                                            scope.launch {
                                                snackbarHostState.showSnackbar(
                                                    "Note added successfully!"
                                                )
                                            }
                                        } else {
                                            viewModel.updateNote(
                                                editingNote!!.copy(
                                                    title = titleInput.trim(),
                                                    content = contentInput.trim(),
                                                    date = currentDate
                                                )
                                            )

                                            scope.launch {
                                                snackbarHostState.showSnackbar(
                                                    "Note updated successfully!"
                                                )
                                            }
                                        }

                                        titleInput = ""
                                        contentInput = ""
                                        editingNote = null

                                        isTitleValid = false
                                        isContentValid = false
                                        titleTouched = false
                                        contentTouched = false

                                    }
                                },
                                enabled = titleInput.isNotBlank() &&
                                        contentInput.isNotBlank()
                            ) {
                                Text(
                                    if (editingNote == null)
                                        "Add Note"
                                    else
                                        "Update Note"
                                )
                            }

                            if (editingNote != null) {

                                OutlinedButton(
                                    onClick = {
                                        titleInput = ""
                                        contentInput = ""
                                        editingNote = null

                                        isTitleValid = false
                                        isContentValid = false
                                        titleTouched = false
                                        contentTouched = false
                                    }
                                ) {
                                    Text("Cancel Edit")
                                }
                            }
                        }
                    }
                }

                Text(
                    text = "Your Notes",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    items(
                        items = notes,
                        key = { it.id }
                    ) { note ->

                        var expanded by remember(note.id) {
                            mutableStateOf(false)
                        }
                        val cardColor by animateColorAsState(
                            targetValue = if (note.isImportant)
                                MaterialTheme.colorScheme.primaryContainer
                            else
                                MaterialTheme.colorScheme.surface,
                            animationSpec = tween(durationMillis = 300),
                            label = "Card Color"
                        )

                        val cardElevation by animateDpAsState(
                            targetValue = if (note.isImportant)
                                8.dp
                            else
                                2.dp,
                            animationSpec = tween(durationMillis = 300),
                            label = "Card Elevation"
                        )

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    expanded = !expanded

                                    editingNote = note
                                    titleInput = note.title
                                    contentInput = note.content

                                    isTitleValid = note.title.isNotBlank()
                                    isContentValid = note.content.isNotBlank()

                                    titleTouched = false
                                    contentTouched = false
                                }
                                .animateContentSize(
                                    animationSpec = tween(300)
                                ),
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(
                                containerColor = cardColor
                            ),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = cardElevation
                            )
                        ) {

                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    text = note.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Spacer(modifier = Modifier.height(4.dp))


                                AnimatedVisibility(
                                    visible = expanded,
                                    enter = expandVertically(
                                        animationSpec = tween(300)
                                    ),
                                    exit = shrinkVertically(
                                        animationSpec = tween(300)
                                    )
                                ) {
                                    Text(
                                        text = note.content,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Text(
                                    text = "Last updated: ${note.date}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 8.dp)
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = {
                                            viewModel.updateNote(
                                                note.copy(
                                                    isImportant = !note.isImportant
                                                )
                                            )
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (note.isImportant)
                                                Icons.Filled.Star
                                            else
                                                Icons.Filled.StarBorder,
                                            contentDescription = "Toggle important",
                                            tint = if (note.isImportant)
                                                MaterialTheme.colorScheme.secondary
                                            else
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))
                                }

                                IconButton(
                                    onClick = {
                                        showDeleteDialog = note
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Delete,
                                        contentDescription = "Delete note",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }

                val noteToDelete = showDeleteDialog

                if (noteToDelete != null) {

                    AlertDialog(
                        onDismissRequest = {
                            showDeleteDialog = null
                        },

                        title = {
                            Text("Delete Note")
                        },

                        text = {
                            Text(
                                "Are you sure you want to delete \"${noteToDelete.title}\"?"
                            )
                        },

                        confirmButton = {
                            TextButton(
                                onClick = {

                                    viewModel.deleteNote(noteToDelete)

                                    showDeleteDialog = null

                                    if (editingNote?.id == noteToDelete.id) {
                                        titleInput = ""
                                        contentInput = ""
                                        editingNote = null
                                        isTitleValid = false
                                        isContentValid = false
                                        titleTouched = false
                                        contentTouched = false
                                    }

                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            "Note deleted successfully!"
                                        )
                                    }
                                }
                            ) {
                                Text(
                                    "Delete",
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        },

                        dismissButton = {
                            TextButton(
                                onClick = {
                                    showDeleteDialog = null
                                }
                            ) {
                                Text("Cancel")
                            }
                        }
                    )
                }
            }
        }
    }
}