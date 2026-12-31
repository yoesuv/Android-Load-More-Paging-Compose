package com.yoesuv.infinitescroll.core.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.yoesuv.infinitescroll.core.networks.PostApiService
import com.yoesuv.infinitescroll.core.repository.PostRepository
import com.yoesuv.infinitescroll.core.repository.PostRepositoryImpl
import com.yoesuv.infinitescroll.feature.paginggrid.PagingGridViewModel
import com.yoesuv.infinitescroll.feature.paginglist.PagingListViewModel

/**
 * Factory for creating ViewModels with dependencies
 */
class ViewModelFactory : ViewModelProvider.Factory {
    private val repository: PostRepository by lazy { PostRepositoryImpl(PostApiService()) }

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        when {
            modelClass.isAssignableFrom(PagingListViewModel::class.java) -> {
                PagingListViewModel(repository) as T
            }

            modelClass.isAssignableFrom(PagingGridViewModel::class.java) -> {
                PagingGridViewModel(repository) as T
            }

            else -> {
                throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
            }
        }

    companion object {
        private val factory: ViewModelFactory by lazy { ViewModelFactory() }

        fun getInstance(): ViewModelFactory = factory
    }
}
