package com.mentalhealth.app.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mentalhealth.app.data.repository.KnowledgeRepository
import com.mentalhealth.app.data.repository.RecommendRepository
import com.mentalhealth.app.data.repository.ToolRepository
import com.mentalhealth.app.model.Knowledge
import com.mentalhealth.app.model.KnowledgeCategory
import com.mentalhealth.app.model.KnowledgeDetail
import com.mentalhealth.app.model.KnowledgeViewItem
import com.mentalhealth.app.model.Recommendation
import com.mentalhealth.app.model.SelfHelpTool
import com.mentalhealth.app.network.ApiResult
import kotlinx.coroutines.launch

/** 知识列表：分类 + 文章 */
class KnowledgeViewModel : ViewModel() {
    private val repo = KnowledgeRepository()

    private val _categories = MutableLiveData<List<KnowledgeCategory>>(emptyList())
    val categories: LiveData<List<KnowledgeCategory>> = _categories

    private val _list = MutableLiveData<List<Knowledge>>(emptyList())
    val list: LiveData<List<Knowledge>> = _list

    private val _message = MutableLiveData<String?>(null)
    val message: LiveData<String?> = _message

    private var currentCategory: Long? = null

    fun load() {
        viewModelScope.launch {
            when (val c = repo.categories()) {
                is ApiResult.Success -> _categories.value = c.data
                is ApiResult.Failure -> {}
            }
            // 保留用户已选中的分类，从详情页返回时不跳回「全部」
            loadList(currentCategory)
        }
    }

    fun loadList(categoryId: Long?) {
        currentCategory = categoryId
        viewModelScope.launch {
            when (val r = repo.list(categoryId, 1, 50)) {
                is ApiResult.Success -> _list.value = r.data.list
                is ApiResult.Failure -> _message.value = r.message
            }
        }
    }

    fun selectCategory(categoryId: Long?) {
        if (currentCategory == categoryId) return
        loadList(categoryId)
    }
}

/** 知识详情 */
class KnowledgeDetailViewModel : ViewModel() {
    private val repo = KnowledgeRepository()

    private val _detail = MutableLiveData<KnowledgeDetail?>(null)
    val detail: LiveData<KnowledgeDetail?> = _detail

    private val _message = MutableLiveData<String?>(null)
    val message: LiveData<String?> = _message

    /** 是否已收藏 */
    private val _favorited = MutableLiveData(false)
    val favorited: LiveData<Boolean> = _favorited

    fun load(id: Long) {
        viewModelScope.launch {
            when (val r = repo.detail(id)) {
                is ApiResult.Success -> {
                    _detail.value = r.data
                    _favorited.value = r.data.favorited
                }
                is ApiResult.Failure -> _message.value = r.message
            }
        }
    }

    /** 收藏 / 取消收藏 */
    fun toggleFavorite(id: Long) {
        val current = _favorited.value ?: false
        viewModelScope.launch {
            val r = if (current) repo.unfavorite(id) else repo.favorite(id)
            when (r) {
                is ApiResult.Success -> {
                    _favorited.value = !current
                    _message.value = if (current) "已取消收藏" else "已加入收藏"
                }
                is ApiResult.Failure -> _message.value = r.message
            }
        }
    }
}

/** 我的收藏列表 */
class FavoriteListViewModel : ViewModel() {
    private val repo = KnowledgeRepository()

    private val _list = MutableLiveData<List<Knowledge>>(emptyList())
    val list: LiveData<List<Knowledge>> = _list

    private val _message = MutableLiveData<String?>(null)
    val message: LiveData<String?> = _message

    fun load() {
        viewModelScope.launch {
            when (val r = repo.myFavorites()) {
                is ApiResult.Success -> _list.value = r.data
                is ApiResult.Failure -> _message.value = r.message
            }
        }
    }

    /** 取消收藏：成功后从列表移除该项 */
    fun remove(id: Long) {
        viewModelScope.launch {
            when (val r = repo.unfavorite(id)) {
                is ApiResult.Success -> {
                    _message.value = "已取消收藏"
                    load()
                }
                is ApiResult.Failure -> _message.value = r.message
            }
        }
    }
}

/** 我的浏览记录 */
class BrowseHistoryViewModel : ViewModel() {
    private val repo = KnowledgeRepository()

    private val _list = MutableLiveData<List<KnowledgeViewItem>>(emptyList())
    val list: LiveData<List<KnowledgeViewItem>> = _list

    private val _message = MutableLiveData<String?>(null)
    val message: LiveData<String?> = _message

    fun load() {
        viewModelScope.launch {
            when (val r = repo.myViews()) {
                is ApiResult.Success -> _list.value = r.data
                is ApiResult.Failure -> _message.value = r.message
            }
        }
    }
}

/** 自助工具列表 */
class ToolViewModel : ViewModel() {
    private val repo = ToolRepository()

    private val _tools = MutableLiveData<List<SelfHelpTool>>(emptyList())
    val tools: LiveData<List<SelfHelpTool>> = _tools

    private val _message = MutableLiveData<String?>(null)
    val message: LiveData<String?> = _message

    fun load(type: Int? = null) {
        viewModelScope.launch {
            // 后端 /api/tool/list 返回全量数组（非分页）
            when (val r = repo.list(type)) {
                is ApiResult.Success -> _tools.value = r.data
                is ApiResult.Failure -> _message.value = r.message
            }
        }
    }
}

/** 工具详情 */
class ToolDetailViewModel : ViewModel() {
    private val repo = ToolRepository()

    private val _detail = MutableLiveData<SelfHelpTool?>(null)
    val detail: LiveData<SelfHelpTool?> = _detail

    /** Report a tool use; failures are silent because it does not affect browsing */
    fun reportUse(toolId: Long, duration: Int?) {
        viewModelScope.launch { repo.recordUse(toolId, duration) }
    }

    private val _message = MutableLiveData<String?>(null)
    val message: LiveData<String?> = _message

    fun load(id: Long) {
        viewModelScope.launch {
            when (val r = repo.detail(id)) {
                is ApiResult.Success -> _detail.value = r.data
                is ApiResult.Failure -> _message.value = r.message
            }
        }
    }
}

/** 个性化推荐 */
class RecommendViewModel : ViewModel() {
    private val repo = RecommendRepository()

    private val _recommends = MutableLiveData<List<Recommendation>>(emptyList())
    val recommends: LiveData<List<Recommendation>> = _recommends

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _message = MutableLiveData<String?>(null)
    val message: LiveData<String?> = _message

    fun generate() {
        viewModelScope.launch {
            _loading.value = true
            when (val r = repo.generate(10)) {
                is ApiResult.Success -> _recommends.value = r.data
                is ApiResult.Failure -> _message.value = r.message
            }
            _loading.value = false
        }
    }

    fun loadMy() {
        viewModelScope.launch {
            when (val r = repo.my()) {
                is ApiResult.Success -> _recommends.value = r.data
                is ApiResult.Failure -> {}
            }
        }
    }
}
