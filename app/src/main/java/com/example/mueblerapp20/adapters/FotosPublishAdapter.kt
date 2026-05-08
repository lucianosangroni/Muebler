package com.example.mueblerapp20.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.mueblerapp20.R

class FotosPublishAdapter (private var fotosList : MutableList<String>, var context : Context) : RecyclerView.Adapter<FotosPublishAdapter.FotosHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FotosHolder {
        val view =  LayoutInflater.from(parent.context).inflate(R.layout.item_fotos_publish,parent,false)
        return (FotosHolder(
            view
        ))
    }

    override fun getItemCount(): Int {
        return fotosList.size
    }

    fun setData(newData: ArrayList<String>) {
        this.fotosList = newData
        this.notifyDataSetChanged()
    }

    override fun onBindViewHolder(holder: FotosHolder, position: Int) {
        Glide
            .with(context)
            .load(fotosList[position])
            .centerInside()
            .into(holder.getImageView())
    }

    class FotosHolder (v: View) : RecyclerView.ViewHolder(v){

        private var view : View = v

        fun getImageView () : ImageView {
            return view.findViewById(R.id.urlFotoPublish)
        }
    }
}