package com.example.lab4.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import com.example.lab4.MyApplication
import com.example.lab4.data.Faculty
import com.example.lab4.data.Group
import com.example.lab4.data.Student
import com.example.lab4.dataBase.ListDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.UUID

class MainRepository private constructor() {

    companion object {
        private var INSTANCE: MainRepository? = null

        fun getInstance(): MainRepository {
            if (INSTANCE == null) {
                INSTANCE = MainRepository()
            }
            return INSTANCE ?: throw IllegalStateException("Репозиторий не инициализирован")
        }
    }

//    var listOfFaculty: MutableLiveData<ListOfFaculty?> = MutableLiveData()
//    var faculty: MutableLiveData<Faculty> = MutableLiveData()
//
//    fun addFaculty(faculty: Faculty) {
//        val listTmp = (listOfFaculty.value ?: ListOfFaculty()).apply {
//            items.add(faculty)
//        }
//        listOfFaculty.postValue(listTmp)
//        setCurrentFaculty(faculty)
//    }
//
//    fun updateFaculty(faculty: Faculty) {
//        val position = getFacultyPosition(faculty)
//        if (position < 0) addFaculty(faculty)
//        else {
//            val listTmp = listOfFaculty.value!!
//            listTmp.items[position] = faculty
//            listOfFaculty.postValue(listTmp)
//        }
//    }
//
//    fun deleteFaculty(faculty: Faculty) {
//        val listTmp = listOfFaculty.value!!
//        if (listTmp.items.remove(faculty)) {
//            listOfFaculty.postValue(listTmp)
//        }
//        setCurrentFaculty(0)
//    }
//
//    fun getFacultyPosition(faculty: Faculty): Int = listOfFaculty.value?.items?.indexOfFirst {
//        it.id == faculty.id
//    } ?: -1
//
//    fun getFacultyPosition() = getFacultyPosition(faculty.value ?: Faculty())
//
//    fun setCurrentFaculty(position: Int) {
//        if (listOfFaculty.value == null || position < 0 ||
//            listOfFaculty.value?.items?.size!! <= position
//        ) return
//        setCurrentFaculty(listOfFaculty.value?.items!![position])
//    }
//
//    fun setCurrentFaculty(_faculty: Faculty) {
//        faculty.postValue(_faculty)
//    }

    private val ListDB by lazy {
        OfflineDBRepository(
            ListDatabase.getDatabase(MyApplication.context).listDAO()
        )
    }

    private val myCoroutineScope = CoroutineScope(Dispatchers.IO)

    fun onDestroy() {
        myCoroutineScope.cancel()
    }

    val groupStudents
        get() = listOfStudent.value
            ?.filter { it.groupID == group.value?.id }
            ?.sortedBy { it.shortName }
            ?: listOf()

    fun getGroupStudents(groupID: UUID) =
        listOfStudent.value
            ?.filter { it.groupID == groupID }
            ?.sortedBy { it.shortName }
            ?: listOf()

    val facultyGroups
        get() = listOfGroup.value
            ?.filter { it.facultyID == faculty.value?.id }
            ?: listOf()

    fun getFacultyGroups(facultyID: UUID) =
        listOfGroup.value
            ?.filter { it.facultyID == facultyID }
            ?: listOf()

    var faculty: MutableLiveData<Faculty> = MutableLiveData()
    var group: MutableLiveData<Group> = MutableLiveData()
    var student: MutableLiveData<Student> = MutableLiveData()

    val listOfFaculty: LiveData<List<Faculty>> =
        ListDB.getFaculty().asLiveData()

    fun addFaculty(faculty: Faculty) {
        myCoroutineScope.launch {
            ListDB.insertFaculty(faculty)
            setCurrentFaculty(faculty)
        }
    }

    fun updateFaculty(faculty: Faculty) {
        myCoroutineScope.launch {
            ListDB.updateFaculty(faculty)
            setCurrentFaculty(faculty)
        }
    }

    fun deleteFaculty(faculty: Faculty) {
        myCoroutineScope.launch {
            ListDB.deleteFaculty(faculty)

            this@MainRepository.faculty.postValue(
                listOfFaculty.value?.firstOrNull {
                    it.id != faculty.id
                }
            )
        }
    }

    val listOfGroup: LiveData<List<Group>> =
        ListDB.getAllGroups().asLiveData()

    fun addGroup(group: Group) {
        myCoroutineScope.launch {
            ListDB.insertGroup(group)
            setCurrentGroup(group)
        }
    }

    fun updateGroup(group: Group) {
        addGroup(group)
    }

    fun deleteGroup(group: Group) {
        myCoroutineScope.launch {
            ListDB.deleteGroup(group)

            this@MainRepository.group.postValue(
                listOfGroup.value?.firstOrNull {
                    it.id != group.id
                }
            )
        }
    }

    var listOfStudent: LiveData<List<Student>> =
        ListDB.getAllStudents().asLiveData()

    fun addStudent(student: Student) {
        myCoroutineScope.launch {
            ListDB.insertStudent(student)
            setCurrentStudent(student)
        }
    }

    fun updateStudent(student: Student) {
        addStudent(student)
    }

    fun deleteStudent(student: Student) {
        myCoroutineScope.launch {
            ListDB.deleteStudent(student)

            this@MainRepository.student.postValue(
                listOfStudent.value?.firstOrNull {
                    it.id != student.id
                }
            )
        }
    }

    fun getStudentPosition(student: Student): Int =
        listOfStudent.value?.indexOfFirst {
            it.id == student.id
        } ?: -1

    fun getStudentPosition() =
        getStudentPosition(student.value ?: Student())

    fun setCurrentStudent(position: Int) {
        val selectedStudent =
            listOfStudent.value?.getOrNull(position) ?: return

        setCurrentStudent(selectedStudent)
    }

    fun setCurrentStudent(_student: Student) {
        student.postValue(_student)
    }

    fun getFacultyPosition(faculty: Faculty): Int =
        listOfFaculty.value?.indexOfFirst {
            it.id == faculty.id
        } ?: -1

    fun getFacultyPosition() =
        getFacultyPosition(faculty.value ?: Faculty())

    fun setCurrentFaculty(position: Int) {
        val selectedFaculty =
            listOfFaculty.value?.getOrNull(position) ?: return

        setCurrentFaculty(selectedFaculty)
    }

    fun setCurrentFaculty(_faculty: Faculty) {
        faculty.postValue(_faculty)
    }

    fun getGroupPosition(group: Group): Int =
        listOfGroup.value?.indexOfFirst {
            it.id == group.id
        } ?: -1

    fun getGroupPosition() =
        getGroupPosition(group.value ?: Group())

    fun setCurrentGroup(position: Int) {
        val selectedGroup =
            listOfGroup.value?.getOrNull(position) ?: return

        setCurrentGroup(selectedGroup)
    }

    fun setCurrentGroup(_group: Group) {
        group.postValue(_group)
    }
}