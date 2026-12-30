package com.mentalhealth.app.ui.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.lifecycle.ViewModelProvider
import com.mentalhealth.app.R
import com.mentalhealth.app.databinding.ActivityRecommendationBinding
import com.mentalhealth.app.model.Recommendation
import com.mentalhealth.app.ui.common.BaseActivity
import com.mentalhealth.app.ui.common.GenericAdapter
import com.mentalhealth.app.ui.common.openRecommendation
import com.mentalhealth.app.ui.common.vertical
import com.mentalhealth.app.ui.viewmodel.RecommendViewModel

/** 个性化推荐页 */
class RecommendationActivity : BaseActivity() {

    private lateinit var binding: ActivityRecommendationBinding
    private val viewModel: RecommendViewModel by lazy { ViewModelProvider(this)[RecommendViewModel::class.java] }
    private lateinit var adapter: GenericAdapter<Recommendation>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRecommendationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ensureLoggedIn {
            binding.recList.vertical()
            adapter = GenericAdapter(R.layout.item_recommend) { v, item, _ ->
                val typeText = item.typeName
                v.findViewById<TextView>(R.id.recType).text = typeText
                v.findViewById<TextView>(R.id.recReason).text = item.reason
                v.setOnClickListener { openRecommendation(item) }
            }
            binding.recList.adapter = adapter

            viewModel.recommends.observe(this) { list ->
                adapter.submit(list)
                binding.emptyView.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            }
            viewModel.loading.observe(this) { binding.btnGenerate.isEnabled = !it }
            observeToast(viewModel.message)

            binding.btnGenerate.setOnClickListener { viewModel.generate() }
            viewModel.loadMy()
        }
    }
}
