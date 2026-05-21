package com.wordspark.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wordspark.MainViewModel
import com.wordspark.data.Word
import com.wordspark.ui.theme.CardGradients

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun DailyWordsScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val words by viewModel.dailyWords.collectAsState()
    
    if (words.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val pagerState = rememberPagerState(pageCount = { words.size })

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Today's Words (${pagerState.currentPage + 1}/${words.size})") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        containerColor = Color(0xFF1E1E2C) // Dark background to make cards pop
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 32.dp)
            ) { page ->
                val word = words[page]
                val gradient = CardGradients[page % CardGradients.size]
                
                WordDetailCard(
                    word = word,
                    gradient = gradient,
                    onPlayAudio = { viewModel.playWordAndMeaning(word) }
                )
            }
            
            // Pager Indicators
            Row(
                Modifier
                    .height(50.dp)
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                repeat(words.size) { iteration ->
                    val color = if (pagerState.currentPage == iteration) Color.White else Color.DarkGray
                    Box(
                        modifier = Modifier
                            .padding(4.dp)
                            .clip(CircleShape)
                            .background(color)
                            .size(if (pagerState.currentPage == iteration) 12.dp else 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun WordDetailCard(
    word: Word,
    gradient: List<Color>,
    onPlayAudio: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp, vertical = 24.dp)
            .clickable { onPlayAudio() },
        shape = RoundedCornerShape(32.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(colors = gradient))
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Part of speech badge
            Surface(
                color = Color.White.copy(alpha = 0.3f),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = word.partOfSpeech.uppercase(),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.DarkGray
                    )
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Word
            Text(
                text = word.word.replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 56.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.DarkGray
                ),
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Phonetic
            Text(
                text = word.phonetic,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = Color.DarkGray.copy(alpha = 0.7f)
                )
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Audio Button
            IconButton(
                onClick = onPlayAudio,
                modifier = Modifier
                    .size(80.dp)
                    .background(Color.White, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.VolumeUp,
                    contentDescription = "Play Pronunciation",
                    tint = gradient[0],
                    modifier = Modifier.size(40.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Meaning
            Text(
                text = word.meaning,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 20.sp,
                    textAlign = TextAlign.Center,
                    color = Color.DarkGray,
                    fontWeight = FontWeight.Medium
                )
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Example
            Text(
                text = "\"${word.example}\"",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontStyle = FontStyle.Italic,
                    textAlign = TextAlign.Center,
                    color = Color.DarkGray.copy(alpha = 0.8f)
                )
            )
        }
    }
}
