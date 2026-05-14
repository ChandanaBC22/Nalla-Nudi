package screens

import android.speech.tts.TextToSpeech
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import model.Term
import java.util.Locale

@Composable
fun WordDetailsScreen(
    term: Term,
    onBackClick: () -> Unit,
    onSaveWord: (Term) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    val scrollState = rememberScrollState()

    LaunchedEffect(Unit) {
        tts = TextToSpeech(context) {
            if (it == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFF8E7))
            .padding(16.dp)
    ) {
        IconButton(onClick = onBackClick) {
            Text(text = "←", fontSize = 28.sp, color = Color(0xFF6A1B9A))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(bottom = 20.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEDE7F6)),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    // English Word
                    Text(
                        text = term.english,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF4A148C)
                    )
                    
                    // Main Kannada Translation
                    Text(
                        text = term.kannada,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF7B1FA2),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                tts?.speak(term.english, TextToSpeech.QUEUE_FLUSH, null, null)
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6A1B9A)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("🔊 Pronounce")
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Button(
                            onClick = { onSaveWord(term) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF43A047)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("⭐ Save")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Kannada Meaning Section (Highlighted)
            Text(
                text = "ಕನ್ನಡ ವಿವರಣೆ (Kannada Explanation)",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF6A1B9A)
            )
            Card(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF3E5F5))
            ) {
                Text(
                    text = term.explanationKannada,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(16.dp),
                    lineHeight = 26.sp,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // English Meaning Section
            Text(
                text = "English Meaning",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray
            )
            Text(
                text = term.meaning,
                fontSize = 17.sp,
                modifier = Modifier.padding(top = 4.dp),
                color = Color.DarkGray
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Full Definition (English)",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray
            )
            Text(
                text = term.explanationEnglish,
                fontSize = 17.sp,
                modifier = Modifier.padding(top = 4.dp),
                color = Color.DarkGray
            )
        }
    }
}
