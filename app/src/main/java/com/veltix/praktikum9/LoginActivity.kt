package com.veltix.praktikum9

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class LoginActivity : AppCompatActivity() {
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var tvMessage: TextView
    private lateinit var progress: ProgressBar
    private lateinit var btnLogin: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        ApiClient.init(this)

        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        tvMessage = findViewById(R.id.tvMessage)
        progress = findViewById(R.id.progress)
        btnLogin = findViewById(R.id.btnLogin)

        btnLogin.setOnClickListener { login() }
        findViewById<Button>(R.id.btnRegister).setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun login() {
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString()

        if (email.isBlank() || password.isBlank()) {
            tvMessage.text = "Email dan password wajib diisi"
            return
        }

        progress.visibility = View.VISIBLE
        btnLogin.isEnabled = false
        tvMessage.text = "Memeriksa kredensial..."

        // lifecycleScope dibatalkan otomatis saat Activity dihancurkan.
        lifecycleScope.launch {
            try {
                val response = ApiClient.filmApi.login(LoginRequest(email, password))
                val payload = response.data
                if (response.success && payload != null) {
                    SessionManager(this@LoginActivity).save(
                        payload.accessToken,
                        payload.member.name,
                        payload.member.email,
                        payload.member.id
                    )
                    startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                    finish()
                } else {
                    tvMessage.text = response.message
                }
            } catch (e: HttpException) {
                tvMessage.text = when (e.code()) {
                    401 -> "Email atau password tidak valid"
                    409 -> "Email dan password cocok di dua akun. Pakai password berbeda."
                    422 -> "Email atau password tidak lolos validasi"
                    429 -> "Terlalu banyak percobaan. Tunggu beberapa menit."
                    else -> "Gagal masuk (kode ${e.code()})"
                }
                Log.w("Login", "Gagal masuk kode ${e.code()}", e)
            } catch (e: IOException) {
                tvMessage.text = "Tidak dapat terhubung ke server"
                Log.e("Login", "Koneksi gagal", e)
            } finally {
                progress.visibility = View.GONE
                btnLogin.isEnabled = true
            }
        }
    }
}