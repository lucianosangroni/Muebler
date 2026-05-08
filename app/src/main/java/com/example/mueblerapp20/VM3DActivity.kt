package com.example.mueblerapp20

import android.app.AlertDialog
import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.MotionEvent
import androidx.core.content.ContentProviderCompat.requireContext
import com.google.ar.core.HitResult
import com.google.ar.core.Plane
import com.google.ar.sceneform.AnchorNode
import com.google.ar.sceneform.assets.RenderableSource
import com.google.ar.sceneform.rendering.ModelRenderable
import com.google.ar.sceneform.ux.ArFragment
import com.google.ar.sceneform.ux.TransformableNode
import com.google.firebase.FirebaseApp
import com.google.firebase.storage.FirebaseStorage
import java.io.File

class VM3DActivity : AppCompatActivity() {

    private var arFragment: ArFragment? = null
    private var objectRenderable: ModelRenderable? = null
    var anchorNode: AnchorNode? = null

    private val storage = FirebaseStorage.getInstance()
    private val storageRef = storage.reference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_v_m3_d)

        FirebaseApp.initializeApp(this)

        val sharedPref: SharedPreferences = this.getSharedPreferences(
            "myPreferences",
            Context.MODE_PRIVATE
        )
        val nombre_modelo = sharedPref.getString("Modelo3D", "default")!!

        val armodel = File.createTempFile("Mueble","glb")
        storageRef.child("3Dmodels/").child(nombre_modelo).getFile(armodel).addOnSuccessListener {
            arFragment = supportFragmentManager.findFragmentById(R.id.sceneform_fragment) as ArFragment
            loadModel(armodel)
            arFragment!!.setOnTapArPlaneListener { hitResult: HitResult, plane: Plane?, motionEvent: MotionEvent? ->
                val anchor = hitResult.createAnchor()
                if (anchorNode == null) {
                    anchorNode = AnchorNode(anchor)
                    anchorNode?.setParent(arFragment!!.arSceneView.scene)
                    createModel()
                }
            }
        }
    }

    private fun createModel() {
        if (anchorNode != null) {
            val node = TransformableNode(arFragment!!.transformationSystem)
            node.setParent(anchorNode)
            node.renderable = objectRenderable
            node.select()
        }
    }

    private fun loadModel(armodel: File) {
        ModelRenderable.builder()
            .setSource(this,
                RenderableSource.builder().setSource(
                    this,
                    Uri.parse(armodel.path),
                    RenderableSource.SourceType.GLB)
                    .setScale(0.75f)
                    .setRecenterMode(RenderableSource.RecenterMode.ROOT)
                    .build())
            .setRegistryId(armodel.path)
            .build()
            .thenAccept { renderable: ModelRenderable ->
                objectRenderable = renderable }
            .exceptionally { throwable: Throwable? ->
                AlertDialog.Builder(this).setTitle("Error").create().show()
                return@exceptionally null
            }
    }
}