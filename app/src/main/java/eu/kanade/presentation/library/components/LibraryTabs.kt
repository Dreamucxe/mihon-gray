package eu.kanade.presentation.library.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.PagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.category.visualName
import eu.kanade.presentation.components.AnimatedFilterChip
import eu.kanade.presentation.theme.LocalClassicDesign
import eu.kanade.presentation.theme.glass.GlassChip
import tachiyomi.domain.category.model.Category
import tachiyomi.presentation.core.components.material.TabText
import tachiyomi.presentation.core.theme.LocalLiquidGlass

@Composable
internal fun LibraryTabs(
    categories: List<Category>,
    pagerState: PagerState,
    getItemCountForCategory: (Category) -> Int?,
    onTabItemClick: (Int) -> Unit,
) {
    val currentPageIndex = pagerState.currentPage.coerceAtMost(categories.lastIndex)
    if (LocalClassicDesign.current) {
        PrimaryScrollableTabRow(
            selectedTabIndex = currentPageIndex,
            edgePadding = 0.dp,
        ) {
            categories.forEachIndexed { index, category ->
                Tab(
                    selected = currentPageIndex == index,
                    onClick = { onTabItemClick(index) },
                    text = {
                        TabText(
                            text = category.visualName,
                            badgeCount = getItemCountForCategory(category),
                        )
                    },
                    unselectedContentColor = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    } else {
        val glass = LocalLiquidGlass.current
        LazyRow(
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = if (glass) 2.dp else 4.dp,
                bottom = if (glass) 10.dp else 4.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            itemsIndexed(
                items = categories,
                key = { _, category -> category.id },
            ) { index, category ->
                if (glass) {
                    GlassChip(
                        text = category.visualName,
                        selected = currentPageIndex == index,
                        badgeCount = getItemCountForCategory(category),
                        onClick = { onTabItemClick(index) },
                    )
                } else {
                    AnimatedFilterChip(
                        text = category.visualName,
                        selected = currentPageIndex == index,
                        badgeCount = getItemCountForCategory(category),
                        onClick = { onTabItemClick(index) },
                    )
                }
            }
        }
    }
}
