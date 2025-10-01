    package com.example.ringsiderevolution.data.firebase

    import android.net.Uri
    import com.example.ringsiderevolution.utils.Constants
    import com.google.firebase.storage.FirebaseStorage
    import com.google.firebase.storage.StorageReference
    import kotlinx.coroutines.tasks.await
    import java.io.InputStream
    import javax.inject.Inject
    import javax.inject.Singleton

    /**
     * Servicio para operaciones de almacenamiento de archivos en Firebase Storage
     */
    @Singleton
    class FirebaseStorageService @Inject constructor(
        private val storage: FirebaseStorage
    ) {

        // Referencias a carpetas principales usando constants
        private val profilesRef: StorageReference = storage.reference.child(Constants.STORAGE_PROFILES.removeSuffix("/"))
        private val wrestlersRef: StorageReference = storage.reference.child(Constants.STORAGE_WRESTLERS.removeSuffix("/"))
        private val eventsRef: StorageReference = storage.reference.child(Constants.STORAGE_EVENTS.removeSuffix("/"))
        private val newsRef: StorageReference = storage.reference.child(Constants.STORAGE_NEWS.removeSuffix("/"))
        private val companiesRef: StorageReference = storage.reference.child(Constants.STORAGE_COMPANIES.removeSuffix("/"))

        // ===== OPERACIONES DE PERFILES =====

        /**
         * Sube imagen de perfil de usuario
         */
        suspend fun uploadProfileImage(userId: String, imageUri: Uri): Result<String> {
            return try {
                val fileName = generateFileName("profile")
                val imageRef = profilesRef.child(userId).child(fileName)

                val uploadTask = imageRef.putFile(imageUri).await()
                val downloadUrl = uploadTask.storage.downloadUrl.await()

                Result.success(downloadUrl.toString())
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        /**
         * Sube imagen de perfil desde InputStream
         */
        suspend fun uploadProfileImageStream(userId: String, inputStream: InputStream, fileName: String): Result<String> {
            return try {
                val finalFileName = generateFileName("profile", fileName.substringAfterLast('.', "jpg"))
                val imageRef = profilesRef.child(userId).child(finalFileName)

                val uploadTask = imageRef.putStream(inputStream).await()
                val downloadUrl = uploadTask.storage.downloadUrl.await()

                Result.success(downloadUrl.toString())
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        /**
         * Elimina imagen de perfil anterior
         */
        suspend fun deleteProfileImage(imageUrl: String): Result<Unit> {
            return deleteFile(imageUrl)
        }

        // ===== OPERACIONES DE LUCHADORES =====

        /**
         * Sube imagen de luchador
         */
        suspend fun uploadWrestlerImage(wrestlerId: String, imageUri: Uri): Result<String> {
            return try {
                val fileName = generateFileName("wrestler")
                val imageRef = wrestlersRef.child(wrestlerId).child(fileName)

                val uploadTask = imageRef.putFile(imageUri).await()
                val downloadUrl = uploadTask.storage.downloadUrl.await()

                Result.success(downloadUrl.toString())
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        /**
         * Sube múltiples imágenes de luchador
         */
        suspend fun uploadWrestlerImages(wrestlerId: String, imageUris: List<Uri>): Result<List<String>> {
            return try {
                val downloadUrls = mutableListOf<String>()

                imageUris.forEachIndexed { index, uri ->
                    val fileName = "wrestler_${System.currentTimeMillis()}_$index.jpg"
                    val imageRef = wrestlersRef.child(wrestlerId).child(fileName)

                    val uploadTask = imageRef.putFile(uri).await()
                    val downloadUrl = uploadTask.storage.downloadUrl.await()
                    downloadUrls.add(downloadUrl.toString())
                }

                Result.success(downloadUrls)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        // ===== OPERACIONES DE EVENTOS =====

        /**
         * Sube poster de evento
         */
        suspend fun uploadEventPoster(eventId: String, imageUri: Uri): Result<String> {
            return try {
                val fileName = generateFileName("poster")
                val imageRef = eventsRef.child(eventId).child(fileName)

                val uploadTask = imageRef.putFile(imageUri).await()
                val downloadUrl = uploadTask.storage.downloadUrl.await()

                Result.success(downloadUrl.toString())
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        /**
         * Sube imágenes adicionales del evento
         */
        suspend fun uploadEventImages(eventId: String, imageUris: List<Uri>): Result<List<String>> {
            return try {
                val downloadUrls = mutableListOf<String>()

                imageUris.forEachIndexed { index, uri ->
                    val fileName = "event_${System.currentTimeMillis()}_$index.jpg"
                    val imageRef = eventsRef.child(eventId).child(fileName)

                    val uploadTask = imageRef.putFile(uri).await()
                    val downloadUrl = uploadTask.storage.downloadUrl.await()
                    downloadUrls.add(downloadUrl.toString())
                }

                Result.success(downloadUrls)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        // ===== OPERACIONES DE NOTICIAS =====

        /**
         * Sube imagen de noticia
         */
        suspend fun uploadNewsImage(newsId: String, imageUri: Uri): Result<String> {
            return try {
                val fileName = generateFileName("news")
                val imageRef = newsRef.child(newsId).child(fileName)

                val uploadTask = imageRef.putFile(imageUri).await()
                val downloadUrl = uploadTask.storage.downloadUrl.await()

                Result.success(downloadUrl.toString())
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        // ===== OPERACIONES DE EMPRESAS =====

        /**
         * Sube logo de empresa
         */
        suspend fun uploadCompanyLogo(companyId: String, imageUri: Uri): Result<String> {
            return try {
                val fileName = generateFileName("logo")
                val imageRef = companiesRef.child(companyId).child(fileName)

                val uploadTask = imageRef.putFile(imageUri).await()
                val downloadUrl = uploadTask.storage.downloadUrl.await()

                Result.success(downloadUrl.toString())
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        // ===== OPERACIONES GENERALES =====

        /**
         * Sube archivo genérico a una ruta específica
         */
        suspend fun uploadFile(path: String, fileName: String, fileUri: Uri): Result<String> {
            return try {
                val fileRef = storage.reference.child(path).child(fileName)

                val uploadTask = fileRef.putFile(fileUri).await()
                val downloadUrl = uploadTask.storage.downloadUrl.await()

                Result.success(downloadUrl.toString())
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        /**
         * Elimina archivo por URL
         */
        suspend fun deleteFile(fileUrl: String): Result<Unit> {
            return try {
                if (!isFirebaseStorageUrl(fileUrl)) {
                    return Result.failure(Exception("URL no pertenece a Firebase Storage"))
                }

                val fileRef = storage.getReferenceFromUrl(fileUrl)
                fileRef.delete().await()
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        /**
         * Obtiene información de un archivo
         */
        suspend fun getFileMetadata(fileUrl: String): Result<Map<String, Any>> {
            return try {
                val fileRef = storage.getReferenceFromUrl(fileUrl)
                val metadata = fileRef.metadata.await()

                val info = mapOf(
                    "name" to (metadata.name ?: ""),
                    "size" to metadata.sizeBytes,
                    "contentType" to (metadata.contentType ?: ""),
                    "timeCreated" to (metadata.creationTimeMillis),
                    "updated" to (metadata.updatedTimeMillis)
                )

                Result.success(info)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        /**
         * Lista archivos en una carpeta específica
         */
        suspend fun listFiles(path: String): Result<List<String>> {
            return try {
                val folderRef = storage.reference.child(path)
                val listResult = folderRef.listAll().await()

                val fileUrls = mutableListOf<String>()
                for (item in listResult.items) {
                    val downloadUrl = item.downloadUrl.await()
                    fileUrls.add(downloadUrl.toString())
                }

                Result.success(fileUrls)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        /**
         * Elimina toda una carpeta con sus archivos
         */
        suspend fun deleteFolder(path: String): Result<Unit> {
            return try {
                val folderRef = storage.reference.child(path)
                val listResult = folderRef.listAll().await()

                // Eliminar todos los archivos
                for (item in listResult.items) {
                    item.delete().await()
                }

                // Eliminar subcarpetas recursivamente
                for (prefix in listResult.prefixes) {
                    deleteFolder(prefix.path).getOrThrow()
                }

                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        // ===== UTILIDADES =====

        /**
         * Genera nombre de archivo único con timestamp
         */
        private fun generateFileName(prefix: String, extension: String = "jpg"): String {
            return "${prefix}_${System.currentTimeMillis()}.$extension"
        }

        /**
         * Extrae el path de Storage de una URL completa
         */
        fun extractPathFromUrl(downloadUrl: String): String? {
            return try {
                val uri = Uri.parse(downloadUrl)
                uri.path?.removePrefix("/v0/b/")?.substringAfter("/o/")?.substringBefore("?")
            } catch (e: Exception) {
                null
            }
        }

        /**
         * Verifica si una URL pertenece a Firebase Storage
         */
        fun isFirebaseStorageUrl(url: String): Boolean {
            return url.contains("firebasestorage.googleapis.com") ||
                    url.contains("firebase")
        }

        /**
         * Obtiene el tamaño de un archivo sin descargarlo
         */
        suspend fun getFileSize(fileUrl: String): Result<Long> {
            return try {
                val fileRef = storage.getReferenceFromUrl(fileUrl)
                val metadata = fileRef.metadata.await()
                Result.success(metadata.sizeBytes)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }