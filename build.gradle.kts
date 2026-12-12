// Arquivo de build da raiz: só declara os plugins usados pelos módulos.
// "apply false" = o plugin fica disponível, mas cada módulo decide se usa.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.serialization) apply false
}
