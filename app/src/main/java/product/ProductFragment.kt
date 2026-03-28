package com.example.flowershop.ui.product

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.flowershop.data.CartManager
import com.example.flowershop.data.FlowerItem
import com.example.flowershop.databinding.FragmentProductBinding

class ProductFragment : Fragment() {

    private var _binding: FragmentProductBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProductBinding.inflate(inflater, container, false)

        val productId = arguments?.getString("productId") ?: ""
        val productName = arguments?.getString("productName") ?: "Название товара"
        val productDescription = arguments?.getString("productDescription") ?: "Описание товара"
        val productPrice = arguments?.getString("productPrice") ?: "Цена не указана"
        val productPriceNumber = arguments?.getInt("productPriceNumber") ?: 0
        val productStock = arguments?.getInt("productStock") ?: 0

        binding.textProductName.text = productName
        binding.textProductDescription.text = productDescription
        binding.textProductPrice.text = productPrice

        if (productStock > 0) {
            binding.textProductStock.text = "В наличии: $productStock шт."
            binding.buttonAddToCart.isEnabled = true
        } else {
            binding.textProductStock.text = "Нет в наличии"
            binding.buttonAddToCart.isEnabled = false
            binding.buttonAddToCart.text = "Товар недоступен"
        }

        binding.buttonAddToCart.setOnClickListener {
            if (productStock > 0 && productId.isNotEmpty()) {
                val item = FlowerItem(
                    productId = productId,
                    name = productName,
                    price = productPriceNumber
                )
                CartManager.addItem(item)
                binding.textCartStatus.text = "Товар добавлен в корзину"
            } else {
                binding.textCartStatus.text = "Товара нет в наличии"
            }
        }

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}