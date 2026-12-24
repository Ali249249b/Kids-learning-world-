package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage

@Composable
fun LearningVideosScreen(
    language: AppLanguage,
    onBack: () -> Unit
) {
    val bilingual = language == AppLanguage.BILINGUAL
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = onBack) {
                    Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
                    Text(if (bilingual || language == AppLanguage.ENGLISH) " Back" else " واپس")
                }
                Text(
                    text = if (language == AppLanguage.ENGLISH) "Learning Videos" else "تعلیمی ویڈیوز",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(start = 16.dp)
                )
            }
            Box(
                modifier = Modifier.fillMaxWidth().weight(1f)
                    .background(Color(0xFFE8F4FF), RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(Icons.Rounded.PlayCircle, contentDescription = null, tint = Color(0xFF2878B8))
                    Text(
                        text = if (language == AppLanguage.ENGLISH) "Safe animated lessons are coming soon" else "محفوظ اینیمیٹڈ تعلیمی ویڈیوز جلد شامل ہوں گی",
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = if (language == AppLanguage.ENGLISH)
                            "Videos will play inside Kids Learning World. A verified child-safe video library is needed before streaming can be enabled."
                        else
                            "ویڈیوز اسی ایپ کے اندر چلیں گی۔ آن لائن چلانے سے پہلے بچوں کے لیے محفوظ اور تصدیق شدہ ویڈیو لائبریری درکار ہے۔",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
