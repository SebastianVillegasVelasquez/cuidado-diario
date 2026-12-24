package com.sebastian.cuidado_diario.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.sebastian.cuidado_diario.ui.theme.CareColors
import com.sebastian.cuidado_diario.ui.theme.CareDimens
import com.sebastian.cuidado_diario.ui.theme.CareType
import java.time.Duration
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.delay

/** [spokenText] replaces [text] for TalkBack, when the button needs the context that is seen around it. */
@Composable
fun CareButton(
    text: String,
    kind: ButtonKind,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int? = null,
    minHeight: Dp = CareDimens.AltoBoton,
    style: TextStyle = CareType.Boton,
    spokenText: String = text,
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = minHeight),
        shape = RoundedCornerShape(CareDimens.RadioBoton),
        colors = ButtonDefaults.buttonColors(containerColor = kind.background, contentColor = kind.content),
        border = BorderStroke(3.dp, kind.outline),
        contentPadding = PaddingValues(CareDimens.Espacio2),
    ) {
        if (icon != null) {
            Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(40.dp))
            Spacer(Modifier.width(CareDimens.Espacio2))
        }
        Text(
            text = text,
            modifier = if (spokenText == text) {
                Modifier
            } else {
                Modifier.clearAndSetSemantics { contentDescription = spokenText }
            },
            style = style.copy(color = kind.content),
        )
    }
}

/** A scrolling page, so nothing is lost with large text or the keyboard open. [bottom] sits low when there is room. */
@Composable
fun CarePage(
    modifier: Modifier = Modifier,
    bottom: @Composable ColumnScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    val gap = Arrangement.spacedBy(CareDimens.Espacio3)
    BoxWithConstraints(
        modifier
            .fillMaxSize()
            .background(CareColors.Fondo)
            .safeDrawingPadding(),
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight)
                .padding(CareDimens.Espacio3),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(Modifier.fillMaxWidth(), verticalArrangement = gap, content = content)
            Column(Modifier.padding(top = CareDimens.Espacio3), verticalArrangement = gap, content = bottom)
        }
    }
}

@Composable
fun PageTitle(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier = modifier.semantics { heading() }, style = CareType.Titulo)
}

/** Shrinks [text] down to [minSize] until [unbreakable] fits in one line. It never cuts it. */
@Composable
fun FittingText(
    text: AnnotatedString,
    unbreakable: AnnotatedString,
    style: TextStyle,
    minSize: TextUnit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier) {
        val measurer = rememberTextMeasurer()
        val width = constraints.maxWidth
        val fitting = remember(unbreakable, style, minSize, width, measurer) {
            generateSequence(style.fontSize.value) { it - 2 }
                .takeWhile { it > minSize.value }
                .map { style.copy(fontSize = it.sp) }
                .firstOrNull { measurer.measure(unbreakable, it, softWrap = false).size.width <= width }
                ?: style.copy(fontSize = minSize)
        }
        Text(text, style = fitting)
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    text: String,
    confirmText: String,
    dismissText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(CareDimens.RadioBoton),
            color = CareColors.Superficie,
            border = BorderStroke(2.dp, CareColors.Borde),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(CareDimens.Espacio3),
                verticalArrangement = Arrangement.spacedBy(CareDimens.Espacio3),
            ) {
                PageTitle(title)
                Text(text, style = CareType.Cuerpo)
                CareButton(confirmText, ButtonKind.PRIMARY, onConfirm)
                CareButton(dismissText, ButtonKind.SECONDARY, onDismiss)
            }
        }
    }
}

/** The current time, updated at every minute while the screen is visible. */
@Composable
fun rememberNow(): State<ZonedDateTime> {
    val lifecycleOwner = LocalLifecycleOwner.current
    return produceState(ZonedDateTime.now(), lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                val now = ZonedDateTime.now()
                value = now
                delay(Duration.between(now, now.truncatedTo(ChronoUnit.MINUTES).plusMinutes(1)).toMillis() + 1)
            }
        }
    }
}
