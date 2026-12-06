package br.edu.iftm.contextpriority.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.SpaceDashboard
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute

import br.edu.iftm.contextpriority.AppContainer
import br.edu.iftm.contextpriority.R
import br.edu.iftm.contextpriority.data.Account
import br.edu.iftm.contextpriority.ui.auth.AuthMode
import br.edu.iftm.contextpriority.ui.auth.AuthViewModel
import br.edu.iftm.contextpriority.ui.auth.SignInScreen
import br.edu.iftm.contextpriority.ui.auth.SignUpScreen
import br.edu.iftm.contextpriority.ui.capacity.CapacityScreen
import br.edu.iftm.contextpriority.ui.capacity.CapacityViewModel
import br.edu.iftm.contextpriority.ui.dashboard.DashboardScreen
import br.edu.iftm.contextpriority.ui.dashboard.DashboardViewModel
import br.edu.iftm.contextpriority.ui.editor.EditorScreen
import br.edu.iftm.contextpriority.ui.editor.EditorViewModel
import br.edu.iftm.contextpriority.ui.tasks.TasksScreen
import br.edu.iftm.contextpriority.ui.tasks.TasksViewModel
import br.edu.iftm.contextpriority.ui.theme.Palette

import kotlinx.serialization.Serializable

/**
 * Rota do login.
 */
@Serializable
object SignInRoute

/**
 * Rota do cadastro.
 */
@Serializable
object SignUpRoute

/**
 * Rota da área logada, com as abas.
 */
@Serializable
object HomeRoute

/**
 * Rota do formulário de pendência.
 *
 * @property taskId pendência em edição, ou null para um cadastro novo.
 */
@Serializable
data class EditorRoute(val taskId: Long? = null)

/**
 * Abas da área logada.
 *
 * @property label nome da aba.
 * @property icon ícone da aba.
 */
private enum class Tab(@StringRes val label: Int, val icon: ImageVector) {
    DASHBOARD(R.string.nav_dashboard, Icons.Rounded.SpaceDashboard),
    TASKS(R.string.nav_tasks, Icons.Rounded.TaskAlt),
    CAPACITY(R.string.nav_capacity, Icons.Rounded.Tune)
}

/**
 * Grafo de navegação do app. Abre no painel quando já existe sessão e no login quando não existe.
 *
 * @param container dependências do app.
 */
@Composable
fun AppNavHost(container: AppContainer) {
    val nav = rememberNavController()
    NavHost(
        navController = nav,
        startDestination = if (container.auth.current != null) HomeRoute else SignInRoute,
        modifier = Modifier.fillMaxSize().background(Palette.Background)
    ) {
        composable<SignInRoute> {
            val model = viewModel { AuthViewModel(container.auth, AuthMode.SIGN_IN) }
            SignInScreen(model, container.auth.isConfigured, onSignedIn = { nav.openHome() }, onCreateAccount = { nav.navigate(SignUpRoute) })
        }
        composable<SignUpRoute> {
            val model = viewModel { AuthViewModel(container.auth, AuthMode.SIGN_UP) }
            SignUpScreen(model, container.auth.isConfigured, onSignedUp = { nav.openHome() }, onBack = { nav.popBackStack() })
        }
        composable<HomeRoute> {
            container.auth.current?.let { account ->
                Home(
                    container = container,
                    account = account,
                    onOpenTask = { nav.navigate(EditorRoute(it)) },
                    onNewTask = { nav.navigate(EditorRoute()) },
                    onSignedOut = { nav.openSignIn() }
                )
            }
        }
        composable<EditorRoute> { entry ->
            val taskId = entry.toRoute<EditorRoute>().taskId
            container.auth.current?.let { account ->
                val model = viewModel { EditorViewModel(container.tasksOf(account), container.capacitiesOf(account), container.time, taskId) }
                EditorScreen(model, onClose = { nav.popBackStack<EditorRoute>(inclusive = true) })
            }
        }
    }
}

/**
 * Área logada com a barra de abas e o botão de nova pendência.
 *
 * @param container dependências do app.
 * @param account conta autenticada.
 * @param onOpenTask abre a edição de uma pendência.
 * @param onNewTask abre o cadastro de pendência.
 * @param onSignedOut volta ao login.
 */
@Composable
private fun Home(container: AppContainer, account: Account, onOpenTask: (Long) -> Unit, onNewTask: () -> Unit, onSignedOut: () -> Unit) {
    var tab by rememberSaveable { mutableStateOf(Tab.DASHBOARD) }
    Scaffold(
        containerColor = Palette.Background,
        bottomBar = { TabBar(tab) { tab = it } },
        floatingActionButton = {
            if (tab != Tab.CAPACITY) {
                FloatingActionButton(onClick = onNewTask, containerColor = Palette.Ivory, contentColor = Palette.OnIvory, shape = MaterialTheme.shapes.large) {
                    Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.new_task))
                }
            }
        }
    ) { padding ->
        val tasks = container.tasksOf(account)
        val capacities = container.capacitiesOf(account)
        when (tab) {
            Tab.DASHBOARD -> DashboardScreen(
                viewModel { DashboardViewModel(tasks, capacities, container.time, account.name) },
                padding,
                onOpenTask
            )
            Tab.TASKS -> TasksScreen(viewModel { TasksViewModel(tasks, capacities, container.time) }, padding, onOpenTask)
            Tab.CAPACITY -> CapacityScreen(
                viewModel { CapacityViewModel(tasks, capacities, container.time, container.auth, account.name) },
                padding,
                onSignedOut
            )
        }
    }
}

/**
 * Barra inferior com as três abas.
 *
 * @param selected aba aberta.
 * @param onSelect troca de aba.
 */
@Composable
private fun TabBar(selected: Tab, onSelect: (Tab) -> Unit) {
    NavigationBar(containerColor = Palette.Surface) {
        Tab.entries.forEach { tab ->
            NavigationBarItem(
                selected = tab == selected,
                onClick = { onSelect(tab) },
                icon = { Icon(tab.icon, contentDescription = null) },
                label = { Text(stringResource(tab.label)) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Palette.OnIvory,
                    selectedTextColor = Palette.TextPrimary,
                    indicatorColor = Palette.Ivory,
                    unselectedIconColor = Palette.TextTertiary,
                    unselectedTextColor = Palette.TextTertiary
                )
            )
        }
    }
}

/**
 * Vai para a área logada, tirando o login e o cadastro da pilha.
 */
private fun NavHostController.openHome() = navigate(HomeRoute) {
    popUpTo(graph.id) { inclusive = true }
}

/**
 * Volta ao login, tirando a área logada da pilha.
 */
private fun NavHostController.openSignIn() = navigate(SignInRoute) {
    popUpTo(graph.id) { inclusive = true }
}
