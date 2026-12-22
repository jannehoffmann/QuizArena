package de.thm.mni.quizarena.duel

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import androidx.lifecycle.viewmodel.compose.viewModel
import de.thm.mni.quizarena.R
import de.thm.mni.quizarena.data.duel.Answer
import de.thm.mni.quizarena.data.duel.Player
import de.thm.mni.quizarena.data.duel.ProfileName
import de.thm.mni.quizarena.data.duel.Question
import de.thm.mni.quizarena.ui.theme.PrimaryBlue
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun DuelScreen(
    modifier: Modifier = Modifier,
    onCloseClick: () -> Unit = {},
    onDuelFinished: () -> Unit = {},
    viewModel: DuelViewModel = viewModel()
) {
    val category by viewModel.category.collectAsState()
    val players by viewModel.players.collectAsState()
    val numberOfCurrentQuestion by viewModel.currentQuestionIndex.collectAsState()
    val questions by viewModel.questions.collectAsState()
    val selectedAnswer by viewModel.selectedAnswer.collectAsState()
    val finished by viewModel.finished.collectAsState()
    val answered by viewModel.answered.collectAsState()
    val secondsLeft by viewModel.secondsLeft.collectAsState()

    // Duell vorbei -> weiter zum Ergebnis
    LaunchedEffect(finished) {
        if (finished) onDuelFinished()
    }

    DuelScreenContent(
        modifier = modifier,
        onCloseClick = onCloseClick,
        category = category,
        // Ich selbst immer links ("Du"), der Gegner rechts
        players = players.sortedByDescending { it.profileId == viewModel.myId },
        numberOfCurrentQuestion = numberOfCurrentQuestion,
        questions = questions,
        selectedAnswer = selectedAnswer,
        timeLeft = secondsLeft,
        answered = answered,
        onAnswerSelected = { answer ->
            viewModel.selectedAnswer.value = answer.id
        },
        onSubmitAnswerClick = {
            viewModel.submitAnswer()
        }
    )
}

@Composable
fun DuelScreenContent(
    modifier: Modifier = Modifier,
    onCloseClick: () -> Unit = {},
    category: String = "",
    players: List<Player> = emptyList(),
    numberOfCurrentQuestion: Int = 0,
    questions: List<Question> = emptyList(),
    selectedAnswer: String = "",
    timeLeft: Int = 30,
    answered: Boolean = false,
    onAnswerSelected: (Answer) -> Unit = {},
    onSubmitAnswerClick: () -> Unit = {}
) {
    val player1 = players.getOrNull(0)
    val namePlayer1 = player1?.profiles?.username ?: ""
    val scorePlayer1 = player1?.score ?: 0

    val player2 = players.getOrNull(1)
    val namePlayer2 = player2?.profiles?.username ?: ""
    val scorePlayer2 = player2?.score ?: 0

    val numberOfQuestions = questions.size
    val currentQuestion = questions.getOrNull(numberOfCurrentQuestion)
    val currentQuestionText = currentQuestion?.text ?: ""
    val answers = currentQuestion?.answers ?: emptyList()

    ConstraintLayout(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .systemBarsPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        val (topBar, scoreDisplay, questionProgressText, categoryText, timer, questionText, answerSelection, submitButton) = createRefs()

        // Header mit Schließen-Button und Titel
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
                onClick = { onCloseClick() },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.close_button_cd),
                    tint = PrimaryBlue,
                    modifier = Modifier.size(28.dp)
                )
            }

            Text(
                text = stringResource(R.string.duel_title),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryBlue,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.size(36.dp))
        }

        // Punkteanzeige
        Row(
            modifier = Modifier.constrainAs(scoreDisplay) {
                top.linkTo(topBar.bottom, margin = 24.dp)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                width = Dimension.fillToConstraints
            },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            // Spieler 1 Karte (Du)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .background(
                        color = PrimaryBlue.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(18.dp)
                    )
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = namePlayer1,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBlue
                )
                Text(
                    text = scorePlayer1.toString(),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = PrimaryBlue
                )
            }

            // VS-Text
            Text(
                text = "vs",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryBlue,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            // Spieler 2 Karte (Gegner)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .background(
                        color = PrimaryBlue.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(18.dp)
                    )
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = namePlayer2,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBlue
                )
                Text(
                    text = scorePlayer2.toString(),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = PrimaryBlue
                )
            }
        }

        // Fragen-Fortschrittstext
        Text(
            text = stringResource(R.string.duel_question_progress, numberOfCurrentQuestion + 1, numberOfQuestions),
            textAlign = TextAlign.Center,
            color = PrimaryBlue,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            modifier = Modifier
                .fillMaxWidth()
                .constrainAs(questionProgressText) {
                    top.linkTo(scoreDisplay.bottom, margin = 16.dp)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                }
        )

        // Kategorietext
        Text(
            text = category,
            textAlign = TextAlign.Center,
            color = PrimaryBlue,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            modifier = Modifier
                .fillMaxWidth()
                .constrainAs(categoryText) {
                    top.linkTo(questionProgressText.bottom, margin = 8.dp)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                }
        )

        // Kreis-Timer
        CircularTimer(
            totalTime = 30,
            timeLeft = timeLeft,
            modifier = Modifier.constrainAs(timer) {
                top.linkTo(categoryText.bottom, margin = 16.dp)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
            }
        )

        // Fragentext
        Text(
            text = currentQuestionText,
            color = PrimaryBlue,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            modifier = Modifier
                .fillMaxWidth()
                .constrainAs(questionText) {
                    top.linkTo(timer.bottom, margin = 16.dp)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                }
        )

        // Radio-Button-Auswahl für Antworten
        RadioButtonSingleSelection(
            radioOptions = answers,
            selectedOption = selectedAnswer,
            onOptionSelected = onAnswerSelected,
            enabled = !answered && timeLeft > 0,
            modifier = Modifier.constrainAs(answerSelection) {
                top.linkTo(questionText.bottom, margin = 16.dp)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                width = Dimension.fillToConstraints
            }
        )

        // Bestätigen-Button
        Button(
            onClick = { onSubmitAnswerClick() },
            enabled = selectedAnswer.isNotEmpty() && !answered && timeLeft > 0,
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryBlue,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .constrainAs(submitButton) {
                    top.linkTo(answerSelection.bottom, margin = 32.dp)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                }
        ) {
            Text(
                text = stringResource(
                    if (answered) R.string.duel_waiting_for_opponent
                    else R.string.duel_submit_answer
                ),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun CircularTimer(
    totalTime: Int,
    timeLeft: Int,
    modifier: Modifier = Modifier
) {
    val progress = if (totalTime > 0) timeLeft.toFloat() / totalTime.toFloat() else 0f

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(76.dp)
    ) {
        CircularProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxSize(),
            color = PrimaryBlue,
            strokeWidth = 7.dp,
        )
        Text(
            text = timeLeft.toString(),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = PrimaryBlue
        )
    }
}

@Composable
fun RadioButtonSingleSelection(
    radioOptions: List<Answer>,
    selectedOption: String,
    onOptionSelected: (Answer) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Column(modifier.selectableGroup()) {
        radioOptions.forEach { answer ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .border(
                        width = 2.dp,
                        color = PrimaryBlue,
                        shape = RoundedCornerShape(18.dp)
                    )
                    .selectable(
                        selected = (answer.id == selectedOption),
                        onClick = { onOptionSelected(answer) },
                        enabled = enabled,
                        role = Role.RadioButton
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = (answer.id == selectedOption),
                    onClick = null,
                    colors = RadioButtonDefaults.colors(
                        selectedColor = PrimaryBlue,
                        unselectedColor = PrimaryBlue
                    )
                )
                Text(
                    text = answer.text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = PrimaryBlue,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(start = 16.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DuelScreenPreview() {
    DuelScreenContent(
        category = "Sport",
        players = listOf(
            Player("1", ProfileName("Spieler 1"), score = 3),
            Player("2", ProfileName("Spieler 2"), score = 1)
        ),
        numberOfCurrentQuestion = 0,
        questions = listOf(
            Question(
                id = "1",
                text = "Welches Land gewann die Fußball-Weltmeisterschaft 2014?",
                answers = listOf(
                    Answer("1", "Deutschland", true),
                    Answer("2", "Argentinien", false),
                    Answer("3", "Brasilien", false),
                    Answer("4", "Spanien", false)
                )
            )
        ),
        selectedAnswer = "1"
    )
}
