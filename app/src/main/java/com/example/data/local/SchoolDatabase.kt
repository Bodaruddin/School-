package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserAccountEntity::class,
        StudentEntity::class,
        TeacherEntity::class,
        FeeTypeEntity::class,
        FeePaymentEntity::class,
        ExpenseEntity::class,
        StudentAttendanceEntity::class,
        TeacherAttendanceEntity::class,
        HolidayEntity::class,
        ExamEntity::class,
        ExamSubjectEntity::class,
        ExamMarkEntity::class,
        MessageEntity::class,
        NotificationEntity::class,
        BirthdayCardEntity::class,
        BrandingEntity::class,
        AuditLogEntity::class,
        SyncOperationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SchoolDatabase : RoomDatabase() {
    abstract fun schoolDao(): SchoolDao

    companion object {
        @Volatile
        private var INSTANCE: SchoolDatabase? = null

        fun getInstance(context: Context): SchoolDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SchoolDatabase::class.java,
                    "campuspulse_school.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
