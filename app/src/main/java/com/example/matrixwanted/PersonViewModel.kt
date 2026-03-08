package com.example.matrixwanted

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

class PersonViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = PersonDatabase.getInstance(application).personDao()
    
    private val isSortedAlphabetically = MutableStateFlow(false)

    val personList: LiveData<List<Person>> = isSortedAlphabetically.flatMapLatest { sorted ->
        if (sorted) {
            dao.getAllSorted()
        } else {
            dao.getAll()
        }
    }.asLiveData()

    private val _triggerEasterEgg = MutableLiveData<Boolean>()
    val triggerEasterEgg: LiveData<Boolean> get() = _triggerEasterEgg
    private var clickCount = 0
    private var lastClickTime = 0L

    fun insert(person: Person) = viewModelScope.launch { 
        val currentList = personList.value ?: emptyList()
        person.position = currentList.size
        dao.insert(person) 
    }
    fun update(person: Person) = viewModelScope.launch { dao.update(person) }
    fun delete(person: Person) = viewModelScope.launch { dao.delete(person) }

    fun getPersonById(id: Int): LiveData<Person> = dao.getById(id).asLiveData()

    fun movePerson(from: Int, to: Int) = viewModelScope.launch {
        val list = personList.value?.toMutableList() ?: return@launch
        if (from !in list.indices || to !in list.indices) return@launch
        
        val item = list.removeAt(from)
        list.add(to, item)
        
        list.forEachIndexed { index, person ->
            person.position = index
            dao.update(person)
        }
    }

    fun sortAlphabetically() {
        isSortedAlphabetically.value = !isSortedAlphabetically.value
    }

    fun registerJCClick() {
        val now = System.currentTimeMillis()
        if (now - lastClickTime > 1000) clickCount = 0
        lastClickTime = now
        clickCount++
        if (clickCount >= 7) {
            _triggerEasterEgg.value = true
            clickCount = 0
        }
    }
    
    fun resetEasterEggTrigger() {
        _triggerEasterEgg.value = false
    }

    fun savePersonPhoto(personId: Int, path: String) = viewModelScope.launch {
        dao.getPersonById(personId)?.let {
            it.photoPath = path
            dao.update(it)
        }
    }

    fun addExtraPhoto(personId: Int, path: String) = viewModelScope.launch {
        dao.getPersonById(personId)?.let { person ->
            val photos = if (person.extraPhotos.isEmpty()) {
                path
            } else {
                "${person.extraPhotos},$path"
            }
            person.extraPhotos = photos
            dao.update(person)
        }
    }

    fun deleteExtraPhoto(personId: Int, path: String) = viewModelScope.launch {
        dao.getPersonById(personId)?.let { person ->
            val photos = person.extraPhotos.split(",").filter { it != path }.joinToString(",")
            person.extraPhotos = photos
            dao.update(person)
        }
    }
}