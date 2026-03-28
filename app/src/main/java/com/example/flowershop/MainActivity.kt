package com.example.flowershop

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
import androidx.navigation.NavDestination
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.flowershop.databinding.ActivityMainBinding
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navHostFragment: NavHostFragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        navHostFragment =
            supportFragmentManager.findFragmentById(binding.appBarMain.contentMain.navHostFragmentContentMain.id) as NavHostFragment
        val navController = navHostFragment.navController

        binding.navView.setupWithNavController(navController)

        binding.appBarMain.buttonAccount.setOnClickListener {
            val currentUser = Firebase.auth.currentUser
            if (currentUser != null) {
                navController.navigate(R.id.nav_profile)
            } else {
                navController.navigate(R.id.nav_login)
            }
        }

        navController.addOnDestinationChangedListener { _, destination, _ ->
            updateTopBar(destination)
        }
    }

    private fun updateTopBar(destination: NavDestination) {
        binding.appBarMain.textToolbarTitle.text = destination.label?.toString() ?: getString(R.string.app_name)

        val topLevel = destination.id == R.id.nav_home || destination.id == R.id.nav_gallery ||
                destination.id == R.id.nav_slideshow ||
                destination.id == R.id.nav_orders

        if (topLevel) {
            binding.appBarMain.buttonMenu.setImageResource(R.drawable.ic_burger)
            binding.appBarMain.buttonMenu.imageTintList =
                ContextCompat.getColorStateList(this, R.color.text_dark)

            binding.appBarMain.buttonMenu.setOnClickListener {
                binding.drawerLayout.openDrawer(GravityCompat.START)
            }
        } else {
            binding.appBarMain.buttonMenu.setImageResource(android.R.drawable.ic_media_previous)
            binding.appBarMain.buttonMenu.imageTintList =
                ContextCompat.getColorStateList(this, R.color.text_dark)

            binding.appBarMain.buttonMenu.setOnClickListener {
                navHostFragment.navController.navigateUp()
            }
        }
    }
}