package br.edu.iftm.contextpriority.ui.components

import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource

import br.edu.iftm.contextpriority.R
import br.edu.iftm.contextpriority.core.CredentialError
import br.edu.iftm.contextpriority.core.DraftError
import br.edu.iftm.contextpriority.core.MIN_PASSWORD_LENGTH
import br.edu.iftm.contextpriority.core.Priority
import br.edu.iftm.contextpriority.core.Stage
import br.edu.iftm.contextpriority.core.TaskContext
import br.edu.iftm.contextpriority.core.TimeLeft
import br.edu.iftm.contextpriority.core.Title
import br.edu.iftm.contextpriority.core.Urgency
import br.edu.iftm.contextpriority.data.AuthFailure
import br.edu.iftm.contextpriority.ui.theme.Palette

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Idioma usado nas datas.
 */
private val PT_BR: Locale = Locale.forLanguageTag("pt-BR")

/**
 * Nome do contexto.
 */
@get:StringRes
val TaskContext.label: Int
    get() = when (this) {
        TaskContext.STUDY_WORK -> R.string.context_study_work
        TaskContext.HOME_PERSONAL -> R.string.context_home_personal
        TaskContext.URGENT -> R.string.context_urgent
    }

/**
 * Cor de destaque do contexto.
 */
val TaskContext.color: Color
    get() = when (this) {
        TaskContext.STUDY_WORK -> Palette.Violet
        TaskContext.HOME_PERSONAL -> Palette.Sky
        TaskContext.URGENT -> Palette.Rose
    }

/**
 * Cor de fundo suave do contexto.
 */
val TaskContext.container: Color
    get() = when (this) {
        TaskContext.STUDY_WORK -> Palette.VioletContainer
        TaskContext.HOME_PERSONAL -> Palette.SkyContainer
        TaskContext.URGENT -> Palette.RoseContainer
    }

/**
 * Nome da prioridade.
 */
@get:StringRes
val Priority.label: Int
    get() = when (this) {
        Priority.HIGH -> R.string.priority_high
        Priority.MEDIUM -> R.string.priority_medium
        Priority.LOW -> R.string.priority_low
    }

/**
 * Nome da etapa.
 */
@get:StringRes
val Stage.label: Int
    get() = when (this) {
        Stage.PENDING -> R.string.stage_pending
        Stage.IN_PROGRESS -> R.string.stage_in_progress
        Stage.DONE -> R.string.stage_done
    }

/**
 * Cor do alerta de prazo, do verde ao vermelho. Concluídas ficam neutras.
 */
val Urgency.color: Color
    get() = when (this) {
        Urgency.OVERDUE -> Palette.Red
        Urgency.DUE_SOON -> Palette.Amber
        Urgency.ON_TRACK -> Palette.Green
        Urgency.DONE -> Palette.TextTertiary
    }

/**
 * Cor de fundo suave do alerta de prazo.
 */
val Urgency.container: Color
    get() = when (this) {
        Urgency.OVERDUE -> Palette.RedContainer
        Urgency.DUE_SOON -> Palette.AmberContainer
        Urgency.ON_TRACK -> Palette.GreenContainer
        Urgency.DONE -> Palette.SurfaceHigh
    }

/**
 * Mensagem de um problema de login ou cadastro.
 */
@get:StringRes
val CredentialError.message: Int
    get() = when (this) {
        CredentialError.NAME_EMPTY -> R.string.error_name_empty
        CredentialError.EMAIL_INVALID -> R.string.error_email_invalid
        CredentialError.PASSWORD_SHORT -> R.string.error_password_short
        CredentialError.PASSWORD_MISMATCH -> R.string.error_password_mismatch
    }

/**
 * Mensagem de uma recusa da autenticação.
 */
@get:StringRes
val AuthFailure.message: Int
    get() = when (this) {
        AuthFailure.INVALID_CREDENTIALS -> R.string.failure_invalid_credentials
        AuthFailure.EMAIL_IN_USE -> R.string.failure_email_in_use
        AuthFailure.WEAK_PASSWORD -> R.string.failure_weak_password
        AuthFailure.TOO_MANY_REQUESTS -> R.string.failure_too_many_requests
        AuthFailure.NETWORK -> R.string.failure_network
        AuthFailure.NOT_CONFIGURED -> R.string.failure_not_configured
        AuthFailure.UNKNOWN -> R.string.failure_unknown
    }

/**
 * Mensagem de um problema do formulário de pendência.
 */
@get:StringRes
val DraftError.message: Int
    get() = when (this) {
        DraftError.TITLE_EMPTY -> R.string.error_title_empty
        DraftError.TITLE_TOO_LONG -> R.string.error_title_too_long
        DraftError.CONTEXT_MISSING -> R.string.error_context_missing
        DraftError.DEADLINE_MISSING -> R.string.error_deadline_missing
        DraftError.DEADLINE_PAST -> R.string.error_deadline_past
        DraftError.CONTEXT_FULL -> R.string.error_context_full
    }

/**
 * Texto de um problema de login ou cadastro, com o tamanho mínimo da senha quando é o caso.
 *
 * @param error problema encontrado.
 * @return o texto para mostrar.
 */
@Composable
fun credentialText(error: CredentialError): String = stringResource(error.message, MIN_PASSWORD_LENGTH)

/**
 * Texto de um problema do formulário, com o tamanho máximo do título quando é o caso.
 *
 * @param error problema encontrado.
 * @return o texto para mostrar.
 */
@Composable
fun draftText(error: DraftError): String = stringResource(error.message, Title.MAX_LENGTH)

/**
 * Plural da unidade de tempo, como "3 h" ou "2 dias".
 */
@get:PluralsRes
val TimeLeft.Unit.plural: Int
    get() = when (this) {
        TimeLeft.Unit.MINUTES -> R.plurals.minutes
        TimeLeft.Unit.HOURS -> R.plurals.hours
        TimeLeft.Unit.DAYS -> R.plurals.days
    }

/**
 * Prazo em palavras, como "Vence em 3 h" ou "Atrasada há 2 dias".
 *
 * @param left tempo até o prazo ou desde ele.
 * @return o texto para mostrar.
 */
@Composable
fun timeLeftText(left: TimeLeft): String {
    val amount = left.amount.toInt()
    val size = pluralStringResource(left.unit.plural, amount, amount)
    return stringResource(if (left.late) R.string.late_by else R.string.due_in, size)
}

/**
 * Data por extenso com o dia da semana, como "Quarta, 9 de dezembro".
 *
 * @param moment data a formatar.
 * @return o texto com a primeira letra maiúscula.
 */
fun longDate(moment: LocalDateTime): String =
    moment.format(DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", PT_BR)).replaceFirstChar { it.titlecase(PT_BR) }

/**
 * Data curta, como "12 dez. 2026".
 *
 * @param moment data a formatar.
 * @return o texto da data.
 */
fun shortDate(moment: LocalDateTime): String = moment.format(DateTimeFormatter.ofPattern("d MMM yyyy", PT_BR))

/**
 * Dia e horário, como "6 dez. às 08:00".
 *
 * @param moment momento a formatar.
 * @return o texto do dia e do horário.
 */
fun dayAndTime(moment: LocalDateTime): String = moment.format(DateTimeFormatter.ofPattern("d MMM 'às' HH:mm", PT_BR))

/**
 * Horário com horas e minutos, como "18:00".
 *
 * @param moment horário a formatar.
 * @return o texto do horário.
 */
fun clockTime(moment: LocalDateTime): String = moment.format(DateTimeFormatter.ofPattern("HH:mm", PT_BR))
