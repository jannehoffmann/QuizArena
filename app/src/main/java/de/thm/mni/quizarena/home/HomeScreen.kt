package de.thm.mni.quizarena.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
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
fun HomeScreen(
    modifier: Modifier = Modifier,
    onProfileClick: (email: String) -> Unit = { _-> },
    onCreateDuelClick: (email: String) -> Unit = { _-> },
    onJoinDuelClick: (email: String) -> Unit = { _-> },
    // viewModel: HomeViewModel = HomeViewModel()
) {
    // Ersetzen durch: by viewmodel.email.collectAsState() usw.
    var email by remember { mutableStateOf("") }

    ConstraintLayout(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .systemBarsPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        val (userIcon, logo, createDuelButton, joinDuelButton) = createRefs()

        // Benutzerprofil-Icon
        IconButton(
            onClick = { onProfileClick(email) },
            modifier = Modifier.constrainAs(userIcon) {
                top.linkTo(parent.top)
                end.linkTo(parent.end)
            }
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = stringResource(R.string.home_profile_icon_cd),
                tint = PrimaryBlue,
                modifier = Modifier.size(36.dp)
            )
        }

        // Logo
        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = stringResource(R.string.logo_cd),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .height(160.dp)
                .constrainAs(logo) {
                    top.linkTo(parent.top, margin = 32.dp)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                }
        )

        // "Duell erstellen"-Button
        Button(
            onClick = { onCreateDuelClick(email) },
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryBlue,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .constrainAs(createDuelButton) {
                    top.linkTo(logo.bottom, margin = 64.dp)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                }
        ) {
            Text(
                text = stringResource(R.string.home_create_duel),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // "Duell beitreten"-Button
        Button(
            onClick = { onJoinDuelClick(email) },
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryBlue,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .constrainAs(joinDuelButton) {
                    top.linkTo(createDuelButton.bottom, margin = 32.dp)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                }
        ) {
            Text(
                text = stringResource(R.string.home_join_duel),
                textAlign = TextAlign.Center,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    HomeScreen()
}
