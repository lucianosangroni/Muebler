package com.example.mueblerapp20.fragmentsLogin

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.navigation.findNavController
import com.example.mueblerapp20.R
import com.example.mueblerapp20.classes.Usuario
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import java.util.*
import kotlin.collections.ArrayList

class PantallaNumeroTelefonico : Fragment() {

    private lateinit var v : View

    private lateinit var tv: TextView
    private lateinit var et_numTelefonico: EditText
    private lateinit var btn_registrarse : Button

    private lateinit var numTelefonico: String

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        v = inflater.inflate(R.layout.fragment_pantalla_numero_telefonico, container, false)

        tv = v.findViewById(R.id.textView)
        et_numTelefonico = v.findViewById(R.id.et_numTelefonico)
        btn_registrarse = v.findViewById(R.id.btn_registrarse)

        return v
    }

    override fun onStart() {
        super.onStart()

        tv.text = "Es necesario que introduzca su numero de telefono para poder establecer la comunacion entre compradores y vendedores via WhatsApp." + System.getProperty ("line.separator") + "El numero debe ser ingresado de la forma del siguiente ejemplo: 5491187654321"

        FirebaseApp.initializeApp(requireContext())
        auth = FirebaseAuth.getInstance()
        db = Firebase.firestore

        btn_registrarse.setOnClickListener{

            if (et_numTelefonico.text.isNotEmpty()) {
                var email = PantallaNumeroTelefonicoArgs.fromBundle(requireArguments()).email
                var nombre = PantallaNumeroTelefonicoArgs.fromBundle(requireArguments()).nombre
                var contrasena = PantallaNumeroTelefonicoArgs.fromBundle(requireArguments()).contrasena
                numTelefonico = et_numTelefonico.text.toString()

                if (numTelefonico.length == 13) {
                    auth.createUserWithEmailAndPassword(email, contrasena)
                        .addOnCompleteListener { task ->
                            if (task.isSuccessful){
                                var usuario = Usuario("https://firebasestorage.googleapis.com/v0/b/muebler-app.appspot.com/o/foto%20de%20perfil%20predeterminada.png?alt=media&token=a06b291c-ef6b-4735-8f41-86e9e6c247e7",nombre,"Añada una descripcion de su negocio",email,numTelefonico.toLong(),ArrayList(),ArrayList(),ArrayList())
                                db.collection("usuarios").document(usuario.email).set(usuario)

                                val toScreenLogin = PantallaNumeroTelefonicoDirections.actionPantallaNumeroTelefonicoToPantallaLogin()
                                v.findNavController().navigate(toScreenLogin)
                            }
                            else {
                                Snackbar.make(v,"Hubo un error al crear el usuario",Snackbar.LENGTH_SHORT).show()
                            }
                        }
                }
                else {
                    Snackbar.make(v, "Ingrese un numero telefonico valido", Snackbar.LENGTH_SHORT).show()
                }
            }
            else {
                Snackbar.make(v, "Rellene los campos", Snackbar.LENGTH_SHORT).show()
            }
        }
    }
}