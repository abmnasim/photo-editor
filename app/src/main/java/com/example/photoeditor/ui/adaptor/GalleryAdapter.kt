package com.example.photoeditor.ui.adaptor

import android.app.Activity
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.example.photoeditor.R
import com.example.photoeditor.utils.ImageLoader

class GalleryAdapter(val context: Context, private val items: List<Uri>, private val onClick: (Uri) -> Unit) : RecyclerView.Adapter<GalleryAdapter.ViewHolder>() {

    private val loader = ImageLoader(context)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val margin = (4 * parent.context.resources.displayMetrics.density).toInt()

//        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_image, parent, false)
        val image = ImageView(parent.context).apply {
            layoutParams = ViewGroup.MarginLayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0).apply {
                setMargins(margin, margin, margin, margin)
                height = parent.measuredWidth / 3
            }
            scaleType = ImageView.ScaleType.CENTER_CROP
        }
        return ViewHolder(image)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val uri = items[position]
        holder.image.tag = uri.toString()
        loader.loadImage(context, uri, holder.image, 600, 600)
        holder.itemView.setOnClickListener { onClick(items[position]) }
    }

    override fun getItemCount(): Int {
        return items.size
    }


    inner class ViewHolder(val image: ImageView) : RecyclerView.ViewHolder(image)
}