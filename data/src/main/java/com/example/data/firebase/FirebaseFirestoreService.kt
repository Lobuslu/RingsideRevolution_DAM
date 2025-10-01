    package com.example.ringsiderevolution.data.firebase

    import com.google.firebase.firestore.FirebaseFirestore
    import com.google.firebase.firestore.Query
    import com.example.ringsiderevolution.data.entities.User
    import com.example.ringsiderevolution.data.entities.Company
    import com.example.ringsiderevolution.data.entities.Comment
    import com.example.ringsiderevolution.data.entities.Event
    import com.example.ringsiderevolution.data.entities.Wrestler
    import com.example.ringsiderevolution.utils.Constants
    import kotlinx.coroutines.tasks.await
    import javax.inject.Inject
    import javax.inject.Singleton

    /**
     * Servicio para operaciones CRUD en Firestore para todas las entidades
     */
    @Singleton
    class FirebaseFirestoreService @Inject constructor(
        private val firestore: FirebaseFirestore
    ) {

        // Collections
        private val usersCollection = firestore.collection(Constants.COLLECTION_USERS)
        private val commentsCollection = firestore.collection(Constants.COLLECTION_COMMENTS)
        private val eventsCollection = firestore.collection(Constants.COLLECTION_EVENTS)
        private val wrestlersCollection = firestore.collection(Constants.COLLECTION_WRESTLERS)
        private val companiesCollection = firestore.collection(Constants.COLLECTION_COMPANIES)

        // ===== OPERACIONES DE USUARIOS =====

        /**
         * Guarda o actualiza un usuario
         */
        suspend fun saveUser(user: User): Result<Unit> {
            return try {
                usersCollection.document(user.id).set(user).await()
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        /**
         * Obtiene un usuario por ID
         */
        suspend fun getUserById(userId: String): Result<User?> {
            return try {
                val doc = usersCollection.document(userId).get().await()
                val user = if (doc.exists()) doc.toObject(User::class.java) else null
                Result.success(user)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        /**
         * Obtiene un usuario por email
         */
        suspend fun getUserByEmail(email: String): Result<User?> {
            return try {
                val snapshot = usersCollection
                    .whereEqualTo(Constants.FIELD_EMAIL, email)
                    .get().await()
                val user = snapshot.documents.firstOrNull()?.toObject(User::class.java)
                Result.success(user)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        /**
         * Obtiene todos los usuarios
         */
        suspend fun getAllUsers(): Result<List<User>> {
            return try {
                val snapshot = usersCollection
                    .orderBy(Constants.FIELD_CREATED_AT, Query.Direction.DESCENDING)
                    .get().await()
                val users = snapshot.documents.mapNotNull { it.toObject(User::class.java) }
                Result.success(users)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        /**
         * Actualiza campos específicos de un usuario
         */
        suspend fun updateUser(userId: String, updates: Map<String, Any>): Result<Unit> {
            return try {
                val finalUpdates = updates + (Constants.FIELD_UPDATED_AT to System.currentTimeMillis())
                usersCollection.document(userId).update(finalUpdates).await()
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        /**
         * Elimina un usuario
         */
        suspend fun deleteUser(userId: String): Result<Unit> {
            return try {
                usersCollection.document(userId).delete().await()
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        // ===== OPERACIONES DE COMENTARIOS =====

        /**
         * Guarda un comentario
         */
        suspend fun saveComment(comment: Comment): Result<Unit> {
            return try {
                commentsCollection.document(comment.id).set(comment).await()
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        /**
         * Obtiene comentarios de un evento
         */
        suspend fun getCommentsByEvent(eventId: String): Result<List<Comment>> {
            return try {
                val snapshot = commentsCollection
                    .whereEqualTo(Constants.FIELD_EVENT_ID, eventId)
                    .orderBy(Constants.FIELD_CREATED_AT, Query.Direction.DESCENDING)
                    .get().await()
                val comments = snapshot.documents.mapNotNull { it.toObject(Comment::class.java) }
                Result.success(comments)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        /**
         * Obtiene comentarios principales de un evento (no respuestas)
         */
        suspend fun getMainCommentsByEvent(eventId: String): Result<List<Comment>> {
            return try {
                val snapshot = commentsCollection
                    .whereEqualTo(Constants.FIELD_EVENT_ID, eventId)
                    .whereEqualTo(Constants.FIELD_PARENT_COMMENT_ID, null)
                    .orderBy(Constants.FIELD_CREATED_AT, Query.Direction.DESCENDING)
                    .get().await()
                val comments = snapshot.documents.mapNotNull { it.toObject(Comment::class.java) }
                Result.success(comments)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        /**
         * Obtiene respuestas de un comentario
         */
        suspend fun getRepliesByComment(commentId: String): Result<List<Comment>> {
            return try {
                val snapshot = commentsCollection
                    .whereEqualTo(Constants.FIELD_PARENT_COMMENT_ID, commentId)
                    .orderBy(Constants.FIELD_CREATED_AT, Query.Direction.ASCENDING)
                    .get().await()
                val replies = snapshot.documents.mapNotNull { it.toObject(Comment::class.java) }
                Result.success(replies)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        /**
         * Obtiene comentarios de un usuario
         */
        suspend fun getCommentsByUser(userId: String): Result<List<Comment>> {
            return try {
                val snapshot = commentsCollection
                    .whereEqualTo(Constants.FIELD_USER_ID, userId)
                    .orderBy(Constants.FIELD_CREATED_AT, Query.Direction.DESCENDING)
                    .get().await()
                val comments = snapshot.documents.mapNotNull { it.toObject(Comment::class.java) }
                Result.success(comments)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        /**
         * Actualiza un comentario
         */
        suspend fun updateComment(commentId: String, updates: Map<String, Any>): Result<Unit> {
            return try {
                val finalUpdates = updates + (Constants.FIELD_UPDATED_AT to System.currentTimeMillis())
                commentsCollection.document(commentId).update(finalUpdates).await()
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        /**
         * Elimina un comentario
         */
        suspend fun deleteComment(commentId: String): Result<Unit> {
            return try {
                commentsCollection.document(commentId).delete().await()
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        // ===== OPERACIONES DE EVENTOS =====

        /**
         * Guarda un evento
         */
        suspend fun saveEvent(event: Event): Result<Unit> {
            return try {
                eventsCollection.document(event.id).set(event).await()
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        /**
         * Obtiene un evento por ID
         */
        suspend fun getEventById(eventId: String): Result<Event?> {
            return try {
                val doc = eventsCollection.document(eventId).get().await()
                val event = if (doc.exists()) doc.toObject(Event::class.java) else null
                Result.success(event)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        /**
         * Obtiene eventos por empresa
         */
        suspend fun getEventsByCompany(companyId: String): Result<List<Event>> {
            return try {
                val snapshot = eventsCollection
                    .whereEqualTo(Constants.FIELD_COMPANY_ID, companyId)
                    .orderBy(Constants.FIELD_DATE, Query.Direction.DESCENDING)
                    .get().await()
                val events = snapshot.documents.mapNotNull { it.toObject(Event::class.java) }
                Result.success(events)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        /**
         * Obtiene eventos por estado
         */
        suspend fun getEventsByStatus(status: String): Result<List<Event>> {
            return try {
                val snapshot = eventsCollection
                    .whereEqualTo(Constants.FIELD_STATUS, status)
                    .orderBy(Constants.FIELD_DATE, Query.Direction.ASCENDING)
                    .get().await()
                val events = snapshot.documents.mapNotNull { it.toObject(Event::class.java) }
                Result.success(events)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        /**
         * Obtiene eventos de WWE por marca
         */
        suspend fun getWWEEventsByBrand(brand: String): Result<List<Event>> {
            return try {
                val snapshot = eventsCollection
                    .whereEqualTo(Constants.FIELD_COMPANY_ID, Constants.COMPANY_WWE)
                    .whereEqualTo(Constants.FIELD_BRAND, brand)
                    .orderBy(Constants.FIELD_DATE, Query.Direction.DESCENDING)
                    .get().await()
                val events = snapshot.documents.mapNotNull { it.toObject(Event::class.java) }
                Result.success(events)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        /**
         * Actualiza un evento
         */
        suspend fun updateEvent(eventId: String, updates: Map<String, Any>): Result<Unit> {
            return try {
                val finalUpdates = updates + (Constants.FIELD_UPDATED_AT to System.currentTimeMillis())
                eventsCollection.document(eventId).update(finalUpdates).await()
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        /**
         * Elimina un evento
         */
        suspend fun deleteEvent(eventId: String): Result<Unit> {
            return try {
                eventsCollection.document(eventId).delete().await()
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        // ===== OPERACIONES DE LUCHADORES =====

        /**
         * Guarda un luchador
         */
        suspend fun saveWrestler(wrestler: Wrestler): Result<Unit> {
            return try {
                wrestlersCollection.document(wrestler.id).set(wrestler).await()
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        /**
         * Obtiene un luchador por ID
         */
        suspend fun getWrestlerById(wrestlerId: String): Result<Wrestler?> {
            return try {
                val doc = wrestlersCollection.document(wrestlerId).get().await()
                val wrestler = if (doc.exists()) doc.toObject(Wrestler::class.java) else null
                Result.success(wrestler)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        /**
         * Obtiene luchadores por empresa
         */
        suspend fun getWrestlersByCompany(companyId: String): Result<List<Wrestler>> {
            return try {
                val snapshot = wrestlersCollection
                    .whereEqualTo(Constants.FIELD_COMPANY_ID, companyId)
                    .whereEqualTo(Constants.FIELD_IS_ACTIVE, false)
                    .orderBy(Constants.FIELD_NAME, Query.Direction.ASCENDING)
                    .get().await()
                val wrestlers = snapshot.documents.mapNotNull { it.toObject(Wrestler::class.java) }
                Result.success(wrestlers)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        /**
         * Obtiene luchadores de WWE por marca
         */
        suspend fun getWWEWrestlersByBrand(brand: String): Result<List<Wrestler>> {
            return try {
                val snapshot = wrestlersCollection
                    .whereEqualTo(Constants.FIELD_COMPANY_ID, Constants.COMPANY_WWE)
                    .whereEqualTo(Constants.FIELD_BRAND, brand)
                    .whereEqualTo(Constants.FIELD_IS_ACTIVE, true)
                    .orderBy(Constants.FIELD_NAME, Query.Direction.ASCENDING)
                    .get().await()
                val wrestlers = snapshot.documents.mapNotNull { it.toObject(Wrestler::class.java) }
                Result.success(wrestlers)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        /**
         * Busca luchadores por nombre
         */
        suspend fun searchWrestlers(query: String): Result<List<Wrestler>> {
            return try {
                val endQuery = query + "\uf8ff"
                val snapshot = wrestlersCollection
                    .whereGreaterThanOrEqualTo(Constants.FIELD_NAME, query)
                    .whereLessThan(Constants.FIELD_NAME, endQuery)
                    .whereEqualTo(Constants.FIELD_IS_ACTIVE, true)
                    .get().await()
                val wrestlers = snapshot.documents.mapNotNull { it.toObject(Wrestler::class.java) }
                Result.success(wrestlers)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        /**
         * Actualiza un luchador
         */
        suspend fun updateWrestler(wrestlerId: String, updates: Map<String, Any>): Result<Unit> {
            return try {
                val finalUpdates = updates + (Constants.FIELD_UPDATED_AT to System.currentTimeMillis())
                wrestlersCollection.document(wrestlerId).update(finalUpdates).await()
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        /**
         * Elimina un luchador
         */
        suspend fun deleteWrestler(wrestlerId: String): Result<Unit> {
            return try {
                wrestlersCollection.document(wrestlerId).delete().await()
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        // ===== OPERACIONES DE EMPRESAS =====

        /**
         * Guarda una empresa
         */
        suspend fun saveCompany(company: Company): Result<Unit> {
            return try {
                companiesCollection.document(company.id).set(company).await()
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        /**
         * Obtiene una empresa por ID
         */
        suspend fun getCompanyById(companyId: String): Result<Company?> {
            return try {
                val doc = companiesCollection.document(companyId).get().await()
                val company = if (doc.exists()) doc.toObject(Company::class.java) else null
                Result.success(company)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        /**
         * Obtiene todas las empresas activas
         */
        suspend fun getActiveCompanies(): Result<List<Company>> {
            return try {
                val snapshot = companiesCollection
                    .whereEqualTo(Constants.FIELD_IS_ACTIVE, true)
                    .orderBy(Constants.FIELD_NAME, Query.Direction.ASCENDING)
                    .get().await()
                val companies = snapshot.documents.mapNotNull { it.toObject(Company::class.java) }
                Result.success(companies)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        /**
         * Inicializa las empresas predeterminadas
         */
        suspend fun initializeDefaultCompanies(): Result<Unit> {
            return try {
                val defaultCompanies = listOf(
                    Company(
                        id = Constants.COMPANY_WWE,
                        name = "World Wrestling Entertainment",
                        description = "La empresa de entretenimiento deportivo más grande del mundo"
                    ),
                    Company(
                        id = Constants.COMPANY_AEW,
                        name = "All Elite Wrestling",
                        description = "Promoción de lucha libre profesional estadounidense"
                    ),
                    Company(
                        id = Constants.COMPANY_CMLL,
                        name = "Consejo Mundial de Lucha Libre",
                        description = "La empresa de lucha libre más antigua del mundo"
                    ),
                    Company(
                        id = Constants.COMPANY_AAA,
                        name = "Lucha Libre AAA Worldwide",
                        description = "Promoción de lucha libre mexicana"
                    )
                )

                defaultCompanies.forEach { company ->
                    companiesCollection.document(company.id).set(company).await()
                }
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        /**
         * Actualiza una empresa
         */
        suspend fun updateCompany(companyId: String, updates: Map<String, Any>): Result<Unit> {
            return try {
                val finalUpdates = updates + (Constants.FIELD_UPDATED_AT to System.currentTimeMillis())
                companiesCollection.document(companyId).update(finalUpdates).await()
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        /**
         * Elimina una empresa
         */
        suspend fun deleteCompany(companyId: String): Result<Unit> {
            return try {
                companiesCollection.document(companyId).delete().await()
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        // ===== OPERACIONES GENERALES =====

        /**
         * Incrementa un campo numérico en un documento
         */
        suspend fun incrementField(
            collectionPath: String,
            documentId: String,
            field: String,
            incrementBy: Double
        ): Result<Unit> {
            return try {
                firestore.collection(collectionPath)
                    .document(documentId)
                    .update(field, com.google.firebase.firestore.FieldValue.increment(incrementBy))
                    .await()
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        /**
         * Verifica si un documento existe
         */
        suspend fun documentExists(collectionPath: String, documentId: String): Result<Boolean> {
            return try {
                val doc = firestore.collection(collectionPath).document(documentId).get().await()
                Result.success(doc.exists())
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    }