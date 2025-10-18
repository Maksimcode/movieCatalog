package com.example.moviecatalog

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.navigation.NavController
import androidx.navigation.findNavController
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var navController: NavController
//    private lateinit var bottomNavigationView: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        installSplashScreen()
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

//        bottomNavigationView = findViewById(R.id.bottom_navigation)
//
//        bottomNavigationView.setOnItemSelectedListener { menuItem ->
//            when(menuItem.itemId){
//                R.id.bottom_main -> {
//                    replaceFragment(MainFragment())
//                    true
//                }
//                R.id.bottom_collections -> {
//                    replaceFragment(CollectionFragment())
//                    true
//                }
//                R.id.bottom_profile -> {
//                    replaceFragment(ProfileFragment())
//                    true
//                }
//                else -> false
//            }
//        }
//        replaceFragment(MainFragment())
        }

//    private fun replaceFragment(fragment: Fragment){
//        supportFragmentManager.beginTransaction().replace(R.id.frame_container, fragment).commit()
//
//    }
    override fun onSupportNavigateUp(): Boolean {
        navController = findNavController(R.id.navHostFragmentContainerView)
        return navController.navigateUp() || super.onSupportNavigateUp()
    }
}