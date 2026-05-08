package com.example.mueblerapp20.adapters

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.mueblerapp20.R
import com.example.mueblerapp20.classes.Mueble
import com.google.android.material.snackbar.Snackbar

class MuebleFavoritoListAdapter (private var muebleList : MutableList<Mueble>,  var context : Context ,val onItemClick : (Int) -> Unit, val onButtonClick : (Int) -> Unit) : RecyclerView.Adapter<MuebleFavoritoListAdapter.MuebleHolder>()  {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MuebleHolder {
        val view =  LayoutInflater.from(parent.context).inflate(R.layout.item_mueble2,parent,false)
        return (MuebleHolder(
            view
        ))
    }

    override fun getItemCount(): Int {
        return muebleList.size
    }

    fun setData(newData: ArrayList<Mueble>) {
        this.muebleList = newData
        this.notifyDataSetChanged()
    }

    override fun onBindViewHolder(holder: MuebleHolder, position: Int) {
        holder.setName(muebleList[position].nombre)
        holder.setPrice(muebleList[position].precio)
        holder.getCardLayout().setOnClickListener {
            onItemClick(position)
        }
        holder.getDeleteButton().setOnClickListener {
            onButtonClick(position)
        }

        Glide
            .with(context)
            .load(muebleList[position].listaDeFotos[0])
            .centerInside()
            .into(holder.getImageView())
    }

    class MuebleHolder (v: View) : RecyclerView.ViewHolder(v){

        private var view : View = v

        fun setName(name : String) {
            val txt : TextView = view.findViewById(R.id.text_name)
            txt.text = name
        }

        fun setPrice(price : Double) {
            val txt : TextView = view.findViewById(R.id.text_price)
            txt.text = "$$price"
        }

        fun getCardLayout ():CardView{
            return view.findViewById(R.id.card_package_item)
        }

        fun getDeleteButton (): Button {
            return view.findViewById(R.id.button_delete)
        }

        fun getImageView () : ImageView {
            return view.findViewById(R.id.urlPhotoFavoritos)
        }
    }
}