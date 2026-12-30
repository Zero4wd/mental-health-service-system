package com.mentalhealth.app.ui.activity

import android.os.Bundle
import androidx.lifecycle.ViewModelProvider
import com.mentalhealth.app.R
import com.mentalhealth.app.databinding.ActivityRegisterBinding
import com.mentalhealth.app.ui.common.BaseActivity
import com.mentalhealth.app.ui.viewmodel.RegisterViewModel

/** 注册页 */
class RegisterActivity : BaseActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val viewModel: RegisterViewModel by lazy { ViewModelProvider(this)[RegisterViewModel::class.java] }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnRegister.setOnClickListener {
            viewModel.register(
                username = binding.etUsername.text.toString().trim(),
                password = binding.etPassword.text.toString(),
                confirm = binding.etConfirm.text.toString(),
                nickname = binding.etNickname.text.toString().trim(),
                realName = binding.etRealName.text.toString().trim(),
                studentNo = binding.etStudentNo.text.toString().trim(),
                college = binding.etCollege.text.toString().trim(),
                grade = binding.etGrade.text.toString().trim(),
                phone = binding.etPhone.text.toString().trim(),
                email = binding.etEmail.text.toString().trim()
            )
        }
        binding.tvBackLogin.setOnClickListener { finish() }

        observeToast(viewModel.message)
        viewModel.loading.observe(this) { binding.btnRegister.isEnabled = !it }
        viewModel.success.observe(this) { ok -> if (ok) finish() }
    }
}
