# Documentación de Cuidado Diario

| Documento | Responde a |
| --- | --- |
| [Contexto y objetivo](contexto-y-objetivo.md) | Para quién es, qué problema resuelve y qué queda fuera |
| [Requisitos funcionales](requisitos-funcionales.md) | Qué hace la app |
| [Requisitos no funcionales](requisitos-no-funcionales.md) | Con qué calidad lo hace, y qué exige Android para lograrlo |
| [Diseño](diseno.md) | Pantallas, textos, colores, tamaños y accesibilidad |
| [Verificación](verificacion.md) | Qué requisitos están comprobados, cómo, y qué falta probar en los celulares |

## Decisiones pendientes

Cada una tiene un valor propuesto, que es el que usan los demás documentos.

| # | Pregunta | Propuesta | Por qué importa |
| --- | --- | --- | --- |
| D-1 | ¿Cuántas veces se puede posponer la misma toma? | 3 | Sin límite, la toma se aplaza todo el día. Con 1, un mal momento la deja sin confirmar. |
| D-2 | ¿Qué pasa si nadie responde a la alarma? | Suena 3 minutos y se pospone sola; esa posposición cuenta para el límite | Una alarma que se rinde en silencio es la falla que la app debe evitar. |
| D-3 | ¿Desde cuándo se puede marcar una toma antes de su hora? | 60 minutos antes | Permite adelantarse un poco sin marcar por error la pastilla de la noche. |
| D-4 | ¿Qué celulares y versiones de Android usan los dos? | Sin confirmar | Define qué permisos hay que activar a mano y en qué equipos se prueba. |
| D-5 | ¿Qué condiciones indicó el médico para cada pastilla? | Ninguna hasta tener la indicación | Ver [Condiciones médicas](requisitos-funcionales.md#condiciones-médicas). |
| D-6 | ¿Hasta cuándo suena una alarma atrasada, por ejemplo al encender el celular? | 15 minutos después de su hora; más tarde queda «Sin confirmar» | Un reinicio breve no debe silenciar una toma, pero tampoco debe sonar horas después. |
| D-7 | ¿Qué pasa al cambiar la hora de una pastilla cuya toma de hoy ya se respondió o venció? | La hora nueva empieza mañana | Volver a pedirla hoy podría llevar a repetir la dosis. |
