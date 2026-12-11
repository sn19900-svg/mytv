package com.alfazi.iptv.core.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.alfazi.iptv.feature.channels.ChannelsScreen
import com.alfazi.iptv.feature.player.PlayerScreen
import com.alfazi.iptv.feature.playlists.PlaylistsScreen

sealed class Screen(val route: String) {
    data object Playlists : Screen("playlists")

    data object Channels : Screen("channels/{playlistId}/{playlistName}") {
        fun createRoute(playlistId: Long, playlistName: String): String {
            val encodedName = Uri.encode(playlistName)
            return "channels/$playlistId/$encodedName"
        }
    }

    data object Player : Screen("player/{channelName}/{streamUrl}") {
        fun createRoute(channelName: String, streamUrl: String): String {
            val encodedName = Uri.encode(channelName)
            val encodedUrl = Uri.encode(streamUrl)
            return "player/$encodedName/$encodedUrl"
        }
    }
}

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Playlists.route
    ) {
        composable(Screen.Playlists.route) {
            PlaylistsScreen(
                onPlaylistClick = { playlistId, playlistName ->
                    navController.navigate(Screen.Channels.createRoute(playlistId, playlistName))
                }
            )
        }

        composable(
            route = Screen.Channels.route,
            arguments = listOf(
                navArgument("playlistId") { type = NavType.LongType },
                navArgument("playlistName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val playlistId = backStackEntry.arguments?.getLong("playlistId") ?: 0L
            val playlistName = backStackEntry.arguments?.getString("playlistName").orEmpty()

            ChannelsScreen(
                playlistId = playlistId,
                playlistName = playlistName,
                onBack = { navController.popBackStack() },
                onChannelClick = { channelName, streamUrl ->
                    navController.navigate(Screen.Player.createRoute(channelName, streamUrl))
                }
            )
        }

        composable(
            route = Screen.Player.route,
            arguments = listOf(
                navArgument("channelName") { type = NavType.StringType },
                navArgument("streamUrl") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val channelName = backStackEntry.arguments?.getString("channelName").orEmpty()
            val streamUrl = backStackEntry.arguments?.getString("streamUrl").orEmpty()

            PlayerScreen(
                channelName = channelName,
                streamUrl = streamUrl,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
