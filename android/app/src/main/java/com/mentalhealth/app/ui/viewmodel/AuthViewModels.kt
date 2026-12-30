package com.mentalhealth.app.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mentalhealth.app.data.repository.AuthRepository
import com.mentalhealth.app.model.RegisterRequest
import com.mentalhealth.app.model.UserInfo
import com.mentalhealth.app.network.ApiResult
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {
    private val repo = AuthRepository()

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _message = MutableLiveData<String?>(null)
    val message: LiveData<String?> = _message

    private val _success = MutableLiveData(false)
    val success: LiveData<Boolean> = _success

    private val _unauthorized = MutableLiveData(false)
    val unauthorized: LiveData<Boolean> = _unauthorized

    fun login(username: String, password: String) {
        if (username.isBlank() || password.isBlank()) {
            _message.value = "请输入用户名和密码"
            return
        }
        viewModelScope.launch {
            _loading.value = true
            when (val r = repo.login(username, password)) {
                is ApiResult.Success -> {
                    _message.value = "登录成功"
                    _success.value = true
                }
                is ApiResult.Failure -> {
                    _message.value = r.message
                    if (r.unauthorized) _unauthorized.value = true
                }
            }
            _loading.value = false
        }
    }
}

class RegisterViewModel : ViewModel() {
    private val repo = AuthRepository()

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _message = MutableLiveData<String?>(null)
    val message: LiveData<String?> = _message

    private val _success = MutableLiveData(false)
    val success: LiveData<Boolean> = _success

    fun register(
        username: String, password: String, confirm: String,
        nickname: String, realName: String, studentNo: String,
        college: String, grade: String, phone: String, email: String
    ) {
        if (username.isBlank() || password.isBlank()) {
            _message.value = "用户名和密码不能为空"
            return
        }
        if (password != confirm) {
            _message.value = "两次输入的密码不一致"
            return
        }
        if (password.length < 6) {
            _message.value = "密码长度不能少于 6 位"
            return
        }
        val body = RegisterRequest(
            username = username,
            password = password,
            nickname = nickname.ifBlank { username },
            realName = realName,
            studentNo = studentNo,
            college = college,
            grade = grade,
            phone = phone,
            email = email
        )
        viewModelScope.launch {
            _loading.value = true
            when (val r = repo.register(body)) {
                is ApiResult.Success -> {
                    _message.value = "注册成功"
                    _success.value = true
                }
                is ApiResult.Failure -> _message.value = r.message
            }
            _loading.value = false
        }
    }
}

/** 找回密码：发送验证码 + 重置密码（FR-S03） */
class ForgotPasswordViewModel : ViewModel() {
    private val repo = AuthRepository()

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _message = MutableLiveData<String?>(null)
    val message: LiveData<String?> = _message

    private val _codeSent = MutableLiveData(false)
    val codeSent: LiveData<Boolean> = _codeSent

    private val _success = MutableLiveData(false)
    val success: LiveData<Boolean> = _success

    fun sendCode(account: String) {
        if (account.isBlank()) {
            _message.value = "请输入账号（用户名或绑定手机号）"
            return
        }
        viewModelScope.launch {
            _loading.value = true
            when (val r = repo.forgotPassword(account)) {
                is ApiResult.Success -> {
                    _message.value = "验证码已发送，请注意查收（开发环境请查看后端日志）"
                    _codeSent.value = true
                }
                is ApiResult.Failure -> _message.value = r.message
            }
            _loading.value = false
        }
    }

    fun reset(account: String, code: String, newPassword: String, confirm: String) {
        if (account.isBlank() || code.isBlank()) {
            _message.value = "请输入账号和验证码"
            return
        }
        if (newPassword.length < 6) {
            _message.value = "新密码长度不能少于 6 位"
            return
        }
        if (newPassword != confirm) {
            _message.value = "两次输入的新密码不一致"
            return
        }
        viewModelScope.launch {
            _loading.value = true
            when (val r = repo.resetPassword(account, code, newPassword)) {
                is ApiResult.Success -> {
                    _message.value = "密码重置成功，请用新密码登录"
                    _success.value = true
                }
                is ApiResult.Failure -> _message.value = r.message
            }
            _loading.value = false
        }
    }
}

class MyViewModel : ViewModel() {
    private val repo = AuthRepository()

    private val _user = MutableLiveData<UserInfo?>(null)
    val user: LiveData<UserInfo?> = _user

    private val _message = MutableLiveData<String?>(null)
    val message: LiveData<String?> = _message

    private val _loggedOut = MutableLiveData(false)
    val loggedOut: LiveData<Boolean> = _loggedOut

    init {
        _user.value = repo.currentUser()
    }

    fun refresh() {
        viewModelScope.launch {
            when (val r = repo.me()) {
                is ApiResult.Success -> _user.value = r.data
                is ApiResult.Failure -> if (r.unauthorized) _loggedOut.value = true
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repo.logout()
            _loggedOut.value = true
        }
    }
}
