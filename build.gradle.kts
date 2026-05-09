// Archivo de configuración principal del proyecto
// Aquí se declaran los plugins que usarán los módulos hijos
plugins {
    alias(libs.plugins.android.aplicacion) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.ksp) apply false
}
