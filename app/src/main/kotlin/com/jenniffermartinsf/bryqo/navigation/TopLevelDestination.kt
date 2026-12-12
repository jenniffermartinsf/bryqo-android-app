package com.jenniffermartinsf.bryqo.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Backpack
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Terrain
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.ui.graphics.vector.ImageVector
import com.jenniffermartinsf.bryqo.R
import com.jenniffermartinsf.bryqo.feature.achievements.navigation.AchievementsRoute
import com.jenniffermartinsf.bryqo.feature.backpack.navigation.BackpackRoute
import com.jenniffermartinsf.bryqo.feature.learn.navigation.LearnGraph
import com.jenniffermartinsf.bryqo.feature.profile.navigation.ProfileRoute
import com.jenniffermartinsf.bryqo.feature.valley.navigation.ValleyRoute
import kotlin.reflect.KClass

/** As cinco abas, na mesma ordem do app iOS. */
enum class TopLevelDestination(
    val route: Any,
    val routeClass: KClass<*>,
    @param:StringRes val label: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    VALLEY(ValleyRoute, ValleyRoute::class, R.string.tab_valley, Icons.Rounded.Terrain, Icons.Outlined.Terrain),
    LEARN(LearnGraph, LearnGraph::class, R.string.tab_learn, Icons.Rounded.School, Icons.Outlined.School),
    BACKPACK(
        BackpackRoute,
        BackpackRoute::class,
        R.string.tab_backpack,
        Icons.Rounded.Backpack,
        Icons.Outlined.Backpack,
    ),
    ACHIEVEMENTS(
        AchievementsRoute,
        AchievementsRoute::class,
        R.string.tab_achievements,
        Icons.Rounded.EmojiEvents,
        Icons.Outlined.EmojiEvents,
    ),
    PROFILE(ProfileRoute, ProfileRoute::class, R.string.tab_profile, Icons.Rounded.Person, Icons.Outlined.Person),
}
