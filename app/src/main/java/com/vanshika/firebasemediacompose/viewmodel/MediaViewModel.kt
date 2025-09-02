package com.vanshika.firebasemediacompose.viewmodel

import android.content.Context
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vanshika.firebasemediacompose.repository.MediaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

//it only requests for data
class MediaViewModel : ViewModel(){
    private val _imageUri = MutableStateFlow<Uri?>(null)
    val imageUri: StateFlow<Uri?> = _imageUri
    
    private val _date = MutableStateFlow("")
    val date: StateFlow<String> = _date
    
    private val _time = MutableStateFlow("")
    val time: StateFlow<String> = _time
    
    private val repository = MediaRepository()
    
    fun setImageUri(uri: Uri?){
        _imageUri.value = uri
    }
    
    fun setDate(selectedDate: String){
        _date.value = selectedDate
    }
    
    fun setTime(selectedTime: String){
        _time.value = selectedTime
    }
    
    fun uploadMedia(context: Context){
        val uri = _imageUri.value
        val date = _date.value
        val time = _time.value
        
        if(uri != null && date.isNotEmpty() && time.isNotEmpty()){
            //it will work in background
            viewModelScope.launch { 
                try {
                    Toast.makeText(context, "Uploading......", Toast.LENGTH_SHORT).show()
                    
                    val result = repository.uploadMedia(context, uri, date, time)
                    
                    if (result){
                        Toast.makeText(context, "Upload successfully!", Toast.LENGTH_SHORT).show()
                        Log.d("FirebaseUpload", "Upload successful")
                    }else{
                        Toast.makeText(context, "Upload failed!", Toast.LENGTH_SHORT).show()
                        Log.d("FirebaseUpload", "Upload failed")
                    }
                }catch (e: Exception){
                    Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    Log.d("FirebaseUpload", "Exception: ${e.message}")
                }
            }
        }else{
            Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
        }
    }
}