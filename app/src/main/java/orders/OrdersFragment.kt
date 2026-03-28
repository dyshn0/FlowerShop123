package com.example.flowershop.ui.orders

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.flowershop.R
import com.example.flowershop.databinding.FragmentOrdersBinding
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore

class OrdersFragment : Fragment() {

    private var _binding: FragmentOrdersBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOrdersBinding.inflate(inflater, container, false)

        binding.buttonGoLogin.setOnClickListener {
            findNavController().navigate(R.id.nav_login)
        }

        loadOrders()
        return binding.root
    }

    override fun onResume() {
        super.onResume()
        loadOrders()
    }

    private fun loadOrders() {
        if (_binding == null) return

        val user = Firebase.auth.currentUser
        binding.layoutOrdersContainer.removeAllViews()

        if (user == null) {
            binding.textOrdersStatus.text = "Чтобы посмотреть свои заказы, сначала войдите в аккаунт"
            binding.buttonGoLogin.visibility = View.VISIBLE
            return
        }

        binding.buttonGoLogin.visibility = View.GONE
        binding.textOrdersStatus.text = "Загрузка заказов..."

        Firebase.firestore
            .collection("orders")
            .whereEqualTo("userId", user.uid)
            .get()
            .addOnSuccessListener { result ->
                if (!isAdded || _binding == null) return@addOnSuccessListener

                val orders = result.documents.sortedByDescending {
                    it.getLong("createdAt") ?: 0L
                }

                binding.layoutOrdersContainer.removeAllViews()

                if (orders.isEmpty()) {
                    binding.textOrdersStatus.text = "У вас пока нет заказов"
                    return@addOnSuccessListener
                }

                binding.textOrdersStatus.text = "Ваши заказы:"

                for (document in orders) {
                    val totalPrice = document.getLong("totalPrice") ?: 0L
                    val status = document.getString("status") ?: "Неизвестно"
                    val createdAt = document.getLong("createdAt") ?: 0L

                    val items = document.get("items") as? List<Map<String, Any>>

                    val orderBlock = LinearLayout(requireContext())
                    orderBlock.orientation = LinearLayout.VERTICAL
                    orderBlock.setPadding(24, 24, 24, 24)

                    val params = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    params.bottomMargin = 24
                    orderBlock.layoutParams = params

                    val textOrderTitle = TextView(requireContext())
                    textOrderTitle.text = "Заказ"
                    textOrderTitle.textSize = 18f

                    val textOrderStatus = TextView(requireContext())
                    textOrderStatus.text = "Статус: $status"

                    val textOrderDate = TextView(requireContext())
                    textOrderDate.text = "Дата: $createdAt"

                    val textOrderItems = TextView(requireContext())
                    val itemsText = StringBuilder()

                    if (items != null && items.isNotEmpty()) {
                        for ((index, item) in items.withIndex()) {
                            val name = item["name"]?.toString() ?: ""
                            val quantity = item["quantity"]?.toString() ?: "0"
                            val sum = item["sum"]?.toString() ?: "0"

                            itemsText.append(index + 1)
                                .append(". ")
                                .append(name)
                                .append(" — ")
                                .append(quantity)
                                .append(" шт., ")
                                .append(sum)
                                .append(" руб.\n")
                        }
                    } else {
                        itemsText.append("Состав заказа не найден")
                    }

                    textOrderItems.text = itemsText.toString()

                    val textOrderTotal = TextView(requireContext())
                    textOrderTotal.text = "Итоговая сумма: $totalPrice руб."

                    orderBlock.addView(textOrderTitle)
                    orderBlock.addView(textOrderStatus)
                    orderBlock.addView(textOrderDate)
                    orderBlock.addView(textOrderItems)
                    orderBlock.addView(textOrderTotal)

                    binding.layoutOrdersContainer.addView(orderBlock)
                }
            }
            .addOnFailureListener { e ->
                if (!isAdded || _binding == null) return@addOnFailureListener
                binding.textOrdersStatus.text = "Ошибка загрузки заказов: ${e.message}"
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}