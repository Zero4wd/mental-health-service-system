package com.mentalhealth.app.ui.common

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.LayoutRes
import androidx.recyclerview.widget.RecyclerView

/**
 * 通用列表适配器：免去每个页面手写 Adapter。
 * [bind] 每次绑定位置时回调，由调用方负责填充。
 */
class GenericAdapter<T>(
    @LayoutRes private val itemLayout: Int,
    private val bind: (View, T, Int) -> Unit
) : RecyclerView.Adapter<GenericAdapter<T>.VH>() {

    private val items = mutableListOf<T>()

    fun submit(list: List<T>) {
        // 先拷贝：允许调用方传入 items()（即本适配器的内部列表），否则 clear() 会把数据清空
        val copy = list.toList()
        items.clear()
        items.addAll(copy)
        notifyDataSetChanged()
    }

    fun items(): List<T> = items

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(itemLayout, parent, false)
        return VH(v)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        bind(holder.itemView, items[position], position)
    }

    inner class VH(val view: View) : RecyclerView.ViewHolder(view)
}
