package com.example.mueblerapp20.fragmentsPublish

import android.Manifest
import android.app.AlertDialog
import android.app.ProgressDialog
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Environment
import android.os.Environment.DIRECTORY_DOWNLOADS
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.net.toUri
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.mueblerapp20.MainActivity
import com.example.mueblerapp20.R
import com.example.mueblerapp20.adapters.FotosPublishAdapter
import com.example.mueblerapp20.classes.Calificacion
import com.example.mueblerapp20.classes.Mueble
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
import java.io.File
import java.util.*
import kotlin.collections.ArrayList
import kotlin.properties.Delegates

class PantallaPublicar : Fragment() {

    private lateinit var v: View

    private var userPref: String = ""
    private var editarPref: Boolean = false
    private var mueble_seleccionadoPref: String = ""

    private lateinit var imgMueble: ImageView
    private lateinit var btn_add_img: Button
    private lateinit var btn_eliminar_img: Button
    private lateinit var btn_modelo3d: Button
    private lateinit var et_nombre: EditText
    private lateinit var et_precio: EditText
    private lateinit var et_descripcion: EditText
    private lateinit var switch_envio: Switch
    private lateinit var et_costo_envio: EditText
    private lateinit var btn_crear_publicacion: Button

    private lateinit var progressDialog: ProgressDialog

    private var costo_envio by Delegates.notNull<Double>()
    private var listaDeFotos: MutableList<String> = ArrayList()
    private var nombre3d: String = ""

    private var first_foto: Boolean = true

    private lateinit var recFotos: RecyclerView

    private lateinit var linearLayoutManager: LinearLayoutManager
    private lateinit var fotosPublishAdapter: FotosPublishAdapter

    private val db = Firebase.firestore
    private val storage = FirebaseStorage.getInstance()
    private val storageRef = storage.reference

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        v = inflater.inflate(R.layout.fragment_pantalla_publicar, container, false)

        imgMueble = v.findViewById(R.id.imgMueble)
        recFotos = v.findViewById(R.id.rec_fotos_publish)
        btn_add_img = v.findViewById(R.id.btn_add_img)
        btn_eliminar_img = v.findViewById(R.id.btn_eliminar_img)
        btn_modelo3d = v.findViewById(R.id.btn_modelo3d)
        et_nombre = v.findViewById(R.id.et_nombre_publicar)
        et_precio = v.findViewById(R.id.et_precio_publicar)
        et_descripcion = v.findViewById(R.id.et_descripcion_publicar)
        switch_envio = v.findViewById(R.id.switch_envio)
        et_costo_envio = v.findViewById(R.id.et_costo_envio_publicar)
        btn_crear_publicacion = v.findViewById(R.id.btn_crear_publicacion)

        progressDialog = ProgressDialog(requireContext())

        imgMueble.visibility = View.GONE

        return v
    }

    override fun onStart() {
        super.onStart()

        val parentJob = Job()
        val fbScope = CoroutineScope(Dispatchers.Main + parentJob)

        val sharedPref: SharedPreferences = requireContext().getSharedPreferences("myPreferences", Context.MODE_PRIVATE)
        userPref = sharedPref.getString("USERID", "default")!!
        editarPref = sharedPref.getBoolean("ArticuloDelVendedor", false)

        btn_add_img.setOnClickListener() {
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
                        if (first_foto) {
                            imgMueble.visibility = View.VISIBLE
                            Glide.with(v)
                                .load(uri)
                                .centerCrop()
                                .into(imgMueble)
                            first_foto = false
                        }
                        listaDeFotos.add(uri.toString())
                        fillRecycler()
                    }
            }
        }

        btn_eliminar_img.setOnClickListener() {
            if (listaDeFotos.isNotEmpty()) {
                confirmDialog()
            }
        }

        btn_modelo3d.setOnClickListener() {
            tutorialDialog()
        }

        var docRefMail = db.collection("usuarios")
        docRefMail.whereEqualTo("email", userPref).get()
            .addOnSuccessListener { dataSnapshot ->
                if (dataSnapshot != null) {
                    val usuarioDataSnapshot = dataSnapshot.documents
                    var usuario = usuarioDataSnapshot[0].toObject<Usuario>()!!
                    var vendedor = usuario.email

                    if (!editarPref) {
                        btn_crear_publicacion.setOnClickListener() {
                            if (et_nombre.text.isNotEmpty() && et_precio.text.isNotEmpty() && et_descripcion.text.isNotEmpty() && listaDeFotos.isNotEmpty() && nombre3d != "") {
                                val nombre = et_nombre.text.toString()
                                val precio = et_precio.text.toString().toDouble()
                                val descripcion = et_descripcion.text.toString()

                                ActivarProgressDialog()
                                fbScope.launch {
                                    val listaDeFotosStorageSubida = subirImagenes()
                                    crearMueble(UUID.randomUUID().toString(), nombre, precio, descripcion, 0f, UUID.randomUUID().toString(), 0, usuario, vendedor, listaDeFotosStorageSubida, nombre3d,true)
                                    navigateToMain()
                                }
                            } else {
                                Snackbar.make(v, "Rellene los campos y suba el modelo 3D y al menos una imagen si aun no lo ha hecho", Snackbar.LENGTH_SHORT).show()
                            }
                        }
                    } else {
                        mueble_seleccionadoPref = sharedPref.getString("MuebleID", "default")!!

                        var docRef = db.collection("muebles")
                        docRef.whereEqualTo("id", mueble_seleccionadoPref).get()
                            .addOnSuccessListener { dataSnapshot ->
                                if (dataSnapshot != null) {
                                    var mueblesDataSnapshot = dataSnapshot.documents
                                    var mueble = mueblesDataSnapshot[0].toObject<Mueble>()!!

                                    nombre3d = mueble.modelo3d
                                    rellenarCampos(mueble)

                                    btn_crear_publicacion.setOnClickListener() {
                                        if (et_nombre.text.isNotEmpty() && et_precio.text.isNotEmpty() && et_descripcion.text.isNotEmpty() && listaDeFotos.isNotEmpty()) {
                                            val nombre = et_nombre.text.toString()
                                            val precio = et_precio.text.toString().toDouble()
                                            val descripcion = et_descripcion.text.toString()

                                            ActivarProgressDialog()
                                            fbScope.launch {
                                                val listaDeFotosStorageSubida = subirNuevasImagenes(mueble.listaDeFotos)
                                                crearMueble(mueble.id, nombre, precio, descripcion, mueble.calificacion, mueble.codigoCalificacion, mueble.cantidadCalificacion, usuario, vendedor, listaDeFotosStorageSubida, nombre3d, false)
                                                navigateToMain()
                                            }
                                        }
                                    }
                                } else {
                                    Log.d("Test", "No such document")
                                }
                            }
                            .addOnFailureListener { exception ->
                                Log.d("Test", "get failed with ", exception)
                            }
                    }
                }
            }
            .addOnFailureListener { exception ->
                Snackbar.make(v, "Ha ocurrido un error inesperado", Snackbar.LENGTH_SHORT)
                    .show()
            }
    }

    private fun confirmDialog() {
        val dialogo: AlertDialog.Builder = AlertDialog.Builder(requireContext())

        dialogo.setTitle("Importante")
        dialogo.setMessage("¿Está seguro de borrar la ultima foto?")
        dialogo.setPositiveButton("Confirmar") { dialogo, id ->
            borrarFoto()
        }
        dialogo.setNegativeButton("Cancelar") { dialogo, id ->
            Log.d("Test", "Se cancelo el borrado de la foto")
        }
        dialogo.show()
    }

    private fun borrarFoto() {
        listaDeFotos.removeLast()

        if (listaDeFotos.isEmpty()) {
            Glide.with(v)
                .load("")
                .centerCrop()
                .into(imgMueble)
            first_foto = true
        }
        fillRecycler()
    }

    private fun tutorialDialog() {
        val dialogo: AlertDialog.Builder = AlertDialog.Builder(requireContext())

        dialogo.setTitle("Tutorial")
        dialogo.setMessage("Si no sabe como subir un modelo 3D a nuestra aplicación, fijese en la publicación de Muebler en Google Play Store, donde tiene una explicación de como hacerlo.")
        dialogo.setPositiveButton("Confirmar") { dialogo, id ->
            buscarModelo()
        }
        dialogo.show()
    }

    private fun buscarModelo() {
        val filepath = Environment.getExternalStorageDirectory().path
        val files = File(filepath,DIRECTORY_DOWNLOADS).listFiles()
        var modeloEncontrado = false
        if (files != null) {
            for (file in files) {
                if (file.extension == "glb" && !modeloEncontrado)
                {
                    modeloEncontrado = true
                    subirModelo(file)
                }
            }
        }
        if (!modeloEncontrado) {
            Snackbar.make(v,"No se encontró el modelo", Snackbar.LENGTH_SHORT).show()
        }
    }

    private fun subirModelo(modelo: File) {
        val metadata = StorageMetadata.Builder()
            .setContentType("application/octet-stream")
            .build()
        val nombre = UUID.randomUUID().toString() + ".glb"
        val modelRef = storageRef.child("3Dmodels/").child(nombre)
        modelRef.putFile(modelo.toUri(), metadata)

        Snackbar.make(v, "Modelo subido con exito", Snackbar.LENGTH_SHORT).show()

        nombre3d = nombre
    }

    private fun ActivarProgressDialog() {
        progressDialog.setTitle("Creando publicacion")
        progressDialog.setMessage("Espere un momento por favor")
        progressDialog.setCancelable(false)
        progressDialog.show()
    }

    private suspend fun subirImagenes() : MutableList<String> {
        val metadata = StorageMetadata.Builder()
            .setContentType("image/jpeg")
            .build()

        var listaDeFotosStorage: MutableList<String> = ArrayList()

        for (foto in listaDeFotos) {
            val imageRefList = storageRef.child(UUID.randomUUID().toString())
            listaDeFotosStorage.add(imageRefList.putFile(foto.toUri(), metadata).await().storage.downloadUrl.await().toString())
        }

        return listaDeFotosStorage
    }

    private fun crearMueble(id: String, nombre: String, precio: Double, descripcion: String, calificacion: Float, codigoCalif: String, cantCalif: Int, usuario: Usuario, vendedor: String, listaDeFotosStorage: MutableList<String>, nombre3d: String, esNuevoMueble: Boolean) {
        if (!switch_envio.isChecked or et_costo_envio.text.isEmpty()) {
            costo_envio = 0.00
        }
        else {
            costo_envio = et_costo_envio.text.toString().toDouble()
        }
        var nuevo_mueble = Mueble(
            id,
            nombre,
            precio,
            descripcion,
            calificacion,
            codigoCalif,
            cantCalif,
            vendedor,
            switch_envio.isChecked,
            costo_envio,
            nombre3d,
            listaDeFotosStorage
        )
        db.collection("muebles").document(nuevo_mueble.id).set(nuevo_mueble)

        if (esNuevoMueble) {
            usuario.venta.add(nuevo_mueble.id)
            db.collection("usuarios").document(usuario.email).set(usuario)
        }
    }

    private fun rellenarCampos(mueble: Mueble) {
        et_nombre.setText(mueble.nombre)
        et_precio.setText(mueble.precio.toString())
        et_descripcion.setText(mueble.descripcion)
        switch_envio.setChecked(mueble.envio)
        if (mueble.envio && mueble.costoDeEnvio.toInt() != 0) {
            et_costo_envio.setText(mueble.costoDeEnvio.toString())
        }
        btn_crear_publicacion.text = "Editar producto"

        first_foto = false

        imgMueble.visibility = View.VISIBLE
        Glide.with(v)
            .load(mueble.listaDeFotos[0])
            .centerCrop()
            .into(imgMueble)

        listaDeFotos = ArrayList(mueble.listaDeFotos)
        fillRecycler()
    }

    private suspend fun subirNuevasImagenes(listaDeFotosSubidas: MutableList<String>) : MutableList<String> {
        val metadata = StorageMetadata.Builder()
            .setContentType("image/jpeg")
            .build()

        var listaDeFotosStorage: MutableList<String> = ArrayList()

        for (foto in listaDeFotos) {
            if (listaDeFotosSubidas.contains(foto)) {
                listaDeFotosStorage.add(foto)
                Log.d("Test", "1")
            }
            else {
                val imageRefList = storageRef.child(UUID.randomUUID().toString())
                listaDeFotosStorage.add(imageRefList.putFile(foto.toUri(), metadata).await().storage.downloadUrl.await().toString())
                Log.d("Test", "2")
            }
        }

        return listaDeFotosStorage
    }

    private fun fillRecycler() {
        recFotos.setHasFixedSize(true)

        linearLayoutManager = LinearLayoutManager(context)
        linearLayoutManager.orientation =
            androidx.recyclerview.widget.LinearLayoutManager.HORIZONTAL
        recFotos.layoutManager = linearLayoutManager

        fotosPublishAdapter = FotosPublishAdapter(listaDeFotos, requireContext())

        recFotos.adapter = fotosPublishAdapter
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

    private fun navigateToMain() {
        val toMain = Intent(this.activity, MainActivity::class.java)
        startActivity(toMain)
    }
}