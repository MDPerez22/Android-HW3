package com.example.navviewmodelstate

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.navviewmodelstate.ui.theme.NavViewModelStateTheme
import kotlinx.serialization.Serializable
import android.util.Log
import android.util.Log.d

data class Category(val id: Int, val name: String, val description: String)

data class Item(
    val id: Int,
    val categoryId: Int,
    val title: String,
    val blurb: String,
)

private const val TAG = "VMState"

private val sampleCategories = listOf(
    Category(1, "Rocky Planets", "Small, dense worlds with solid surfaces."),
    Category(2, "Gas Giants", "Massive planets made mostly of gas."),
)

private val sampleItems = listOf(
    Item(1, 1, "Mercury", "The smallest planet and the closest to the Sun."),
    Item(2, 1, "Venus", "The hottest planet, wrapped in thick clouds of acid."),
    Item(3, 1, "Earth", "The only planet known to support life — so far."),
    Item(4, 1, "Mars", "The red planet, a frequent target for rovers."),
    Item(5, 2, "Jupiter", "The largest planet, a gas giant with a great red spot."),
    Item(6, 2, "Saturn", "The ringed gas giant, second largest in the system."),
)

private fun categoryById(id: Int): Category = sampleCategories.first { it.id == id }
private fun itemById(id: Int): Item = sampleItems.first { it.id == id }
private fun itemsInCategory(categoryId: Int): List<Item> =
    sampleItems.filter { it.categoryId == categoryId }

@Serializable
data object CategoriesKey : NavKey

@Serializable
data class ItemsKey(val categoryId: Int) : NavKey

@Serializable
data class DetailKey(val itemId: Int) : NavKey

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NavViewModelStateTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AppNavigation(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(CategoriesKey)
    val favoritesViewModel: FavoritesViewModel = viewModel()

    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<CategoriesKey> {
                CategoriesScreen(
                    categories = sampleCategories,
                    onOpen = { categoryId -> backStack.add(ItemsKey(categoryId)) }
                )
            }
            entry<ItemsKey> { key ->
                ItemsRoute(
                    category = categoryById(key.categoryId),
                    items = itemsInCategory(key.categoryId),
                    favoritesViewModel = favoritesViewModel,
                    onOpen = { itemId -> backStack.add(DetailKey(itemId)) },
                    onBack = { backStack.removeLastOrNull() }
                )
            }
            entry<DetailKey> { key ->
                DetailRoute(
                    item = itemById(key.itemId),
                    favoritesViewModel = favoritesViewModel,
                    onBack = { backStack.removeLastOrNull() }
                )
            }
        }
    )
}

@Composable
fun ItemsRoute(
    category: Category,
    items: List<Item>,
    favoritesViewModel: FavoritesViewModel,
    onOpen: (Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Log.d("LT", "Entered ItemsRoute")
    val favorites by favoritesViewModel.favorites.collectAsStateWithLifecycle()

    ItemsScreen(
        category = category,
        items = items,
        favoriteIds = favorites,
        onOpen = onOpen,
        onBack = onBack,
        modifier = modifier,
    )
}

@Composable
fun DetailRoute(
    item: Item,
    favoritesViewModel: FavoritesViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Log.d("LT", "Entered DetailRoute")
    val favorites by favoritesViewModel.favorites.collectAsStateWithLifecycle()
    val isFavorite = item.id in favorites

    DetailScreen(
        item = item,
        isFavorite = isFavorite,
        onToggleFavorite = { favoritesViewModel.toggleFavorite(item.id) },
        onBack = onBack,
        modifier = modifier,
    )
}

@Composable
fun CategoriesScreen(
    categories: List<Category>,
    onOpen: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Log.d("LT", "Entered CategoriesScreen")
    LazyColumn(modifier = modifier.fillMaxSize()) {
        items(categories) { category ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpen(category.id) }
                    .padding(16.dp)
            ) {
                Text(text = category.name, style = MaterialTheme.typography.titleMedium)
                Text(text = category.description, style = MaterialTheme.typography.bodyMedium)
            }
            HorizontalDivider()
        }
    }
}

@Composable
fun ItemsScreen(
    category: Category,
    items: List<Item>,
    favoriteIds: Set<Int>,
    onOpen: (Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Log.d("LT", "Entered ItemsScreen")

    Column(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text(text = category.name, style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = onBack) {
                Text("Back to categories")
            }
        }
        HorizontalDivider()

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(items) { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpen(item.id) }
                        .padding(16.dp)
                ) {
                    Column {
                        Text(text = item.title, style = MaterialTheme.typography.titleMedium)
                        Text(text = item.blurb, style = MaterialTheme.typography.bodyMedium)
                    }
                    if (item.id in favoriteIds) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "★", style = MaterialTheme.typography.titleMedium)
                    }
                }
                HorizontalDivider()
            }
        }
    }
}

@Composable
fun DetailScreen(
    item: Item,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Log.d("LT", "Entered DetailScreen")
    var count by rememberSaveable { mutableStateOf(0) }

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Text(text = item.title, style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = item.blurb, style = MaterialTheme.typography.bodyLarge)
        Spacer(modifier = Modifier.height(24.dp))

        Button(onClick = onToggleFavorite) {
            Text(if (isFavorite) "★ Unfavorite" else "☆ Favorite")
        }
        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Local taps (rememberSaveable): $count",
            style = MaterialTheme.typography.bodyMedium,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = { count++ }) {
            Text("Tap me (+1)")
        }
        Spacer(modifier = Modifier.height(24.dp))

        Button(onClick = onBack) {
            Text("Back to list")
        }
    }
}