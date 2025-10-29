package com.example.moviecatalog.profileScreen

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.moviecatalog.MainActivity
import com.example.moviecatalog.R
import com.example.moviecatalog.databinding.FragmentProfileBinding
import com.example.moviecatalog.network.AppContainer
import java.text.SimpleDateFormat
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.getValue

class ProfileFragment : Fragment() {

    private lateinit var binding: FragmentProfileBinding

    private val appContainer: AppContainer
        get() = (requireActivity() as MainActivity).appContainer

    private val viewModel: ProfileViewModel by viewModels{
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
                    @Suppress("UNCHECKED_CAST")

                    val apiService = appContainer.apiService
                    val tokenRepository = appContainer.tokenRepository

                    return ProfileViewModel(apiService, tokenRepository) as T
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

        viewModel.logoutTrigger.observe(viewLifecycleOwner) { isLoggedOut ->

            if (isLoggedOut == false) {

                findNavController().navigate(R.id.action_profileFragment_to_loginFragment)

                viewModel.resetLogoutTrigger()
            }
        }

        viewModel.profileData.observe(viewLifecycleOwner) { profile ->
            profile?.let {
                binding.textView3.text = it.nickName

                binding.profileEmail.setText(it.email)
                binding.profileName.setText(it.name)


                val apiDateString = it.birthDate
                val uiDateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
                var parsedDate: Date? = null

                val parser = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT)
                parsedDate = parser.parse(apiDateString)

                binding.profileDate.setText(uiDateFormat.format(parsedDate))

                val genderButtonId = when (it.gender) {
                    0 -> binding.buttonMale.id
                    1 -> binding.buttonFemale.id
                    else -> View.NO_ID
                }

                if (genderButtonId != View.NO_ID) {
                    binding.genderToggleGroup.check(genderButtonId)
                }

                binding.buttonMale.isEnabled = false
                binding.buttonFemale.isEnabled = false
                binding.genderToggleGroup.isEnabled = false
            }
        }
    }

}