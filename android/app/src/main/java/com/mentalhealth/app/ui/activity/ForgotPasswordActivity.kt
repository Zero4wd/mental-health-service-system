package com.mentalhealth.app.ui.activity

import android.os.Bundle
import androidx.lifecycle.ViewModelProvider
import com.mentalhealth.app.R
import com.mentalhealth.app.databinding.ActivityForgotPasswordBinding
import com.mentalhealth.app.ui.common.BaseActivity
import com.mentalhealth.app.ui.viewmodel.ForgotPasswordViewModel

/** 找回密码页：发送验证码 + 重置密码（FR-S03） */
class ForgotPasswordActivity : BaseActivity() {

    private lateinit var binding: ActivityForgotPasswordBinding
    private val viewModel: ForgotPasswordViewModel by lazy { ViewModelProvider(this)[ForgotPasswordViewModel::class.java] }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityForgotPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tvBackLogin.setOnClickListener { finish() }
        binding.btnSendCode.setOnClickListener {
            viewModel.sendCode(binding.etAccount.text.toString().trim())
        }
        binding.btnReset.setOnClickListener {
            viewModel.reset(
                account = binding.etAccount.text.toString().trim(),
                code = binding.etCode.text.toString().trim(),
                newPassword = binding.etNewPassword.text.toString(),
                confirm = binding.etConfirm.text.toString()
            )
        }

        observeToast(viewModel.message)
        viewModel.loading.observe(this) {
            binding.btnSendCode.isEnabled = !it
        }
        viewModel.codeSent.observe(this) { set ->
            binding.etCode.isEnabled = set
            binding.btnReset.isEnabled = set
            binding.tvCodeHint.visibility = if (set) android.view.View.VISIBLE else android.view.View.GONE
        }
        viewModel.success.observe(this) { ok -> if (ok) finish() }
    }
}
