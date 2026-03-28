package com.example.flowershop.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.flowershop.R
import com.example.flowershop.databinding.FragmentLoginBinding
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)

        binding.textOpenRegister.setOnClickListener {
            findNavController().navigate(R.id.nav_register)
        }

        binding.buttonLogin.setOnClickListener {
            handleLoginButton()
        }

        updateAuthState()

        return binding.root
    }
    override fun onResume() {
        super.onResume()
        updateAuthState()
    }

    private fun updateAuthState() {
        val currentUser = Firebase.auth.currentUser

        if (currentUser != null) {
            binding.textLoginStatus.text = "Вы вошли как: ${currentUser.email}"
            binding.buttonLogin.text = "Выйти"
        } else {
            binding.textLoginStatus.text = ""
            binding.buttonLogin.text = "Войти"
        }
    }

    private fun handleLoginButton() {
        val auth = Firebase.auth
        val currentUser = auth.currentUser

        if (currentUser != null) {
            auth.signOut()
            binding.editLoginEmail.setText("")
            binding.editLoginPassword.setText("")
            binding.textLoginStatus.text = "Вы вышли из аккаунта"
            binding.buttonLogin.text = "Войти"
            return
        }

        val email = binding.editLoginEmail.text.toString().trim()
        val password = binding.editLoginPassword.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            binding.textLoginStatus.text = "Заполни email и пароль"
            return
        }

        binding.textLoginStatus.text = "Вход..."

        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                binding.textLoginStatus.text = "Вход выполнен"
                binding.buttonLogin.text = "Выйти"
                findNavController().navigate(R.id.nav_home)
            }
            .addOnFailureListener { e ->
                binding.textLoginStatus.text = "Ошибка входа: ${e.message}"
            }
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null

    }
}