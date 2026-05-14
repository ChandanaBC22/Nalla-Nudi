package screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import model.Term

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

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "←",
                fontSize = 28.sp,
                color = Color(0xFF6A1B9A),

                modifier = Modifier
                    .clickable {
                        onBackClick()
                    }
                    .padding(end = 10.dp)
            )

            Text(
                text = "My Saved Words",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF6A1B9A)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (savedWords.isEmpty()) {

            Card(

                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(24.dp),

                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFDCCEF7)
                )
            ) {

                Column(
                    modifier = Modifier.padding(24.dp)
                ) {

                    Text(
                        text = "No saved words yet",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Save important words from the details screen.",
                        fontSize = 16.sp
                    )
                }
            }

        } else {

            LazyColumn(
                modifier = Modifier.weight(1f)
            ) {

                items(savedWords) { term ->

                    Card(

                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),

                        shape = RoundedCornerShape(24.dp),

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

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = term.kannada,
                                fontSize = 20.sp
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = term.meaning,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }
}