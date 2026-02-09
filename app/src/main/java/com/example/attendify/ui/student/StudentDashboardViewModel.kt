package com.example.attendify.ui.student

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.attendify.data.model.Student
import com.example.attendify.data.model.Subject

import com.example.attendify.data.repository.AuthRepository
import com.example.attendify.data.repository.FirestoreRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import javax.inject.Inject


import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.lang.reflect.Type
import dagger.hilt.android.qualifiers.ApplicationContext

@HiltViewModel
class StudentDashboardViewModel @Inject constructor(
    val authRepo: AuthRepository,
    private val firestoreRepo: FirestoreRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {
    private val gson = Gson()
    private val prefs = context.getSharedPreferences("student_dashboard_cache", Context.MODE_PRIVATE)

    private val _student = mutableStateOf<Student?>(null)
    val student = _student

    private val _subjects = mutableStateOf<List<Subject>>(emptyList())
    val subjects = _subjects

    private val _subjectAttendancePairs = mutableStateOf<List<Pair<Subject, Int>>>(emptyList())
    val subjectAttendancePairs = _subjectAttendancePairs

    private val _presentDates = MutableStateFlow<List<String>>(emptyList())
    val presentDates: StateFlow<List<String>> = _presentDates

    private val _absentDates = MutableStateFlow<List<String>>(emptyList())
    val absentDates: StateFlow<List<String>> = _absentDates

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading



    init {
        loadCache()
        fetchStudentData()
    }

    private fun loadCache() {
        try {
            val studentJson = prefs.getString("cached_student", null)
            if (studentJson != null) {
                _student.value = gson.fromJson(studentJson, Student::class.java)
            }

            val pairsJson = prefs.getString("cached_subjects_attendance", null)
            if (pairsJson != null) {
                val wrappedArray: Array<PairWrapper>? = gson.fromJson(pairsJson, Array<PairWrapper>::class.java)
                if (wrappedArray != null) {
                    val mappedList: List<Pair<Subject, Int>> = wrappedArray.map { w: PairWrapper -> 
                        Pair<Subject, Int>(w.subject, w.attendance) 
                    }
                    _subjectAttendancePairs.value = mappedList
                }
            }
        } catch (e: Exception) {
            Log.e("StudentDashboardVM", "Failed to load cache", e)
        }
    }

    private fun saveCache() {
        try {
            val studentJson = gson.toJson(_student.value)
            val wrappedList = _subjectAttendancePairs.value.map { PairWrapper(it.first, it.second) }
            val pairsJson = gson.toJson(wrappedList)

            prefs.edit().apply {
                putString("cached_student", studentJson)
                putString("cached_subjects_attendance", pairsJson)
                apply()
            }
        } catch (e: Exception) {
            Log.e("StudentDashboardVM", "Failed to save cache", e)
        }
    }

    // Helper class for Pair serialization
    private data class PairWrapper(val subject: Subject, val attendance: Int) {
        fun toPair() = Pair(subject, attendance)
    }

    fun fetchStudentData() {
        val userId = authRepo.getCurrentUser()?.uid
        Log.d("StudentDashboardVM", "UserID: $userId")
        if (userId == null) return
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val studentData = firestoreRepo.getStudentDetails(userId)
                _student.value = studentData
                fetchSubjectsForStudent(studentData)
                saveCache()
            } catch (e: Exception) {
                e.printStackTrace()
            }
            finally {
                _isLoading.value = false  // Done refreshing
            }
        }
    }

    private suspend fun fetchSubjectsForStudent(student: Student) {
        try {
            val subjectsData = firestoreRepo.getSubjectsByBranchAndSemester(student.branch, student.semester)
            _subjects.value = subjectsData

            val attendanceList = subjectsData.map { subject ->
                val percentages = firestoreRepo.getAttendancePercentages(
                    subjectName = subject.subjectName,
                    branch = student.branch ,
                    semester = student.semester
                )
                val percentage = percentages[student.email] ?: 0
                subject to percentage
            }
            _subjectAttendancePairs.value = attendanceList
            saveCache()

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private val _attendanceMap = mutableStateOf<Map<String, Int>>(emptyMap())
    val attendanceMap = _attendanceMap

    private val _totalClasses = mutableStateOf(0)
    val totalClasses = _totalClasses

    private val _attendedClasses = mutableStateOf(0)
    val attendedClasses = _attendedClasses


    private var _lastSubjectName: String? = null

    fun fetchAttendanceForSubject(
        subjectName: String,
        branch: String,
        semester: String
    ) {
        viewModelScope.launch {
            try {
                val studentEmail = _student.value?.email ?: return@launch
                
                // If switching subjects, clear current states immediately
                if (_lastSubjectName != subjectName) {
                    _attendanceMap.value = emptyMap()
                    _totalClasses.value = 0
                    _attendedClasses.value = 0
                    _presentDates.value = emptyList()
                    _absentDates.value = emptyList()
                }
                _lastSubjectName = subjectName

                Log.d("StudentVM", "Subscribing to attendance flow for subjectName=$subjectName, studentEmail=$studentEmail")

                _isLoading.value = true
                firestoreRepo.getAttendanceLifeUpdates(
                    subjectName = subjectName,
                    branch = branch,
                    semester = semester,
                    studentEmail = studentEmail
                ).collect { attendanceRecords ->
                    Log.d("StudentVM", "Received ${attendanceRecords.size} attendance records via flow")
                    _attendanceMap.value = attendanceRecords

                    _totalClasses.value = attendanceRecords.size
                    _attendedClasses.value = attendanceRecords.values.count { it == 1 }

                    val present = mutableListOf<String>()
                    val absent = mutableListOf<String>()
                    attendanceRecords.forEach { (date, status) ->
                        if (status == 1) present.add(date)
                        else absent.add(date)
                    }

                    _presentDates.value = present
                    _absentDates.value = absent
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                Log.e("StudentVM", "Failed to subscribe to attendance updates", e)
                _isLoading.value = false
            }
        }
    }









    fun getAttendancePercentage(): Int {
        return if (_totalClasses.value > 0) {
            (_attendedClasses.value * 100) / _totalClasses.value
        } else {
            0
        }
    }






    fun signOut() {
        viewModelScope.launch {
            try {
                authRepo.signOut()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}