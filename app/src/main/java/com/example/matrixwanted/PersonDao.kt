package com.example.matrixwanted

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PersonDao {
    @Query("SELECT * FROM persons ORDER BY position ASC")
    fun getAll(): Flow<List<Person>>

    @Query("SELECT * FROM persons ORDER BY name ASC")
    fun getAllSorted(): Flow<List<Person>>

    @Insert
    suspend fun insert(person: Person)

    @Update
    suspend fun update(person: Person)

    @Delete
    suspend fun delete(person: Person)

    @Query("SELECT * FROM persons WHERE id = :id")
    fun getById(id: Int): Flow<Person>

    @Query("SELECT * FROM persons WHERE id = :id")
    suspend fun getPersonById(id: Int): Person?
}