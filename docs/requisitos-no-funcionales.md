# Requisitos no funcionales

Los números son metas del proyecto y se miden en los celulares reales, no en el emulador.

| ID | Requisito | Cómo se verifica |
| --- | --- | --- |
| RNF-01 | **Puntualidad.** La alarma se ve y suena como máximo 2 segundos después de la hora programada. | Con el celular en reposo toda la noche y sin cargar |
| RNF-02 | **Voz.** Empieza como máximo 5 segundos después del sonido y nunca lo retrasa. | Medición en ambos celulares |
| RNF-03 | **Pantalla de bloqueo.** La alarma se muestra y se responde sin desbloquear. | Prueba manual con PIN activo |
| RNF-04 | **Volumen.** Usa el canal de alarma, no el de multimedia. Sube del 30 % al 100 % en 30 segundos. Mientras suena, la app pone el volumen de alarma al máximo, y al terminar lo deja como estaba. Suena con el celular en silencio. | Prueba en silencio y con el volumen de alarma en cero |
| RNF-05 | **Reinicio.** Las alarmas se recuperan al reiniciar, incluso antes del primer desbloqueo. | Reiniciar, no desbloquear y esperar la hora |
| RNF-06 | **Cambios de hora.** Las alarmas se recalculan si cambia la hora o la zona horaria. | Cambio manual en ajustes |
| RNF-07 | **Sin conexión.** Todo funciona en modo avión. La app no pide permiso de internet. | Revisión del manifiesto |
| RNF-08 | **Persistencia.** Una confirmación queda guardada antes de mostrarse como tomada. | Cerrar la app a la fuerza justo después de confirmar |
| RNF-09 | **Privacidad.** Los datos no salen del celular ni entran en la copia de seguridad en la nube. | Revisión de las reglas de copia |
| RNF-10 | **Accesibilidad.** Contraste de texto de 7:1 o más, botones principales de 96 dp o más, y uso completo con la letra del sistema al 200 % y con TalkBack. | Accessibility Scanner y prueba manual |
| RNF-11 | **Simplicidad.** Atender una alarma toma un solo toque. Agregar una pastilla, menos de un minuto. | Prueba con los dos usuarios |

RNF-09 tiene un costo: al cambiar de celular hay que escribir la lista otra vez. Es aceptable con una
lista corta.

## Qué exige Android

El proyecto usa `minSdk 26` y `targetSdk 37`.

| Tema | Decisión | Motivo |
| --- | --- | --- |
| Programar | `AlarmManager.setAlarmClock()` | El sistema la entrega a la hora exacta y sale del modo de ahorro si hace falta. WorkManager no garantiza la hora. |
| Permiso de hora exacta | `USE_EXACT_ALARM` (Android 13+) y `SCHEDULE_EXACT_ALARM` hasta Android 12L | El primero se concede solo y no se puede revocar. En Google Play está limitado a apps de alarma o calendario. |
| Pantalla completa | Notificación con `USE_FULL_SCREEN_INTENT` | Es el mecanismo para abrir la alarma sobre el bloqueo. Desde Android 14 se consulta con `canUseFullScreenIntent()`. |
| Sonido | `USAGE_ALARM`, también en la voz | En Android 17 el audio en segundo plano está restringido. Con permiso de alarma exacta y `USAGE_ALARM`, las alarmas quedan exentas del requisito adicional para `targetSdk 37`. |
| Mantenerla sonando | Servicio en primer plano de tipo `systemExempted` | Está permitido para apps con permiso de alarma exacta. |
| Voz | `TextToSpeech` de Android | Viene en el sistema. Hay que comprobar que exista una voz en español que funcione sin conexión. |
| Reinicio | `LOCKED_BOOT_COMPLETED` y almacenamiento protegido por dispositivo | Android borra las alarmas al apagar. Sin esto, un reinicio nocturno por actualización silencia la mañana. |
| Datos | Room | Dos tablas, consultas por día y migraciones. Alternativa: DataStore, más simple para la lista pero incómodo para la historia. |

### Modelo de datos

| Tabla | Campos |
| --- | --- |
| `medication` | `id`, `name`, `time`, `effective_from`, `active` |
| `dose` | `id`, `medication_id`, `medication_name`, `scheduled_at`, `status`, `answered_at`, `snooze_count`, `ring_at` |

`dose` copia el nombre para que cambiar o quitar una pastilla no altere lo ya registrado. Un índice único
sobre `medication_id` y `scheduled_at` impide duplicar una toma.

- `scheduled_at` es una hora local: al cambiar de zona horaria la toma no se mueve ni se repite.
- `effective_from` indica desde cuándo rige la hora. Sin él no se distingue una pastilla recién agregada de una
  toma que no sonó.
- `ring_at` guarda cuándo vuelve a sonar una toma pospuesta, para recuperarla después de un reinicio.

## Riesgos

| Riesgo | Qué pasa | Mitigación |
| --- | --- | --- |
| La alarma suena mientras se usa el celular | Android muestra una notificación emergente en lugar de la pantalla completa | Se acepta el aviso emergente, con los dos botones. `SYSTEM_ALERT_WINDOW` se descarta por ahora: se activa a mano, es un permiso sensible y puede tapar una llamada. Se reconsidera si alguno de los dos no ve o no entiende el aviso |
| Celular Xiaomi | Puede cerrar la app o bloquear la pantalla de alarma | Activar inicio automático, batería sin restricciones, mostrar en pantalla de bloqueo y ventanas emergentes en segundo plano. RF-21 lo avisa hasta donde Android permite consultarlo |
| Celular apagado | No suena nada | Al encender, la toma suena si pasaron 15 minutos o menos (D-6). Si no, aparece «Sin confirmar» |
| Toque accidental en «Ya la tomé» | Queda registrada una toma que no ocurrió | Botones separados, un segundo sin respuesta táctil al abrir y opción de deshacer (RF-18) |
| Confirmar sin haberla tomado | La historia es incorrecta | El texto es una afirmación en primera persona. No tiene solución técnica en el MVP |

**Orden recomendado:** construir primero una prueba mínima con una alarma fija, pantalla completa, sonido
y voz, e instalarla en los dos celulares. Es la parte que puede obligar a cambiar el diseño.

## Fuentes

- [Alarmas exactas](https://developer.android.com/develop/background-work/services/alarms/schedule)
- [Límites de la pantalla completa](https://source.android.com/docs/core/permissions/fsi-limits)
- [Notificaciones urgentes](https://developer.android.com/develop/ui/views/notifications/time-sensitive)
- [Cambios de Android 17](https://developer.android.com/about/versions/17/behavior-changes-17)
- [Tipos de servicio en primer plano](https://developer.android.com/develop/background-work/services/fgs/service-types)
- [Direct Boot](https://developer.android.com/privacy-and-security/direct-boot)
- [Restricciones de Xiaomi](https://dontkillmyapp.com/xiaomi)
