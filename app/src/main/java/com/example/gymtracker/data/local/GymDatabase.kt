package com.example.gymtracker.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.gymtracker.data.local.converter.GymConverters
import com.example.gymtracker.data.local.dao.ExerciseDao
import com.example.gymtracker.data.local.dao.RoutineDao
import com.example.gymtracker.data.local.dao.TrainingDayDao
import com.example.gymtracker.data.local.dao.WorkoutSessionDao
import com.example.gymtracker.data.local.dao.WorkoutSetDao
import com.example.gymtracker.data.local.entity.ExerciseEntity
import com.example.gymtracker.data.local.entity.RoutineEntity
import com.example.gymtracker.data.local.entity.TrainingDayEntity
import com.example.gymtracker.data.local.entity.WorkoutSessionEntity
import com.example.gymtracker.data.local.entity.WorkoutSetEntity

/**
 * Base de datos local (offline-first).
 *
 * Los esquemas se exportan a `app/schemas` para poder revisar y probar las
 * migraciones cuando suba la versión.
 */
@Database(
    entities = [
        RoutineEntity::class,
        TrainingDayEntity::class,
        ExerciseEntity::class,
        WorkoutSessionEntity::class,
        WorkoutSetEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
@TypeConverters(GymConverters::class)
abstract class GymDatabase : RoomDatabase() {

    abstract fun routineDao(): RoutineDao

    abstract fun trainingDayDao(): TrainingDayDao

    abstract fun exerciseDao(): ExerciseDao

    abstract fun workoutSessionDao(): WorkoutSessionDao

    abstract fun workoutSetDao(): WorkoutSetDao

    companion object {
        private const val DATABASE_NAME = "gymtracker.db"

        /**
         * v1 -> v2: RPE objetivo/registrado y modo de repeticiones. La columna
         * `muscleGroup` sigue siendo TEXT y ahora guarda una lista separada por
         * comas, así que no necesita cambios de esquema.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE exercises ADD COLUMN repMode TEXT NOT NULL DEFAULT 'RANGE'")
                db.execSQL("ALTER TABLE exercises ADD COLUMN targetRpe REAL")
                db.execSQL("ALTER TABLE workout_sets ADD COLUMN rpe REAL")
            }
        }

        @Volatile
        private var instance: GymDatabase? = null

        /** Instancia única; Room ya maneja su propio pool de conexiones. */
        fun getInstance(context: Context): GymDatabase =
            instance ?: synchronized(this) {
                instance ?: build(context).also { instance = it }
            }

        private fun build(context: Context): GymDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                GymDatabase::class.java,
                DATABASE_NAME,
            )
                .addMigrations(MIGRATION_1_2)
                .build()
    }
}
