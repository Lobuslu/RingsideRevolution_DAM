package com.example.ringsiderevolution.di

import com.example.ringsiderevolution.data.RingsideDatabase
import com.example.ringsiderevolution.data.dao.*
import com.example.ringsiderevolution.data.firebase.FirebaseAuthService
import com.example.ringsiderevolution.data.firebase.FirebaseFirestoreService
import com.example.ringsiderevolution.data.firebase.FirebaseStorageService
import com.example.ringsiderevolution.data.repository.*
import com.example.ringsiderevolution.utils.Constants
import android.content.Context
import androidx.room.Room
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Módulo de Hilt para proveer dependencias de la capa de datos
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideRingsideDatabase(
        @ApplicationContext context: Context
    ): RingsideDatabase {
        return Room.databaseBuilder(
            context,
            RingsideDatabase::class.java,
            Constants.DATABASE_NAME
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    // ===== DAOs =====

    @Provides
    @Singleton
    fun provideUserDAO(database: RingsideDatabase): UserDAO {
        return database.userDAO()
    }

    @Provides
    @Singleton
    fun provideCompanyDAO(database: RingsideDatabase): CompanyDAO {
        return database.companyDAO()
    }

    @Provides
    @Singleton
    fun provideCommentDAO(database: RingsideDatabase): CommentDAO {
        return database.commentDAO()
    }

    @Provides
    @Singleton
    fun provideEventDAO(database: RingsideDatabase): EventDAO {
        return database.eventDAO()
    }

    @Provides
    @Singleton
    fun provideWrestlerDAO(database: RingsideDatabase): WrestlerDAO {
        return database.wrestlerDAO()
    }
}

@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth {
        return FirebaseAuth.getInstance()
    }

    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore {
        return FirebaseFirestore.getInstance()
    }

    @Provides
    @Singleton
    fun provideFirebaseStorage(): FirebaseStorage {
        return FirebaseStorage.getInstance()
    }

    // ===== SERVICIOS DE FIREBASE =====

    @Provides
    @Singleton
    fun provideFirebaseAuthService(
        auth: FirebaseAuth
    ): FirebaseAuthService {
        return FirebaseAuthService(auth)
    }

    @Provides
    @Singleton
    fun provideFirebaseFirestoreService(
        firestore: FirebaseFirestore
    ): FirebaseFirestoreService {
        return FirebaseFirestoreService(firestore)
    }

    @Provides
    @Singleton
    fun provideFirebaseStorageService(
        storage: FirebaseStorage
    ): FirebaseStorageService {
        return FirebaseStorageService(storage)
    }
}

/**
 * Módulo de Hilt para proveer dependencias de Repository Pattern
 * Conecta los DAOs con Firebase Services para crear los Repositories
 */
@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    // ===== USER REPOSITORY =====
    @Provides
    @Singleton
    fun provideUserRepository(
        userDAO: UserDAO,
        authService: FirebaseAuthService,
        firestoreService: FirebaseFirestoreService
    ): UserRepository {
        return UserRepository(userDAO, authService, firestoreService)
    }

    // ===== STORAGE REPOSITORY =====
    @Provides
    @Singleton
    fun provideStorageRepository(
        storageService: FirebaseStorageService
    ): StorageRepository {
        return StorageRepository(storageService)
    }

    // ===== COMPANY REPOSITORY =====
    @Provides
    @Singleton
    fun provideCompanyRepository(
        companyDAO: CompanyDAO,
        firestoreService: FirebaseFirestoreService
    ): CompanyRepository {
        return CompanyRepository(companyDAO, firestoreService)
    }

    // ===== EVENT REPOSITORY  =====
    @Provides
    @Singleton
    fun provideEventRepository(
        eventDAO: EventDAO,
        firestoreService: FirebaseFirestoreService
    ): EventRepository {
        return EventRepository(eventDAO, firestoreService)
    }

    // ===== WRESTLER REPOSITORY =====
    @Provides
    @Singleton
    fun provideWrestlerRepository(
        wrestlerDAO: WrestlerDAO,
        firestoreService: FirebaseFirestoreService
    ): WrestlerRepository {
        return WrestlerRepository(wrestlerDAO, firestoreService)
    }

    // ===== COMMENT REPOSITORY =====
    @Provides
    @Singleton
    fun provideCommentRepository(
        commentDAO: CommentDAO,
        firestoreService: FirebaseFirestoreService
    ): CommentRepository {
        return CommentRepository(commentDAO, firestoreService)
    }
}

/**
 * Repository para operaciones de almacenamiento de archivos
 */
@Singleton
class StorageRepository @javax.inject.Inject constructor(
    private val storageService: FirebaseStorageService
) {

    // ===== IMÁGENES DE PERFIL =====

    suspend fun uploadProfileImage(userId: String, imageUri: android.net.Uri): Result<String> {
        return storageService.uploadProfileImage(userId, imageUri)
    }

    suspend fun deleteProfileImage(imageUrl: String): Result<Unit> {
        return storageService.deleteProfileImage(imageUrl)
    }

    // ===== IMÁGENES DE LUCHADORES =====

    suspend fun uploadWrestlerImage(wrestlerId: String, imageUri: android.net.Uri): Result<String> {
        return storageService.uploadWrestlerImage(wrestlerId, imageUri)
    }

    suspend fun uploadWrestlerImages(
        wrestlerId: String,
        imageUris: List<android.net.Uri>
    ): Result<List<String>> {
        return storageService.uploadWrestlerImages(wrestlerId, imageUris)
    }

    // ===== IMÁGENES DE EVENTOS =====

    suspend fun uploadEventPoster(eventId: String, imageUri: android.net.Uri): Result<String> {
        return storageService.uploadEventPoster(eventId, imageUri)
    }

    suspend fun uploadEventImages(
        eventId: String,
        imageUris: List<android.net.Uri>
    ): Result<List<String>> {
        return storageService.uploadEventImages(eventId, imageUris)
    }

    // ===== IMÁGENES DE NOTICIAS =====

    suspend fun uploadNewsImage(newsId: String, imageUri: android.net.Uri): Result<String> {
        return storageService.uploadNewsImage(newsId, imageUri)
    }

    // ===== LOGOS DE EMPRESAS =====

    suspend fun uploadCompanyLogo(companyId: String, imageUri: android.net.Uri): Result<String> {
        return storageService.uploadCompanyLogo(companyId, imageUri)
    }

    // ===== OPERACIONES GENERALES =====

    suspend fun uploadFile(
        path: String,
        fileName: String,
        fileUri: android.net.Uri
    ): Result<String> {
        return storageService.uploadFile(path, fileName, fileUri)
    }

    suspend fun deleteFile(fileUrl: String): Result<Unit> {
        return storageService.deleteFile(fileUrl)
    }

    suspend fun getFileMetadata(fileUrl: String): Result<Map<String, Any>> {
        return storageService.getFileMetadata(fileUrl)
    }

    suspend fun listFiles(path: String): Result<List<String>> {
        return storageService.listFiles(path)
    }

    suspend fun deleteFolder(path: String): Result<Unit> {
        return storageService.deleteFolder(path)
    }

    // ===== UTILIDADES =====

    fun extractPathFromUrl(downloadUrl: String): String? {
        return storageService.extractPathFromUrl(downloadUrl)
    }

    fun isFirebaseStorageUrl(url: String): Boolean {
        return storageService.isFirebaseStorageUrl(url)
    }

    suspend fun getFileSize(fileUrl: String): Result<Long> {
        return storageService.getFileSize(fileUrl)
    }
}