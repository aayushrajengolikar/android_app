package com.example.blinkit_clone.viewmodels
import android.app.Activity
import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.blinkit_clone.Utils
import com.example.blinkit_clone.models.Users
import com.google.firebase.FirebaseException
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import java.util.concurrent.TimeUnit
import kotlin.coroutines.coroutineContext


class AuthViewModel : ViewModel(){
    private val _verificationId= MutableStateFlow<String?>(null)
    private val _otpSent=MutableStateFlow(false)
    val otpSent=_otpSent
    private val _isSignedInSuccessfully=MutableStateFlow(false)
    val isSignedInSuccessfully=_isSignedInSuccessfully
    private val _isACurrentUser= MutableStateFlow(false)
    val isACurrentUser=_isACurrentUser
    init {
        Utils.getAuthInstance().currentUser?.let {
            _isACurrentUser.value=true
        }
    }
    fun sendOTP(userNumber:String,activity: Activity){
        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

            override fun onVerificationCompleted(credential: PhoneAuthCredential) {

            }

            override fun onVerificationFailed(e: FirebaseException) {
                _otpSent.value = false
                Log.e("AuthViewModel", "Verification failed: ${e.message}", e)
            }


            override fun onCodeSent(
                verificationId: String,
                token: PhoneAuthProvider.ForceResendingToken,
            ) {
                _verificationId.value=verificationId
                _otpSent.value=true

            }
        }
        val options = PhoneAuthOptions.newBuilder(Utils.getAuthInstance())
            .setPhoneNumber("+91$userNumber") // Phone number to verify
            .setTimeout(60L, TimeUnit.SECONDS) // Timeout and unit
            .setActivity(activity) // Activity (for callback binding)
            .setCallbacks(callbacks) // OnVerificationStateChangedCallbacks
            .build()
        PhoneAuthProvider.verifyPhoneNumber(options)

    }
    fun signInWithPhoneAuthCredential(otp: String, userNumber: String, user: Users) {
        val credential = PhoneAuthProvider.getCredential(_verificationId.value.toString(), otp)
        Utils.getAuthInstance().signInWithCredential(credential)
            .addOnCompleteListener() { task ->
                if (task.isSuccessful) {
                    FirebaseDatabase.getInstance().getReference("AllUsers").child("Users").child(user.uid!!).setValue(user)
                    _isSignedInSuccessfully.value=true
                } else {

                }
            }
    }
}

private fun Any.signInWithCredential(credential: PhoneAuthCredential) {}
