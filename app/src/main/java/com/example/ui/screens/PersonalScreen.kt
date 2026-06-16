package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PinkAccent
import com.example.ui.theme.SoftCreamBg
import com.example.ui.theme.SoftLavenderCard
import com.example.ui.theme.WarmRoseCard

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun PersonalScreen() {
    val scrollState = rememberScrollState()

    // Breathing pulse animation for the heart
    val infiniteTransition = rememberInfiniteTransition(label = "heartPulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "heartPulse"
    )

    var envelopeOpened by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftCreamBg)
            .verticalScroll(scrollState)
            .padding(16.dp)
            .testTag("personal_screen"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Aesthetic Top Header
        Spacer(modifier = Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(PinkAccent.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = "Heart Icon",
                tint = PinkAccent,
                modifier = Modifier
                    .size(36.dp)
                    .animateContentSize()
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "From Aadityaa",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = PinkAccent,
            letterSpacing = 1.5.sp
        )
        Text(
            text = "A heartfelt milestone gift for the best Mother & Teacher.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Interative Interactive Birthday Gift Box / Envelope
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { envelopeOpened = !envelopeOpened }
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (envelopeOpened) Icons.Default.MailOutline else Icons.Default.CardGiftcard,
                        contentDescription = null,
                        tint = PinkAccent,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (envelopeOpened) "Your Birthday Letter" else "Click to Unbox Gift Letter",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                AnimatedContent(
                    targetState = envelopeOpened,
                    transitionSpec = {
                        slideInVertically { height -> height } + fadeIn() with
                                slideOutVertically { height -> -height } + fadeOut()
                    }, label = "envelope"
                ) { opened ->
                    if (opened) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        listOf(WarmRoseCard, SoftLavenderCard)
                                    )
                                )
                                .border(1.dp, PinkAccent.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                                .padding(16.dp)
                        ) {
                            Text(
                                text = "Dear Mom, ❤️",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                color = PinkAccent
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            // Heartfelt, customizable letter placeholder
                            Text(
                                text = "[ This section is ready for you to write your custom, personal letter! I've set up this space so you can write everything you want to express to your wonderful Mom. Until then, you can add your texts anytime. Just tap to notify. - Aadityaa ]",
                                style = MaterialTheme.typography.bodyMedium,
                                fontStyle = FontStyle.Italic,
                                color = Color.Gray,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "To be filled by Aadityaa...",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(80.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(PinkAccent.copy(alpha = 0.05f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "✉️ MomCare Sweet Envelope",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = PinkAccent
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Beautiful Pre-Populated Photos / Polaroids Carousel
        Text(
            text = "Precious Slides Container",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFFFFD1DC), Color(0xFFC7E2F2))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = PinkAccent, modifier = Modifier.size(32.dp))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Family Photos Album Frame",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = PinkAccent
                        )
                        Text(
                            text = "[ Happy memories will display here ]",
                            fontSize = 10.sp,
                            color = Color.Gray
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Slides Carousel Preview",
                    fontSize = 11.sp,
                    color = Color.LightGray,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Large display text for Aadityaa quote (LOVING FOCUS POINT)
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = WarmRoseCard),
            border = BorderStroke(2.dp, PinkAccent.copy(alpha = 0.3f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Heart graphic
                Text(
                    text = "❤️",
                    style = TextStyle(fontSize = 32.sp),
                    modifier = Modifier.animateContentSize()
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "\"Thank you for everything you do for our family and your students. Happy Birthday, Mom ❤️\"",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic,
                    textAlign = TextAlign.Center,
                    lineHeight = 26.sp,
                    color = PinkAccent,
                    modifier = Modifier.testTag("aadityaa_birthday_quote")
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "— With eternal love, your son Aadityaa",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 1.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(40.dp))
    }
}
