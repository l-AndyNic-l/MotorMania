package com.example.motormania.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.guia_22.data.local.UsuarioDao
import com.example.guia_22.data.local.UsuarioEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UsuarioEntity::class,
        ProductoEntity::class,
        VentaEntity::class,
        ReposicionEntity::class,
        ConsumoEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDataBase : RoomDatabase() {

    abstract fun usuarioDao(): UsuarioDao
    abstract fun productoDao(): ProductoDao
    abstract fun ventaDao(): VentaDao
    abstract fun reposicionDao(): ReposicionDao
    abstract fun consumoDao(): ConsumoDao

    companion object {
        @Volatile
        private var INSTANCE: AppDataBase? = null

        fun getDataBase(context: Context): AppDataBase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDataBase::class.java,
                    "motormania_database"
                )
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)

                            INSTANCE?.let { database ->
                                CoroutineScope(Dispatchers.IO).launch {
                                    database.usuarioDao().insertar(
                                        UsuarioEntity(
                                            nombre = "Admin",
                                            apellido = "MotorMania",
                                            nickname = "admin",
                                            fechaNacimiento = "01/01/1990",
                                            correo = "admin@motormania.com",
                                            clave = "admin123",
                                            direccion = "Casa central",
                                            promociones = "NO",
                                            tipo_usuario = "ADMIN"
                                        )
                                    )
                                }
                            }
                        }
                    })
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}