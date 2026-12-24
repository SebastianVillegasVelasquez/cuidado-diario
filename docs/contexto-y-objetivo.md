# Contexto y objetivo

## Contexto

La app es para dos adultos mayores de una misma familia que toman varias pastillas al día, a horas
distintas. Cada uno la usa en su propio celular Android.

Tienen dos problemas:

1. **Se les pasa la hora.** Una notificación pequeña no basta: no la oyen, no la ven o la descartan.
2. **No recuerdan si ya la tomaron.** Es el más delicado, porque la duda puede llevar a repetir una
   dosis o a saltársela.

## Objetivo

Que cada persona se entere de que es hora de una pastilla y que, en cualquier momento del día, pueda
responder con certeza: **¿ya me la tomé?**

## Cómo sabremos que funciona

Se evalúa usando la app dos semanas en los dos celulares:

- Todas las alarmas sonaron y aparecieron en pantalla a su hora.
- Los dos atienden una alarma sin ayuda.
- Los dos miran la pantalla principal y dicen correctamente qué pastillas ya tomaron.

## Alcance del MVP

**Incluye**

- Lista de pastillas, cada una con nombre y hora, que se repite todos los días.
- Alarma a pantalla completa, con volumen creciente y voz.
- Dos respuestas: «Ya la tomé» y «Posponer».
- Historia del día.

**No incluye**

- Panel de administrador, cuentas, servidor o sincronización entre celulares.
- Avisos a un familiar cuando una toma queda sin confirmar.
- Días de la semana, tratamientos con fecha de fin, dosis o inventario.
- Condiciones médicas de cada pastilla (segunda fase).

## Límites

La app **recuerda y registra; no da indicaciones médicas**. No decide si una pastilla se debe tomar, no
recomienda recuperar una toma olvidada y no interpreta mediciones. Ante la duda, remite al médico.

El registro dice lo que la persona *confirmó*, no lo que ocurrió. Por eso una toma sin respuesta se
llama «Sin confirmar» y nunca «No tomada».

## Glosario

| Término | Significado |
| --- | --- |
| Pastilla | Un nombre y una hora. Si se toma dos veces al día, son dos entradas. |
| Toma | Una pastilla en un día concreto. Es lo que se confirma o se pospone. |
| Alarma | El aviso a pantalla completa, con sonido y voz, de una toma. |
| Historia del día | Las tomas de hoy con su estado. |
