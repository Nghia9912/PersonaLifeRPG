package com.personaliferpg.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.personaliferpg.app.core.assets.MorganaMood
import com.personaliferpg.app.core.audio.P5Sfx
import com.personaliferpg.app.core.audio.SoundManager
import com.personaliferpg.app.ui.components.MorganaDialogueBox
import com.personaliferpg.app.ui.components.SocialStatsStarCanvas
import com.personaliferpg.app.ui.components.SocialStatsVisualState
import com.personaliferpg.app.ui.theme.P5Colors
import com.personaliferpg.app.ui.theme.P5DisplayFont
import com.personaliferpg.app.ui.theme.PersonaLifeRpgTheme

class MainActivity : ComponentActivity() {
    private lateinit var soundManager: SoundManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        soundManager = SoundManager(this)

        setContent {
            PersonaLifeRpgTheme {
                Stage0SandboxScreen(soundManager = soundManager)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        soundManager.release()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Stage0SandboxScreen(soundManager: SoundManager) {
    var stats by remember { mutableStateOf(SocialStatsVisualState()) }
    var mood by remember { mutableStateOf(MorganaMood.NEUTRAL) }
    var line by remember {
        mutableStateOf("Chào mừng tới Persona Life RPG! Thử bấm nút bên dưới để kiểm tra ngôi sao và âm thanh nhé!")
    }

    // Lời thoại theo từng biểu cảm
    val moodDialogues = mapOf(
        MorganaMood.NEUTRAL to "Hôm nay chúng ta sẽ bắt đầu hành trình mới. Sẵn sàng chưa?",
        MorganaMood.SMILING to "Hehe, tớ biết cậu sẽ làm được mà! Cứ từ từ, từng bước một nhé.",
        MorganaMood.SCOWLING to "Hmph! Cậu đang lười biếng à? Không được đâu, phải cố lên chứ!",
        MorganaMood.FROWNING to "Ừm... tớ hơi lo lắng. Chỉ số này đang tụt rồi, cậu nên chú ý hơn.",
        MorganaMood.SURPRISED to "WHOA!! Không thể tin nổi! Cậu vừa làm cái gì vậy!?",
        MorganaMood.SQUINTING to "Để tớ xem kỹ nào... Có vẻ cậu đang giấu gì đó thì phải?",
        MorganaMood.GREEDY to "Ohhh! Nhìn kìa, tớ thấy đống treasure rồi! Lấy hết đi, lấy hết!",
        MorganaMood.SCARED to "C-Cậu ơi... Có gì đó không ổn rồi... Tớ sợ quá...",
        MorganaMood.GRINNING to "HAHA! Tuyệt vời! Cậu đúng là Phantom Thief thứ thiệt!"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(P5Colors.Black)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Ngôi sao Social Stats
        SocialStatsStarCanvas(stats = stats)

        // Hộp thoại Morgana với lip-sync + blink
        MorganaDialogueBox(mood = mood, fullText = line)

        // Nút tăng stat & test MAX
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    soundManager.play(P5Sfx.NOTE_UP)
                    stats = stats.copy(
                        knowledge = (stats.knowledge + 0.6f).coerceAtMost(5f),
                        proficiency = (stats.proficiency + 0.5f).coerceAtMost(5f)
                    )
                    mood = MorganaMood.SMILING
                    line = "Tuyệt lắm! Knowledge và Proficiency vừa tăng lên rồi đấy ♪♪"
                },
                colors = ButtonDefaults.buttonColors(containerColor = P5Colors.Red),
                shape = RectangleShape,
                modifier = Modifier.weight(1f)
            ) {
                Text("Tăng Stat ♪♪", fontFamily = P5DisplayFont)
            }

            Button(
                onClick = {
                    soundManager.play(P5Sfx.RANK_UP)
                    stats = SocialStatsVisualState(5f, 5f, 5f, 5f, 5f)
                    mood = MorganaMood.SURPRISED
                    line = "Không thể tin được — toàn bộ chỉ số đã chạm đỉnh MAX!"
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = P5Colors.Yellow,
                    contentColor = P5Colors.Black
                ),
                shape = RectangleShape,
                modifier = Modifier.weight(1f)
            ) {
                Text("Test MAX ★", fontFamily = P5DisplayFont)
            }
        }

        // Grid nút test biểu cảm Morgana
        Text(
            text = "TEST BIỂU CẢM MORGANA",
            color = P5Colors.Muted,
            fontFamily = P5DisplayFont,
            fontSize = 11.sp
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MorganaMood.entries.forEach { testMood ->
                Button(
                    onClick = {
                        soundManager.play(P5Sfx.CURSOR)
                        mood = testMood
                        line = moodDialogues[testMood] ?: testMood.label
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (mood == testMood) P5Colors.Red else P5Colors.Surface
                    ),
                    shape = RectangleShape
                ) {
                    Text(
                        text = testMood.label,
                        fontFamily = P5DisplayFont,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Nút Reset
        Button(
            onClick = {
                soundManager.play(P5Sfx.CANCEL)
                stats = SocialStatsVisualState()
                mood = MorganaMood.NEUTRAL
                line = "Đã reset về trạng thái ban đầu. Sẵn sàng thử lại!"
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = P5Colors.Surface,
                contentColor = P5Colors.Muted
            ),
            shape = RectangleShape,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Reset ↺", fontFamily = P5DisplayFont)
        }
    }
}
