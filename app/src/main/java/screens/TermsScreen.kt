package screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import data.DictionaryApi
import kotlinx.coroutines.launch
import model.Term

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TermsScreen(
    title: String,
    terms: List<Term>,
    onBackClick: () -> Unit,
    onWordClick: (Term) -> Unit
) {
    var searchText by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    
    var onlineTerm by remember { mutableStateOf<Term?>(null) }
    var isSearchingOnline by remember { mutableStateOf(false) }

    val filteredTerms = terms.filter {
        it.english.contains(searchText, ignoreCase = true) ||
                it.kannada.contains(searchText, ignoreCase = true)
    }

    LaunchedEffect(searchText) {
        onlineTerm = null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFF8E7))
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        ) {
            IconButton(onClick = onBackClick) {
                Text(text = "←", fontSize = 28.sp, color = Color(0xFF6A1B9A))
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF6A1B9A)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = searchText,
            onValueChange = { searchText = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search Technical Word") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            shape = RoundedCornerShape(18.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search)
        )

        Spacer(modifier = Modifier.height(20.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            if (searchText.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillParentMaxHeight(0.7f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text(text = "Start typing to search...", color = Color.Gray)
                    }
                }
            } else if (filteredTerms.isNotEmpty()) {
                items(filteredTerms) { term ->
                    TermCard(term = term, onClick = { onWordClick(term) })
                }
            } else {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "Not found locally", color = Color.Gray)
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        if (isSearchingOnline) {
                            CircularProgressIndicator(color = Color(0xFF6A1B9A))
                        } else if (onlineTerm == null) {
                            Button(
                                onClick = {
                                    isSearchingOnline = true
                                    scope.launch {
                                        onlineTerm = DictionaryApi.fetchWordOnline(searchText, title.split(" ")[0].lowercase())
                                        isSearchingOnline = false
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6A1B9A))
                            ) {
                                Text("Search & Translate Online")
                            }
                        }
                    }
                }
                
                onlineTerm?.let { term ->
                    item {
                        Text(
                            text = "Online Result (Translated):",
                            modifier = Modifier.padding(vertical = 12.dp),
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF6A1B9A)
                        )
                        TermCard(term = term, onClick = { onWordClick(term) })
                    }
                }
            }
        }
    }
}

@Composable
fun TermCard(term: Term, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFEDE7F6)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = term.english, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4A148C))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "(${term.kannada})", fontSize = 20.sp, color = Color(0xFF6A1B9A), fontWeight = FontWeight.Medium)
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(text = "Meaning:", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Gray)
            Text(text = term.meaning, fontSize = 16.sp, color = Color.Black)
            
            if (term.explanationKannada.isNotEmpty() && term.explanationKannada != "ಅಂತರ್ಜಾಲದಿಂದ ಮಾಹಿತಿ ಪಡೆಯಲಾಗಿದೆ.") {
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = "ಕನ್ನಡ ಅರ್ಥ:", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF6A1B9A))
                Text(text = term.explanationKannada, fontSize = 16.sp, color = Color.DarkGray)
            }
        }
    }
}
