package com.example.navfourscreen

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.navfourscreen.ui.theme.NavFourScreenTheme
import kotlinx.serialization.Serializable
import android.util.Log
//A1
data class Category(val id: Int, val name: String, val description: String)

data class Item(
    val id: Int,
    val categoryId: Int,
    val title: String,
    val blurb: String,
    val fact: String,
)

private const val TAG = "L4"

private val sampleCategories = listOf(
    Category(1, "Rocky Planets", "Small, dense worlds with solid surfaces."),
    Category(2, "Gas Giants", "Massive planets made mostly of gas."),
)

private val sampleItems = listOf(
    Item(1, 1, "Mercury", "The smallest planet and the closest to the Sun.",
        "A year on Mercury is just 88 Earth days, but a single day lasts 176."),
    Item(2, 1, "Venus", "The hottest planet, wrapped in thick clouds of acid.",
        "Venus spins backwards, so the Sun rises in the west and sets in the east."),
    Item(3, 1, "Earth", "The only planet known to support life — so far.",
        "Earth is the only planet not named after a Greek or Roman god."),
    Item(4, 1, "Mars", "The red planet, a frequent target for rovers.",
        "Mars hosts Olympus Mons, the tallest volcano in the solar system."),
    Item(5, 2, "Jupiter", "The largest planet, a gas giant with a great red spot.",
        "Jupiter's Great Red Spot is a storm wider than the entire Earth."),
    Item(6, 2, "Saturn", "The ringed gas giant, second largest in the system.",
        "Saturn is so light it would float in water — if you found a big enough tub."),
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

@Serializable
data class FactKey(val itemId: Int) : NavKey

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NavFourScreenTheme {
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

    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<CategoriesKey> {
                CategoriesScreen(
                    categories = sampleCategories,
                    onOpen = { categoryId ->
                        Log.d("LT", "In entry<CategoriesKey>, categoryId = ${categoryId}")
                        backStack.add(ItemsKey(categoryId))
                    }

                )
            }
            entry<ItemsKey> { key ->
                Log.d("LT", "categoryId = ${key.categoryId}")
                ItemsScreen(
                    category = categoryById(key.categoryId),
                    items = itemsInCategory(key.categoryId),
                    onOpen = { itemId ->
                        Log.d("LT", "In entry<ItemsKey>, categoryId = ${key.categoryId}")
                        backStack.add(DetailKey(itemId)) },
                    onBack = { backStack.removeLastOrNull() }
                )
            }
            entry<DetailKey> { key ->
                DetailScreen(
                    item = itemById(key.itemId),
                    onOpenFact = { itemId -> backStack.add(FactKey(itemId)) },
                    onBack = { backStack.removeLastOrNull() }
                )
            }
            entry<FactKey> { key ->
                FactScreen(
                    item = itemById(key.itemId),
                    onBack = { backStack.removeLastOrNull() },
                    onStartOver = { while (backStack.size > 1) backStack.removeLastOrNull() }
                )
            }
        }
    )
}

@Composable
fun CategoriesScreen(
    categories: List<Category>,
    onOpen: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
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
    onOpen: (Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpen(item.id) }
                        .padding(16.dp)
                ) {
                    Text(text = item.title, style = MaterialTheme.typography.titleMedium)
                    Text(text = item.blurb, style = MaterialTheme.typography.bodyMedium)
                }
                HorizontalDivider()
            }
        }
    }
}

@Composable
fun DetailScreen(
    item: Item,
    onOpenFact: (Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Text(text = item.title, style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = item.blurb, style = MaterialTheme.typography.bodyLarge)
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = { onOpenFact(item.id) }) {
            Text("View fun fact")
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = onBack) {
            Text("Back to list")
        }
    }
}

@Composable
fun FactScreen(
    item: Item,
    onBack: () -> Unit,
    onStartOver: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Fun fact about ${item.title}",
            style = MaterialTheme.typography.headlineSmall,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = item.fact, style = MaterialTheme.typography.bodyLarge)
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = onBack) {
            Text("Back")
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = onStartOver) {
            Text("Start over")
        }
    }
}

@Preview(name = "Categories", showBackground = true, widthDp = 320, heightDp = 480)
@Composable
fun CategoriesScreenPreview() {
    NavFourScreenTheme {
        CategoriesScreen(categories = sampleCategories, onOpen = {})
    }
}

class CategoryPreviewProvider : PreviewParameterProvider<Category> {
    override val values: Sequence<Category> = sampleCategories.asSequence()
}

@Preview(name = "Items", showBackground = true, widthDp = 320, heightDp = 480)
@Composable
fun ItemsScreenPreview(
    @PreviewParameter(CategoryPreviewProvider::class) category: Category
) {
    NavFourScreenTheme {
        ItemsScreen(
            category = category,
            items = itemsInCategory(category.id),
            onOpen = {},
            onBack = {},
        )
    }
}

class ItemPreviewProvider : PreviewParameterProvider<Item> {
    override val values: Sequence<Item> = sampleItems.asSequence()
}

@Preview(name = "Detail", showBackground = true, widthDp = 320, heightDp = 480)
@Composable
fun DetailScreenPreview(
    @PreviewParameter(ItemPreviewProvider::class) item: Item
) {
    NavFourScreenTheme {
        DetailScreen(item = item, onOpenFact = {}, onBack = {})
    }
}

@Preview(name = "Fact", showBackground = true, widthDp = 320, heightDp = 480)
@Composable
fun FactScreenPreview(
    @PreviewParameter(ItemPreviewProvider::class) item: Item
) {
    NavFourScreenTheme {
        FactScreen(item = item, onBack = {}, onStartOver = {})
    }
}