# Política de privacidad — DepositLens

**Fecha de vigencia:** 27 de diciembre de 2026  
**Desarrollador:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Dirección:** 89 Queens Head Road, Birmingham, Reino Unido  
**URL en línea:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#deposit-lens

## 1. Almacenamiento local sin conexión
DepositLens opera 100% sin conexión de forma predeterminada, sin muro de cuentas obligatorio. Las unidades de inspección, listas de habitaciones, cálculos de depreciación, firmas y fotos de inspección selladas se almacenan localmente en su dispositivo dentro del almacenamiento privado de la aplicación (base de datos Room, preferencias DataStore y archivos locales).

## 2. Acceso a la cámara y fotos compartidas
DepositLens solicita `android.permission.CAMERA` únicamente cuando elige fotografiar una habitación durante una inspección, y accede a las imágenes que comparte explícitamente para calcular hashes SHA-256 y aplicar marcas de agua de fecha y hora.

## 3. Sincronización en la nube Pro opcional y lógica de IA de Firebase
- **Inicio de sesión opcional con Google y sincronización en Cloud Firestore**: Si elige iniciar sesión mediante Google Credential Manager en Configuración, sus registros se aíslan en su ruta de usuario autenticada bajo la base de datos `deposit-lens`.
- **Lógica de IA de Firebase (`gemini-2.5-flash`)**: Cuando toca explícitamente **Redactar delta neutral (IA)** en un plan Pro mientras está en línea, los metadatos del par de habitaciones y las fotos seleccionadas se envían a la lógica de IA de Firebase únicamente para generar un resumen neutral de condición. Ningún dato se utiliza para publicidad de terceros.

## 4. Google Play Billing
Las suscripciones y desbloqueos Pro únicos se procesan directamente mediante Google Play Billing. Northfield Software LTD nunca recibe ni almacena los datos de su tarjeta de pago.

## 5. Eliminación de datos y contacto
Puede eliminar cualquier unidad localmente en cualquier momento, cerrar sesión en Configuración o solicitar la eliminación de registros en la nube contactando a `maanindersinghsidhu@gmail.com`.
