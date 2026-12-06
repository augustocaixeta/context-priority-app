package br.edu.iftm.contextpriority.core

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Testes da validação de login e cadastro.
 */
class CredentialsTest {

    /**
     * E-mail e senha válidos não têm problemas, mesmo com espaços nas pontas do e-mail.
     */
    @Test
    fun validSignInHasNoProblems() {
        assertEquals(emptySet<CredentialError>(), checkSignIn(" ana@iftm.edu.br ", "segredo"))
    }

    /**
     * E-mails sem usuário, sem arroba, sem domínio ou com espaço no meio são recusados.
     */
    @Test
    fun malformedEmailsAreRejected() {
        listOf("", "ana", "ana@", "@iftm.edu.br", "ana@iftm", "ana maria@iftm.edu.br").forEach { email ->
            assertEquals(email, setOf(CredentialError.EMAIL_INVALID), checkSignIn(email, "segredo"))
        }
    }

    /**
     * A senha precisa do mínimo de caracteres exigido pelo Firebase.
     */
    @Test
    fun passwordNeedsTheMinimumLength() {
        val short = "a".repeat(MIN_PASSWORD_LENGTH - 1)
        val enough = "a".repeat(MIN_PASSWORD_LENGTH)
        assertEquals(setOf(CredentialError.PASSWORD_SHORT), checkSignIn("ana@iftm.edu.br", short))
        assertEquals(emptySet<CredentialError>(), checkSignIn("ana@iftm.edu.br", enough))
    }

    /**
     * Um cadastro completo e coerente não tem problemas.
     */
    @Test
    fun validSignUpHasNoProblems() {
        assertEquals(emptySet<CredentialError>(), checkSignUp("Ana", "ana@iftm.edu.br", "segredo", "segredo"))
    }

    /**
     * No cadastro todos os problemas aparecem juntos.
     */
    @Test
    fun signUpReportsEveryProblem() {
        val expected = setOf(
            CredentialError.NAME_EMPTY,
            CredentialError.EMAIL_INVALID,
            CredentialError.PASSWORD_SHORT,
            CredentialError.PASSWORD_MISMATCH
        )
        assertEquals(expected, checkSignUp("  ", "ana", "123", "321"))
    }
}
