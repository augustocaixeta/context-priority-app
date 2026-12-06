package br.edu.iftm.contextpriority.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

import br.edu.iftm.contextpriority.R
import br.edu.iftm.contextpriority.core.ContextLoad
import br.edu.iftm.contextpriority.core.DraftError
import br.edu.iftm.contextpriority.core.Priority
import br.edu.iftm.contextpriority.core.Stage
import br.edu.iftm.contextpriority.core.TaskContext
import br.edu.iftm.contextpriority.core.Title
import br.edu.iftm.contextpriority.ui.components.AppTextField
import br.edu.iftm.contextpriority.ui.components.Choice
import br.edu.iftm.contextpriority.ui.components.PrimaryButton
import br.edu.iftm.contextpriority.ui.components.SectionLabel
import br.edu.iftm.contextpriority.ui.components.clockTime
import br.edu.iftm.contextpriority.ui.components.color
import br.edu.iftm.contextpriority.ui.components.draftText
import br.edu.iftm.contextpriority.ui.components.label
import br.edu.iftm.contextpriority.ui.components.shortDate
import br.edu.iftm.contextpriority.ui.tasks.DeleteDialog
import br.edu.iftm.contextpriority.ui.theme.Palette

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneOffset

/**
 * Cadastro rápido e edição de uma pendência.
 *
 * @param model ViewModel do formulário.
 * @param onClose fecha a tela.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(model: EditorViewModel, onClose: () -> Unit) {
    val state by model.state.collectAsStateWithLifecycle()
    var deleting by remember { mutableStateOf(false) }
    LaunchedEffect(state.closed) {
        if (state.closed) {
            onClose()
        }
    }
    Scaffold(
        containerColor = Palette.Background,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(if (state.isNew) R.string.editor_new else R.string.editor_edit)) },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.action_close))
                    }
                },
                actions = {
                    if (!state.isNew) {
                        IconButton(onClick = { deleting = true }) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = stringResource(R.string.action_delete))
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Palette.Background)
            )
        }
    ) { padding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            TitleField(state.draft.title, model::onTitleChange, state.errors)
            Section(R.string.section_context, state.errors, DraftError.CONTEXT_MISSING, DraftError.CONTEXT_FULL) {
                ContextChoices(state.draft.context, state.loads, model::onContextChange)
            }
            Section(R.string.section_priority, state.errors) {
                PriorityChoices(state.draft.priority, model::onPriorityChange)
            }
            Section(R.string.section_deadline, state.errors, DraftError.DEADLINE_MISSING, DraftError.DEADLINE_PAST) {
                DeadlineChoices(state.draft.deadline, state.now, model::onDeadlineDateChange, model::onDeadlineTimeChange)
            }
            Section(R.string.section_status, state.errors) {
                StageChoices(state.draft.stage, model::onStageChange)
            }
            Spacer(Modifier.height(12.dp))
            PrimaryButton(stringResource(R.string.action_save), model::save, Modifier.navigationBarsPadding().padding(bottom = 12.dp))
        }
    }
    if (deleting) {
        DeleteDialog(onConfirm = { deleting = false; model.delete() }, onDismiss = { deleting = false })
    }
}

/**
 * Campo do título com o contador de caracteres.
 *
 * @param value título atual.
 * @param onValueChange recebe o texto digitado.
 * @param errors problemas do formulário.
 */
@Composable
private fun TitleField(value: String, onValueChange: (String) -> Unit, errors: Set<DraftError>) {
    val error = errors.firstOrNull { it == DraftError.TITLE_EMPTY || it == DraftError.TITLE_TOO_LONG }
    AppTextField(
        value = value,
        onValueChange = onValueChange,
        label = stringResource(R.string.field_title),
        icon = Icons.Outlined.Edit,
        error = error?.let { draftText(it) },
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
    )
    Text(
        text = stringResource(R.string.title_counter, value.trim().length, Title.MAX_LENGTH),
        style = MaterialTheme.typography.labelMedium,
        color = if (value.trim().length > Title.MAX_LENGTH) Palette.Red else Palette.TextTertiary,
        modifier = Modifier.fillMaxWidth().padding(end = 4.dp),
        textAlign = TextAlign.End
    )
}

/**
 * Seção do formulário com rótulo, conteúdo e as mensagens dos problemas que pertencem a ela.
 *
 * @param title rótulo da seção.
 * @param errors problemas do formulário.
 * @param owned problemas mostrados nesta seção.
 * @param content opções da seção.
 */
@Composable
private fun Section(title: Int, errors: Set<DraftError>, vararg owned: DraftError, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 10.dp)) {
        SectionLabel(stringResource(title))
        content()
        owned.filter { it in errors }.forEach { error ->
            Text(draftText(error), style = MaterialTheme.typography.bodySmall, color = Palette.Red)
        }
    }
}

/**
 * Opções de contexto, cada uma com as vagas em uso.
 *
 * @param selected contexto escolhido, ou null.
 * @param loads situação de cada contexto.
 * @param onSelect escolhe um contexto.
 */
@Composable
private fun ContextChoices(selected: TaskContext?, loads: List<ContextLoad>, onSelect: (TaskContext) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        loads.forEach { load ->
            Choice(
                text = stringResource(load.context.label),
                selected = selected == load.context,
                onClick = { onSelect(load.context) },
                accent = load.context.color,
                detail = stringResource(R.string.slots_in_use, load.active, load.limit.value),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/**
 * Opções de prioridade, lado a lado.
 *
 * @param selected prioridade escolhida.
 * @param onSelect escolhe uma prioridade.
 */
@Composable
private fun PriorityChoices(selected: Priority, onSelect: (Priority) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Priority.entries.forEach { priority ->
            Choice(stringResource(priority.label), selected == priority, { onSelect(priority) }, Modifier.weight(1f))
        }
    }
}

/**
 * Opções de etapa, quebrando a linha quando não cabem.
 *
 * @param selected etapa escolhida.
 * @param onSelect escolhe uma etapa.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StageChoices(selected: Stage, onSelect: (Stage) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Stage.entries.forEach { stage ->
            Choice(stringResource(stage.label), selected == stage, { onSelect(stage) })
        }
    }
}

/**
 * Botões de data e de horário do prazo, com os seletores do sistema.
 *
 * @param deadline prazo escolhido, ou null.
 * @param now momento atual, que limita a data mínima.
 * @param onDate recebe a data escolhida.
 * @param onTime recebe o horário escolhido.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DeadlineChoices(deadline: LocalDateTime?, now: LocalDateTime, onDate: (LocalDate) -> Unit, onTime: (LocalTime) -> Unit) {
    var picking by remember { mutableStateOf<Picker?>(null) }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Choice(
            text = deadline?.let(::shortDate) ?: stringResource(R.string.pick_date),
            selected = deadline != null,
            onClick = { picking = Picker.DATE },
            icon = Icons.Outlined.CalendarMonth,
            modifier = Modifier.weight(1.4f)
        )
        Choice(
            text = deadline?.let(::clockTime) ?: stringResource(R.string.pick_time),
            selected = deadline != null,
            onClick = { picking = Picker.TIME },
            icon = Icons.Outlined.Schedule,
            modifier = Modifier.weight(1f)
        )
    }
    when (picking) {
        Picker.DATE -> DateDialog(deadline, now.toLocalDate(), { onDate(it); picking = null }, { picking = null })
        Picker.TIME -> TimeDialog(deadline, { onTime(it); picking = null }, { picking = null })
        null -> Unit
    }
}

/**
 * Seletor aberto no momento.
 */
private enum class Picker {
    DATE,
    TIME
}

/**
 * Calendário para escolher a data do prazo, a partir de hoje.
 *
 * @param deadline prazo atual, usado como data inicial.
 * @param today data de hoje.
 * @param onPick recebe a data escolhida.
 * @param onDismiss fecha sem escolher.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateDialog(deadline: LocalDateTime?, today: LocalDate, onPick: (LocalDate) -> Unit, onDismiss: () -> Unit) {
    val firstDay = today.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
    val state = rememberDatePickerState(
        initialSelectedDateMillis = (deadline?.toLocalDate() ?: today).atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli(),
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis >= firstDay
        }
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { state.selectedDateMillis?.let { onPick(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()) } }) {
                Text(stringResource(R.string.action_confirm), color = Palette.Ivory)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel), color = Palette.TextSecondary)
            }
        },
        colors = DatePickerDefaults.colors(containerColor = Palette.SurfaceHigh)
    ) {
        DatePicker(
            state = state,
            colors = DatePickerDefaults.colors(
                containerColor = Palette.SurfaceHigh,
                selectedDayContainerColor = Palette.Ivory,
                selectedDayContentColor = Palette.OnIvory,
                todayDateBorderColor = Palette.Ivory,
                todayContentColor = Palette.Ivory
            )
        )
    }
}

/**
 * Relógio para escolher o horário do prazo, no formato de 24 horas.
 *
 * @param deadline prazo atual, usado como horário inicial.
 * @param onPick recebe o horário escolhido.
 * @param onDismiss fecha sem escolher.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimeDialog(deadline: LocalDateTime?, onPick: (LocalTime) -> Unit, onDismiss: () -> Unit) {
    val start = deadline?.toLocalTime() ?: LocalTime.of(18, 0)
    val state = rememberTimePickerState(initialHour = start.hour, initialMinute = start.minute, is24Hour = true)
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Palette.SurfaceHigh,
        text = {
            TimePicker(
                state = state,
                colors = TimePickerDefaults.colors(
                    clockDialColor = Palette.Surface,
                    selectorColor = Palette.Ivory,
                    timeSelectorSelectedContainerColor = Palette.SurfaceHighest,
                    timeSelectorSelectedContentColor = Palette.Ivory
                )
            )
        },
        confirmButton = {
            TextButton(onClick = { onPick(LocalTime.of(state.hour, state.minute)) }) {
                Text(stringResource(R.string.action_confirm), color = Palette.Ivory)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel), color = Palette.TextSecondary)
            }
        },
        modifier = Modifier.background(Palette.SurfaceHigh, MaterialTheme.shapes.extraLarge)
    )
}
