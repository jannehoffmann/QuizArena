package de.thm.mni.quizarena.chooseCategory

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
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
import de.thm.mni.quizarena.data.category.Category
import de.thm.mni.quizarena.ui.theme.PrimaryBlue

@Composable
fun ChooseCategoryScreen(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onDuelCreated: (roomCode: String) -> Unit,
    viewModel: ChooseCategoryViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val createDuelState by viewModel.createDuelState.collectAsState()
    val createdDuel = createDuelState as? CreateDuelUiState.Created

    LaunchedEffect(createdDuel) {
        if (createdDuel != null) {
            onDuelCreated(createdDuel.roomCode)
            viewModel.onDuelCreatedHandled()
        }
    }

    ChooseCategoryContent(
        uiState = uiState,
        modifier = modifier,
        createDuelState = createDuelState,
        onBackClick = onBackClick,
        onCreateDuelClick = viewModel::createDuel,
        onRetry = viewModel::retry
    )
}

@Composable
private fun ChooseCategoryContent(
    uiState: CategoriesUiState,
    modifier: Modifier = Modifier,
    createDuelState: CreateDuelUiState = CreateDuelUiState.Idle,
    onBackClick: () -> Unit = {},
    onCreateDuelClick: (categoryId: String) -> Unit = {},
    onRetry: () -> Unit = {}
) {
    val categories = (uiState as? CategoriesUiState.Loaded)?.categories.orEmpty()
    var selectedCategoryId by rememberSaveable { mutableStateOf<String?>(null) }
    val selectedCategory = categories.firstOrNull { it.id == selectedCategoryId }
        ?: categories.firstOrNull()
    val isCreating = createDuelState == CreateDuelUiState.Creating

    ConstraintLayout(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        val (topBar, categoryText, categorySelection, createDuelButton, createError) = createRefs()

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
                text = stringResource(R.string.choose_category_title),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryBlue,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.size(36.dp))
        }

        // Kategorietext
        Text(
            text = stringResource(R.string.choose_category_subtitle),
            color = PrimaryBlue,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            modifier = Modifier
                .fillMaxWidth()
                .constrainAs(categoryText) {
                    top.linkTo(topBar.bottom, margin = 32.dp)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                }
        )

        Column(
            modifier = Modifier.constrainAs(categorySelection) {
                top.linkTo(categoryText.bottom, margin = 16.dp)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                width = Dimension.fillToConstraints
            },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when (uiState) {
                CategoriesUiState.Loading -> CircularProgressIndicator()
                CategoriesUiState.Error -> {
                    Text(stringResource(R.string.choose_category_load_error))
                    TextButton(onClick = onRetry) {
                        Text(stringResource(R.string.choose_category_retry))
                    }
                }
                is CategoriesUiState.Loaded -> {
                    if (categories.isEmpty()) {
                        Text(stringResource(R.string.choose_category_empty))
                    } else {
                        RadioButtonSingleSelection(
                            categories = categories,
                            selectedCategoryId = selectedCategory?.id,
                            onCategorySelected = { selectedCategoryId = it }
                        )
                    }
                }
            }
        }

        // "Duell erstellen"-Button
        Button(
            onClick = { selectedCategory?.let { onCreateDuelClick(it.id) } },
            enabled = selectedCategory != null && !isCreating &&
                createDuelState !is CreateDuelUiState.Created,
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryBlue,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .constrainAs(createDuelButton) {
                    top.linkTo(categorySelection.bottom, margin = 32.dp)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                }
        ) {
            Text(
                text = stringResource(
                    if (isCreating) R.string.choose_category_creating_duel
                    else R.string.choose_category_create_duel
                ),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (createDuelState == CreateDuelUiState.Error) {
            Text(
                text = stringResource(R.string.choose_category_create_error),
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
                modifier = Modifier.constrainAs(createError) {
                    top.linkTo(createDuelButton.bottom, margin = 12.dp)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                }
            )
        }
    }
}

@Composable
private fun RadioButtonSingleSelection(
    categories: List<Category>,
    selectedCategoryId: String?,
    onCategorySelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.selectableGroup()) {
        categories.forEach { category ->
            val selected = category.id == selectedCategoryId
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
                        selected = selected,
                        onClick = { onCategorySelected(category.id) },
                        role = Role.RadioButton
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = selected,
                    onClick = null,
                    colors = RadioButtonDefaults.colors(
                        selectedColor = PrimaryBlue,
                        unselectedColor = PrimaryBlue
                    )
                )
                Text(
                    text = category.name,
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
fun ChooseCategoryScreenPreview() {
    ChooseCategoryContent(
        uiState = CategoriesUiState.Loaded(
            listOf(Category("preview-sport", "Sport"), Category("preview-technology", "Technologie"))
        )
    )
}
