package com.example.mobpri11.data

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.example.mobpri11.data.model.Post
import com.example.mobpri11.data.remote.PostPagingSource
import com.example.mobpri11.data.remote.RetrofitClient
import kotlinx.coroutines.flow.Flow

/**
 * Объект, предоставляющий Flow с PagingData
 */
object PostPagingProvider {

    private val api = RetrofitClient.postApi

    fun getPostsFlow(): Flow<PagingData<Post>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                enablePlaceholders = false,
                initialLoadSize = 20,
                prefetchDistance = 5
            ),
            pagingSourceFactory = { PostPagingSource(api) }
        ).flow
    }
}