package com.example.mueblerapp20.fragmentsLogin

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import androidx.fragment.app.Fragment
import androidx.navigation.findNavController
import com.example.mueblerapp20.MainActivity
import com.example.mueblerapp20.R
import com.example.mueblerapp20.classes.Guest
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import java.util.*
import java.util.regex.Pattern
import kotlin.collections.ArrayList

class PantallaLogin : Fragment() {

    private lateinit var v: View

    private lateinit var et_email: EditText
    private lateinit var et_contrasena: EditText
    private lateinit var btn_cambiar_contrasena: Button
    private lateinit var btn_login: Button
    private lateinit var btn_registrarse: Button
    private lateinit var btn_login_invitado: Button
    private lateinit var btn_login_google: ImageButton

    private lateinit var email: String
    private lateinit var contrasena: String

    private lateinit var auth: FirebaseAuth
    private lateinit var db : FirebaseFirestore

    private val RC_SIGN_IN = 41

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        v = inflater.inflate(R.layout.fragment_pantalla_login, container, false)

        et_email = v.findViewById(R.id.et_email)
        et_contrasena = v.findViewById(R.id.et_contrasena)
        btn_cambiar_contrasena = v.findViewById(R.id.btn_cambiar_contrasena)
        btn_login = v.findViewById(R.id.btn_login)
        btn_registrarse = v.findViewById(R.id.btn_registrarse)
        btn_login_invitado = v.findViewById(R.id.btn_login_invitado)
        btn_login_google = v.findViewById(R.id.btn_login_google)

        return v
    }

    override fun onStart() {
        super.onStart()

        FirebaseApp.initializeApp(requireContext())
        auth = FirebaseAuth.getInstance()
        db = Firebase.firestore
        val sharedPref: SharedPreferences = requireContext().getSharedPreferences(
            "myPreferences",
            Context.MODE_PRIVATE
        )
        val editor = sharedPref.edit()
        editor.putString("Search", "noseenvioningunfiltrodebusqueda")

        autoLog()

        btn_cambiar_contrasena.setOnClickListener() {

            val toScreenCambiarContrasena = PantallaLoginDirections.actionPantallaLoginToPantallaCambiarContrasena()
            v.findNavController().navigate(toScreenCambiarContrasena)
        }

        btn_registrarse.setOnClickListener() {

            val toScreenTerminosYCond = PantallaLoginDirections.actionPantallaLoginToPantallaTerminosYCond()
            v.findNavController().navigate(toScreenTerminosYCond)
        }

        btn_login.setOnClickListener() {

            if (et_email.text.isNotEmpty() && et_contrasena.text.isNotEmpty()) {
                email = et_email.text.toString()
                contrasena = et_contrasena.text.toString()

                auth.signInWithEmailAndPassword(email, contrasena)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            editor.putString("USERID", email)
                            editor.putString("Permiso", "Usuario")
                            editor.apply()

                            val toMain = Intent(this.activity, MainActivity::class.java)
                            startActivity(toMain)
                        }
                        else {
                            Snackbar.make(v, "Usuario o contraseña incorrectos", Snackbar.LENGTH_SHORT).show()
                        }
                    }
                }
            else {
                Snackbar.make(v, "Rellene los campos", Snackbar.LENGTH_SHORT).show()
            }
        }

        btn_login_invitado.setOnClickListener() {

            Log("guest")
        }

        btn_login_google.setOnClickListener() {

            val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build()

            val signInIntent = GoogleSignIn.getClient(requireContext(), gso)
            signInIntent.signOut()

            startActivityForResult(signInIntent.signInIntent, RC_SIGN_IN)
        }
    }

    private fun autoLog()
    {
        val currentUser = auth.currentUser
        if(currentUser != null) {
            var docRefMail = db.collection("usuarios")
            docRefMail.whereEqualTo("email", auth.currentUser?.email).get()
                .addOnSuccessListener { dataSnapshot ->
                    if (dataSnapshot != null) {
                        if (dataSnapshot.isEmpty) {
                            val toCrearCuentaGoogle = PantallaLoginDirections.actionPantallaLoginToPantallaCrearCuentaGoogle()
                            v.findNavController().navigate(toCrearCuentaGoogle)
                        }
                        else {
                            Log("usuario")
                        }
                    }
                }
                .addOnFailureListener { exception ->
                    Snackbar.make(v, "Ha ocurrido un error inesperado", Snackbar.LENGTH_SHORT).show()
                }
        }
    }

    private fun Log(permiso: String)
    {
        if (permiso == "usuario")
        {
            val sharedPref: SharedPreferences = requireContext().getSharedPreferences(
                "myPreferences",
                Context.MODE_PRIVATE
            )
            val editor = sharedPref.edit()
            editor.putString("USERID", auth.currentUser?.email)
            editor.putString("Permiso", "Usuario")
            editor.apply()
        }
        else
        {
            var guest = Guest(UUID.randomUUID().toString(), ArrayList(), ArrayList())
            db.collection("guest").document(guest.idguest).set(guest)

            val sharedPref: SharedPreferences = requireContext().getSharedPreferences(
                "myPreferences",
                Context.MODE_PRIVATE
            )
            val editor = sharedPref.edit()
            editor.putString("USERID", guest.idguest)
            editor.putString("Permiso", "Invitado")
            editor.apply()
        }

        val toMain = Intent(this.activity, MainActivity::class.java)
        startActivity(toMain)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        // Result returned from launching the Intent from GoogleSignInApi.getSignInIntent(...);
        if (requestCode == RC_SIGN_IN) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            try {
                // Google Sign In was successful
                val account = task.getResult(ApiException::class.java)!!
                firebaseAuthWithGoogle(account.idToken!!)
            } catch (e: ApiException) {
                // Google Sign In failed
                Snackbar.make(v, "No se pudo iniciar sesion", Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    private fun firebaseAuthWithGoogle(idToken: String) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)

        auth.signInWithCredential(credential)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    // Sign in success
                    var docRefMail = db.collection("usuarios")
                    docRefMail.whereEqualTo("email", auth.currentUser?.email).get()
                        .addOnSuccessListener { dataSnapshot ->
                            if (dataSnapshot != null) {
                                if (dataSnapshot.isEmpty) {
                                    val toCrearCuentaGoogle = PantallaLoginDirections.actionPantallaLoginToPantallaCrearCuentaGoogle()
                                    v.findNavController().navigate(toCrearCuentaGoogle)
                                }
                                else {
                                    Log("usuario")
                                }
                            }
                        }
                        .addOnFailureListener { exception ->
                            Snackbar.make(
                                v,
                                "Ha ocurrido un error inesperado",
                                Snackbar.LENGTH_SHORT
                            ).show()
                        }
                } else {
                    // If sign in fails, display a message to the user.
                    Snackbar.make(v, "No se pudo iniciar sesion", Snackbar.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { exception ->
                Snackbar.make(v, "Ha ocurrido un error inesperado", Snackbar.LENGTH_SHORT).show()
            }
    }
}