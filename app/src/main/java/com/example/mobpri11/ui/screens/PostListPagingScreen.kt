package com.example.mobpri11.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.example.mobpri11.data.PostPagingProvider
import com.example.mobpri11.ui.components.ErrorItem
import com.example.mobpri11.ui.components.PostItem

@Composable
fun PostListPagingScreen() {
    val posts = PostPagingProvider.getPostsFlow().collectAsLazyPagingItems()

    // Добавим логирование для отладки
    LaunchedEffect(posts.loadState) {
        println("LoadState refresh: ${posts.loadState.refresh}")
        println("LoadState append: ${posts.loadState.append}")
        println("Item count: ${posts.itemCount}")
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(16.dp)
    ) {
        // Состояние загрузки
        when (posts.loadState.refresh) {
            is LoadState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
            is LoadState.Error -> {
                val error = posts.loadState.refresh as LoadState.Error
                item {
                    ErrorItem(
                        message = error.error.message ?: "Ошибка загрузки",
                        onRetry = { posts.retry() }
                    )
                }
            }
            else -> {
                // Посты
                items(posts.itemCount) { index ->
                    val post = posts[index]
                    if (post != null) {
                        PostItem(post = post)
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(modifier = Modifier.height(20.dp))
                        }
                    }
                }

                // Индикатор загрузки следующей страницы
                if (posts.loadState.append is LoadState.Loading) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }
            }
        }
    }
}