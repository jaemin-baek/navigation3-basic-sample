package com.example.navigation3basic

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import kotlinx.serialization.Serializable

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Navigation3BasicApp()
        }
    }
}

@Serializable
sealed interface AppDestination : NavKey

@Serializable
data object Home : AppDestination

@Serializable
data class Detail(val itemId: Int) : AppDestination

@Serializable
data object Profile : AppDestination

@Composable
private fun Navigation3BasicApp() {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            val backStack: NavBackStack<NavKey> = rememberNavBackStack(Home)

            NavDisplay(
                backStack = backStack,
                onBack = {
                    if (backStack.size > 1) {
                        backStack.removeAt(backStack.lastIndex)
                    }
                },
                entryProvider = entryProvider<NavKey> {
                    entry<Home> {
                        HomeScreen(
                            stackText = backStack.readableText(),
                            onOpenDetail = { backStack.add(Detail(itemId = 1)) },
                            onOpenProfile = { backStack.add(Profile) },
                        )
                    }

                    entry<Detail> { key ->
                        DetailScreen(
                            itemId = key.itemId,
                            stackText = backStack.readableText(),
                            onOpenNextDetail = { backStack.add(Detail(key.itemId + 1)) },
                            onBack = { backStack.pop() },
                            onResetHome = { backStack.resetToHome() },
                        )
                    }

                    entry<Profile> {
                        ProfileScreen(
                            stackText = backStack.readableText(),
                            onBack = { backStack.pop() },
                            onResetHome = { backStack.resetToHome() },
                        )
                    }
                },
            )
        }
    }
}

@Composable
private fun HomeScreen(
    stackText: String,
    onOpenDetail: () -> Unit,
    onOpenProfile: () -> Unit,
) {
    SampleScaffold(
        title = "Home",
        stackText = stackText,
    ) {
        Text("Navigation3는 화면을 문자열 route 대신 NavKey로 표현합니다.")
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onOpenDetail) {
            Text("Detail(1) push")
        }
        OutlinedButton(onClick = onOpenProfile) {
            Text("Profile push")
        }
    }
}

@Composable
private fun DetailScreen(
    itemId: Int,
    stackText: String,
    onOpenNextDetail: () -> Unit,
    onBack: () -> Unit,
    onResetHome: () -> Unit,
) {
    SampleScaffold(
        title = "Detail $itemId",
        stackText = stackText,
    ) {
        Text("같은 화면 타입도 다른 값으로 여러 번 backStack에 쌓을 수 있습니다.")
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onOpenNextDetail) {
            Text("Detail(${itemId + 1}) push")
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onBack) {
                Text("pop")
            }
            OutlinedButton(onClick = onResetHome) {
                Text("reset Home")
            }
        }
    }
}

@Composable
private fun ProfileScreen(
    stackText: String,
    onBack: () -> Unit,
    onResetHome: () -> Unit,
) {
    SampleScaffold(
        title = "Profile",
        stackText = stackText,
    ) {
        Text("Navigation3에서는 backStack을 직접 바꾸는 코드가 곧 화면 이동입니다.")
        Spacer(modifier = Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onBack) {
                Text("pop")
            }
            OutlinedButton(onClick = onResetHome) {
                Text("reset Home")
            }
        }
    }
}

@Composable
private fun SampleScaffold(
    title: String,
    stackText: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Navigation3 Basic",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "현재 backStack",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(stackText)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        content()
    }
}

private fun NavBackStack<NavKey>.pop() {
    if (size > 1) {
        removeAt(lastIndex)
    }
}

private fun NavBackStack<NavKey>.resetToHome() {
    clear()
    add(Home)
}

private fun List<NavKey>.readableText(): String {
    return joinToString(separator = " > ") { destination ->
        when (destination) {
            Home -> "Home"
            is Detail -> "Detail(${destination.itemId})"
            Profile -> "Profile"
            else -> destination.toString()
        }
    }
}
