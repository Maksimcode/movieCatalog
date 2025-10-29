package com.example.moviecatalog.profileScreen

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.moviecatalog.MainActivity
import com.example.moviecatalog.R
import com.example.moviecatalog.databinding.FragmentProfileBinding
import com.example.moviecatalog.loginScreen.LoginViewModel
import com.example.moviecatalog.network.AppContainer
import kotlin.getValue

class ProfileFragment : Fragment() {

    private lateinit var binding: FragmentProfileBinding

    private val appContainer: AppContainer
        get() = (requireActivity() as MainActivity).appContainer

    private val viewModel: LoginViewModel by activityViewModels{
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(LoginViewModel::class.java)) {
                    @Suppress("UNCHECKED_CAST")

                    val apiService = appContainer.apiService
                    val tokenRepository = appContainer.tokenRepository

                    return LoginViewModel(apiService, tokenRepository) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.logoutButton.setOnClickListener {
            viewModel.logout()
        }

        viewModel.loginStatus.observe(viewLifecycleOwner) { isAuthenticated ->

            if (isAuthenticated == false) {

                findNavController().navigate(R.id.action_profileFragment_to_loginFragment)

                viewModel.resetLoginStatus()
            }
        }
    }

}