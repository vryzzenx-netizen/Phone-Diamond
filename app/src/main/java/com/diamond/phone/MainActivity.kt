
package com.diamond.phone

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.graphics.RuntimeShader
import android.graphics.LinearGradient
import android.graphics.Shader
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntOffset
import kotlin.math.abs
import kotlin.math.min

private val Background = Color(0xFF080D1C)
private val Blue = Color(0xFF8BD7FF)
private val White = Color(0xFFF4F8FF)

private const val DIAMOND_SHADER = """
uniform shader environment;
uniform float2 resolution;
uniform float2 stretch;
uniform float pressed;

half4 main(float2 p) {
    float2 uv = p / resolution;
    float2 center = uv - float2(0.5, 0.5);

    float radius = length(center);
    float2 normal = center / max(radius, 0.001);

    float curvature = 1.0 - smoothstep(0.15, 0.72, radius);

    float2 bend = normal * (12.0 * curvature + 2.0);
    bend += stretch * 0.025;

    float dispersion = 2.2 * curvature + 0.8;

    half4 r = environment.eval(
        clamp(p + bend * dispersion, float2(0.0), resolution)
    );

    half4 g = environment.eval(
        clamp(p + bend, float2(0.0), resolution)
    );

    half4 b = environment.eval(
        clamp(p - bend * dispersion, float2(0.0), resolution)
    );

    float fresnel = pow(
        1.0 - abs(normal.y),
        3.0
    );

    float facets = pow(
        abs(sin(uv.x * 32.0 + uv.y * 19.0)),
        18.0
    );

    float edge = smoothstep(0.40, 0.49, radius)
               * (1.0 - smoothstep(0.49, 0.54, radius));

    float shine = fresnel * 0.24
                + facets * 0.10
                + edge * 0.30
                + pressed * 0.05;

    half3 rgb = half3(r.r, g.g, b.b);

    rgb += half3(0.20, 0.28, 0.42) * shine;

    return half4(rgb, 0.96);
}
"""

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor =
            android.graphics.Color.rgb(8, 13, 28)

        window.navigationBarColor =
            android.graphics.Color.rgb(8, 13, 28)

        setContent {
            PhoneApp()
        }
    }
}

@Composable
fun PhoneApp() {
    var number by remember { mutableStateOf("") }
    val context = LocalContext.current

    val keys = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("*", "0", "#")
    )

    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF17294C),
                        Color(0xFF0B1227),
                        Background,
                        Color(0xFF030711)
                    )
                )
            )
    ) {
        Box(
            Modifier
                .size(350.dp)
                .align(Alignment.TopCenter)
                .offset(y = (-150).dp)
                .background(
                    Brush.radialGradient(
                        listOf(
                            Color(0x6681CFFF),
                            Color(0x227A8CFF),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(20.dp))

            Text(
                "PHONE",
                color = White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 7.sp
            )

            Spacer(Modifier.height(7.dp))

            Text(
                "DIAMOND",
                color = Blue,
                fontSize = 10.sp,
                letterSpacing = 5.sp
            )

            Spacer(Modifier.weight(1f))

            GlassPanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(105.dp),
                radius = 30.dp
            ) {
                Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        number.ifEmpty { "Введите номер" },
                        color = if (number.isEmpty())
                            White.copy(alpha = 0.4f)
                        else White,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Light,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }

            Spacer(Modifier.height(25.dp))

            keys.forEach { row ->
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    row.forEach { key ->
                        val letters = when (key) {
                            "2" -> "ABC"
                            "3" -> "DEF"
                            "4" -> "GHI"
                            "5" -> "JKL"
                            "6" -> "MNO"
                            "7" -> "PQRS"
                            "8" -> "TUV"
                            "9" -> "WXYZ"
                            else -> ""
                        }

                        SpringGlass(
                            modifier = Modifier.size(86.dp),
                            onClick = {
                                if (number.length < 20) {
                                    number += key
                                }
                            }
                        ) {
                            Column(
                                Modifier.fillMaxSize(),
                                horizontalAlignment =
                                    Alignment.CenterHorizontally,
                                verticalArrangement =
                                    Arrangement.Center
                            ) {
                                Text(
                                    key,
                                    color = White,
                                    fontSize = 29.sp,
                                    fontWeight = FontWeight.Light
                                )

                                if (letters.isNotEmpty()) {
                                    Text(
                                        letters,
                                        color = Blue,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 2.sp
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
            }

            Spacer(Modifier.height(15.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SpringGlass(
                    modifier = Modifier.size(58.dp),
                    radius = 50.dp,
                    onClick = {
                        if (number.isNotEmpty()) {
                            number = number.dropLast(1)
                        }
                    }
                ) {
                    Box(
                        Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("⌫", color = White, fontSize = 26.sp)
                    }
                }

                SpringGlass(
                    modifier = Modifier.size(76.dp),
                    radius = 50.dp,
                    green = true,
                    onClick = {
                        if (number.isNotBlank()) {
                            context.startActivity(
                                Intent(
                                    Intent.ACTION_DIAL,
                                    Uri.parse(
                                        "tel:${Uri.encode(number)}"
                                    )
                                )
                            )
                        }
                    }
                ) {
                    Box(
                        Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("☎", color = White, fontSize = 32.sp)
                    }
                }

                SpringGlass(
                    modifier = Modifier.size(58.dp),
                    radius = 50.dp,
                    onClick = {
                        number = ""
                    }
                ) {
                    Box(
                        Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "C",
                            color = White,
                            fontSize = 20.sp
                        )
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            Text(
                "LIQUID GLASS  •  DIAMOND EDITION",
                color = White.copy(alpha = 0.3f),
                fontSize = 9.sp,
                letterSpacing = 2.sp
            )

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun SpringGlass(
    modifier: Modifier = Modifier,
    radius: Dp = 28.dp,
    green: Boolean = false,
    onClick: () -> Unit,
    content: @Composable BoxScope.() -> Unit
) {
    var dragX by remember { mutableFloatStateOf(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }
    var dragging by remember { mutableStateOf(false) }

    val interaction = remember {
        MutableInteractionSource()
    }

    val isPressed by interaction.collectIsPressedAsState()

    val scaleX by animateFloatAsState(
        targetValue = if (dragging)
            1f + min(abs(dragX) / 450f, 0.23f)
        else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "scaleX"
    )

    val scaleY by animateFloatAsState(
        targetValue = if (dragging)
            1f + min(abs(dragY) / 450f, 0.23f)
        else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "scaleY"
    )

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.91f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "pressScale"
    )

    val translationX by animateFloatAsState(
        targetValue = if (dragging) dragX * 0.18f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy
        ),
        label = "translationX"
    )

    val translationY by animateFloatAsState(
        targetValue = if (dragging) dragY * 0.18f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy
        ),
        label = "translationY"
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                this.scaleX = scaleX * pressScale
                this.scaleY = scaleY * pressScale
                this.translationX = translationX
                this.translationY = translationY
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = {
                        dragging = true
                    },
                    onDragEnd = {
                        dragging = false
                        dragX = 0f
                        dragY = 0f
                    },
                    onDragCancel = {
                        dragging = false
                        dragX = 0f
                        dragY = 0f
                    }
                ) { change, amount ->
                    change.consume()
                    dragX += amount.x
                    dragY += amount.y
                }
            }
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        GlassPanel(
            modifier = Modifier.fillMaxSize(),
            radius = radius,
            green = green,
            stretch = Offset(dragX, dragY),
            pressed = isPressed
        ) {
            content()
        }
    }
}

@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    radius: Dp = 28.dp,
    green: Boolean = false,
    stretch: Offset = Offset.Zero,
    pressed: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(radius)

    Box(
        modifier = modifier
            .clip(shape)
            .drawWithCache {
                val shader = RuntimeShader(DIAMOND_SHADER)

                val environment = if (green) {
                    intArrayOf(
                        android.graphics.Color.rgb(20, 120, 85),
                        android.graphics.Color.rgb(50, 220, 145),
                        android.graphics.Color.rgb(8, 65, 55)
                    )
                } else {
                    intArrayOf(
                        android.graphics.Color.rgb(65, 115, 180),
                        android.graphics.Color.rgb(25, 45, 85),
                        android.graphics.Color.rgb(105, 150, 210)
                    )
                }

                shader.setInputShader(
                    "environment",
                    LinearGradient(
                        0f,
                        0f,
                        size.width,
                        size.height,
                        environment,
                        null,
                        Shader.TileMode.CLAMP
                    )
                )

                shader.setFloatUniform(
                    "resolution",
                    size.width,
                    size.height
                )

                shader.setFloatUniform(
                    "stretch",
                    stretch.x,
                    stretch.y
                )

                shader.setFloatUniform(
                    "pressed",
                    if (pressed) 1f else 0f
                )

                val brush = ShaderBrush(shader)

                onDrawBehind {
                    drawRoundRect(
                        brush = brush,
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                            radius.toPx()
                        )
                    )
                }
            }
            .border(
                1.dp,
                Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.85f),
                        Color(0x668BD7FF),
                        Color.White.copy(alpha = 0.12f),
                        Color(0x558BD7FF)
                    )
                ),
                shape
            )
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.9f),
                            Blue,
                            Color.Transparent
                        )
                    )
                )
        )

        content()
    }
}
