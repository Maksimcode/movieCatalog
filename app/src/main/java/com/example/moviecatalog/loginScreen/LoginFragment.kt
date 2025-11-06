package com.example.moviecatalog.loginScreen

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.findNavController
import androidx.navigation.fragment.findNavController
import com.example.moviecatalog.MainActivity
import com.example.moviecatalog.R
import com.example.moviecatalog.databinding.FragmentLoginBinding
import com.example.moviecatalog.network.AppContainer

class LoginFragment : Fragment() {
    private lateinit var binding: FragmentLoginBinding

    private val appContainer: AppContainer
        get() = (requireActivity() as MainActivity).appContainer

    private val viewModel: LoginViewModel by viewModels {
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

        binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root

    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        viewModel.checkAuthStatus()

        viewModel.loginStatus.observe(viewLifecycleOwner) { isSuccess ->
            if (isSuccess == true) {
                findNavController().navigate(R.id.action_loginFragment_to_main_flow_graph)
            }
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            if (!message.isNullOrEmpty()) {
                Toast.makeText(context, message, Toast.LENGTH_LONG).show()
            }
        }

        binding.goToSignupButton.setOnClickListener {
            it.findNavController().navigate(R.id.action_loginFragment_to_signupFragment)
        }

        binding.loginButton.setOnClickListener {
            val username = binding.login.text.toString()
            val password = binding.loginPassword.text.toString()
            if (binding.loginButton.isEnabled) {
                viewModel.login(username, password)
            }
        }

        val loginEditText = binding.login
        val passwordEditText = binding.loginPassword
        val loginButton = binding.loginButton

        val textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                val loginInput = loginEditText.text.toString().trim()
                val passwordInput = passwordEditText.text.toString().trim()

                loginButton.isEnabled = loginInput.isNotEmpty() && passwordInput.isNotEmpty()
            }
        }

        loginEditText.addTextChangedListener(textWatcher)
        passwordEditText.addTextChangedListener(textWatcher)

    }
}