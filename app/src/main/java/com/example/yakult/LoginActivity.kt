package com.example.yakult

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import com.example.yakult.ui.screens.LoginScreen
import com.example.yakult.ui.theme.YakultTheme
import com.example.yakult.utils.SessionManager

class LoginActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)

        sessionManager = SessionManager(this)

        setContent {
            YakultTheme {
                LoginScreen(
                    onLoginSuccess = { email, pass ->
                        if (email == "rifqiramadhan@gmail.com" && pass == "rifqiramadhan23") {
                            sessionManager.saveLoginSession(email)
                            Toast.makeText(this, "Login berhasil!", Toast.LENGTH_SHORT).show()
                            startActivity(Intent(this, MainActivity::class.java))
                            finish()
                        } else {
                            Toast.makeText(this, "Email atau password salah!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onShowError = { msg ->
                        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }
}
