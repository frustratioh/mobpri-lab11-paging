package com.example.mobpri11.data.remote

import android.util.Log
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.mobpri11.data.model.Post
import retrofit2.HttpException
import java.io.IOException

private const val TAG = "PostPaging"

/**
 * PagingSource для постраничной загрузки постов
 */
class PostPagingSource(
    private val api: PostApi
) : PagingSource<Int, Post>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Post> {
        return try {
            val page = params.key ?: 1
            val pageSize = params.loadSize

            Log.d(TAG, "Загрузка страницы $page (по $pageSize элементов)")

            val response = api.getPosts(page = page, limit = pageSize)

            Log.d(TAG, "Страница $page загружена: ${response.size} постов")

            // JSONPlaceholder всего 100 постов
            // Проверяем, есть ли следующая страница
            val nextKey = if (response.size < pageSize) {
                null // Это последняя страница
            } else {
                page + 1 // Есть следующая страница
            }

            LoadResult.Page(
                data = response,
                prevKey = if (page == 1) null else page - 1,
                nextKey = nextKey
            )
        } catch (e: IOException) {
            Log.e(TAG, "Ошибка сети при загрузке страницы", e)
            LoadResult.Error(e)
        } catch (e: HttpException) {
            Log.e(TAG, "HTTP ошибка при загрузке страницы", e)
            LoadResult.Error(e)
        } catch (e: Exception) {
            Log.e(TAG, "Неизвестная ошибка при загрузке страницы", e)
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Post>): Int? {
        // Возвращаем ключ для обновления
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
        }
    }
}