package com.example.ringsiderevolution.utils

object Constants {

    // ===== BASE DE DATOS =====
    const val DATABASE_NAME = "ringside_database"
    const val DATABASE_VERSION = 1

    // ===== EMPRESAS =====
    const val COMPANY_WWE = "WWE"
    const val COMPANY_AEW = "AEW"
    const val COMPANY_CMLL = "CMLL"
    const val COMPANY_AAA = "AAA"

    // ===== MARCAS DE WWE =====
    const val WWE_RAW = "RAW"
    const val WWE_SMACKDOWN = "SMACKDOWN"
    const val WWE_NXT = "NXT"

    // ===== RUTAS DE NAVEGACIÓN =====
    const val ROUTE_SPLASH = "splash"
    const val ROUTE_HOME = "home"
    const val ROUTE_LOGIN = "login"
    const val ROUTE_REGISTER = "register"
    const val ROUTE_AUTH = "auth"
    const val ROUTE_PROFILE = "profile"
    const val ROUTE_SETTINGS = "settings"

    const val ROUTE_COMPANY = "company/{companyName}"
    const val ROUTE_WRESTLER_DETAIL = "wrestler/{wrestlerId}"
    const val ROUTE_EVENT_DETAIL = "event/{eventId}"

    // Argumentos para navegación
    const val ARG_COMPANY_NAME = "companyName"
    const val ARG_WRESTLER_ID = "wrestlerId"
    const val ARG_EVENT_ID = "eventId"

    // WorkManager
    const val SYNC_WORK_NAME = "sync_data_work"
    const val NOTIFICATION_WORK_NAME = "notification_work"
    const val CLEANUP_WORK_NAME = "cleanup_work"

    // Preferences
    const val PREF_NAME = "ringside_preferences"
    const val PREF_USER_ID = "user_id"
    const val PREF_IS_FIRST_LAUNCH = "is_first_launch"
    const val PREF_THEME_MODE = "theme_mode"

    // ===== UI BÁSICO =====
    const val SPLASH_DURATION = 2000L

    // ===== ROLES DE USUARIO =====
    const val ROLE_ADMIN = "ADMIN"
    const val ROLE_USER = "USER"
    const val ROLE_ANONYMOUS = "ANONYMOUS"

    // ===== ESTADOS DE EVENTOS =====
    const val EVENT_STATUS_UPCOMING = "UPCOMING"
    const val EVENT_STATUS_LIVE = "LIVE"
    const val EVENT_STATUS_FINISHED = "FINISHED"

    // ===== COLECCIONES DE FIREBASE =====
    const val COLLECTION_USERS = "users"
    const val COLLECTION_WRESTLERS = "wrestlers"
    const val COLLECTION_EVENTS = "events"
    const val COLLECTION_COMMENTS = "comments"
    const val COLLECTION_COMPANIES = "companies"

    // ===== CAMPOS DE FIRESTORE =====
    // Campos de contadores
    const val FIELD_LIKES_COUNT = "likesCount"
    const val FIELD_FOLLOWERS_COUNT = "followersCount"
    const val FIELD_COMMENTS_COUNT = "commentsCount"
    const val FIELD_REPLIES_COUNT = "repliesCount"

    // Campos de timestamps
    const val FIELD_CREATED_AT = "createdAt"
    const val FIELD_UPDATED_AT = "updatedAt"
    const val FIELD_LAST_LOGIN_AT = "lastLoginAt"

    // Campos de estado
    const val FIELD_IS_ACTIVE = "isActive"
    const val FIELD_IS_EDITED = "isEdited"
    const val FIELD_IS_REPORTED = "isReported"
    const val FIELD_IS_MODERATED = "isModerated"

    // Campos de relaciones
    const val FIELD_USER_ID = "userId"
    const val FIELD_EVENT_ID = "eventId"
    const val FIELD_COMPANY_ID = "companyId"
    const val FIELD_PARENT_COMMENT_ID = "parentCommentId"

    // Campos de ordenamiento
    const val FIELD_NAME = "name"
    const val FIELD_EMAIL = "email"
    const val FIELD_DATE = "date"
    const val FIELD_STATUS = "status"
    const val FIELD_BRAND = "brand"

    // ===== RUTAS DE STORAGE =====
    const val STORAGE_PROFILES = "profiles/"
    const val STORAGE_WRESTLERS = "wrestlers/"
    const val STORAGE_EVENTS = "events/"
    const val STORAGE_NEWS = "news/"
    const val STORAGE_COMPANIES = "companies/"

    // ===== VALIDACIONES =====
    const val MIN_PASSWORD_LENGTH = 6
    const val MAX_COMMENT_LENGTH = 500
    const val MIN_DISPLAY_NAME_LENGTH = 2
    const val MAX_DISPLAY_NAME_LENGTH = 50

//    ===== GOOGLE SERVICES =====
    const val GOOGLE_WEB_CLIENT_ID = "527812269336-rbca8l7n6njdvjlm2tuadoto3dlb270v.apps.googleusercontent.com"

}