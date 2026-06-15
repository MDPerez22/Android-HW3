package com.example.navdatalayer

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.navdatalayer.ui.theme.NavDataLayerTheme
import kotlinx.serialization.Serializable

@Serializable
data object ListKey : NavKey

@Serializable
data class DetailKey(val planetId: Int) : NavKey

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NavDataLayerTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AppNavigation(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(ListKey)

    Log.d("LT", "Entered AppNavigation")

    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<ListKey> {
                PlanetListScreen(
                    onOpen = { planetId -> backStack.add(DetailKey(planetId)) }
                )
            }
            entry<DetailKey> { key ->
                PlanetDetailScreen(
                    planetId = key.planetId,
                    onBack = { backStack.removeLastOrNull() }
                )
            }
        }
    )
}

@Composable
private fun DataLayerBanner(modifier: Modifier = Modifier) {
    Log.d("LT", "Entered DataLayerBanner")
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Data-layer demo",
                style = MaterialTheme.typography.titleSmall,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "This screen owns NO data. It observes a PlanetRepository through PlanetsViewModel and just renders the current state (Loading / Empty / Error / Success).",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
fun PlanetListScreen(
    onOpen: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PlanetsViewModel = viewModel(),
) {
    Log.d("LT", "Entered PlanetListScreen")
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    PlanetListScreenBody(
        uiState = uiState,
        onOpen = onOpen,
        onRetry = viewModel::retry,
        modifier = modifier,
    )
}

@Composable
fun PlanetListScreenBody(
    uiState: PlanetsUiState,
    onOpen: (Int) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Log.d("LT", "Entered PlanetListScreenBody")
    Column(modifier = modifier.fillMaxSize()) {
        DataLayerBanner()
        HorizontalDivider()

        when (uiState) {
            is PlanetsUiState.Loading -> CenteredMessage {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(12.dp))
                Text("Loading planets…", style = MaterialTheme.typography.bodyMedium)
            }

            is PlanetsUiState.Empty -> CenteredMessage {
                Text("No planets to show.", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "The repository returned an empty list.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            is PlanetsUiState.Error -> CenteredMessage {
                Text("Something went wrong", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(uiState.message, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onRetry) { Text("Retry") }
            }

            is PlanetsUiState.Success -> LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(uiState.planets) { planet ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpen(planet.id) }
                            .padding(16.dp)
                    ) {
                        Text(planet.title, style = MaterialTheme.typography.titleMedium)
                        Text(planet.blurb, style = MaterialTheme.typography.bodyMedium)
                    }
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun CenteredMessage(content: @Composable () -> Unit) {
    Log.d("LT", "Entered CenteredMessage")
    Box(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            content()
        }
    }
}

@Composable
fun PlanetDetailScreen(
    planetId: Int,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    repo: PlanetRepository = remember { InMemoryPlanetRepository() },
) {
    Log.d("LT", "Entered PlanetDetailScreen")
    var loading by remember { mutableStateOf(true) }
    var planet by remember { mutableStateOf<Item?>(null) }

    LaunchedEffect(planetId) {
        loading = true
        planet = repo.planet(planetId)
        loading = false
    }

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        when {
            loading -> CenteredMessage {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(12.dp))
                Text("Loading planet…", style = MaterialTheme.typography.bodyMedium)
            }

            planet != null -> {
                val p = planet!!
                Text(p.title, style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(8.dp))
                Text(p.blurb, style = MaterialTheme.typography.bodyLarge)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "Fun fact: ${p.fact}",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(onClick = onBack) { Text("Back to list") }
            }

            else -> {
                Text("Planet not found", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onBack) { Text("Back to list") }
            }
        }
    }
}