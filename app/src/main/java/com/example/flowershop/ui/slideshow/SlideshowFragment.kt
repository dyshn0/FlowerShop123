package com.example.flowershop.ui.slideshow

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.flowershop.R
import com.example.flowershop.data.CartManager
import com.example.flowershop.databinding.FragmentSlideshowBinding
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.firestore

class SlideshowFragment : Fragment() {

    private var _binding: FragmentSlideshowBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSlideshowBinding.inflate(inflater, container, false)

        binding.buttonClearCart.setOnClickListener {
            CartManager.clearCart()
            binding.textOrderStatus.text = "Корзина очищена"
            updateCart()
        }

        binding.buttonMakeOrder.setOnClickListener {
            makeOrder()
        }

        updateCart()
        return binding.root
    }

    override fun onResume() {
        super.onResume()
        updateCart()
    }

    private fun updateCart() {
        if (_binding == null) return

        binding.layoutCartItemsContainer.removeAllViews()

        if (CartManager.items.isEmpty()) {
            binding.textCartInfo.text = "Корзина пока пуста"
            binding.textCartTotal.text = "Итоговая сумма: 0 руб."
            binding.buttonMakeOrder.isEnabled = false
            return
        }

        binding.textCartInfo.text = "Выбранные товары:"
        binding.buttonMakeOrder.isEnabled = true

        for (item in CartManager.items) {
            val rowLayout = LinearLayout(requireContext())
            rowLayout.orientation = LinearLayout.HORIZONTAL
            rowLayout.layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            rowLayout.setPadding(0, 0, 0, 20)

            val textView = TextView(requireContext())
            val textParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
            textView.layoutParams = textParams
            textView.text = "${item.name}\n${item.quantity} шт. - ${item.price * item.quantity} руб."
            textView.textSize = 16f

            val buttonMinus = Button(requireContext())
            buttonMinus.text = "-"
            buttonMinus.setOnClickListener {
                CartManager.decreaseItem(item.productId)
                updateCart()
            }

            val buttonPlus = Button(requireContext())
            buttonPlus.text = "+"
            buttonPlus.setOnClickListener {
                CartManager.increaseItem(item.productId)
                updateCart()
            }

            rowLayout.addView(textView)
            rowLayout.addView(buttonMinus)
            rowLayout.addView(buttonPlus)

            binding.layoutCartItemsContainer.addView(rowLayout)
        }

        binding.textCartTotal.text = "Итоговая сумма: ${CartManager.getTotalPrice()} руб."
    }

    private fun makeOrder() {
        val auth = Firebase.auth
        val user = auth.currentUser

        if (CartManager.items.isEmpty()) {
            binding.textOrderStatus.text = "Корзина пуста"
            return
        }

        if (user == null) {
            binding.textOrderStatus.text = "Сначала войди в аккаунт"
            findNavController().navigate(R.id.nav_login)
            return
        }

        binding.textOrderStatus.text = "Сохранение заказа..."

        val db = Firebase.firestore
        val orderRef = db.collection("orders").document()

        db.runTransaction { transaction ->
            for (item in CartManager.items) {
                val productRef = db.collection("flowers").document(item.productId)
                val snapshot = transaction.get(productRef)

                if (!snapshot.exists()) {
                    throw FirebaseFirestoreException(
                        "Товар ${item.name} не найден",
                        FirebaseFirestoreException.Code.ABORTED
                    )
                }

                val currentStock = when (val value = snapshot.get("stock")) {
                    is Long -> value.toInt()
                    is Int -> value
                    is Double -> value.toInt()
                    is String -> value.toIntOrNull() ?: 0
                    else -> 0
                }

                if (currentStock < item.quantity) {
                    throw FirebaseFirestoreException(
                        "Недостаточно товара: ${item.name}",
                        FirebaseFirestoreException.Code.ABORTED
                    )
                }

                transaction.update(productRef, "stock", currentStock - item.quantity)
            }

            val orderItems = mutableListOf<HashMap<String, Any>>()
            for (item in CartManager.items) {
                val itemMap = hashMapOf<String, Any>(
                    "productId" to item.productId,
                    "name" to item.name,
                    "price" to item.price,
                    "quantity" to item.quantity,
                    "sum" to (item.price * item.quantity)
                )
                orderItems.add(itemMap)
            }

            val orderData = hashMapOf(
                "userId" to user.uid,
                "userEmail" to (user.email ?: ""),
                "items" to orderItems,
                "totalPrice" to CartManager.getTotalPrice(),
                "status" to "Создан",
                "createdAt" to System.currentTimeMillis()
            )

            transaction.set(orderRef, orderData)
            null
        }.addOnSuccessListener {
            binding.textOrderStatus.text = "Заказ оформлен"
            CartManager.clearCart()
            updateCart()
        }.addOnFailureListener { e ->
            binding.textOrderStatus.text = "Ошибка заказа: ${e.message}"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}