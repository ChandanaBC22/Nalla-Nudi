package com.example.nallanudi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.*
import data.DataLoader
import data.DictionaryApi
import model.Term
import screens.TermsScreen
import screens.WordDetailsScreen

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            NallaNudiApp()
        }
    }
}

@Composable
fun NallaNudiApp() {

    val navController = rememberNavController()
    val context = LocalContext.current

    // Load terms from JSON
    val allTerms = remember { DataLoader.loadTerms(context) }
    
    val scienceTerms = allTerms.filter { it.subject == "science" }
    val mathsTerms = allTerms.filter { it.subject == "maths" }
    val commerceTerms = allTerms.filter { it.subject == "commerce" }

    val savedWords = remember {
        mutableStateListOf<Term>()
    }

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {

        composable("home") {

            HomeScreen(

                onStartClick = {

                    navController.navigate("subjects")
                }
            )
        }

        composable("subjects") {

            SubjectScreen(

                onScienceClick = {
                    navController.navigate("science")
                },

                onMathsClick = {
                    navController.navigate("maths")
                },

                onCommerceClick = {
                    navController.navigate("commerce")
                },

                onMyListClick = {
                    navController.navigate("mylist")
                }
            )
        }

        composable("science") {

            TermsScreen(

                title = "Science Terms",

                terms = scienceTerms,

                onBackClick = {

                    navController.popBackStack()
                },

                onWordClick = { term ->

                    navController.navigate(
                        "details/science/${term.english}"
                    )
                }
            )
        }
        composable("maths") {

            TermsScreen(

                title = "Mathematics Terms",

                terms = mathsTerms,

                onBackClick = {

                    navController.popBackStack()
                },

                onWordClick = { term ->

                    navController.navigate(
                        "details/maths/${term.english}"
                    )
                }
            )
        }

        composable("commerce") {

            TermsScreen(

                title = "Commerce Terms",

                terms = commerceTerms,

                onBackClick = {

                    navController.popBackStack()
                },

                onWordClick = { term ->

                    navController.navigate(
                        "details/commerce/${term.english}"
                    )
                }
            )
        }

        composable(
            route = "details/{subject}/{word}"
        ) { backStackEntry ->

            val subject =
                backStackEntry.arguments?.getString("subject") ?: ""

            val word =
                backStackEntry.arguments?.getString("word") ?: ""

            val selectedList = when (subject) {

                "science" -> scienceTerms

                "maths" -> mathsTerms

                else -> commerceTerms
            }

            // Try to find locally first
            var selectedTerm by remember { mutableStateOf(selectedList.find { it.english == word }) }
            var isLoading by remember { mutableStateOf(selectedTerm == null) }

            // If not found locally, search online
            if (selectedTerm == null) {
                LaunchedEffect(word) {
                    selectedTerm = DictionaryApi.fetchWordOnline(word, subject)
                    isLoading = false
                }
            }

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFF6A1B9A))
                }
            } else if (selectedTerm != null) {

                WordDetailsScreen(

                    term = selectedTerm!!,

                    onBackClick = {

                        navController.popBackStack()
                    },

                    onSaveWord = {

                        if (!savedWords.contains(it)) {

                            savedWords.add(it)
                        }
                    }
                )
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Word not found")
                }
            }
        }

        composable("mylist") {

            MyListScreen(

                savedWords = savedWords,

                onBackClick = {

                    navController.popBackStack()
                }
            )
        }
    }
}

@Composable
fun HomeScreen(
    onStartClick: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFF8E7),
                        Color(0xFFEDE7F6)
                    )
                )
            )
            .padding(24.dp),

        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "📚",
            fontSize = 100.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Nalla-Nudi",
            fontSize = 42.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF6A1B9A)
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Technical Dictionary App",
            fontSize = 20.sp,
            color = Color.DarkGray
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Learn technical terms in Kannada easily",
            fontSize = 16.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(50.dp))

        Button(
            onClick = {
                onStartClick()
            },

            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),

            shape = RoundedCornerShape(18.dp),

            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF7B1FA2)
            )
        ) {

            Text(
                text = "Start Learning",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun SubjectScreen(

    onScienceClick: () -> Unit,

    onMathsClick: () -> Unit,

    onCommerceClick: () -> Unit,

    onMyListClick: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFF8E7))
            .padding(18.dp)
    ) {

        Text(
            text = "Choose Subject",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF6A1B9A)
        )

        Spacer(modifier = Modifier.height(24.dp))

        SubjectCard(
            emoji = "🔬",
            title = "Science",
            color = Color(0xFFD1C4E9),
            onClick = onScienceClick
        )

        SubjectCard(
            emoji = "📐",
            title = "Mathematics",
            color = Color(0xFFFFCCBC),
            onClick = onMathsClick
        )

        SubjectCard(
            emoji = "💼",
            title = "Commerce",
            color = Color(0xFFC8E6C9),
            onClick = onCommerceClick
        )

        SubjectCard(
            emoji = "⭐",
            title = "My List",
            color = Color(0xFFFFF59D),
            onClick = onMyListClick
        )
    }
}

@Composable
fun SubjectCard(

    emoji: String,

    title: String,

    color: Color,

    onClick: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 18.dp)
            .clickable {
                onClick()
            },

        shape = RoundedCornerShape(24.dp),

        colors = CardDefaults.cardColors(
            containerColor = color
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 8.dp
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),

            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = emoji,
                fontSize = 40.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = title,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun MyListScreen(

    savedWords: List<Term>,

    onBackClick: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFF8E7))
            .padding(20.dp)
    ) {

        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(
                onClick = {
                    onBackClick()
                }
            ) {
                Text(
                    text = "← Back",
                    fontSize = 18.sp,
                    color = Color(0xFF6A1B9A)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "My Saved Words",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF6A1B9A)
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (savedWords.isEmpty()) {

            Card(
                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(20.dp),

                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFD1C4E9)
                )
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    Text(
                        text = "No saved words yet",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Save words from details screen.",
                        fontSize = 16.sp
                    )
                }
            }
        }

        else {

            LazyColumn {

                items(savedWords) { term ->

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),

                        shape = RoundedCornerShape(20.dp),

                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFDCCEF7)
                        )
                    ) {

                        Column(
                            modifier = Modifier.padding(20.dp)
                        ) {

                            Text(
                                text = term.english,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF4A148C)
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = term.kannada,
                                fontSize = 20.sp
                            )
                        }
                    }
                }
            }
        }
    }
}