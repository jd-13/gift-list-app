package me.jdevlin.gift_list.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import me.jdevlin.gift_list.R
import me.jdevlin.gift_list.data.Person
import me.jdevlin.gift_list.data.readableDate
import me.jdevlin.gift_list.ui.theme.GiftlistTheme
import java.time.LocalDate
import kotlin.math.roundToInt

@Composable
fun PersonListScreen(
    persons: List<Person>,
    onAdd: () -> Unit,
    onEdit: (Person) -> Unit,
    onDelete: (Person) -> Unit,
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAdd,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) {
                Icon(painterResource(R.drawable.ic_add), contentDescription = stringResource(R.string.add_person))
            }
        },
    ) { innerPadding ->
        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = innerPadding) {
            items(persons, key = { it.uuid }) { person ->
                SwipeToRevealDelete(onDelete = { onDelete(person) }) {
                    PersonRow(person, onClick = { onEdit(person) })
                }
            }
        }
    }
}

@Composable
private fun PersonRow(person: Person, onClick: () -> Unit) {
    Box(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(15.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = person.name.ifEmpty { stringResource(R.string.no_name) },
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
            )
            Text(
                text = person.date?.let { readableDate(it, person.useYear) }
                    ?: stringResource(R.string.no_birthday),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }

        if (person.giftIdeas.isEmpty()) {
            Icon(
                painterResource(R.drawable.ic_priority_high),
                contentDescription = stringResource(R.string.no_gift_ideas),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 16.dp),
            )
        }

        HorizontalDivider(modifier = Modifier.align(Alignment.BottomCenter))
    }
}

/** Swiping the content left reveals a delete button behind it. */
@Composable
private fun SwipeToRevealDelete(onDelete: () -> Unit, content: @Composable () -> Unit) {
    val actionWidth = 80.dp
    val actionWidthPx = with(LocalDensity.current) { actionWidth.toPx() }
    val offset = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .width(actionWidth)
                .fillMaxHeight()
                .clickable(onClick = onDelete),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painterResource(R.drawable.ic_delete),
                contentDescription = stringResource(R.string.delete),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Box(
            modifier = Modifier
                .offset { IntOffset(offset.value.roundToInt(), 0) }
                .background(MaterialTheme.colorScheme.background)
                .draggable(
                    orientation = Orientation.Horizontal,
                    state = rememberDraggableState { delta ->
                        scope.launch { offset.snapTo((offset.value + delta).coerceIn(-actionWidthPx, 0f)) }
                    },
                    onDragStopped = { velocity ->
                        val open = offset.value < -actionWidthPx / 2 || velocity < -1000f
                        offset.animateTo(if (open) -actionWidthPx else 0f)
                    },
                ),
        ) {
            content()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PersonListScreenPreview() {
    GiftlistTheme {
        PersonListScreen(
            persons = listOf(
                Person(name = "Alice", date = LocalDate.of(1990, 3, 3), useYear = true, giftIdeas = "Book"),
                Person(name = "Bob", date = LocalDate.of(1985, 7, 21)),
                Person(),
            ),
            onAdd = {},
            onEdit = {},
            onDelete = {},
        )
    }
}
