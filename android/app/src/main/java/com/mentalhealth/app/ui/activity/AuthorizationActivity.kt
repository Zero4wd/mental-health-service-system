package com.mentalhealth.app.ui.activity

import android.os.Bundle
import android.view.View
import android.widget.CompoundButton
import android.widget.Switch
import android.widget.TextView
import androidx.lifecycle.ViewModelProvider
import com.mentalhealth.app.R
import com.mentalhealth.app.databinding.ActivityAuthorizationBinding
import com.mentalhealth.app.model.DataAuthorization
import com.mentalhealth.app.ui.common.BaseActivity
import com.mentalhealth.app.ui.common.GenericAdapter
import com.mentalhealth.app.ui.common.vertical
import com.mentalhealth.app.ui.viewmodel.AuthorizationViewModel

/** 隐私授权页 */
class AuthorizationActivity : BaseActivity() {

    private lateinit var binding: ActivityAuthorizationBinding
    private val viewModel: AuthorizationViewModel by lazy { ViewModelProvider(this)[AuthorizationViewModel::class.java] }
    private lateinit var adapter: GenericAdapter<DataAuthorization>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAuthorizationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ensureLoggedIn {
            binding.authList.vertical()
            adapter = GenericAdapter(R.layout.item_authorization) { v, item, _ ->
                v.findViewById<TextView>(R.id.authType).text = dataTypeText(item.dataType)
                v.findViewById<TextView>(R.id.authMeta).text = "咨询师 ID：${item.counselorId}"
                val sw = v.findViewById<Switch>(R.id.swAuth)
                sw.setOnCheckedChangeListener(null)
                sw.isChecked = item.authorizedBool
                sw.setOnCheckedChangeListener { _, checked ->
                    viewModel.toggle(item, checked)
                }
            }
            binding.authList.adapter = adapter

            viewModel.list.observe(this) { list ->
                adapter.submit(list)
                binding.emptyView.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            }
            observeToast(viewModel.message)
            viewModel.load()
        }
    }

    private fun dataTypeText(type: Int): String = when (type) {
        1 -> "测评数据"
        2 -> "心情打卡数据"
        3 -> "心理健康档案"
        else -> "数据类型 $type"
    }
}
