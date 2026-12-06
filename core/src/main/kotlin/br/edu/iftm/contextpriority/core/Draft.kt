package br.edu.iftm.contextpriority.core

/**
 * Motivos que impedem salvar uma pendência.
 */
enum class DraftError {
    TITLE_EMPTY,
    TITLE_TOO_LONG,
    CONTEXT_MISSING,
    DEADLINE_MISSING,
    DEADLINE_PAST,
    CONTEXT_FULL
}
