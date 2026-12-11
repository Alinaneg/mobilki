package com.example.lab4.dataBase

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.lab4.data.Faculty
import com.example.lab4.data.Group
import com.example.lab4.data.Student
import kotlinx.coroutines.flow.Flow
import java.util.UUID

// Data Access Object

@Dao
interface ListDAO {
    @Query("SELECT * FROM `Faculty` ORDER BY faculty_name")
    fun getFaculty(): Flow<List<Faculty>>

    @Insert(entity = Faculty::class, onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFaculty(faculty: Faculty)

    @Update(entity = Faculty::class)
    suspend fun updateFaculty(faculty: Faculty)

    @Insert(entity = Faculty::class, onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllFaculty(facultyList: List<Faculty>)

    @Delete(entity = Faculty::class)
    suspend fun deleteFaculty(faculty: Faculty)

    @Query("DELETE FROM `Faculty`")
    suspend fun deleteAllFaculty()

    @Query("SELECT * FROM `groups`")
    fun getAllGroups(): Flow<List<Group>>

    @Query("SELECT * FROM `groups` WHERE faculty_id = :facultyID")
    fun getFacultyGroups(facultyID: UUID): Flow<List<Group>>

    @Insert(entity = Group::class, onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroup(group: Group)

    @Delete(entity = Group::class)
    suspend fun deleteGroup(group: Group)

    @Query("DELETE FROM `groups`")
    suspend fun deleteAllGroups()

    @Query("SELECT * FROM `students`")
    fun getAllStudents(): Flow<List<Student>>

    @Query("SELECT * FROM `students` WHERE group_id = :groupID")
    fun getGroupStudents(groupID: UUID): Flow<List<Student>>

    @Insert(entity = Student::class, onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: Student)

    @Delete(entity = Student::class)
    suspend fun deleteStudent(student: Student)

    @Query("DELETE FROM `students`")
    suspend fun deleteAllStudents()
}