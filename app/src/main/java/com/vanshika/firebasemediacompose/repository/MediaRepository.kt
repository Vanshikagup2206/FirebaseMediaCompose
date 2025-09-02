package com.vanshika.firebasemediacompose.repository

import android.content.Context
import android.net.Uri
import android.util.Log
import com.cloudinary.Cloudinary
import com.cloudinary.utils.ObjectUtils
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.vanshika.firebasemediacompose.data.model.MediaItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class MediaRepository {
    //firestore collection that stores metadata such as imageurl, date, time
    private val firestore = Firebase.firestore.collection("media")

    // Create Cloudinary instance
    private val cloudinary = Cloudinary(
        mapOf(
            "cloud_name" to "diey61vc3",
            "api_key" to "554239114899574",
            "api_secret" to "xZlLAAnfKGUyHZuT9-I7txXPhhE"
        )
    )

    //suspend is used because this is long running operation
    //suspend will help from ui freezing becuase of that
    suspend fun uploadMedia(
        context: Context,
        uri: Uri,
        date: String,
        time: String
    ): Boolean {
        val fileName = UUID.randomUUID().toString() + ".jpg" //this will generate unique name for image

        return try {
            Log.d("UploadDebug", "URI passed to uploadMedia: $uri")

//            contentResolver.openInputStream(uri) → ths will read uri and returns input stream(binary data ka stream).
//            ?: return false → if file does not open or not supported (early exit).

            val inputStream = context.contentResolver.openInputStream(uri)
                ?: return false

            val tempFile = File.createTempFile("upload", ".jpg", context.cacheDir)
            inputStream.use { input ->
                FileOutputStream(tempFile).use { output ->
                    input.copyTo(output)
                }
            }

            // Upload to Cloudinary (suspend for coroutine)
            val uploadResult = withContext(Dispatchers.IO) {
                cloudinary.uploader().upload(
                    tempFile,
                    ObjectUtils.asMap("folder", "media_uploads")
                )
            }

            val downloadUrl = uploadResult["secure_url"] as String
            Log.d("UploadDebug", "Cloudinary URL: $downloadUrl")

            // Save only URL + details to Firestore
            val mediaItem = MediaItem(
                id = fileName,
                imageUrl = downloadUrl,
                date = date,
                time = time
            )

//            firestore.document(fileName).set(mediaItem) → it creates a document in the firestore in which we have given filename as an id
//            .await() → it remains suspend till data is not saved(coroutines + tasks integration).

            // it will save the url to firestore this is the main purpose of writing this
            firestore.document(fileName).set(mediaItem).await()
            true
        } catch (e: Exception) {
            Log.e("CloudinaryUpload", "Upload failed: ${e.message}", e)
            false
        }
    }
}