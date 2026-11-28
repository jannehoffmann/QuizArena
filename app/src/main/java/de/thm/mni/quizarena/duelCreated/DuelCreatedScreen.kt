package de.thm.mni.quizarena.duelCreated

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import de.thm.mni.quizarena.R
import de.thm.mni.quizarena.ui.theme.PrimaryBlue

@Composable
fun DuelCreatedScreen(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onCopyCodeClick: () -> Unit = {},
    // viewModel: DuelCreatedViewModel = DuelCreatedViewModel()
) {
    // Ersetzen durch: by viewmodel.email.collectAsState() usw.
    var email by remember { mutableStateOf("") }
    var roomcode by remember { mutableStateOf("7FB3") }

    ConstraintLayout(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .systemBarsPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        val (topBar, topicText, roomCodeText, copyCodeButton, opponentText) = createRefs()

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
            text = roomcode,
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
            onClick = { onCopyCodeClick() },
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

        // Gegner-Text
        Text(
            text = stringResource(R.string.duel_created_waiting_opponent),
            textAlign = TextAlign.Center,
            color = PrimaryBlue,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            modifier = Modifier
                .fillMaxWidth()
                .constrainAs(opponentText) {
                    top.linkTo(copyCodeButton.bottom, margin = 16.dp)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DuelCreatedScreenPreview() {
    DuelCreatedScreen()
}
