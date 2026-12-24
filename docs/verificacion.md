# Verificación del MVP

Última revisión: 24 de diciembre de 2026, con la app compilada de esta rama y un emulador con Android 17.

| Estado | Significa |
| --- | --- |
| **Cumple** | Hay una prueba automática, o una manual en el emulador, que lo demuestra |
| **Parcial** | Está hecho y probado en parte; la columna de prueba dice qué falta |
| **Sin verificar** | Está hecho, pero solo un celular real puede demostrarlo |

Las pruebas automáticas están en `app/src/test` y corren con `./gradlew testDebugUnitTest`.

## Requisitos funcionales

| ID | Estado | Prueba automática | Prueba manual en el emulador |
| --- | --- | --- | --- |
| RF-01 | Cumple | `ScreensTest`: `newMedication_isSavedWithItsHour`, `medicationWithoutName_isNotSaved`. `CareRepositoryTest`: `blankName_isRejected` | Agregar una pastilla con nombre largo |
| RF-02 | Cumple | `CareFlowTest`: `medications_areListedByHour` | Lista con tres pastillas |
| RF-03 | Cumple | `CareRepositoryTest`: `changingTheHour_reschedules`. `AlarmPlannerTest`: `changingTheHour_doesNotRepeatADoseAlreadyAnsweredToday` | — |
| RF-04 | Cumple | `CareFlowTest`: `medication_canBeAddedAndRemoved`. `CareRepositoryTest`: `removingAMedication_keepsItsDosesAndCancelsItsAlarms` | Pregunta de confirmación |
| RF-05 | Cumple | `CareRepositoryTest`: `threeMedications_ringIndependently`. `AlarmPlannerTest`: `nextAlarm_isTomorrow_whenTodayIsDone`, `medicationAddedAfterItsHour_startsTomorrow` | — |
| RF-06 | Cumple | — | Pantalla apagada y bloqueada: pantalla completa. Otra app abierta: aviso emergente con las dos respuestas |
| RF-07 | Cumple | `ScreensTest`: `alarmButtons_areBig` | Alarma de «Vitamina D» |
| RF-08 | Sin verificar | `AlarmVolumeTest` comprueba cómo sube el volumen | Falta oírlo |
| RF-09 | Sin verificar | `SpokenPhraseTest` comprueba la frase | El emulador no tenía voz en español: el tono sonó igual. Falta oír la voz |
| RF-10 | Cumple | `CareRepositoryTest`: `alarm_isSavedBeforeItRings_andTheAnswerToo` | Apaga la alarma y muestra la hora |
| RF-11 | Cumple | `DoseTransitionsTest`: `snooze_ringsAgainTenMinutesLater`. `CareRepositoryTest`: `snoozeDelay_comesFromTheSettings`. `CareFlowTest`: `snoozeDelay_canBeChangedToFifteenMinutes` | Volvió a sonar a los 10 minutos exactos |
| RF-12 | Cumple | `DoseTransitionsTest`: `dose_canBeSnoozedThreeTimes`. `ScreensTest`: `lastWarning_cannotBeSnoozed` | Último aviso sin «Posponer» |
| RF-13 | Cumple | `AlarmFlowTest`: `unansweredAlarm_ringsForThreeMinutesAndStops`. `CareRepositoryTest`: `fourUnansweredWarnings_leaveTheDoseUnconfirmed` | Se detuvo a los 3 minutos |
| RF-14 | Cumple | `CareRepositoryTest`: `dosesAtTheSameHour_ringOneAfterTheOther` | Dos pastillas a la misma hora |
| RF-15 | Cumple | `ScreensTest`: `today_saysTheStateOfEachDoseInWords`. `AlarmPlannerTest`: `history_showsEveryDoseOfTheDayInOrder` | Los cuatro estados en pantalla |
| RF-16 | Cumple | `ScreensTest`: `today_saysTheStateOfEachDoseInWords` | «Tomada a las 8:02 a. m.» |
| RF-17 | Cumple | `ScreensTest`: `today_onlyOffersToTakeWhatCanBeTaken`. `CareRepositoryTest`: `doseTakenEarlyFromTheHistory_doesNotRing_untilItIsUndone` | Marcar una toma pospuesta |
| RF-18 | Cumple | `ScreensTest`: `undo_asksBefore`. `DoseTransitionsTest`: `undo_dependsOnWhetherTheHourHasPassed` | Botón «Corregir» |
| RF-19 | Cumple | `AlarmPlannerTest`: `snoozedDoseThatCrossesMidnight_belongsToItsDay`, `doseAtMidnight_belongsToTheNewDay` | Con la app abierta a medianoche, la pantalla pasó sola al día nuevo |
| RF-20 | Cumple | `AlarmFlowTest`: `receiver_startsTheAlarmService`, `testAlarm_neverReplacesADoseThatIsRinging` | Sonó con la pantalla apagada y no registró ninguna toma |
| RF-21 | Cumple | `AlarmBlockerTest`: alarma exacta, avisos, canal y silencio total | Permiso de avisos, pantalla completa y silencio total. «Arreglar» abrió el ajuste de pantalla completa |

## Requisitos no funcionales

| ID | Estado | Qué se comprobó | Qué falta |
| --- | --- | --- | --- |
| RNF-01 | Sin verificar | En el emulador el sonido empezó normalmente en menos de 0,5 s. Hubo un caso de 2,3 s tras un salto del reloj, y la pantalla tardó 2,1 s una vez que estaba apagada | Una noche en reposo, en los dos celulares |
| RNF-02 | Sin verificar | La voz empezó a los 2,6 s con una voz en inglés, solo para medir | Medirlo con la voz en español |
| RNF-03 | Cumple | Se mostró y se respondió con PIN activo, sin desbloquear | Repetirlo en Xiaomi, si alguno lo es (D-4) |
| RNF-04 | Sin verificar | `AlarmVolumeTest`. Con el celular en silencio, el volumen de alarma subió al máximo y luego volvió al anterior | Oírlo en silencio y con el volumen de alarma en cero |
| RNF-05 | Cumple | Sonó después de reiniciar y antes del primer desbloqueo | Repetirlo en los dos celulares |
| RNF-06 | Cumple | `AlarmPlannerTest`: `timeZoneChange_keepsTheLocalHourAndDoesNotRepeatTheDose`, `clockSetBack_doesNotSilenceDosesStillAhead`. Cambio de zona y de hora en el emulador | — |
| RNF-07 | Cumple | `AlarmBlockerTest`: `app_cannotUseTheInternet`. Sonó en modo avión | — |
| RNF-08 | Cumple | `CareRepositoryTest`: `alarm_isSavedBeforeItRings_andTheAnswerToo`. La confirmación siguió ahí tras cerrar la app a la fuerza | — |
| RNF-09 | Cumple | Revisión de las reglas de copia: excluyen todos los datos. Las voces que necesitan internet se descartan | — |
| RNF-10 | Parcial | `ContrastTest`: 7:1 o más. `ScreensTest`: alturas y letra al 200 %. Todas las pantallas revisadas con letra al 200 % | Accessibility Scanner y un recorrido completo con TalkBack |
| RNF-11 | Sin verificar | La alarma se atiende con un toque | Medir a los dos usuarios |

## Pendiente en los celulares

En cada uno de los dos celulares, y anotando modelo y versión de Android (D-4):

- [ ] No hay avisos en la pantalla principal. En Xiaomi, además, activar los ajustes de la tabla de
  [riesgos](requisitos-no-funcionales.md#riesgos).
- [ ] «Probar alarma» con el celular bloqueado: se oye el tono, sube el volumen y la voz dice la hora en español.
- [ ] «Probar alarma» en silencio y con el volumen de alarma en cero.
- [ ] «Probar alarma» mientras se usa otra app: la persona ve el aviso emergente y sabe responderlo.
- [ ] Quitar la app de recientes y comprobar que la siguiente alarma suena.
- [ ] Reiniciar, no desbloquear y esperar una alarma.
- [ ] Dejar una alarma para la mañana, con el celular sin cargar toda la noche.
- [ ] Recorrer las cuatro pantallas con TalkBack y con Accessibility Scanner.
- [ ] Cada persona atiende una alarma sin ayuda y agrega una pastilla en menos de un minuto.

Para medir los tiempos: `adb logcat -s AlarmTiming`.
