package com.mindspace.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.mindspace.app.audio.AudioRecorder
import com.mindspace.app.audio.VoiceStreamManager
import com.mindspace.app.ui.components.MindSpaceBackdrop
import com.mindspace.app.ui.components.squishyClick
import com.mindspace.app.ui.theme.PrimaryFixedDim
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun BrainDumpScreen(
    animatedVisibilityScope: AnimatedVisibilityScope,
    sharedTransitionScope: SharedTransitionScope,
    onNext: (String) -> Unit,
    onCrisis: () -> Unit,
    modifier: Modifier = Modifier
) {
    var textState by rememberSaveable { mutableStateOf("") }
    var isRecording by remember { mutableStateOf(false) }
    var interimTranscript by remember { mutableStateOf("") }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val streamManager = remember {
        VoiceStreamManager { transcript, isFinal ->
            if (isFinal) {
                textState += if (textState.isEmpty()) transcript else " $transcript"
                interimTranscript = ""
            } else {
                interimTranscript = transcript
            }
        }
    }
    val recorder = remember { AudioRecorder(context) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasMicPermission = isGranted
        if (isGranted) {
            isRecording = true
            streamManager.connect()
            coroutineScope.launch {
                recorder.startRecording(File(context.cacheDir, "temp.pcm"))
            }
        }
    }

    MindSpaceBackdrop(
        modifier = modifier.fillMaxSize(),
        hue = "primary"
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 32.dp)
        ) {
            // Top row: timestamp + Overwhelmed text link
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Timestamp kicker
                Text(
                    text = "TUESDAY · 9:30",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        letterSpacing = 0.16.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    color = MaterialTheme.colorScheme.outline
                )

                // Overwhelmed as text link
                Row(
                    modifier = Modifier
                        .clickable(onClick = onCrisis)
                        .border(
                            width = 0.dp,
                            color = Color.Transparent,
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp)
                        )
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Overwhelmed?",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 13.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                    Box(
                        modifier = Modifier
                            .width(30.dp)
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.outlineVariant)
                            .offset(x = (-36).dp)
                    )
                    Text(
                        text = "→",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(56.dp))

            // Editorial prompt section
            Column(
                modifier = Modifier.weight(1f)
            ) {
                // Kicker
                Text(
                    text = "A QUIET PLACE · JUST FOR YOU",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        letterSpacing = 0.18.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    color = PrimaryFixedDim,
                    modifier = Modifier.padding(bottom = 20.dp)
                )

                // Main headline with serif and italic "mind"
                val headlineText = buildAnnotatedString {
                    withStyle(
                        SpanStyle(
                            fontWeight = FontWeight.Light,
                            fontSize = 36.sp,
                            letterSpacing = (-0.72).sp
                        )
                    ) {
                        append("What's on your ")
                    }
                    withStyle(
                        SpanStyle(
                            fontStyle = FontStyle.Italic,
                            color = PrimaryFixedDim,
                            fontWeight = FontWeight.Normal,
                            fontSize = 36.sp,
                            letterSpacing = (-0.72).sp
                        )
                    ) {
                        append("mind")
                    }
                    withStyle(
                        SpanStyle(
                            fontWeight = FontWeight.Light,
                            fontSize = 36.sp,
                            letterSpacing = (-0.72).sp
                        )
                    ) {
                        append(" right now?")
                    }
                }

                Text(
                    text = headlineText,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 41.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Subtitle
                Text(
                    text = "No edits. No pressure. Just let it land somewhere other than your head.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 22.sp,
                    modifier = Modifier.fillMaxWidth(0.8f)
                )

                Spacer(modifier = Modifier.height(44.dp))

                // Text input area
                Box(modifier = Modifier.weight(1f)) {
                    val greyColor = MaterialTheme.colorScheme.outline
                    val interimVisualTransformation = VisualTransformation { text ->
                        val annotatedString = buildAnnotatedString {
                            append(text.text)
                            if (isRecording && interimTranscript.isNotEmpty()) {
                                withStyle(SpanStyle(color = greyColor)) {
                                    append((if (text.text.isEmpty()) "" else " ") + interimTranscript)
                                }
                            }
                        }
                        val offsetMapping = object : OffsetMapping {
                            override fun originalToTransformed(offset: Int): Int = offset
                            override fun transformedToOriginal(offset: Int): Int =
                                if (offset <= text.text.length) offset else text.text.length
                        }
                        TransformedText(annotatedString, offsetMapping)
                    }

                    TextField(
                        value = textState,
                        onValueChange = { if (!isRecording) textState = it },
                        modifier = Modifier.fillMaxSize(),
                        readOnly = isRecording,
                        visualTransformation = interimVisualTransformation,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            disabledIndicatorColor = Color.Transparent,
                            cursorColor = MaterialTheme.colorScheme.primary
                        ),
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 16.sp,
                            lineHeight = 24.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
            }

            // Bottom row: word count + mic + CTA button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 100.dp, top = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Word count
                Text(
                    text = "${textState.split(" ").filter { it.isNotBlank() }.size} words · 00:00",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        letterSpacing = 0.08.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    color = MaterialTheme.colorScheme.outline
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Mic button - simplified
                    Surface(
                        shape = CircleShape,
                        color = Color.Transparent,
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .size(40.dp)
                            .squishyClick(onClick = {
                                if (isRecording) {
                                    isRecording = false
                                    recorder.stopRecording()
                                    streamManager.disconnect()
                                    if (interimTranscript.isNotEmpty()) {
                                        textState += (if (textState.isEmpty()) "" else " ") + interimTranscript
                                        interimTranscript = ""
                                    }
                                } else if (hasMicPermission) {
                                    isRecording = true
                                    streamManager.connect()
                                    coroutineScope.launch {
                                        recorder.startRecording(File(context.cacheDir, "temp.pcm"))
                                    }
                                } else {
                                    permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            })
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = "Voice input",
                                tint = if (isRecording) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // "Let it settle" button
                    Surface(
                        shape = CircleShape,
                        color = if (textState.isNotBlank() && !isRecording) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                        },
                        shadowElevation = if (textState.isNotBlank() && !isRecording) 6.dp else 0.dp,
                        modifier = Modifier.squishyClick(
                            onClick = {
                                if (textState.isNotBlank() && !isRecording) {
                                    onNext(textState)
                                }
                            }
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Let it settle",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    letterSpacing = 0.1.sp
                                ),
                                color = Color.White
                            )
                            Text(
                                text = "→",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}
