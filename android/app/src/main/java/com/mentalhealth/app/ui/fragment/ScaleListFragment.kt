package com.mentalhealth.app.ui.fragment

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.mentalhealth.app.R
import com.mentalhealth.app.databinding.FragmentScaleListBinding
import com.mentalhealth.app.model.AssessmentRecord
import com.mentalhealth.app.model.Scale
import com.mentalhealth.app.ui.activity.AssessmentResultActivity
import com.mentalhealth.app.ui.activity.ScaleDetailActivity
import com.mentalhealth.app.ui.common.GenericAdapter
import com.mentalhealth.app.ui.common.formatTime
import com.mentalhealth.app.ui.common.vertical
import com.mentalhealth.app.ui.viewmodel.ScaleListViewModel
import com.mentalhealth.app.ui.theme.ThemeColors

/** 测评列表页签：量表列表 + 我的测评记录 */
class ScaleListFragment : Fragment() {

    private var _binding: FragmentScaleListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ScaleListViewModel by lazy {
        ViewModelProvider(this)[ScaleListViewModel::class.java]
    }

    private lateinit var scaleAdapter: GenericAdapter<Scale>
    private lateinit var recordAdapter: GenericAdapter<AssessmentRecord>

    /** 全部量表（筛选前） */
    private var allScales: List<Scale> = emptyList()

    /** 当前筛选的类型：null=全部，2=专业量表，1=趣味测评 */
    private var filterType: Int? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentScaleListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.scaleList.vertical()
        scaleAdapter = GenericAdapter(R.layout.item_scale) { v, item, _ ->
            v.findViewById<TextView>(R.id.scaleName).text = item.name
            v.findViewById<TextView>(R.id.scaleType).text = "${item.typeText} · ${item.questionCount} 题"
            v.findViewById<TextView>(R.id.scaleDesc).text = item.description
            v.setOnClickListener {
                startActivity(Intent(requireContext(), ScaleDetailActivity::class.java).putExtra("scale_id", item.id))
            }
        }
        binding.scaleList.adapter = scaleAdapter

        // 测评线路筛选：全部 / 专业量表 / 趣味测评
        binding.typeContainer.removeAllViews()
        binding.typeContainer.addView(createChip("全部", filterType == null) { selectType(null) })
        binding.typeContainer.addView(createChip("专业量表", filterType == 2) { selectType(2) })
        binding.typeContainer.addView(createChip("趣味测评", filterType == 1) { selectType(1) })

        binding.recordList.vertical()
        recordAdapter = GenericAdapter(R.layout.item_record) { v, item, _ ->
            v.findViewById<TextView>(R.id.recordName).text = "测评记录 #${item.id}"
            v.findViewById<TextView>(R.id.recordInfo).text = "总分 ${item.totalScore} · ${item.riskText}"
            v.findViewById<TextView>(R.id.recordTime).text = formatTime(item.createTime)
            v.setOnClickListener {
                startActivity(Intent(requireContext(), AssessmentResultActivity::class.java).putExtra("record_id", item.id))
            }
        }
        binding.recordList.adapter = recordAdapter

        viewModel.scales.observe(viewLifecycleOwner) {
            allScales = it
            applyFilter()
            binding.scaleEmpty.visibility = if (it.isEmpty()) View.VISIBLE else View.GONE
        }
        viewModel.records.observe(viewLifecycleOwner) {
            recordAdapter.submit(it)
            binding.recordEmpty.visibility = if (it.isEmpty()) View.VISIBLE else View.GONE
        }
        viewModel.message.observe(viewLifecycleOwner) { msg ->
            if (!msg.isNullOrBlank()) android.widget.Toast.makeText(requireContext(), msg, android.widget.Toast.LENGTH_SHORT).show()
        }

        viewModel.loadScales()
        viewModel.loadRecords()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    /** 按线路筛选量表：专业量表排在前面 */
    private fun applyFilter() {
        val filtered = filterType?.let { t -> allScales.filter { it.type == t } } ?: allScales
        scaleAdapter.submit(filtered.sortedBy { if (it.type == 2) 0 else 1 })
    }

    /** 切换测评线路 */
    private fun selectType(type: Int?) {
        filterType = type
        binding.typeContainer.removeAllViews()
        binding.typeContainer.addView(createChip("全部", filterType == null) { selectType(null) })
        binding.typeContainer.addView(createChip("专业量表", filterType == 2) { selectType(2) })
        binding.typeContainer.addView(createChip("趣味测评", filterType == 1) { selectType(1) })
        applyFilter()
    }

    /** 生成线路筛选标签 */
    private fun createChip(text: String, selected: Boolean, onClick: () -> Unit): TextView {
        return TextView(requireContext()).apply {
            this.text = text
            textSize = 13f
            setPadding(32, 16, 32, 16)
            setTextColor(ThemeColors.of(requireContext(), R.attr.mhColorPrimary))
            setBackgroundResource(R.drawable.bg_chip)
            isSelected = selected
            alpha = if (selected) 1f else 0.6f
            setOnClickListener { onClick() }
        }
    }
}
