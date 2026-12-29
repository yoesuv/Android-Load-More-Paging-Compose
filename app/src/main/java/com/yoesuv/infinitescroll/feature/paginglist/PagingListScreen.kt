package com.yoesuv.infinitescroll.feature.paginglist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.yoesuv.infinite_scroll.compose.R
import com.yoesuv.infinitescroll.core.route.AppRoute
import com.yoesuv.infinitescroll.core.theme.Grey50
import com.yoesuv.infinitescroll.feature.widgets.AppTopBar

@Composable
fun PagingListScreen(
    navHost: NavHostController,
    viewModel: PagingListViewModel,
    modifier: Modifier = Modifier,
) {
    val pagingItems = viewModel.posts.collectAsLazyPagingItems()
    Scaffold(
        modifier = modifier,
        topBar = {
            AppTopBar(title = stringResource(R.string.pagination_list), navigateUp = {
                navHost.navigateUp()
            })
        },
        containerColor = Grey50,
    ) { innerPadding ->
        LazyColumn(
            modifier =
                Modifier
                    .padding(paddingValues = innerPadding)
                    .fillMaxSize(),
        ) {
            items(
                count = pagingItems.itemCount,
                key = { index -> pagingItems.peek(index)?.id ?: "placeholder_$index" },
            ) { index ->
                val post = pagingItems[index]
                ItemPost(
                    post = post,
                    modifier =
                        if (post != null) {
                            Modifier.clickable {
                                navHost.navigate(AppRoute.DetailPost(post))
                            }
                        } else {
                            Modifier
                        },
                )
                HorizontalDivider(color = Color.LightGray)
            }

            // Handle initial loading state
            when (pagingItems.loadState.refresh) {
                is LoadState.Loading -> {
                    item {
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 16.dp),
                            contentAlignment = Alignment.Center,
                        ) { CircularProgressIndicator(modifier = Modifier.size(32.dp)) }
                    }
                }

                is LoadState.Error -> {
                    item {
                        Column(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text =
                                    pagingItems.loadState.refresh.let { state ->
                                        (state as? LoadState.Error)?.error?.message
                                            ?: stringResource(R.string.error_loading_posts)
                                    },
                                color = MaterialTheme.colorScheme.error,
                            )
                            TextButton(onClick = { pagingItems.retry() }) {
                                Text(stringResource(R.string.retry))
                            }
                        }
                    }
                }

                else -> {}
            }

            // Handle append loading state
            when (pagingItems.loadState.append) {
                is LoadState.Loading -> {
                    item {
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 16.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(
                                modifier =
                                    Modifier
                                        .size(32.dp),
                            )
                        }
                    }
                }

                is LoadState.Error -> {
                    item {
                        Column(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text =
                                    pagingItems.loadState.append.let { state ->
                                        (state as? LoadState.Error)?.error?.message
                                            ?: stringResource(R.string.error_loading_more_posts)
                                    },
                                color = MaterialTheme.colorScheme.error,
                            )
                            TextButton(onClick = { pagingItems.retry() }) {
                                Text(stringResource(R.string.retry))
                            }
                        }
                    }
                }

                else -> {}
            }
        }
    }
}
