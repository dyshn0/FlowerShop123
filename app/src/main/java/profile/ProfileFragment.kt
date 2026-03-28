package com.example.flowershop.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.flowershop.R
import com.example.flowershop.databinding.FragmentProfileBinding
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)

        binding.buttonGoLogin.setOnClickListener {
            findNavController().navigate(R.id.nav_login)
        }

        binding.buttonLogout.setOnClickListener {
            Firebase.auth.signOut()
            binding.textProfileStatus.text = "Вы вышли из аккаунта"
            updateProfile()
        }

        updateProfile()
        return binding.root
    }

    override fun onResume() {
        super.onResume()
        updateProfile()
    }

    private fun updateProfile() {
        val user = Firebase.auth.currentUser

        if (user == null) {
            binding.textProfileTitle.text = "Аккаунт"
            binding.textProfileEmail.text = "Пользователь не вошёл"
            binding.textProfileStatus.text = "Чтобы оформлять заказы и смотреть свои покупки, нужно войти в аккаунт"
            binding.buttonGoLogin.visibility = View.VISIBLE
            binding.buttonLogout.visibility = View.GONE
        } else {
            binding.textProfileTitle.text = "Профиль"
            binding.textProfileEmail.text = "Email: ${user.email}"
            binding.textProfileStatus.text = "Вы авторизованы"
            binding.buttonGoLogin.visibility = View.GONE
            binding.buttonLogout.visibility = View.VISIBLE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}