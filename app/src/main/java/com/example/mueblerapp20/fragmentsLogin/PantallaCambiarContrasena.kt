package com.example.mueblerapp20.fragmentsLogin

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import androidx.navigation.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mueblerapp20.R
import com.example.mueblerapp20.adapters.MuebleListAdapter
import com.example.mueblerapp20.classes.Mueble
import com.example.mueblerapp20.classes.Usuario
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.firestore.ktx.toObject
import com.google.firebase.ktx.Firebase

class PantallaCambiarContrasena : Fragment() {

    private lateinit var v : View

    private lateinit var et_email: EditText
    private lateinit var btn_cambiar_contrasena: Button

    private lateinit var email: String

    private lateinit var auth: FirebaseAuth
    private val db = Firebase.firestore

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        v = inflater.inflate(R.layout.fragment_pantalla_cambiar_contrasena, container, false)

        et_email = v.findViewById(R.id.et_email)
        btn_cambiar_contrasena = v.findViewById(R.id.btn_cambiar_contrasena)

        return v
    }

    override fun onStart() {
        super.onStart()

        FirebaseApp.initializeApp(requireContext())
        auth = FirebaseAuth.getInstance()

        btn_cambiar_contrasena.setOnClickListener{

            if (et_email.text.isNotEmpty()) {
                email = et_email.text.toString()

                var docRef = db.collection("usuarios")
                docRef.whereEqualTo("email",email).get()
                    .addOnSuccessListener { dataSnapshot ->
                        if (dataSnapshot != null) {
                            if (dataSnapshot.isEmpty) {
                                Snackbar.make(v, "Ingrese un email valido", Snackbar.LENGTH_SHORT).show()
                            }
                            else {
                                auth.setLanguageCode("es")
                                auth.sendPasswordResetEmail(email).addOnCompleteListener { task ->
                                    if (task.isSuccessful) {
                                        Snackbar.make(v, "Se ha enviado un email para el cambio de contraseña", Snackbar.LENGTH_SHORT).show()
                                    }
                                    else {
                                        Snackbar.make(v, "No se pudo enviar el email para el cambio de contraseña, intentelo nuevamente", Snackbar.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        }
                    }
                    .addOnFailureListener { exception ->
                        Snackbar.make(v, "Ha ocurrido un error inseperado", Snackbar.LENGTH_SHORT).show()
                    }
            }
            else {
                Snackbar.make(v, "Coloque su email", Snackbar.LENGTH_SHORT).show()
            }
        }
    }
}