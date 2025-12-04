package com.example.blinkit_clone.auth

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.blinkit_clone.R
import com.example.blinkit_clone.Utils
import com.example.blinkit_clone.activity.UsersMainActivity
import com.example.blinkit_clone.databinding.FragmentOtpBinding
import com.example.blinkit_clone.models.Users
import com.example.blinkit_clone.viewmodels.AuthViewModel
import kotlinx.coroutines.launch




class OtpFragment : Fragment() {
    private val viewModel: AuthViewModel by viewModels()
    private lateinit var binding: FragmentOtpBinding
    private lateinit var userNumber: String
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View?{
        binding= FragmentOtpBinding.inflate(layoutInflater)
        getuserNumber()
        customizingEnteringOTP()
        sendOTP()
        onLoginButtonClicked()
        onBackButtonClicked()
        return binding.root

    }

    private fun onLoginButtonClicked() {
        binding.btnLogin.setOnClickListener{
            Utils.showDialog(requireContext(), "Singing you...")
            val editTexts=arrayOf(binding.et0tp1,binding.et0tp2,binding.et0tp3,binding.et0tp4,binding.et0tp5,binding.et0tp6)
            val otp=editTexts.joinToString (""){ it.text.toString()}
            if(otp.length<editTexts.size){
                Utils.showToast(requireContext(),"Please enter right otp")
            }
            else{
                editTexts.forEach { it.text?.clear();it.clearFocus()
                }
                verifyOtp(otp)
            }
        }
    }
    private fun verifyOtp(otp: String) {
        val user=
            Users(uid = Utils.gerCurrentUserId(),userPhoneNumber = userNumber, userAddress = null)
        viewModel.signInWithPhoneAuthCredential(otp,userNumber,user)
        lifecycleScope.launch {
            viewModel.isSignedInSuccessfully.collect {
                if (it){
                    Utils.hideDialog()
                    Utils.showToast(requireContext(),"Logged In......")

                    startActivity(Intent(requireActivity(), UsersMainActivity::class.java))
                    requireActivity().finish()
                }
            }
        }
    }


    private fun sendOTP() {
        Utils.showDialog(requireContext(),"Sending OTP....")
        viewModel.apply {
            sendOTP(userNumber,requireActivity())
            lifecycleScope.launch {
                otpSent.collect{
                    if(it){
                        Utils.hideDialog()
                        Utils.showToast(requireContext(),"otp sent to the number..")
                    }
                }
            }

        }

    }

    private fun onBackButtonClicked(){
        binding.tvUserNumber.setOnClickListener(){
            findNavController().navigate(R.id.action_otpFragment_to_signinFragment)

        }
    }
    private fun customizingEnteringOTP(){
        val editTexts=arrayOf(binding.et0tp1,binding.et0tp2,binding.et0tp3,binding.et0tp4,binding.et0tp5,binding.et0tp6)
        for(i in editTexts.indices){
            editTexts[i].addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {

                }

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {

                }

                override fun afterTextChanged(s: Editable?) {
                    if(s?.length==1){
                        if(i<editTexts.size-1){
                            editTexts[i+1].requestFocus()
                        }
                    }else if(s?.length==0){
                        if(i>0){
                            editTexts[i-1].requestFocus()
                        }

                    }
                }
            })
        }
    }
    private fun getuserNumber() {
        val bundle = arguments
        userNumber = bundle?.getString("number") ?: ""
        if (userNumber.isEmpty()) {
            Utils.showToast(requireContext(), "Phone number missing!")
            findNavController().popBackStack() // go back safely
            return
        }
        binding.tvUserNumber.text = userNumber
    }



}










