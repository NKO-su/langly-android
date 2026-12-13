package com.langly.langly_android.auth.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.langly.langly_android.auth.data.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

class LoginViewModel : ViewModel() {

    private val repository = AuthRepository()

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = LoginUiState(errorMessage = "Vui lòng nhập email và mật khẩu")
            return
        }

        viewModelScope.launch {
            _uiState.value = LoginUiState(isLoading = true)
            try {
                repository.login(email.trim(), password)
                _uiState.value = LoginUiState(isSuccess = true)
            } catch (e: HttpException) {
                _uiState.value = LoginUiState(
                    errorMessage = "Đăng nhập thất bại. Hãy kiểm tra email và mật khẩu. " +
                            "Nếu vừa đăng ký, hãy chắc chắn bạn đã bấm link xác nhận trong email."
                )
            } catch (e: Exception) {
                _uiState.value = LoginUiState(
                    errorMessage = "Không kết nối được máy chủ. Hãy kiểm tra mạng và thử lại."
                )
            }
        }
    }

    fun reset() {
        _uiState.value = LoginUiState()
    }
}