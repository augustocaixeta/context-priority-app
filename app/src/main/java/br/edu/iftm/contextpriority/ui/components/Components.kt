package br.edu.iftm.contextpriority.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Timelapse
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import br.edu.iftm.contextpriority.R
import br.edu.iftm.contextpriority.core.Priority
import br.edu.iftm.contextpriority.core.Stage
import br.edu.iftm.contextpriority.core.Task
import br.edu.iftm.contextpriority.core.TaskContext
import br.edu.iftm.contextpriority.core.Urgency
import br.edu.iftm.contextpriority.core.timeLeft
import br.edu.iftm.contextpriority.core.urgencyAt
import br.edu.iftm.contextpriority.ui.theme.Palette

import java.time.LocalDateTime

/**
 * Cartão base do app, com fundo grafite e borda suave.
 *
 * @param modifier modificador aplicado ao cartão.
 * @param onClick ação do toque, ou null para um cartão sem toque.
 * @param onLongClick ação do toque longo, ou null para nenhuma.
 * @param content conteúdo do cartão.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Panel(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = MaterialTheme.shapes.large
    val clickable = if (onClick != null) Modifier.combinedClickable(onClick = onClick, onLongClick = onLongClick) else Modifier
    Column(
        modifier = modifier
            .clip(shape)
            .background(Palette.Surface)
            .border(1.dp, Palette.OutlineSoft, shape)
            .then(clickable),
        content = content
    )
}

/**
 * Rótulo de seção em letras maiúsculas e espaçadas.
 *
 * @param text texto do rótulo.
 * @param modifier modificador aplicado ao texto.
 */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = Palette.TextTertiary,
        modifier = modifier
    )
}

/**
 * Botão da ação principal da tela, em marfim.
 *
 * @param text texto do botão.
 * @param onClick ação do toque.
 * @param modifier modificador aplicado ao botão.
 * @param loading true para mostrar o indicador de espera no lugar do texto.
 */
@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, loading: Boolean = false) {
    Button(
        onClick = onClick,
        enabled = !loading,
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(
            containerColor = Palette.Ivory,
            contentColor = Palette.OnIvory,
            disabledContainerColor = Palette.Ivory.copy(alpha = 0.6f),
            disabledContentColor = Palette.OnIvory
        ),
        modifier = modifier.fillMaxWidth().height(54.dp)
    ) {
        if (loading) {
            CircularProgressIndicator(color = Palette.OnIvory, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
        } else {
            Text(text, style = MaterialTheme.typography.labelLarge)
        }
    }
}

/**
 * Campo de texto no estilo do app, com ícone e mensagem de erro abaixo.
 *
 * @param value texto atual.
 * @param onValueChange recebe o texto digitado.
 * @param label rótulo do campo.
 * @param icon ícone à esquerda.
 * @param modifier modificador aplicado ao campo.
 * @param error mensagem de erro, ou null quando o campo está certo.
 * @param keyboardOptions opções do teclado.
 * @param visualTransformation transformação do texto exibido, usada para esconder a senha.
 * @param trailing conteúdo à direita, como o botão de mostrar a senha.
 */
@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    error: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailing: @Composable (() -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(icon, contentDescription = null) },
        trailingIcon = trailing,
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        singleLine = true,
        keyboardOptions = keyboardOptions,
        visualTransformation = visualTransformation,
        shape = MaterialTheme.shapes.medium,
        colors = fieldColors(),
        modifier = modifier.fillMaxWidth()
    )
}

/**
 * Cores dos campos de texto: fundo grafite, borda discreta e foco em marfim.
 *
 * @return as cores do campo.
 */
@Composable
fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = Palette.SurfaceHigh,
    unfocusedContainerColor = Palette.Surface,
    errorContainerColor = Palette.Surface,
    focusedBorderColor = Palette.Ivory,
    unfocusedBorderColor = Palette.Outline,
    focusedLabelColor = Palette.Ivory,
    unfocusedLabelColor = Palette.TextSecondary,
    focusedLeadingIconColor = Palette.Ivory,
    unfocusedLeadingIconColor = Palette.TextTertiary,
    cursorColor = Palette.Ivory
)

/**
 * Ponto colorido que identifica um contexto.
 *
 * @param context contexto representado.
 * @param size diâmetro do ponto.
 */
@Composable
fun ContextDot(context: TaskContext, size: Dp = 8.dp) {
    Box(Modifier.size(size).clip(CircleShape).background(context.color))
}

/**
 * Barra de progresso arredondada.
 *
 * @param fraction parte preenchida, de 0 a 1.
 * @param color cor da parte preenchida.
 * @param modifier modificador aplicado à barra.
 * @param height altura da barra.
 */
@Composable
fun ProgressTrack(fraction: Float, color: Color, modifier: Modifier = Modifier, height: Dp = 6.dp) {
    Canvas(modifier.fillMaxWidth().height(height)) {
        val radius = CornerRadius(size.height / 2)
        drawRoundRect(Palette.SurfaceHighest, cornerRadius = radius)
        val filled = size.width * fraction.coerceIn(0f, 1f)
        if (filled > 0f) {
            drawRoundRect(color, size = Size(maxOf(filled, size.height), size.height), cornerRadius = radius)
        }
    }
}

/**
 * Vagas de um contexto, uma pílula por vaga. As ocupadas ficam na cor do contexto e as que
 * passam do limite ficam em vermelho.
 *
 * @param active pendências ativas.
 * @param limit limite do contexto.
 * @param color cor do contexto.
 */
@Composable
fun CapacityPips(active: Int, limit: Int, color: Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        repeat(maxOf(active, limit)) { index ->
            val fill = when {
                index >= limit -> Palette.Red
                index < active -> color
                else -> Palette.SurfaceHighest
            }
            Box(Modifier.width(14.dp).height(6.dp).clip(RoundedCornerShape(3.dp)).background(fill))
        }
    }
}

/**
 * Pílula de texto com fundo suave.
 *
 * @param text texto da pílula.
 * @param color cor do texto.
 * @param container cor do fundo.
 * @param modifier modificador aplicado à pílula.
 */
@Composable
fun Pill(text: String, color: Color, container: Color, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = color,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(container)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

/**
 * Opção selecionável usada nos filtros e no formulário.
 *
 * @param text texto da opção.
 * @param selected true quando a opção está escolhida.
 * @param onClick ação do toque.
 * @param modifier modificador aplicado à opção.
 * @param accent cor do ponto à esquerda, ou null para nenhum ponto.
 * @param detail texto menor alinhado à direita, ou null para nenhum.
 * @param icon ícone à esquerda, ou null para nenhum.
 */
@Composable
fun Choice(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Color? = null,
    detail: String? = null,
    icon: ImageVector? = null
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.small,
        color = if (selected) Palette.SurfaceHighest else Palette.Surface,
        border = BorderStroke(1.dp, if (selected) Palette.Ivory else Palette.Outline),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            accent?.let { Box(Modifier.size(8.dp).clip(CircleShape).background(it)) }
            icon?.let { Icon(it, contentDescription = null, tint = Palette.TextSecondary, modifier = Modifier.size(18.dp)) }
            Text(
                text = text,
                style = MaterialTheme.typography.titleSmall,
                color = if (selected) Palette.TextPrimary else Palette.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            detail?.let {
                Spacer(Modifier.weight(1f))
                Text(it, style = MaterialTheme.typography.labelMedium, color = Palette.TextTertiary)
            }
        }
    }
}

/**
 * Linha de pendência com a faixa do alerta de prazo, o contexto, a prioridade e o status.
 *
 * @param task pendência exibida.
 * @param now momento usado no alerta de prazo.
 * @param onClick ação do toque na linha.
 * @param onAdvance ação do toque no status, ou null para um status sem toque.
 * @param onLongClick ação do toque longo na linha, ou null para nenhuma.
 */
@Composable
fun TaskRow(task: Task, now: LocalDateTime, onClick: () -> Unit, onAdvance: (() -> Unit)? = null, onLongClick: (() -> Unit)? = null) {
    val urgency = task.urgencyAt(now)
    Panel(onClick = onClick, onLongClick = onLongClick) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            Box(Modifier.width(4.dp).fillMaxHeight().background(urgency.color))
            Column(Modifier.weight(1f).padding(start = 14.dp, top = 14.dp, bottom = 14.dp, end = 8.dp)) {
                Text(
                    text = task.title.text,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (task.isOpen) Palette.TextPrimary else Palette.TextSecondary,
                    textDecoration = if (task.isOpen) null else TextDecoration.LineThrough,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                TaskMeta(task.context, task.priority)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = deadlineText(task, now, urgency),
                    style = MaterialTheme.typography.bodySmall,
                    color = urgency.color
                )
            }
            StatusButton(task.status.stage, onAdvance, Modifier.align(Alignment.CenterVertically).padding(end = 10.dp))
        }
    }
}

/**
 * Contexto e prioridade lado a lado.
 *
 * @param context contexto da pendência.
 * @param priority prioridade da pendência.
 */
@Composable
private fun TaskMeta(context: TaskContext, priority: Priority) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        ContextDot(context, 7.dp)
        Spacer(Modifier.width(6.dp))
        Text(stringResource(context.label), style = MaterialTheme.typography.bodySmall, color = Palette.TextSecondary)
        Spacer(Modifier.width(12.dp))
        Icon(Icons.Rounded.Flag, contentDescription = null, tint = priority.tint, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(4.dp))
        Text(stringResource(priority.label), style = MaterialTheme.typography.bodySmall, color = Palette.TextSecondary)
    }
}

/**
 * Prazo em palavras para a linha da pendência.
 *
 * @param task pendência exibida.
 * @param now momento atual.
 * @param urgency alerta de prazo da pendência.
 * @return o momento da conclusão para as concluídas, ou o tempo até o prazo ou desde ele.
 */
@Composable
private fun deadlineText(task: Task, now: LocalDateTime, urgency: Urgency): String {
    val doneAt = task.completedAt
    return if (urgency == Urgency.DONE && doneAt != null) {
        stringResource(R.string.done_on, dayAndTime(doneAt))
    } else {
        timeLeftText(timeLeft(task.deadline, now))
    }
}

/**
 * Cor da bandeira de prioridade, mais forte quanto mais alta.
 */
private val Priority.tint: Color
    get() = when (this) {
        Priority.HIGH -> Palette.Ivory
        Priority.MEDIUM -> Palette.TextSecondary
        Priority.LOW -> Palette.TextTertiary
    }

/**
 * Botão de status com o ícone e o nome da etapa. Tocar avança para a próxima etapa.
 *
 * @param stage etapa atual.
 * @param onClick ação do toque, ou null para um status só informativo.
 * @param modifier modificador aplicado ao botão.
 */
@Composable
fun StatusButton(stage: Stage, onClick: (() -> Unit)?, modifier: Modifier = Modifier) {
    val (icon, tint) = when (stage) {
        Stage.PENDING -> Icons.Rounded.RadioButtonUnchecked to Palette.TextSecondary
        Stage.IN_PROGRESS -> Icons.Rounded.Timelapse to Palette.Ivory
        Stage.DONE -> Icons.Rounded.CheckCircle to Palette.Green
    }
    val description = stringResource(R.string.advance_status)
    val clickable = if (onClick != null) Modifier.clickable(onClickLabel = description, onClick = onClick) else Modifier
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.clip(MaterialTheme.shapes.small).then(clickable).padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
        Spacer(Modifier.height(2.dp))
        Text(stringResource(stage.label), style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.sp), color = tint)
    }
}

/**
 * Marca do app: três barras, uma por contexto, como vagas sendo ocupadas.
 *
 * @param size lado do quadrado da marca.
 */
@Composable
fun BrandMark(size: Dp = 56.dp) {
    Canvas(
        Modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.28f))
            .background(Palette.SurfaceHigh)
    ) {
        val bar = this.size.height * 0.11f
        val left = this.size.width * 0.24f
        val full = this.size.width * 0.52f
        val bars = listOf(Palette.Violet to 0.62f, Palette.Sky to 0.85f, Palette.Rose to 0.38f)
        bars.forEachIndexed { index, (color, share) ->
            val top = this.size.height * (0.28f + index * 0.17f)
            val radius = CornerRadius(bar / 2)
            drawRoundRect(Palette.Outline, Offset(left, top), Size(full, bar), radius)
            drawRoundRect(color, Offset(left, top), Size(full * share, bar), radius)
        }
    }
}

/**
 * Mensagem centralizada para listas vazias.
 *
 * @param text texto da mensagem.
 * @param modifier modificador aplicado à mensagem.
 */
@Composable
fun EmptyNote(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = Palette.TextTertiary,
        modifier = modifier.fillMaxWidth().padding(vertical = 24.dp, horizontal = 8.dp)
    )
}
