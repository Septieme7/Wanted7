package com.example.matrixwanted

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "persons")
data class Person(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    var name: String,
    var photoPath: String = "",
    var extraPhotos: String = "",
    var description: String = "",
    var agency: String = "",
    var position: Int = 0
)