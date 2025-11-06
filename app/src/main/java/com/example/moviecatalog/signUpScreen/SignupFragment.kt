package com.example.moviecatalog.signUpScreen

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.moviecatalog.MainActivity
import com.example.moviecatalog.R
import com.example.moviecatalog.databinding.FragmentSignupBinding
import com.example.moviecatalog.network.AppContainer
import com.google.android.material.datepicker.MaterialDatePicker
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

class SignupFragment : Fragment() {

    private lateinit var binding: FragmentSignupBinding
    private var isGenderSelected = false

    private val appContainer: AppContainer
        get() = (requireActivity() as MainActivity).appContainer

    private fun checkAllFields(signupButton: View) {

        val allTextFilled = binding.signupLogin.text.isNotEmpty() &&
                binding.signupEmail.text.isNotEmpty() &&
                binding.signupUsername.text.isNotEmpty() &&
                binding.signupPassword.text.isNotEmpty() &&
                binding.signupSamePassword.text.isNotEmpty() &&
                binding.signupDateOfBirth.text.isNotEmpty()

        signupButton.isEnabled = allTextFilled && isGenderSelected
    }

    private fun showDatePicker(editText: EditText) {
        val datePicker = MaterialDatePicker.Builder.datePicker()
            .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
            .setTheme(R.style.CustomDatePicker)
            .build()

        datePicker.addOnPositiveButtonClickListener { selection ->
            val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
            calendar.timeInMillis = selection
            val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
            val selectedDate = dateFormat.format(calendar.time)
            editText.setText(selectedDate)

            checkAllFields(binding.signupButton)
        }

        datePicker.show(parentFragmentManager, "DATE_PICKER_TAG")
    }

    private val viewModel: SignupViewModel by viewModels {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(SignupViewModel::class.java)) {
                    @Suppress("UNCHECKED_CAST")
                    return SignupViewModel(appContainer.apiService, appContainer.tokenRepository) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentSignupBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val loginEditText = binding.signupLogin
        val emailEditText = binding.signupEmail
        val usernameEditText = binding.signupUsername
        val passwordEditText = binding.signupPassword
        val samePasswordEditText = binding.signupSamePassword
        val dateOfBirthEditText = binding.signupDateOfBirth
        val genderToggleGroup = binding.genderToggleGroup
        val signupButton = binding.signupButton

        dateOfBirthEditText.setOnClickListener {
            showDatePicker(dateOfBirthEditText)
        }

        val textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                checkAllFields(signupButton)
            }
        }

        loginEditText.addTextChangedListener(textWatcher)
        emailEditText.addTextChangedListener(textWatcher)
        usernameEditText.addTextChangedListener(textWatcher)
        passwordEditText.addTextChangedListener(textWatcher)
        samePasswordEditText.addTextChangedListener(textWatcher)
        dateOfBirthEditText.addTextChangedListener(textWatcher)
        genderToggleGroup.addOnButtonCheckedListener { _, _, _ ->
            isGenderSelected = genderToggleGroup.checkedButtonId != View.NO_ID
            checkAllFields(signupButton)
        }

        super.onViewCreated(view, savedInstanceState)
        binding.goToLoginButton.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.signupButton.setOnClickListener {
            val login = binding.signupLogin.text.toString()
            val email = binding.signupEmail.text.toString()
            val username = binding.signupUsername.text.toString()
            val password = binding.signupPassword.text.toString()
            val birthDateString = binding.signupDateOfBirth.text.toString()

            val uiDateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
            val apiDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

            val date = uiDateFormat.parse(birthDateString)

            val baseDate = apiDateFormat.format(date!!)
            val isoDate = "${baseDate}T00:00:00.000Z"

            val gender = when (binding.genderToggleGroup.checkedButtonId) {
                binding.buttonMale.id -> 0
                binding.buttonFemale.id -> 1
                else -> 0
            }

            val request = SignupRequest(
                userName = login,
                name = username,
                password = password,
                email = email,
                birthDate = isoDate,
                gender = gender
            )
            viewModel.register(request)
        }

        viewModel.registrationStatus.observe(viewLifecycleOwner) { isSuccess ->
            if (isSuccess == true) {
                findNavController().navigate(R.id.action_signupFragment_to_main_flow_graph)
            }
        }
    }
}