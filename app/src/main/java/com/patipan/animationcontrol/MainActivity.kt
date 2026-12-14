package com.patipan.animationcontrol

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import kotlin.math.roundToInt
import java.util.Locale

private data class AnimationSetting(
    val title: String,
    val key: String,
    val description: String
)

private val animationSettings = listOf(
    AnimationSetting("Window animation scale", "window_animation_scale", "ความเร็วแอนิเมชันของหน้าต่างและหน้าต่างป๊อปอัป"),
    AnimationSetting("Transition animation scale", "transition_animation_scale", "ความเร็วการเปลี่ยนหน้าระหว่างแอปและหน้าจอ"),
    AnimationSetting("Animator duration scale", "animator_duration_scale", "ระยะเวลาของแอนิเมชันภายในแอป")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AnimationControlApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AnimationControlApp() {
    val context = LocalContext.current
    var hasPermission by remember { mutableStateOf(hasWritePermission(context)) }
    var values by remember { mutableStateOf(readAllValues(context)) }
    var message by remember { mutableStateOf("พร้อมตรวจสอบการตั้งค่า") }
    val selected = remember { mutableStateListOf<Float>().apply { addAll(values) } }

    fun refresh() {
        hasPermission = hasWritePermission(context)
        val latest = readAllValues(context)
        // รีเซ็ตเฉพาะสไลเดอร์ที่ค่าในระบบเปลี่ยนจริง
        latest.forEachIndexed { i, v -> if (v != values[i]) selected[i] = v }
        values = latest
    }

    fun applyAll(value: Float) {
        // ลองเขียนครบทุกรายการ แล้วรายงานรายการที่ไม่สำเร็จ
        val failed = animationSettings.filterNot { writeValue(context, it.key, value) }
        refresh()
        if (failed.isEmpty()) values.indices.forEach { selected[it] = values[it] }
        message = if (failed.isEmpty()) "ตั้งค่าทั้ง 3 รายการเป็น ${formatValue(value)}x แล้ว"
        else "ไม่สำเร็จ: ${failed.joinToString { it.title }}"
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { refresh() }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = androidx.compose.ui.graphics.Color(0xFF7DD3A7),
            secondary = androidx.compose.ui.graphics.Color(0xFF9CCDB5),
            background = androidx.compose.ui.graphics.Color(0xFF101512),
            surface = androidx.compose.ui.graphics.Color(0xFF19211C)
        )
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("Animation Control", fontWeight = FontWeight.Bold)
                            Text("ปรับความเร็วแอนิเมชัน Android", style = MaterialTheme.typography.labelSmall)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Card {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("สถานะสิทธิ์", fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.weight(1f))
                            AssistChip(
                                onClick = { refresh() },
                                label = { Text(if (hasPermission) "อนุญาตแล้ว" else "ยังไม่ได้อนุญาต") }
                            )
                        }
                        Text(
                            if (hasPermission) "แอปสามารถอ่านและปรับค่าแอนิเมชันได้"
                            else "ต้องให้สิทธิ์ WRITE_SECURE_SETTINGS ผ่าน ADB ก่อนจึงจะเปลี่ยนค่าได้",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (!hasPermission) {
                            val command = "adb shell pm grant com.patipan.animationcontrol android.permission.WRITE_SECURE_SETTINGS"
                            Button(
                                onClick = {
                                    copyText(context, command)
                                    message = "คัดลอกคำสั่ง ADB แล้ว นำไปรันบนคอมพิวเตอร์"
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("คัดลอกคำสั่ง ADB") }
                        }
                        OutlinedButton(onClick = { refresh() }, modifier = Modifier.fillMaxWidth()) {
                            Text("ตรวจสอบสิทธิ์และอ่านค่าใหม่")
                        }
                    }
                }

                Text("ควบคุมแอนิเมชัน", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                animationSettings.forEachIndexed { index, setting ->
                    val current = values[index]
                    val sliderValue = selected[index]
                    Card {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            Text(setting.title, fontWeight = FontWeight.SemiBold)
                            Text(setting.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("ค่าปัจจุบัน")
                                Spacer(Modifier.weight(1f))
                                Text("${formatValue(current)}x", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            Slider(
                                value = sliderValue.coerceIn(0f, 2f),
                                onValueChange = { selected[index] = (it * 10).roundToInt() / 10f },
                                valueRange = 0f..2f,
                                steps = 19,
                                enabled = hasPermission
                            )
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("0x", style = MaterialTheme.typography.labelSmall)
                                Text("1x", style = MaterialTheme.typography.labelSmall)
                                Text("2x", style = MaterialTheme.typography.labelSmall)
                            }
                            Text("ค่าที่เลือก: ${formatValue(sliderValue)}x", style = MaterialTheme.typography.bodyMedium)
                            Button(
                                onClick = {
                                    val ok = writeValue(context, setting.key, sliderValue)
                                    message = if (ok) "บันทึก ${setting.title} แล้ว" else "บันทึกไม่สำเร็จ ตรวจสอบสิทธิ์อีกครั้ง"
                                    refresh()
                                },
                                enabled = hasPermission && sliderValue != current,
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("ใช้ค่านี้") }
                        }
                    }
                }

                Text("ตั้งค่าด่วน", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Card {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            "ปิดแอนิเมชัน (0x)" to 0f,
                            "เร็วขึ้น (0.5x)" to 0.5f
                        ).forEach { (label, value) ->
                            OutlinedButton(
                                onClick = { applyAll(value) },
                                enabled = hasPermission,
                                modifier = Modifier.fillMaxWidth()
                            ) { Text(label) }
                        }
                    }
                }

                Card {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("คืนค่าเริ่มต้น", fontWeight = FontWeight.SemiBold)
                        Text("กำหนดค่าทั้งสามรายการกลับเป็น 1.0x ซึ่งเป็นค่ามาตรฐานทั่วไปของ Android", style = MaterialTheme.typography.bodySmall)
                        OutlinedButton(
                            onClick = { applyAll(1f) },
                            enabled = hasPermission,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("คืนค่า 1.0x ทั้งหมด") }
                    }
                }

                Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                Text(
                    "หมายเหตุ: ผลของการเปลี่ยนค่าอาจแตกต่างกันตาม OriginOS และเวอร์ชัน Android บางแอปอาจไม่ใช้ค่าระบบเหล่านี้",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

private fun hasWritePermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(
        context,
        "android.permission.WRITE_SECURE_SETTINGS"
    ) == PackageManager.PERMISSION_GRANTED

private fun readAllValues(context: Context): List<Float> =
    animationSettings.map { setting ->
        runCatching {
            Settings.Global.getFloat(context.contentResolver, setting.key, 1f)
        }.getOrDefault(1f)
    }

private fun writeValue(context: Context, key: String, value: Float): Boolean {
    if (!hasWritePermission(context)) return false
    return runCatching {
        Settings.Global.putFloat(context.contentResolver, key, value)
    }.getOrDefault(false)
}

private fun formatValue(value: Float): String =
    String.format(Locale.US, "%.1f", value)

private fun copyText(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("ADB command", text))
}
