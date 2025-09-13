package com.example.myapps.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapps.data.database.DatabaseProvider
import com.example.myapps.data.entity.BahanEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class BahanViewModel : ViewModel(){
    private val _bahanList = MutableStateFlow<List<BahanEntity>>(emptyList())
    val bahanList: StateFlow<List<BahanEntity>> = _bahanList

    fun loadData(){
        viewModelScope.launch {
            val dao = DatabaseProvider.db.bahanDao()
            _bahanList.value = dao.getAll()
        }
    }
}