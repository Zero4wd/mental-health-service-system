package com.mentalhealth.app.ui.activity

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import com.mentalhealth.app.R
import com.mentalhealth.app.databinding.ActivityMainBinding
import com.mentalhealth.app.ui.common.BaseActivity
import com.mentalhealth.app.ui.fragment.AiHomeFragment
import com.mentalhealth.app.ui.fragment.HomeFragment
import com.mentalhealth.app.ui.fragment.KnowledgeListFragment
import com.mentalhealth.app.ui.fragment.MyFragment
import com.mentalhealth.app.ui.fragment.ScaleListFragment

/** 首页：底部导航承载 首页/AI助手/测评/知识/我的 五个页签 */
class MainActivity : BaseActivity() {

    private lateinit var binding: ActivityMainBinding

    private val homeFragment = HomeFragment()
    private val aiFragment = AiHomeFragment()
    private val scaleFragment = ScaleListFragment()
    private val knowledgeFragment = KnowledgeListFragment()
    private val myFragment = MyFragment()

    private val fragments = arrayOf(homeFragment, aiFragment, scaleFragment, knowledgeFragment, myFragment)
    private var pendingTab: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        pendingTab = intent.getIntExtra("tab", -1).takeIf { it >= 0 }

        ensureLoggedIn {
            supportFragmentManager.beginTransaction()
                .add(R.id.container, homeFragment)
                .commit()
            binding.bottomNav.setOnItemSelectedListener { item ->
                when (item.itemId) {
                    R.id.nav_home -> switchTab(0)
                    R.id.nav_ai -> switchTab(1)
                    R.id.nav_scale -> switchTab(2)
                    R.id.nav_knowledge -> switchTab(3)
                    R.id.nav_my -> switchTab(4)
                }
                true
            }
            pendingTab?.let { switchTab(it) }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val tab = intent.getIntExtra("tab", -1)
        if (tab >= 0 && this::binding.isInitialized) {
            switchTab(tab)
        }
    }

    private fun switchTab(index: Int) {
        pendingTab = null
        binding.bottomNav.menu.getItem(index).isChecked = true
        val tx = supportFragmentManager.beginTransaction()
        fragments.forEachIndexed { i, f ->
            if (f.isAdded) {
                if (i == index) tx.show(f) else tx.hide(f)
            } else if (i == index) {
                tx.add(R.id.container, f)
            }
        }
        tx.commit()
    }
}
