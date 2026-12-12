package cz.petraf.game

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MenuScreen(
    difficulty: Difficulty,
    bestScore: Int,
    onDifficultyChange: (Difficulty) -> Unit,
    onPlay: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.MenuGradient)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(16.dp))
            Text(text = "🍎 🥕 🍩 🥐 🍗", fontSize = 30.sp)
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Petra F.",
                fontSize = 58.sp,
                fontWeight = FontWeight.Black,
                color = AppColors.TextDark
            )
            Text(
                text = "Chytej na talíř jen to správné jídlo!",
                fontSize = 17.sp,
                color = AppColors.TextMuted,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(24.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White.copy(alpha = 0.85f))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "🏆 NEJVYŠŠÍ SKÓRE · ${difficulty.label.uppercase()}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextMuted
                )
                Text(
                    text = "$bestScore",
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Black,
                    color = AppColors.Accent
                )
            }

            Spacer(Modifier.height(24.dp))

            Text(
                text = "Obtížnost",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.TextDark,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Difficulty.entries.forEach { d ->
                DifficultyOption(
                    difficulty = d,
                    selected = d == difficulty,
                    onClick = { onDifficultyChange(d) }
                )
                Spacer(Modifier.height(8.dp))
            }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = onPlay,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                shape = RoundedCornerShape(32.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.Accent)
            ) {
                Text(text = "HRÁT", fontSize = 24.sp, fontWeight = FontWeight.Black)
            }

            Spacer(Modifier.height(24.dp))

            RulesCard()

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun DifficultyOption(difficulty: Difficulty, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (selected) Color.White else Color.White.copy(alpha = 0.5f))
            .border(
                width = if (selected) 3.dp else 1.dp,
                color = if (selected) AppColors.Accent else AppColors.HeartEmpty,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .border(2.dp, AppColors.Accent, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(AppColors.Accent)
                )
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = difficulty.label,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.TextDark
            )
            Text(
                text = difficulty.description,
                fontSize = 13.sp,
                color = AppColors.TextMuted
            )
        }
        Text(
            text = when (difficulty) {
                Difficulty.KLIDNA -> "🐢"
                Difficulty.STREDNI -> "🐇"
                Difficulty.RYCHLA -> "🚀"
            },
            fontSize = 26.sp
        )
    }
}

@Composable
private fun RulesCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.7f))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "Jak se hraje",
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = AppColors.TextDark
        )
        RuleLine("👆", "Táhni prstem vlevo a vpravo a posouvej talíř.")
        RuleLine("🎯", "Chytej jen skupinu z odznaku „CHYTEJ“. Správný úlovek = +10 bodů, série zvyšuje násobič až na ×5.")
        RuleLine("💔", "Jídlo z jiné skupiny na talíři = −1 život. Máš 3 životy.")
        RuleLine("⚠️", "Správné jídlo, které spadne mimo talíř, vynuluje kombo (život neubírá).")
        RuleLine("🔄", "Po několika úlovcích se cíl změní – sleduj banner!")
    }
}

@Composable
private fun RuleLine(icon: String, text: String) {
    Row(verticalAlignment = Alignment.Top) {
        Text(text = icon, fontSize = 16.sp)
        Spacer(Modifier.width(8.dp))
        Text(text = text, fontSize = 14.sp, color = AppColors.TextDark)
    }
}
