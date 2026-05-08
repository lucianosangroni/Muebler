package com.example.mueblerapp20.fragmentsLogin

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.navigation.findNavController
import com.example.mueblerapp20.MainActivity
import com.example.mueblerapp20.R
import com.example.mueblerapp20.classes.Usuario
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

class PantallaCrearCuentaGoogle : Fragment() {

    private lateinit var v : View

    private lateinit var tv: TextView
    private lateinit var et_nombre: EditText
    private lateinit var et_numTelefonico: EditText
    private lateinit var btn_registrarse : Button

    private lateinit var numTelefonico: String
    private lateinit var nombre: String

    private lateinit var auth: FirebaseAuth
    private val db = Firebase.firestore

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        v = inflater.inflate(R.layout.fragment_pantalla_crear_cuenta_google, container, false)

        tv = v.findViewById(R.id.textView)

        et_nombre = v.findViewById(R.id.et_nombre_google)
        et_numTelefonico = v.findViewById(R.id.et_numTelefonico)
        btn_registrarse = v.findViewById(R.id.btn_registrarse)

        auth = FirebaseAuth.getInstance()

        return v
    }

    override fun onStart() {
        super.onStart()

        tv.text = "Es necesario que introduzca su numero de telefono para poder establecer la comunacion entre compradores y vendedores via WhatsApp." + System.getProperty ("line.separator") + "El numero debe ser ingresado de la forma del siguiente ejemplo: 5491187654321"

        btn_registrarse.setOnClickListener{

            if (et_numTelefonico.text.isNotEmpty() && et_nombre.text.isNotEmpty()) {
                if (et_numTelefonico.length() == 13) {
                    nombre = et_nombre.text.toString()
                    numTelefonico = et_numTelefonico.text.toString()

                    var usuario = Usuario("https://firebasestorage.googleapis.com/v0/b/muebler-app.appspot.com/o/foto%20de%20perfil%20predeterminada.png?alt=media&token=a06b291c-ef6b-4735-8f41-86e9e6c247e7",nombre,"Añada una descripcion de su negocio",auth.currentUser?.email,numTelefonico.toLong(),ArrayList(),ArrayList(),ArrayList())
                    db.collection("usuarios").document(usuario.email).set(usuario)

                    val sharedPref: SharedPreferences = requireContext().getSharedPreferences("myPreferences", Context.MODE_PRIVATE)
                    val editor = sharedPref.edit()
                    editor.putString("USERID", auth.currentUser?.email)
                    editor.putString("Permiso", "Usuario")
                    editor.apply()

                    val toMain = Intent(this.activity, MainActivity::class.java)
                    startActivity(toMain)
                }
                else
                {
                    Snackbar.make(v, "Ingrese un numero de telefono valido", Snackbar.LENGTH_SHORT).show()
                }
            }
            else {
                Snackbar.make(v, "Rellene los campos", Snackbar.LENGTH_SHORT).show()
            }
        }
    }
}