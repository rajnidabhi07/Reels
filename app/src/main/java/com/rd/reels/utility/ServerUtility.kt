@file:Suppress("NULLABILITY_MISMATCH_BASED_ON_JAVA_ANNOTATIONS")

package com.rd.reels.utility

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import android.view.animation.AnimationUtils
import androidx.recyclerview.widget.RecyclerView
import com.rd.reels.R
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object ServerUtility {
    var viewWidth = "";
    fun showProgress(dialog: Dialog) {
        try {
            if (!dialog.isShowing) {
                dialog.setCancelable(false)
                dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
                dialog.window!!.setDimAmount(0f)
                dialog.setContentView(R.layout.preloader)
                dialog.show()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun showProgressWithLabel(dialog: Dialog) {
        try {
            if (!dialog.isShowing) {
                Log.e("TAG", "showProgressRecreateAudio: ")
                dialog.setCancelable(false)
                dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
                dialog.window!!.setDimAmount(0f)
                dialog.setContentView(R.layout.preloader_with_label)
                dialog.show()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun showProgressWithBackground(dialog: Dialog) {
        try {
            if (!dialog.isShowing) {
                Log.e("TAG", "showProgressRecreateAudio: ")
                dialog.setCancelable(false)
                dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
                dialog.window!!.setDimAmount(0f)
                dialog.setContentView(R.layout.preloader_graycolor)
                dialog.show()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun hideProgress(dialog: Dialog) {
        try {
            if (dialog != null && dialog.isShowing) {
                dialog.dismiss()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun zipFolder(sourceFolder: File, zipFile: File) {
        val zipOutputStream = ZipOutputStream(BufferedOutputStream(FileOutputStream(zipFile)))
        try {
            sourceFolder.walkTopDown()
                .filter { it.isFile }
                .forEach { file ->
                    // Get the relative path of the file to place it directly in the ZIP root
                    val relativePath = file.relativeTo(sourceFolder).path
                    val zipEntry = ZipEntry(relativePath)
                    zipOutputStream.putNextEntry(zipEntry)

                    file.inputStream().use { inputStream ->
                        inputStream.copyTo(zipOutputStream)
                    }

                    zipOutputStream.closeEntry()
                }
        } finally {
            zipOutputStream.close()
        }
    }

    fun setFontScale(context: Context, scale: Float) {
        val configuration = context.resources.configuration
        configuration.fontScale = scale // Set the desired font scale

        // Apply the configuration changes
        val metrics = context.resources.displayMetrics
        context.resources.updateConfiguration(configuration, metrics)
    }

    fun applyRecyclerViewAnimation(recyclerView: RecyclerView) {
        val animation = AnimationUtils.loadLayoutAnimation(
            recyclerView.context,
            R.anim.layout_animation_fall_down
        )
        recyclerView.layoutAnimation = animation
        recyclerView.scheduleLayoutAnimation()
    }

    fun checkInternetConnectivity(context: Context): Boolean {
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager?
        if (connectivityManager != null) {
            val network = connectivityManager.activeNetwork
            if (network != null) {
                val networkCapabilities = connectivityManager.getNetworkCapabilities(network)
                return networkCapabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
            }
        }
        return false
    }

    var sdf: SimpleDateFormat = SimpleDateFormat("EEEE")
    var d: Date = Date()
    var dayOfTheWeek: String = sdf.format(d)

}