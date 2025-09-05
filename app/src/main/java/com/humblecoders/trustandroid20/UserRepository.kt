package com.humblecoders.trustandroid20


import android.os.Build
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class UserRepository (
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {

    suspend fun login(email: String, password: String): Result<Boolean> =
        try {
            auth.signInWithEmailAndPassword(email, password).await()
            Result.Success(true)
        } catch (e: Exception) {
            Result.Error(e)
        }

    suspend fun signUp(email: String, password: String, name: String, mobile: String): Result<Boolean> =
        try {
            auth.createUserWithEmailAndPassword(email, password).await()
            val userType = "User"
            val id = auth.currentUser?.uid ?: ""
            val androidId = Globalvariable.androidId
            val deviceName = Build.MANUFACTURER + " " + Build.MODEL
            val isVerified = false

            val user = User(name, email, password, mobile, userType, id, androidId, deviceName, isVerified)
            saveUserToFirestore(user)
            Result.Success(true)
        } catch (e: FirebaseAuthUserCollisionException) {
            Result.Error(Exception("Email already exists"))
        } catch (e: Exception) {
            Result.Error(e)
        }


    private suspend fun saveUserToFirestore(user: User) {
        firestore.collection("devices").document(user.email).set(user).await()
        //firestore saves data as documents within a collection.
        // For each user document we will save them in a collection called users providing their email as a
        // key rather than letting firestore generate random characters. With this email we can then manage each user better in the chatrooms.
    }
}