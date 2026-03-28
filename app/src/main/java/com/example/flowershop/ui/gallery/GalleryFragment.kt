package com.example.flowershop.ui.gallery

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.flowershop.R
import com.example.flowershop.data.FlowerProduct
import com.example.flowershop.databinding.FragmentGalleryBinding
import com.google.firebase.Firebase
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.firestore

class GalleryFragment : Fragment() {

    private var _binding: FragmentGalleryBinding? = null
    private val binding get() = _binding!!

    private val products = mutableListOf<FlowerProduct>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGalleryBinding.inflate(inflater, container, false)

        binding.buttonFirstProduct.setOnClickListener {
            openProductByIndex(0)
        }

        binding.buttonSecondProduct.setOnClickListener {
            openProductByIndex(1)
        }

        binding.buttonThirdProduct.setOnClickListener {
            openProductByIndex(2)
        }
        binding.buttonThirdProduct.setOnClickListener {
            openProductByIndex(3)
        }

        loadProductsFromFirestore()

        return binding.root
    }

    private fun loadProductsFromFirestore() {
        val db = Firebase.firestore

        db.collection("flowers")
            .get()
            .addOnSuccessListener { result ->
                if (!isAdded || _binding == null) return@addOnSuccessListener

                products.clear()

                for (document in result) {
                        val product = parseProduct(document)
                    if (product != null) {
                        products.add(product)
                    }
                }

                products.sortBy {
                    when (it.name) {
                        "Букет из красных роз" -> 1
                        "Тюльпаны микс" -> 2
                        "Свадебная композиция" -> 3
                        "Букет" -> 4
                        else -> 99
                    }
                }

                showProducts()
            }
            .addOnFailureListener { e ->
                if (!isAdded || _binding == null) return@addOnFailureListener

                Toast.makeText(
                    requireContext(),
                    "Ошибка загрузки товаров: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun parseProduct(document: DocumentSnapshot): FlowerProduct? {
        return try {
            val name = document.getString("name") ?: ""
            val description = document.getString("description") ?: ""
            val priceTextFromDb = document.getString("priceText") ?: ""

            val price = when (val value = document.get("price")) {
                is Long -> value.toInt()
                is Int -> value
                is Double -> value.toInt()
                is String -> value.toIntOrNull() ?: 0
                else -> 0
            }

            val stock = when (val value = document.get("stock")) {
                is Long -> value.toInt()
                is Int -> value
                is Double -> value.toInt()
                is String -> value.toIntOrNull() ?: 0
                else -> 0
            }

            if (name.isBlank()) return null

            val finalPriceText = if (priceTextFromDb.isNotBlank()) {
                priceTextFromDb
            } else {
                "Цена: $price руб."
            }
            FlowerProduct(
                productId = document.id,
                name = name,
                description = description,
                price = price,
                priceText = finalPriceText,
                stock = stock
            )
        } catch (e: Exception) {
            null
        }
    }

    private fun stockText(stock: Int): String {
        return if (stock > 0) {
            "В наличии: $stock шт."
        } else {
            "Нет в наличии"
        }
    }

    private fun showProducts() {
        if (_binding == null) return

        if (products.isEmpty()) {
            binding.textFirstName.text = "Товары не найдены"
            binding.textFirstDescription.text = "Проверь данные в Firestore"
            binding.textFirstPrice.text = ""
            binding.textFirstStock.text = ""
            binding.buttonFirstProduct.isEnabled = false

            binding.textSecondName.text = ""
            binding.textSecondDescription.text = ""
            binding.textSecondPrice.text = ""
            binding.textSecondStock.text = ""
            binding.buttonSecondProduct.isEnabled = false

            binding.textThirdName.text = ""
            binding.textThirdDescription.text = ""
            binding.textThirdPrice.text = ""
            binding.textThirdStock.text = ""
            binding.buttonThirdProduct.isEnabled = false
            return
        }

        if (products.size > 0) {
            binding.textFirstName.text = products[0].name
            binding.textFirstDescription.text = products[0].description
            binding.textFirstPrice.text = products[0].priceText
            binding.textFirstStock.text = stockText(products[0].stock)
            binding.buttonFirstProduct.isEnabled = true
        }

        if (products.size > 1) {
            binding.textSecondName.text = products[1].name
            binding.textSecondDescription.text = products[1].description
            binding.textSecondPrice.text = products[1].priceText
            binding.textSecondStock.text = stockText(products[1].stock)
            binding.buttonSecondProduct.isEnabled = true
        }

        if (products.size > 2) {
            binding.textThirdName.text = products[2].name
            binding.textThirdDescription.text = products[2].description
            binding.textThirdPrice.text = products[2].priceText
            binding.textThirdStock.text = stockText(products[2].stock)
            binding.buttonThirdProduct.isEnabled = true
        }
    }

    private fun openProductByIndex(index: Int) {
        if (index >= products.size) {
            Toast.makeText(requireContext(), "Товар ещё не загружен", Toast.LENGTH_SHORT).show()
            return
        }

        val product = products[index]

        val bundle = bundleOf(
            "productId" to product.productId,
            "productName" to product.name,
            "productDescription" to product.description,
            "productPrice" to product.priceText,
            "productPriceNumber" to product.price,
            "productStock" to product.stock
        )

        findNavController().navigate(R.id.productFragment, bundle)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}