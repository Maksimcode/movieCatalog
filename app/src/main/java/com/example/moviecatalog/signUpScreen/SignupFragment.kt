package com.example.moviecatalog.signUpScreen

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.navigation.findNavController
import com.example.moviecatalog.R
import com.example.moviecatalog.databinding.FragmentSignupBinding
import com.google.android.material.datepicker.MaterialDatePicker
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

class SignupFragment : Fragment() {

    private lateinit var binding: FragmentSignupBinding
    private var isGenderSelected = false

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

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentSignupBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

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
            it.findNavController().popBackStack()
        }

        binding.signupButton.setOnClickListener {
            it.findNavController().popBackStack()
        }
    }


}