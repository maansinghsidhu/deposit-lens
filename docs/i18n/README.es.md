# DepositLens — Inspección de entrada y salida y registro de depósito de garantía

**DepositLens** (`com.northfield.depositlens`) es una aplicación de inspección de propiedades y contabilidad de depósitos de garantía para Android que funciona 100% sin conexión, construida con Kotlin, Jetpack Compose, Material 3, Room, DataStore y Jetpack Glance.

## Funciones principales
- **Cronograma de diferencias lado a lado e inspector de habitaciones**: Organice las habitaciones por unidad y compare el estado inicial de entrada con la auditoría de salida (`Sin cambios`, `Desgaste por uso`, `Daño del inquilino`, `Faltante`).
- **Lienzo de cortina dividida y superposición fantasma**: Arrastre horizontalmente a través de las fotos de las habitaciones y ajuste la opacidad para una alineación precisa.
- **Motor de depreciación por uso normal**: Prorrateo automático de vida útil para pintura interior (3 años), alfombra y base (5 años), accesorios (7 años), electrodomésticos (10 años) y cargos de limpieza sin prorrateo.
- **Sellado de evidencia inmutable**: Calcula resúmenes SHA-256 de fotos e incrusta marcas de agua de fecha y hora visibles o EXIF.
- **Panel de firmas dual para propietario e inquilino + exportaciones**: Exportaciones gratuitas sin conexión en CSV y texto, además de informes PDF judiciales Pro, redacción neutral de delta con IA de Firebase (`gemini-2.5-flash`) y sincronización opcional con Firestore.
- **Integración nativa con Android**: Receptor de imágenes compartido, accesos directos dinámicos de aplicaciones y widget de pantalla de inicio Jetpack Glance.

## Desarrollador y soporte
- **Empresa**: Northfield Software LTD (89 Queens Head Road, Birmingham, Reino Unido)
- **Soporte**: `maanindersinghsidhu@gmail.com`
- **Política de privacidad**: [PRIVACY_POLICY.es.md](PRIVACY_POLICY.es.md)
