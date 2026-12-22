package de.thm.mni.quizarena.duelCreated

import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import androidx.lifecycle.viewmodel.compose.viewModel
import de.thm.mni.quizarena.R
import de.thm.mni.quizarena.data.duel.Player
import de.thm.mni.quizarena.data.duel.ProfileName
import de.thm.mni.quizarena.ui.theme.PrimaryBlue

// Verbindet den Screen mit dem ViewModel
@Composable
fun DuelCreatedScreen(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onGameStart: (duelId: String) -> Unit = {},
    viewModel: DuelCreatedViewModel = viewModel()
) {
    val roomCode by viewModel.code.collectAsState()
    val players by viewModel.players.collectAsState()
    val countdown by viewModel.countdown.collectAsState()
    val startGame by viewModel.startGame.collectAsState()

    LaunchedEffect(startGame) {
        if (startGame) onGameStart(viewModel.duelId)
    }

    DuelCreatedContent(
        roomCode = roomCode,
        players = players,
        countdown = countdown,
        myId = viewModel.myId,
        modifier = modifier,
        onBackClick = onBackClick
    )
}

// Zeigt nur an, was übergeben wird (ohne ViewModel, daher auch für die Preview geeignet)
@Composable
fun DuelCreatedContent(
    roomCode: String,
    players: List<Player>,
    countdown: Int?,
    myId: String?,
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val codeLabel = stringResource(R.string.duel_created_room_code_label)

    ConstraintLayout(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .systemBarsPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        val (topBar, topicText, roomCodeText, copyCodeButton, playerList, countdownText) = createRefs()

        // Header mit Zurück-Button und Titel
        Row(
            modifier = Modifier.constrainAs(topBar) {
                top.linkTo(parent.top)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                width = Dimension.fillToConstraints
            },
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.back_button_cd),
                    tint = PrimaryBlue,
                    modifier = Modifier.size(28.dp)
                )
            }

            Text(
                text = stringResource(R.string.duel_created_title),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryBlue,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.size(36.dp))
        }

        // Thema-Text
        Text(
            text = stringResource(R.string.duel_created_room_code_label),
            textAlign = TextAlign.Center,
            color = PrimaryBlue,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            modifier = Modifier
                .fillMaxWidth()
                .constrainAs(topicText) {
                    top.linkTo(topBar.bottom, margin = 64.dp)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                }
        )

        // Raumcode-Text
        Text(
            text = roomCode,
            textAlign = TextAlign.Center,
            color = PrimaryBlue,
            fontWeight = FontWeight.Bold,
            fontSize = 64.sp,
            modifier = Modifier
                .fillMaxWidth()
                .constrainAs(roomCodeText) {
                    top.linkTo(topicText.bottom, margin = 8.dp)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                }
        )

        // "Code kopieren"-Button
        Button(
            onClick = {
                val clipboard = context.getSystemService(ClipboardManager::class.java)
                clipboard.setPrimaryClip(ClipData.newPlainText(codeLabel, roomCode))
            },
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = PrimaryBlue
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .border(
                    width = 2.dp,
                    color = PrimaryBlue,
                    shape = RoundedCornerShape(18.dp)
                )
                .constrainAs(copyCodeButton) {
                    top.linkTo(roomCodeText.bottom, margin = 16.dp)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                }
        ) {
            Icon(
                imageVector = Icons.Default.ContentCopy,
                contentDescription = stringResource(R.string.duel_created_copy_code_cd),
                tint = PrimaryBlue,
                modifier = Modifier.size(26.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = stringResource(R.string.duel_created_copy_code),
                textAlign = TextAlign.Center,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Spielerliste
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .constrainAs(playerList) {
                    top.linkTo(copyCodeButton.bottom, margin = 32.dp)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                }
        ) {
            players.forEach { player ->
                val name = player.profiles.username
                Text(
                    text = if (player.profileId == myId)
                        stringResource(R.string.duel_created_player_you, name) else name,
                    color = PrimaryBlue,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                )
            }
            if (players.size < 2) {
                Text(
                    text = stringResource(R.string.duel_created_waiting_opponent),
                    color = PrimaryBlue,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }

        // Countdown (nur sichtbar, solange er läuft)
        countdown?.let { seconds ->
            Text(
                text = seconds.toString(),
                color = PrimaryBlue,
                fontWeight = FontWeight.Bold,
                fontSize = 96.sp,
                modifier = Modifier.constrainAs(countdownText) {
                    top.linkTo(playerList.bottom, margin = 32.dp)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DuelCreatedScreenPreview() {
    DuelCreatedContent(
        roomCode = "7FB3",
        players = listOf(
            Player("1", ProfileName("Mo"), score = 0),
            Player("2", ProfileName("Anna"), score = 0)
        ),
        countdown = 3,
        myId = "1"
    )
}