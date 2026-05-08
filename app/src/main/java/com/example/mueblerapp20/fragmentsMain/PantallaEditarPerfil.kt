package com.example.mueblerapp20.fragmentsMain

import android.Manifest
import android.app.ProgressDialog
import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.net.toUri
import androidx.fragment.app.Fragment
import androidx.navigation.findNavController
import com.bumptech.glide.Glide
import com.example.mueblerapp20.R
import com.example.mueblerapp20.classes.Usuario
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.firestore.ktx.toObject
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageMetadata
import gun0912.tedbottompicker.TedBottomPicker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class PantallaEditarPerfil : Fragment() {

    private lateinit var v: View

    private var userPref : String = ""

    private lateinit var img_foto_perfil: ImageView
    private lateinit var btn_cambiar_foto_perfil: Button
    private lateinit var et_cambiar_nombre: EditText
    private lateinit var et_cambiar_descripcion: EditText
    private lateinit var et_cambiar_numTelefonico: EditText
    private lateinit var btn_cambiar: Button

    private lateinit var progressDialog: ProgressDialog

    private lateinit var nombre: String
    private lateinit var descripcion: String
    private lateinit var numTelefonico: String
    private var imgURL: String = ""
    private var cambio_foto : Boolean = false

    private val db = Firebase.firestore
    private val storage = FirebaseStorage.getInstance()
    private val storageRef = storage.reference

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        v = inflater.inflate(R.layout.fragment_pantalla_editar_perfil, container, false)

        img_foto_perfil = v.findViewById(R.id.img_foto_perfil)
        btn_cambiar_foto_perfil = v.findViewById(R.id.btn_cambiar_foto_perfil)
        et_cambiar_nombre = v.findViewById(R.id.et_cambiar_nombre)
        et_cambiar_descripcion = v.findViewById(R.id.et_cambiar_descripcion)
        et_cambiar_numTelefonico = v.findViewById(R.id.et_cambiar_numTelefonico)
        btn_cambiar = v.findViewById(R.id.btn_cambiar)

        progressDialog = ProgressDialog(requireContext())

        return v
    }

    override fun onStart() {
        super.onStart()

        if (!checkPermissions()) {
            requestPermissions()
        }

        val parentJob = Job()
        val fbScope = CoroutineScope(Dispatchers.Main + parentJob)

        val sharedPref: SharedPreferences = requireContext().getSharedPreferences(
            "myPreferences",
            Context.MODE_PRIVATE
        )
        userPref = sharedPref.getString("USERID", "default")!!

        var docRefMail = db.collection("usuarios")
        docRefMail.whereEqualTo("email", userPref).get()
            .addOnSuccessListener { dataSnapshot ->
                if (dataSnapshot != null) {
                    var usuarioDataSnapshot = dataSnapshot.documents
                    var usuario = usuarioDataSnapshot[0].toObject<Usuario>()!!

                    Glide
                        .with(this)
                        .load(usuario.foto)
                        .centerInside()
                        .into(img_foto_perfil)

                    et_cambiar_nombre.setText(usuario.nombre)
                    et_cambiar_numTelefonico.setText(usuario.numeroTelefonico.toString())
                    et_cambiar_descripcion.setText(usuario.descripcion)

                    btn_cambiar_foto_perfil.setOnClickListener {
                        if (!checkPermissions()) {
                            requestPermissions()
                        }
                        else
                        {
                            TedBottomPicker.with(activity as AppCompatActivity)
                                .showCameraTile(false)
                                .showTitle(false)
                                .setCompleteButtonText("Done")
                                .setEmptySelectionText("No Select")
                                .show { uri ->
                                    Glide.with(v)
                                        .load(uri)
                                        .centerCrop()
                                        .into(img_foto_perfil)
                                    imgURL = uri.toString()
                                    cambio_foto = true
                                }
                        }
                    }

                    btn_cambiar.setOnClickListener {
                        if (et_cambiar_nombre.text.isNotEmpty() && et_cambiar_descripcion.text.isNotEmpty() && et_cambiar_numTelefonico.text.isNotEmpty()) {
                            nombre = et_cambiar_nombre.text.toString()
                            descripcion = et_cambiar_descripcion.text.toString()
                            numTelefonico = et_cambiar_numTelefonico.text.toString()

                            if (cambio_foto) {
                                ActivarProgressDialog()
                                val metadata = StorageMetadata.Builder()
                                    .setContentType("image/jpeg")
                                    .build()
                                val imageRef = storageRef.child(usuario.email)
                                fbScope.launch {
                                    val nuevaimgURL = imageRef.putFile(imgURL.toUri(), metadata).await().storage.downloadUrl.await().toString()
                                    crearUsuario(usuario, nuevaimgURL)
                                    DesactivarProgressDialog()
                                    cambio_foto = false
                                }
                            }
                            else {
                                crearUsuario(usuario, usuario.foto)
                            }
                            navigateToMain()
                        }
                        else {
                            Snackbar.make(v, "Rellene los campos", Snackbar.LENGTH_SHORT).show()
                        }
                    }
                }
            }
            .addOnFailureListener { exception ->
                Snackbar.make(v, "Ha ocurrido un error inesperado", Snackbar.LENGTH_SHORT).show()
            }
    }

    private fun ActivarProgressDialog() {
        progressDialog.setTitle("Editando perfil")
        progressDialog.setMessage("Espere un momento por favor")
        progressDialog.setCancelable(false)
        progressDialog.show()
    }

    private fun DesactivarProgressDialog() {
        progressDialog.dismiss()
    }

    private fun crearUsuario(usuario: Usuario, nuevaimgURL : String) {
        usuario.foto = nuevaimgURL
        usuario.nombre = nombre
        usuario.descripcion = descripcion
        usuario.numeroTelefonico = numTelefonico.toLong()
        db.collection("usuarios").document(usuario.email).set(usuario)
    }

    private fun navigateToMain() {
        val toScreenPerfil = PantallaEditarPerfilDirections.actionPantallaEditarPerfilToPantallaPerfil()
        v.findNavController().navigate(toScreenPerfil)
    }

    private fun checkPermissions(): Boolean {
        var permissionState = 0

        val permissions = arrayOf(
            Manifest.permission.INTERNET,
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.READ_EXTERNAL_STORAGE
        )

        for (perm in permissions) {
            permissionState = ActivityCompat.checkSelfPermission(requireContext(), perm)
        }
        return permissionState == PackageManager.PERMISSION_GRANTED
    }

    private fun requestPermissions() {
        val permissions = arrayOf(
            Manifest.permission.INTERNET,
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.READ_EXTERNAL_STORAGE
        )

        requestPermissions(permissions, 0)
    }
}