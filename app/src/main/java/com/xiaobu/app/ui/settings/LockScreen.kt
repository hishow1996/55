package com.xiaobu.app.ui.settings

import android.app.Activity
import android.content.Context
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import androidx.biometric.BiometricManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaobu.app.App
import com.xiaobu.app.ui.theme.LocalPalette
import com.xiaobu.app.ui.theme.XiaobuColors
import com.xiaobu.app.util.sha256

// 应用锁解锁页（MainActivity 启动时用）。
// 密码用 sha256 与 prefs.appLockPasswordHash 比对；hash 为空时走设置新密码流程（两次输入）。
// 指纹用系统 android.hardware.biometrics.BiometricPrompt（API 28+，无需 FragmentActivity），
// 仅当 API 28+、硬件可用且用户在应用锁设置里开启了指纹时才显示；失败回落密码。
// 注意：MainActivity 是 ComponentActivity 而非 FragmentActivity，
// 因此不用 androidx.biometric.BiometricPrompt（它要求 FragmentActivity）。
@Composable
fun LockScreen(onUnlocked: () -> Unit) {
    val palette = LocalPalette.current
    val context = LocalContext.current
    val prefs = App.repo.prefs
    val storedHash = prefs.appLockPasswordHash.value
    val isSetup = storedHash.isEmpty()
    val fingerprintEnabled = remember {
        context.getSharedPreferences("xiaobu_prefs", Context.MODE_PRIVATE)
            .getBoolean("app_lock_fingerprint", false)
    }
    val showFingerprint = remember {
        fingerprintEnabled && isBiometricAvailable(context)
    }

    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var biometricError by remember { mutableStateOf("") }

    fun submit() {
        if (isSetup) {
            when {
                password.length < 4 -> error = "密码至少 4 位"
                password != confirm -> error = "两次输入的密码不一致"
                else -> {
                    prefs.setAppLockPwd(sha256(password))
                    onUnlocked()
                }
            }
        } else {
            if (sha256(password) == storedHash) {
                onUnlocked()
            } else {
                error = "密码错误，请重试"
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg)
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(120.dp))
        Icon(
            Icons.Filled.Lock,
            contentDescription = null,
            tint = XiaobuColors.Primary,
            modifier = Modifier.size(56.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "小布",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = palette.text
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (isSetup) "请设置应用锁密码" else "请输入应用锁密码",
            fontSize = 15.sp,
            color = palette.hint
        )
        Spacer(modifier = Modifier.height(32.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it; error = "" },
            label = { Text(if (isSetup) "新密码（至少 4 位）" else "密码") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.NumberPassword,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { submit() }),
            modifier = Modifier.fillMaxWidth()
        )
        if (isSetup) {
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = confirm,
                onValueChange = { confirm = it; error = "" },
                label = { Text("再次输入新密码") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.NumberPassword,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { submit() }),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (error.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = error, color = XiaobuColors.Danger, fontSize = 14.sp)
        }
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = { submit() },
            colors = ButtonDefaults.buttonColors(containerColor = XiaobuColors.Primary),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text(
                text = if (isSetup) "设置密码并进入" else "解锁",
                fontSize = 16.sp,
                color = Color.White
            )
        }
        if (showFingerprint) {
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(
                onClick = {
                    startBiometricAuth(
                        context,
                        onSuccess = { onUnlocked() },
                        onError = { biometricError = it }
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(Icons.Filled.Fingerprint, contentDescription = null, tint = XiaobuColors.Primary)
                Spacer(modifier = Modifier.padding(start = 8.dp))
                Text(text = "指纹解锁", fontSize = 16.sp, color = XiaobuColors.Primary)
            }
            if (biometricError.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = biometricError, color = XiaobuColors.Danger, fontSize = 13.sp)
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "忘记密码只能清除应用数据，请妥善保管。",
            fontSize = 13.sp,
            color = palette.hint,
            textAlign = TextAlign.Center
        )
    }
}

/** API 28+ 且设备可进行生物识别（已录入）时返回 true。 */
fun isBiometricAvailable(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return false
    val manager = BiometricManager.from(context)
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) ==
            BiometricManager.BIOMETRIC_SUCCESS
    } else {
        @Suppress("DEPRECATION")
        manager.canAuthenticate() == BiometricManager.BIOMETRIC_SUCCESS
    }
}

/** 系统指纹验证（API 28+）；成功调 onSuccess，失败/出错调 onError（回落密码）。 */
private fun startBiometricAuth(
    context: Context,
    onSuccess: () -> Unit,
    onError: (String) -> Unit
) {
    val activity = context as? Activity ?: run {
        onError("当前界面不支持指纹解锁，请使用密码")
        return
    }
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
        onError("当前系统版本不支持指纹解锁，请使用密码")
        return
    }
    val executor = activity.mainExecutor
    val prompt = BiometricPrompt.Builder(activity)
        .setTitle("指纹解锁")
        .setSubtitle("验证指纹以打开小布")
        .setNegativeButton(
            "使用密码",
            executor,
            android.content.DialogInterface.OnClickListener { _, _ -> /* 回落密码，不做任何事 */ }
        )
        .build()
    val signal = CancellationSignal()
    prompt.authenticate(
        signal,
        executor,
        object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                onSuccess()
            }

            override fun onAuthenticationFailed() {
                onError("指纹不匹配，请重试或使用密码")
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) {
                // 用户点“使用密码”或取消时不报错，只回落密码
                if (errorCode != BiometricPrompt.BIOMETRIC_ERROR_USER_CANCELED &&
                    errorCode != BiometricPrompt.BIOMETRIC_ERROR_NEGATIVE_BUTTON
                ) {
                    onError(errString?.toString() ?: "指纹验证失败，请使用密码")
                }
            }
        }
    )
}
