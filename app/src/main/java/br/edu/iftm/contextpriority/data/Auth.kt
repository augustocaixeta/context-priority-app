package br.edu.iftm.contextpriority.data

import android.content.Context

import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.userProfileChangeRequest

import kotlinx.coroutines.tasks.await

/**
 * Motivos de falha da autenticação.
 */
enum class AuthFailure {
    INVALID_CREDENTIALS,
    EMAIL_IN_USE,
    WEAK_PASSWORD,
    TOO_MANY_REQUESTS,
    NETWORK,
    NOT_CONFIGURED,
    UNKNOWN
}

/**
 * Falha de autenticação com o motivo identificado.
 *
 * @property failure motivo da falha.
 */
class AuthException(val failure: AuthFailure) : Exception(failure.name)

/**
 * Usuário autenticado.
 *
 * @property id identificador do usuário no Firebase.
 * @property name nome de exibição.
 */
data class Account(val id: String, val name: String)

/**
 * Entrada e saída da sessão do usuário.
 */
interface AuthGateway {

    /**
     * Usuário com sessão aberta, ou null quando ninguém entrou.
     */
    val current: Account?

    /**
     * Diz se o Firebase foi configurado com o google-services.json.
     */
    val isConfigured: Boolean

    /**
     * Entra com e-mail e senha.
     *
     * @param email e-mail já validado.
     * @param password senha já validada.
     * @return a conta, ou falha com [AuthException].
     */
    suspend fun signIn(email: String, password: String): Result<Account>

    /**
     * Cria a conta e já entra com ela.
     *
     * @param name nome de exibição já validado.
     * @param email e-mail já validado.
     * @param password senha já validada.
     * @return a conta criada, ou falha com [AuthException].
     */
    suspend fun signUp(name: String, email: String, password: String): Result<Account>

    /**
     * Encerra a sessão.
     */
    fun signOut()
}

/**
 * Escolhe a autenticação do app. Sem o google-services.json o Firebase não é inicializado, e o
 * app usa [UnconfiguredAuthGateway] em vez de cair.
 *
 * @param context contexto da aplicação.
 * @return a autenticação pelo Firebase, ou a que avisa que falta configurar.
 */
fun authGatewayFor(context: Context): AuthGateway =
    if (FirebaseApp.getApps(context).isEmpty()) UnconfiguredAuthGateway else FirebaseAuthGateway(FirebaseAuth.getInstance())

/**
 * Autenticação usada enquanto o Firebase não foi configurado. Nenhuma sessão existe e todo
 * envio responde [AuthFailure.NOT_CONFIGURED].
 */
object UnconfiguredAuthGateway : AuthGateway {

    override val current: Account? = null

    override val isConfigured: Boolean = false

    /**
     * Recusa o login.
     *
     * @param email e-mail digitado.
     * @param password senha digitada.
     * @return falha com [AuthFailure.NOT_CONFIGURED].
     */
    override suspend fun signIn(email: String, password: String): Result<Account> = notConfigured()

    /**
     * Recusa o cadastro.
     *
     * @param name nome digitado.
     * @param email e-mail digitado.
     * @param password senha digitada.
     * @return falha com [AuthFailure.NOT_CONFIGURED].
     */
    override suspend fun signUp(name: String, email: String, password: String): Result<Account> = notConfigured()

    /**
     * Não faz nada, porque não há sessão.
     */
    override fun signOut() = Unit

    /**
     * Falha que avisa que o Firebase não foi configurado.
     *
     * @return o resultado com a falha.
     */
    private fun notConfigured(): Result<Account> = Result.failure(AuthException(AuthFailure.NOT_CONFIGURED))
}

/**
 * Autenticação pelo Firebase.
 *
 * @param auth instância do Firebase Authentication.
 */
class FirebaseAuthGateway(private val auth: FirebaseAuth) : AuthGateway {

    override val current: Account?
        get() = auth.currentUser?.toAccount()

    override val isConfigured: Boolean = true

    /**
     * Entra com e-mail e senha no Firebase.
     *
     * @param email e-mail já validado.
     * @param password senha já validada.
     * @return a conta, ou falha com [AuthException].
     */
    override suspend fun signIn(email: String, password: String): Result<Account> = runCatching {
        val result = auth.signInWithEmailAndPassword(email, password).await()
        checkNotNull(result.user).toAccount()
    }.asAuthResult()

    /**
     * Cria a conta no Firebase e grava o nome no perfil.
     *
     * @param name nome de exibição já validado.
     * @param email e-mail já validado.
     * @param password senha já validada.
     * @return a conta criada, ou falha com [AuthException].
     */
    override suspend fun signUp(name: String, email: String, password: String): Result<Account> = runCatching {
        val user = checkNotNull(auth.createUserWithEmailAndPassword(email, password).await().user)
        user.updateProfile(userProfileChangeRequest { displayName = name }).await()
        Account(user.uid, name)
    }.asAuthResult()

    /**
     * Encerra a sessão no Firebase.
     */
    override fun signOut() {
        auth.signOut()
    }
}

/**
 * Conta correspondente ao usuário do Firebase.
 *
 * @return a conta.
 */
private fun FirebaseUser.toAccount(): Account = Account(uid, displayNameOf(displayName, email))

/**
 * Nome de exibição de uma conta. Sem nome no perfil, usa o começo do e-mail.
 *
 * @param displayName nome gravado no perfil, se houver.
 * @param email e-mail da conta, se houver.
 * @return o nome a exibir.
 */
internal fun displayNameOf(displayName: String?, email: String?): String =
    displayName?.takeIf { it.isNotBlank() } ?: email.orEmpty().substringBefore("@")

/**
 * Troca as exceções do Firebase por uma [AuthException] com o motivo da falha.
 *
 * @return o mesmo resultado, com a falha convertida.
 */
internal fun <T> Result<T>.asAuthResult(): Result<T> = recoverCatching { throwable ->
    throw throwable as? AuthException ?: AuthException(failureOf(throwable))
}

/**
 * Identifica o motivo da falha pelo tipo da exceção e pelo código de erro do Firebase.
 *
 * @param throwable exceção lançada pelo Firebase.
 * @return o motivo da falha.
 */
internal fun failureOf(throwable: Throwable): AuthFailure = when (throwable) {
    is FirebaseNetworkException -> AuthFailure.NETWORK
    is FirebaseTooManyRequestsException -> AuthFailure.TOO_MANY_REQUESTS
    is FirebaseAuthException -> FIREBASE_CODES[throwable.errorCode] ?: AuthFailure.UNKNOWN
    else -> AuthFailure.UNKNOWN
}

/**
 * Códigos de erro do Firebase Authentication e o motivo correspondente.
 */
private val FIREBASE_CODES = mapOf(
    "ERROR_INVALID_EMAIL" to AuthFailure.INVALID_CREDENTIALS,
    "ERROR_WRONG_PASSWORD" to AuthFailure.INVALID_CREDENTIALS,
    "ERROR_INVALID_CREDENTIAL" to AuthFailure.INVALID_CREDENTIALS,
    "ERROR_USER_NOT_FOUND" to AuthFailure.INVALID_CREDENTIALS,
    "ERROR_USER_DISABLED" to AuthFailure.INVALID_CREDENTIALS,
    "ERROR_EMAIL_ALREADY_IN_USE" to AuthFailure.EMAIL_IN_USE,
    "ERROR_WEAK_PASSWORD" to AuthFailure.WEAK_PASSWORD,
    "ERROR_TOO_MANY_REQUESTS" to AuthFailure.TOO_MANY_REQUESTS
)
