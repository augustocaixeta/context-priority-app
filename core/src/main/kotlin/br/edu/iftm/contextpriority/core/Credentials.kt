package br.edu.iftm.contextpriority.core

/**
 * Problemas nos dados de login e cadastro.
 */
enum class CredentialError {
    NAME_EMPTY,
    EMAIL_INVALID,
    PASSWORD_SHORT,
    PASSWORD_MISMATCH
}

/**
 * Menor senha aceita pelo Firebase Authentication.
 */
const val MIN_PASSWORD_LENGTH = 6

/**
 * Valida os dados do login.
 *
 * @param email e-mail digitado.
 * @param password senha digitada.
 * @return os problemas encontrados, vazio quando os dados servem.
 */
fun checkSignIn(email: String, password: String): Set<CredentialError> = setOfNotNull(
    CredentialError.EMAIL_INVALID.takeUnless { EMAIL.matches(email.trim()) },
    CredentialError.PASSWORD_SHORT.takeIf { password.length < MIN_PASSWORD_LENGTH }
)

/**
 * Valida os dados do cadastro.
 *
 * @param name nome digitado.
 * @param email e-mail digitado.
 * @param password senha digitada.
 * @param confirmation repetição da senha.
 * @return os problemas encontrados, vazio quando os dados servem.
 */
fun checkSignUp(name: String, email: String, password: String, confirmation: String): Set<CredentialError> =
    checkSignIn(email, password) + setOfNotNull(
        CredentialError.NAME_EMPTY.takeIf { name.isBlank() },
        CredentialError.PASSWORD_MISMATCH.takeIf { password != confirmation }
    )

/**
 * Formato aceito de e-mail: usuário, arroba e domínio com ponto, sem espaços.
 */
private val EMAIL = Regex("""[^@\s]+@[^@\s]+\.[^@\s]+""")
