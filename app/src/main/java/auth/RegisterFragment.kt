package com.example.flowershop.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.flowershop.R
import com.example.flowershop.databinding.FragmentRegisterBinding
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore

class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)

        binding.textOpenLogin.setOnClickListener {
            findNavController().navigate(R.id.nav_login)
        }

        binding.buttonRegister.setOnClickListener {
            registerUser()
        }

        return binding.root
    }

    private fun registerUser() {
        val email = binding.editRegisterEmail.text.toString().trim()
        val password = binding.editRegisterPassword.text.toString().trim()
        val repeatPassword = binding.editRegisterPasswordRepeat.text.toString().trim()

        if (email.isEmpty() || password.isEmpty() || repeatPassword.isEmpty()) {
            binding.textRegisterStatus.text = "Заполни все поля"
            return
        }

        if (password.length < 6) {
            binding.textRegisterStatus.text = "Пароль должен быть не короче 6 символов"
            return
        }

        if (password != repeatPassword) {
            binding.textRegisterStatus.text = "Пароли не совпадают"
            return
        }

        binding.textRegisterStatus.text = "Регистрация..."

        val auth = Firebase.auth
        val db = Firebase.firestore

        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                val user = auth.currentUser

                if (user == null) {
                    binding.textRegisterStatus.text = "Пользователь не получен"
                    return@addOnSuccessListener
                }

                val userData = hashMapOf(
                    "uid" to user.uid,
                    "email" to email,
                    "createdAt" to System.currentTimeMillis()
                )

                db.collection("users")
                    .document(user.uid)
                    .set(userData)
                    .addOnSuccessListener {
                        binding.textRegisterStatus.text = "Регистрация успешна"
                        findNavController().navigate(R.id.nav_home)
                    }
                    .addOnFailureListener { e ->
                        binding.textRegisterStatus.text =
                            "Аккаунт создан, но профиль не сохранился: ${e.message}"
                    }
            }
            .addOnFailureListener { e ->
                binding.textRegisterStatus.text = "Ошибка регистрации: ${e.message}"
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}