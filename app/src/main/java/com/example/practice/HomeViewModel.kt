package com.example.practice

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel

class HomeViewModel: ViewModel() {
    val visibledialog = mutableStateListOf<String>()


    fun onpermissionresult(permission: String, isgranted: Boolean){

        if(!isgranted && !visibledialog.contains(permission)){
            visibledialog.add(permission)
        }
    }

}